#!/usr/bin/env python3
"""
Builds the pre-populated offline SQLite database for ShuiJiao (睡覺):
  - CC-CEDICT (~124,000+ Traditional Chinese <-> English entries)
  - Unicode Unihan (kVietnamese Hán-Việt readings + Simplified<->Traditional variants)
  - MakeMeAHanzi (~9,500+ characters with radicals, decomposition, etymology & stroke medians)
  - Curated TOCFL Vietnamese/English entries from app/src/main/assets/offline_dictionary.tsv

Output: app/src/main/assets/shuijiao_preloaded.db.gz
"""

import gzip
import json
import os
import re
import shutil
import sqlite3
import unicodedata
import urllib.request
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CACHE_DIR = ROOT / "scripts" / "cache"
ASSETS_DIR = ROOT / "app" / "src" / "main" / "assets"
CURATED_TSV = ASSETS_DIR / "offline_dictionary.tsv"
OUT_DB = CACHE_DIR / "shuijiao_preloaded.db"
OUT_GZ = ASSETS_DIR / "shuijiao_preloaded.bin"

URLS = {
    "cedict.txt.gz": "https://www.mdbg.net/chinese/export/cedict/cedict_1_0_ts_utf-8_mdbg.txt.gz",
    "Unihan.zip": "https://www.unicode.org/Public/UCD/latest/ucd/Unihan.zip",
    "mmh_dictionary.txt": "https://raw.githubusercontent.com/skishore/makemeahanzi/master/dictionary.txt",
    "mmh_graphics.txt": "https://raw.githubusercontent.com/skishore/makemeahanzi/master/graphics.txt",
}

TONE_VOWELS = {
    "a": "āáǎàa",
    "e": "ēéěèe",
    "i": "īíǐìi",
    "o": "ōóǒòo",
    "u": "ūúǔùu",
    "ü": "ǖǘǚǜü",
}


def download_file(name: str, url: str) -> Path:
    CACHE_DIR.mkdir(parents=True, exist_ok=True)
    dest = CACHE_DIR / name
    if dest.exists() and dest.stat().st_size > 1024:
        print(f"[cache] {name} ({dest.stat().st_size / 1024 / 1024:.2f} MB)")
        return dest
    print(f"[download] {url} -> {dest}")
    req = urllib.request.Request(url, headers={"User-Agent": "ShuiJiao-OfflineDB-Builder/1.0"})
    with urllib.request.urlopen(req, timeout=120) as resp, open(dest, "wb") as f:
        shutil.copyfileobj(resp, f)
    print(f"[ok] {name} ({dest.stat().st_size / 1024 / 1024:.2f} MB)")
    return dest


def normalize_search(text: str) -> str:
    decomposed = unicodedata.normalize("NFD", text.lower())
    stripped = "".join(ch for ch in decomposed if unicodedata.category(ch) != "Mn")
    return stripped.replace("đ", "d").replace(" ", "").strip()


def numbered_syllable_to_marked(syl: str) -> str:
    m = re.match(r"^([a-zA-ZüÜvV:]+)([1-5])$", syl)
    if not m:
        return syl.replace("u:", "ü").replace("v", "ü")
    base = m.group(1).replace("u:", "ü").replace("U:", "Ü").replace("v", "ü").replace("V", "Ü")
    tone = int(m.group(2))
    if tone == 5:
        return base
    lower = base.lower()
    idx = -1
    for vowel in ("a", "e"):
        pos = lower.find(vowel)
        if pos != -1:
            idx = pos
            break
    if idx == -1 and "ou" in lower:
        idx = lower.find("o")
    if idx == -1:
        for i in range(len(lower) - 1, -1, -1):
            if lower[i] in TONE_VOWELS:
                idx = i
                break
    if idx == -1:
        return base
    ch = lower[idx]
    marked = TONE_VOWELS[ch][tone - 1]
    if base[idx].isupper():
        marked = marked.upper()
    return base[:idx] + marked + base[idx + 1 :]


def convert_cedict_pinyin(raw_pinyin: str) -> str:
    # Split on spaces AND separate concatenated numbered syllables like "shi2ke4"
    tokens = []
    for part in raw_pinyin.split():
        sub = re.findall(r"[a-zA-ZüÜvV:]+[1-5]|[^a-zA-ZüÜvV:1-5]+|[a-zA-ZüÜvV:]+", part)
        tokens.extend(sub if sub else [part])
    return " ".join(numbered_syllable_to_marked(p) for p in tokens)


