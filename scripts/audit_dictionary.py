#!/usr/bin/env python3
"""
Automated accuracy audit of ShuiJiao's offline dictionary database against
official CC-CEDICT and Unicode Unihan data.
"""
import re
import sqlite3
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DB_PATH = ROOT / "scripts" / "cache" / "shuijiao_preloaded.db"
CURATED_TSV = ROOT / "app" / "src" / "main" / "assets" / "offline_dictionary.tsv"


def run_audit():
    conn = sqlite3.connect(DB_PATH)
    cur = conn.cursor()

    print("=== 1. DATABASE OVERVIEW ===")
    for tbl in ("dictionary_entries", "char_info", "han_viet_chars", "st_variants"):
        cnt = cur.execute(f"SELECT COUNT(*) FROM {tbl}").fetchone()[0]
        print(f"  {tbl}: {cnt:,} rows")

    print("\n=== 2. CHECK FOR SURNAME / VARIANT SHADOWING ON COMMON WORDS ===")
    # Words where CC-CEDICT has a surname/variant entry before or competing with the common meaning
    test_words = [
        "高", "明", "白", "長", "好", "大", "小", "中", "水", "火", "山", "木", "日", "月",
        "覺", "睡", "看", "聽", "說", "讀", "寫", "吃", "喝", "去", "來", "做", "想", "愛",
        "錢", "家", "車", "書", "花", "風", "雨", "天", "地", "人", "手", "心", "口", "目"
    ]
    shadowed = []
    for w in test_words:
        rows = cur.execute(
            """
            SELECT traditional, pinyin, english, tocfl_band
            FROM dictionary_entries
            WHERE traditional = ?
            ORDER BY priority ASC, LENGTH(traditional) ASC
            """,
            (w,),
        ).fetchall()
        if not rows:
            print(f"  [MISSING] {w}")
            continue
        first_py, first_en = rows[0][1], rows[0][2]
        if (
            first_en.lower().startswith("surname ")
            or first_en.lower().startswith("variant of ")
            or first_en.lower().startswith("old variant of ")
            or (first_py and first_py[0].isupper())
        ):
            shadowed.append((w, first_py, first_en[:70], len(rows)))

    print(f"  Common words shadowed by surname/variant/proper-noun ({len(shadowed)}/{len(test_words)}):")
    for w, py, en, total in shadowed:
        print(f"    {w} [{py}] -> '{en}' (has {total} total entries)")

    print("\n=== 3. CHECK ALL 125K ENTRIES FOR MALFORMED PINYIN ===")
    bad_pinyin = cur.execute(
        """
        SELECT traditional, pinyin FROM dictionary_entries
        WHERE pinyin GLOB '*[0-9]*' OR pinyin LIKE '%u:%' OR pinyin LIKE '%v%'
        LIMIT 25
        """
    ).fetchall()
    bad_pinyin_count = cur.execute(
        """
        SELECT COUNT(*) FROM dictionary_entries
        WHERE pinyin GLOB '*[0-9]*' OR pinyin LIKE '%u:%'
        """
    ).fetchone()[0]
    print(f"  Entries with unconverted digits or 'u:' in pinyin: {bad_pinyin_count}")
    for trad, py in bad_pinyin[:15]:
        print(f"    {trad} -> '{py}'")

    print("\n=== 4. CHECK CURATED TOCFL ENTRIES VS UNIHAN HÁN-VIỆT ===")
    hv_mismatches = []
    with open(CURATED_TSV, "r", encoding="utf-8") as f:
        f.readline()
        for line in f:
            parts = line.rstrip("\r\n").split("\t")
            if len(parts) < 9:
                continue
            trad, simp, py, hv, pos, en, vi, tocfl, ex = parts[:9]
            unihan_parts = []
            for ch in trad:
                r = cur.execute("SELECT reading FROM han_viet_chars WHERE character = ?", (ch,)).fetchone()
                if r:
                    unihan_parts.append(r[0])
            unihan_hv = " ".join(unihan_parts)
            if unihan_hv and unihan_hv.lower() != hv.lower():
                hv_mismatches.append((trad, hv, unihan_hv))
    print(f"  Curated entries differing from Unihan first kVietnamese ({len(hv_mismatches)}):")
    for trad, hv, uhv in hv_mismatches[:25]:
        print(f"    {trad}: curated='{hv}' vs unihan='{uhv}'")

    print("\n=== 5. CHECK AMBIGUOUS SIMPLIFIED -> TRADITIONAL MAPPINGS ===")
    ambiguous = ["面", "干", "后", "发", "复", "里", "只", "系", "松", "钟", "云", "划", "历", "范", "余", "台"]
    for ch in ambiguous:
        r = cur.execute("SELECT traditional FROM st_variants WHERE simplified = ?", (ch,)).fetchone()
        print(f"    {ch} -> {r[0] if r else '(none)'}")

    print("\n=== 6. CHECK MAKEMEAHANZI STROKE COVERAGE FOR TOP TRADITIONAL CHARS ===")
    missing_strokes = []
    for w in ["睡", "覺", "喜", "歡", "學", "習", "繁", "體", "謝", "愛", "國", "臺", "台", "灣", "越", "南", "餃", "麵", "氣", "關"]:
        r = cur.execute("SELECT stroke_count FROM char_info WHERE character = ?", (w,)).fetchone()
        if not r or r[0] == 0:
            missing_strokes.append(w)
    print(f"  Missing stroke data among key Traditional chars: {missing_strokes}")

    conn.close()


if __name__ == "__main__":
    run_audit()