# Verified standard Sino-Vietnamese (Hán-Việt) readings to override Unihan's alphabetical Nôm entries
VERIFIED_HAN_VIET: dict[str, str] = {
    "一": "Nhất", "二": "Nhị", "三": "Tam", "四": "Tứ", "五": "Ngũ",
    "六": "Lục", "七": "Thất", "八": "Bát", "九": "Cửu", "十": "Thập",
    "百": "Bách", "千": "Thiên", "萬": "Vạn", "零": "Linh",
    "人": "Nhân", "大": "Đại", "小": "Tiểu", "中": "Trung", "國": "Quốc",
    "台": "Đài", "臺": "Đài", "灣": "Loan", "越": "Việt", "南": "Nam",
    "北": "Bắc", "東": "Đông", "西": "Tây", "上": "Thượng", "下": "Hạ",
    "天": "Thiên", "地": "Địa", "山": "Sơn", "水": "Thủy", "火": "Hỏa",
    "風": "Phong", "雨": "Vũ", "日": "Nhật", "月": "Nguyệt", "木": "Mộc",
    "花": "Hoa", "金": "Kim", "土": "Thổ", "石": "Thạch", "玉": "Ngọc",
    "你": "Nhĩ", "我": "Ngã", "他": "Tha", "她": "Tha", "們": "Môn",
    "好": "Hảo", "不": "Bất", "是": "Thị", "有": "Hữu", "無": "Vô",
    "沒": "Một", "在": "Tại", "的": "Đích", "了": "Liễu", "和": "Hòa",
    "喜": "Hỷ", "歡": "Hoan", "愛": "Ái", "心": "Tâm", "情": "Tình",
    "感": "Cảm", "謝": "Tạ", "對": "Đối", "起": "Khởi", "客": "Khách",
    "氣": "Khí", "請": "Thỉnh", "問": "Vấn", "題": "Đề", "睡": "Thụy",
    "覺": "Giác", "學": "Học", "習": "Tập", "生": "Sinh", "老": "Lão",
    "師": "Sư", "校": "Hiệu", "書": "Thư", "文": "Văn", "字": "Tự",
    "語": "Ngữ", "言": "Ngôn", "繁": "Phồn", "體": "Thể", "簡": "Giản",
    "單": "Đơn", "英": "Anh", "典": "Điển", "翻": "Phiên", "譯": "Dịch",
    "讀": "Độc", "寫": "Tả", "聽": "Thính", "說": "Thuyết", "看": "Khán",
    "見": "Kiến", "知": "Tri", "道": "Đạo", "得": "Đắc", "想": "Tưởng",
    "思": "Tư", "意": "Ý", "希": "Hy", "望": "Vọng", "準": "Chuẩn",
    "備": "Bị", "開": "Khai", "始": "Thủy", "結": "Kết", "束": "Thúc",
    "成": "Thành", "功": "Công", "作": "Tác", "休": "Hưu", "息": "Tức",
    "幫": "Bang", "助": "Trợ", "家": "Gia", "朋": "Bằng", "友": "Hữu",
    "時": "Thời", "間": "Gian", "今": "Kim", "明": "Minh", "昨": "Tạc",
    "現": "Hiện", "早": "Tảo", "晚": "Vãn", "吃": "Ngật", "飯": "Phạn",
    "喝": "Hát", "茶": "Trà", "奶": "Nãi", "麵": "Diện", "餃": "Giảo",
    "高": "Cao", "興": "Hưng", "快": "Khoái", "樂": "Lạc", "幸": "Hạnh",
    "福": "Phúc", "平": "Bình", "安": "An", "健": "Kiện", "康": "Khang",
    "漂": "Phiếu", "亮": "Lượng", "車": "Xa", "機": "Cơ", "飛": "Phi",
    "電": "Điện", "腦": "Não", "手": "Thủ", "網": "Võng", "軟": "Nhuyễn",
    "資": "Tư", "訊": "Tấn", "影": "Ảnh", "片": "Phiến", "音": "Âm",
    "加": "Gia", "油": "Du", "媽": "Ma", "爸": "Ba", "關": "Quan", "係": "Hệ",
}


def compute_entry_priority(pinyin: str, english: str) -> int:
    """
    Ranks entries so common everyday meanings ALWAYS appear before surnames,
    archaic variants, abbreviations, and proper nouns:
      0 = curated TOCFL
      1 = common everyday word
      2 = capitalized proper noun / place / dynasty
      3 = variant / abbreviation / archaic / classifier-only
      4 = surname
    """
    en_low = english.lower().strip()
    if en_low.startswith("surname ") or "; surname " in en_low and en_low.startswith("surname"):
        return 4
    if (
        en_low.startswith("variant of ")
        or en_low.startswith("old variant of ")
        or en_low.startswith("archaic variant of ")
        or en_low.startswith("abbr. for ")
        or en_low.startswith("see ")
        or en_low.startswith("erhua variant of ")
    ):
        return 3
    if pinyin and pinyin[0].isupper():
        return 2
    return 1


def parse_unihan(zip_path: Path):
    han_viet: dict[str, str] = {}
    s2t: dict[str, str] = {}
    with zipfile.ZipFile(zip_path, "r") as zf:
        if "Unihan_Readings.txt" in zf.namelist():
            with zf.open("Unihan_Readings.txt") as f:
                for raw in f:
                    line = raw.decode("utf-8", errors="ignore").strip()
                    if not line or line.startswith("#"):
                        continue
                    cols = line.split("\t")
                    if len(cols) >= 3 and cols[1] == "kVietnamese":
                        cp = int(cols[0][2:], 16)
                        ch = chr(cp)
                        reading = cols[2].split()[0].strip()
                        if reading:
                            han_viet[ch] = reading[0].upper() + reading[1:]

        if "Unihan_Variants.txt" in zf.namelist():
            with zf.open("Unihan_Variants.txt") as f:
                for raw in f:
                    line = raw.decode("utf-8", errors="ignore").strip()
                    if not line or line.startswith("#"):
                        continue
                    cols = line.split("\t")
                    if len(cols) >= 3 and cols[1] == "kTraditionalVariant":
                        simp_ch = chr(int(cols[0][2:], 16))
                        first_target = cols[2].split()[0].split("<")[0]
                        if first_target.startswith("U+"):
                            trad_ch = chr(int(first_target[2:], 16))
                            if simp_ch != trad_ch:
                                s2t[simp_ch] = trad_ch

    print(f"[unihan] kVietnamese chars: {len(han_viet)}, S->T variants: {len(s2t)}")
    return han_viet, s2t


def compose_han_viet(traditional: str, han_viet_map: dict[str, str]) -> str:
    parts = []
    for ch in traditional:
        hv = han_viet_map.get(ch)
        if hv:
            parts.append(hv)
    return " ".join(parts)


def encode_medians(medians: list) -> str:
    """
    Compresses MakeMeAHanzi medians (1024x1024, y=900 top, y=-124 bottom) into compact
    normalized 0.00..1.00 strings: "0.50,0.14;0.50,0.84|..."
    """
    encoded_strokes = []
    for stroke in medians:
        if not stroke or len(stroke) < 2:
            continue
        # Downsample very dense strokes to at most 6 key points while preserving start & end
        pts = stroke
        if len(pts) > 6:
            step = (len(pts) - 1) / 5.0
            pts = [stroke[round(i * step)] for i in range(6)]
        pairs = []
        for x, y in pts:
            nx = max(0.0, min(1.0, x / 1024.0))
            ny = max(0.0, min(1.0, (900.0 - y) / 1024.0))
            pairs.append(f"{nx:.2f},{ny:.2f}")
        encoded_strokes.append(";".join(pairs))
    return "|".join(encoded_strokes)


def build_database():
    cedict_gz = download_file("cedict.txt.gz", URLS["cedict.txt.gz"])
    unihan_zip = download_file("Unihan.zip", URLS["Unihan.zip"])
    mmh_dict_path = download_file("mmh_dictionary.txt", URLS["mmh_dictionary.txt"])
    mmh_gfx_path = download_file("mmh_graphics.txt", URLS["mmh_graphics.txt"])

    han_viet_map, s2t_map = parse_unihan(unihan_zip)
    # Overlay verified standard Sino-Vietnamese readings over Unihan's alphabetical Nôm entries
    han_viet_map.update(VERIFIED_HAN_VIET)

    if OUT_DB.exists():
        OUT_DB.unlink()

    conn = sqlite3.connect(OUT_DB)
    cur = conn.cursor()
    cur.execute("PRAGMA journal_mode = OFF")
    cur.execute("PRAGMA synchronous = OFF")
    cur.execute("PRAGMA page_size = 4096")

    # Core tables (matches ShuiJiaoDatabase schema + expanded offline tables)
    cur.executescript(
        """
        CREATE TABLE dictionary_entries (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            traditional TEXT NOT NULL,
            simplified TEXT NOT NULL,
            pinyin TEXT NOT NULL,
            pinyin_plain TEXT NOT NULL,
            zhuyin TEXT NOT NULL DEFAULT '',
            han_viet TEXT NOT NULL DEFAULT '',
            han_viet_plain TEXT NOT NULL DEFAULT '',
            pos TEXT NOT NULL DEFAULT '',
            english TEXT NOT NULL,
            vietnamese TEXT NOT NULL DEFAULT '',
            vietnamese_plain TEXT NOT NULL DEFAULT '',
            tocfl_band TEXT NOT NULL DEFAULT '',
            example TEXT NOT NULL DEFAULT '',
            priority INTEGER NOT NULL DEFAULT 1
        );

        CREATE TABLE char_info (
            character TEXT PRIMARY KEY,
            radical TEXT NOT NULL DEFAULT '',
            decomposition TEXT NOT NULL DEFAULT '',
            etymology TEXT NOT NULL DEFAULT '',
            pinyin TEXT NOT NULL DEFAULT '',
            definition TEXT NOT NULL DEFAULT '',
            han_viet TEXT NOT NULL DEFAULT '',
            stroke_count INTEGER NOT NULL DEFAULT 0,
            medians TEXT NOT NULL DEFAULT ''
        );

        CREATE TABLE han_viet_chars (
            character TEXT PRIMARY KEY,
            reading TEXT NOT NULL
        );

        CREATE TABLE st_variants (
            simplified TEXT PRIMARY KEY,
            traditional TEXT NOT NULL
        );

        CREATE TABLE bookmarks (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            source_text TEXT NOT NULL,
            translated_text TEXT NOT NULL,
            source_lang TEXT NOT NULL,
            target_lang TEXT NOT NULL,
            pinyin TEXT,
            zhuyin TEXT,
            han_viet TEXT,
            tocfl_band TEXT,
            created_at INTEGER NOT NULL,
            UNIQUE(source_text, source_lang, target_lang)
        );

        CREATE TABLE search_history (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            source_text TEXT NOT NULL,
            translated_text TEXT NOT NULL,
            source_lang TEXT NOT NULL,
            target_lang TEXT NOT NULL,
            pinyin TEXT,
            zhuyin TEXT,
            han_viet TEXT,
            tocfl_band TEXT,
            is_offline INTEGER NOT NULL DEFAULT 0,
            updated_at INTEGER NOT NULL,
            UNIQUE(source_text, source_lang, target_lang)
        );

        CREATE TABLE srs_progress (
            traditional TEXT PRIMARY KEY,
            box INTEGER NOT NULL DEFAULT 0,
            next_review_at INTEGER NOT NULL DEFAULT 0,
            review_count INTEGER NOT NULL DEFAULT 0
        );
        """
    )

    # 1. Insert Unihan Hán-Việt & S->T variants
    cur.executemany(
        "INSERT OR REPLACE INTO han_viet_chars (character, reading) VALUES (?, ?)",
        han_viet_map.items(),
    )
    cur.executemany(
        "INSERT OR REPLACE INTO st_variants (simplified, traditional) VALUES (?, ?)",
        s2t_map.items(),
    )

    # 2. Insert Curated TOCFL entries first (highest priority, full EN + VI + TOCFL + examples)
    curated_trads = set()
    curated_rows = []
    if CURATED_TSV.exists():
        with open(CURATED_TSV, "r", encoding="utf-8") as f:
            header = f.readline()
            for line in f:
                parts = line.rstrip("\r\n").split("\t")
                if len(parts) < 9:
                    continue
                trad, simp, pinyin, hv, pos, en, vi, tocfl, example = [p.strip() for p in parts[:9]]
                curated_trads.add(trad)
                curated_rows.append(
                    (
                        trad,
                        simp,
                        pinyin,
                        normalize_search(pinyin),
                        "",  # zhuyin computed on the fly by PinyinToZhuyinConverter in Kotlin
                        hv,
                        normalize_search(hv),
                        pos,
                        en,
                        vi,
                        normalize_search(vi),
                        tocfl,
                        example,
                        0,
                    )
                )
    cur.executemany(
        """
        INSERT INTO dictionary_entries
        (traditional, simplified, pinyin, pinyin_plain, zhuyin, han_viet, han_viet_plain, pos, english, vietnamese, vietnamese_plain, tocfl_band, example, priority)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """,
        curated_rows,
    )
    print(f"[curated] inserted {len(curated_rows)} curated TOCFL entries")

    # 3. Parse & insert CC-CEDICT (~124,000+ entries)
    cedict_pattern = re.compile(r"^(\S+)\s+(\S+)\s+\[([^\]]+)\]\s+/(.+)/$")
    cedict_rows = []
    seen_pairs = set()
    with gzip.open(cedict_gz, "rt", encoding="utf-8") as f:
        for line in f:
            if not line or line.startswith("#"):
                continue
            m = cedict_pattern.match(line.strip())
            if not m:
                continue
            trad, simp, raw_py, defs_raw = m.groups()
            if trad in curated_trads:
                continue
            # Keep definitions concise & clean
            defs = [d.strip() for d in defs_raw.split("/") if d.strip()]
            if not defs:
                continue
            en = "; ".join(defs[:6])
            pinyin = convert_cedict_pinyin(raw_py)
            key = (trad, pinyin)
            if key in seen_pairs:
                continue
            seen_pairs.add(key)

            hv = compose_han_viet(trad, han_viet_map)
            prio = compute_entry_priority(pinyin, en)
            cedict_rows.append(
                (
                    trad,
                    simp,
                    pinyin,
                    normalize_search(pinyin),
                    "",
                    hv,
                    normalize_search(hv),
                    "",
                    en,
                    "",
                    "",
                    "",
                    "",
                    prio,
                )
            )
            if len(cedict_rows) >= 5000:
                cur.executemany(
                    """
                    INSERT INTO dictionary_entries
                    (traditional, simplified, pinyin, pinyin_plain, zhuyin, han_viet, han_viet_plain, pos, english, vietnamese, vietnamese_plain, tocfl_band, example, priority)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    cedict_rows,
                )
                cedict_rows.clear()

    if cedict_rows:
        cur.executemany(
            """
            INSERT INTO dictionary_entries
            (traditional, simplified, pinyin, pinyin_plain, zhuyin, han_viet, han_viet_plain, pos, english, vietnamese, vietnamese_plain, tocfl_band, example, priority)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            cedict_rows,
        )

    total_dict = cur.execute("SELECT COUNT(*) FROM dictionary_entries").fetchone()[0]
    print(f"[cedict] total dictionary_entries: {total_dict:,}")

    # 4. Parse MakeMeAHanzi (dictionary + stroke medians for ~9,500+ characters)
    medians_map: dict[str, tuple[int, str]] = {}
    with open(mmh_gfx_path, "r", encoding="utf-8") as f:
        for line in f:
            line = line.strip()
            if not line:
                continue
            obj = json.loads(line)
            ch = obj.get("character", "")
            meds = obj.get("medians", [])
            if ch and meds:
                medians_map[ch] = (len(meds), encode_medians(meds))

    char_rows = []
    with open(mmh_dict_path, "r", encoding="utf-8") as f:
        for line in f:
            line = line.strip()
            if not line:
                continue
            obj = json.loads(line)
            ch = obj.get("character", "")
            if not ch:
                continue
            radical = obj.get("radical", "")
            decomp = obj.get("decomposition", "")
            if decomp == "？":
                decomp = ""
            etym_obj = obj.get("etymology") or {}
            etym_parts = []
            if etym_obj.get("type"):
                etym_parts.append(etym_obj["type"])
            if etym_obj.get("hint"):
                etym_parts.append(etym_obj["hint"])
            etymology = ": ".join(etym_parts)
            pinyin = ", ".join(obj.get("pinyin", [])[:2])
            definition = obj.get("definition", "")
            hv = han_viet_map.get(ch, "")
            stroke_count, med_str = medians_map.get(ch, (0, ""))
            char_rows.append((ch, radical, decomp, etymology, pinyin, definition, hv, stroke_count, med_str))

    cur.executemany(
        """
        INSERT OR REPLACE INTO char_info
        (character, radical, decomposition, etymology, pinyin, definition, han_viet, stroke_count, medians)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """,
        char_rows,
    )
    print(f"[makemeahanzi] inserted {len(char_rows):,} characters with stroke medians & radicals")

    # 5. Build fast indexes + VACUUM for minimal file size
    print("[index] creating indexes...")
    cur.executescript(
        """
        CREATE INDEX idx_dict_trad ON dictionary_entries(traditional);
        CREATE INDEX idx_dict_simp ON dictionary_entries(simplified);
        CREATE INDEX idx_dict_pinyin ON dictionary_entries(pinyin_plain);
        CREATE INDEX idx_dict_tocfl ON dictionary_entries(tocfl_band);
        """
    )
    conn.commit()
    cur.execute("PRAGMA user_version = 1")
    cur.execute("VACUUM")
    conn.close()

    raw_mb = OUT_DB.stat().st_size / 1024 / 1024
    print(f"[db] uncompressed SQLite size: {raw_mb:.2f} MB")

    with open(OUT_DB, "rb") as f_in, gzip.open(OUT_GZ, "wb", compresslevel=9) as f_out:
        shutil.copyfileobj(f_in, f_out)

    gz_mb = OUT_GZ.stat().st_size / 1024 / 1024
    print(f"[done] compressed asset written: {OUT_GZ} ({gz_mb:.2f} MB)")


if __name__ == "__main__":
    build_database()
