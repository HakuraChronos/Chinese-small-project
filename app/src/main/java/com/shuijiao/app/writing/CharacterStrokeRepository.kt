package com.shuijiao.app.writing

import com.shuijiao.app.model.DrawnPoint
import com.shuijiao.app.phonetics.HanVietDictionary
import com.shuijiao.app.phonetics.PinyinToZhuyinConverter
import kotlin.math.hypot

data class CharacterStrokeGuide(
    val character: Char,
    val pinyin: String,
    val zhuyin: String,
    val hanViet: String,
    val radical: String,
    val radicalMeaning: String,
    val components: List<String>,
    val meaningEn: String,
    val meaningVi: String,
    /** Each stroke is a list of normalized (x, y) coordinates in 0f..1f */
    val strokes: List<List<Pair<Float, Float>>>
) {
    val strokeCount: Int get() = strokes.size
}

/**
 * Offline Traditional Chinese stroke-order, radical, and component breakdown repository.
 * Includes normalized stroke paths for animated playback and interactive stroke-order validation.
 */
object CharacterStrokeRepository {

    val guidedCharacters: List<CharacterStrokeGuide> = listOf(
        CharacterStrokeGuide(
            character = '睡',
            pinyin = "shuì",
            zhuyin = PinyinToZhuyinConverter.convert("shuì"),
            hanViet = "Thụy",
            radical = "目",
            radicalMeaning = "eye",
            components = listOf("目 (eye)", "垂 (droop/hang down)"),
            meaningEn = "to sleep",
            meaningVi = "ngủ",
            strokes = listOf(
                listOf(0.16f to 0.22f, 0.16f to 0.80f), // 目 1
                listOf(0.16f to 0.22f, 0.34f to 0.22f, 0.34f to 0.80f), // 目 2
                listOf(0.16f to 0.42f, 0.34f to 0.42f), // 目 3
                listOf(0.16f to 0.60f, 0.34f to 0.60f), // 目 4
                listOf(0.16f to 0.78f, 0.34f to 0.78f), // 目 5
                listOf(0.76f to 0.16f, 0.50f to 0.24f), // 垂 1 top sweep
                listOf(0.44f to 0.34f, 0.84f to 0.34f), // 垂 2 horizontal
                listOf(0.42f to 0.50f, 0.88f to 0.50f), // 垂 3 long horizontal
                listOf(0.50f to 0.40f, 0.50f to 0.62f), // 垂 4 left vertical
                listOf(0.78f to 0.40f, 0.78f to 0.62f), // 垂 5 right vertical
                listOf(0.46f to 0.66f, 0.84f to 0.66f), // 垂 6 horizontal
                listOf(0.64f to 0.22f, 0.64f to 0.82f), // 垂 7 center vertical
                listOf(0.42f to 0.82f, 0.88f to 0.82f)  // 垂 8 bottom horizontal
            )
        ),
        CharacterStrokeGuide(
            character = '水',
            pinyin = "shuǐ",
            zhuyin = PinyinToZhuyinConverter.convert("shuǐ"),
            hanViet = "Thủy",
            radical = "水",
            radicalMeaning = "water",
            components = listOf("水 (pictograph of flowing water)"),
            meaningEn = "water; river; liquid",
            meaningVi = "nước",
            strokes = listOf(
                listOf(0.50f to 0.14f, 0.50f to 0.84f, 0.42f to 0.77f), // 1. vertical hook
                listOf(0.20f to 0.42f, 0.38f to 0.42f, 0.18f to 0.72f), // 2. left bend-sweep
                listOf(0.78f to 0.28f, 0.54f to 0.48f),                  // 3. right top sweep
                listOf(0.52f to 0.48f, 0.82f to 0.78f)                   // 4. right press-down
            )
        ),
        CharacterStrokeGuide(
            character = '人',
            pinyin = "rén",
            zhuyin = PinyinToZhuyinConverter.convert("rén"),
            hanViet = "Nhân",
            radical = "人",
            radicalMeaning = "person",
            components = listOf("人 (pictograph of a walking person)"),
            meaningEn = "person; people; human",
            meaningVi = "người",
            strokes = listOf(
                listOf(0.50f to 0.16f, 0.44f to 0.48f, 0.20f to 0.82f),
                listOf(0.46f to 0.42f, 0.62f to 0.64f, 0.82f to 0.82f)
            )
        ),
        CharacterStrokeGuide(
            character = '大',
            pinyin = "dà",
            zhuyin = PinyinToZhuyinConverter.convert("dà"),
            hanViet = "Đại",
            radical = "大",
            radicalMeaning = "big",
            components = listOf("一 (outstretched arms)", "人 (person)"),
            meaningEn = "big; large; great",
            meaningVi = "to; lớn",
            strokes = listOf(
                listOf(0.18f to 0.40f, 0.82f to 0.40f),
                listOf(0.50f to 0.14f, 0.48f to 0.46f, 0.20f to 0.84f),
                listOf(0.50f to 0.44f, 0.66f to 0.66f, 0.84f to 0.84f)
            )
        ),
        CharacterStrokeGuide(
            character = '小',
            pinyin = "xiǎo",
            zhuyin = PinyinToZhuyinConverter.convert("xiǎo"),
            hanViet = "Tiểu",
            radical = "小",
            radicalMeaning = "small",
            components = listOf("小 (three tiny grains)"),
            meaningEn = "small; little; young",
            meaningVi = "nhỏ; bé",
            strokes = listOf(
                listOf(0.50f to 0.16f, 0.50f to 0.84f, 0.41f to 0.76f),
                listOf(0.32f to 0.40f, 0.18f to 0.68f),
                listOf(0.68f to 0.40f, 0.82f to 0.68f)
            )
        ),
        CharacterStrokeGuide(
            character = '中',
            pinyin = "zhōng",
            zhuyin = PinyinToZhuyinConverter.convert("zhōng"),
            hanViet = "Trung",
            radical = "丨",
            radicalMeaning = "line",
            components = listOf("口 (enclosure)", "丨 (center axis)"),
            meaningEn = "middle; center; China",
            meaningVi = "giữa; trung tâm",
            strokes = listOf(
                listOf(0.22f to 0.34f, 0.26f to 0.64f),
                listOf(0.22f to 0.34f, 0.78f to 0.34f, 0.74f to 0.64f),
                listOf(0.26f to 0.62f, 0.74f to 0.62f),
                listOf(0.50f to 0.14f, 0.50f to 0.88f)
            )
        ),
        CharacterStrokeGuide(
            character = '文',
            pinyin = "wén",
            zhuyin = PinyinToZhuyinConverter.convert("wén"),
            hanViet = "Văn",
            radical = "文",
            radicalMeaning = "script / culture",
            components = listOf("亠 (top)", "乂 (crossed pattern)"),
            meaningEn = "language; script; culture",
            meaningVi = "văn; chữ viết; ngôn ngữ",
            strokes = listOf(
                listOf(0.48f to 0.15f, 0.53f to 0.24f),
                listOf(0.18f to 0.32f, 0.82f to 0.32f),
                listOf(0.64f to 0.34f, 0.50f to 0.60f, 0.20f to 0.84f),
                listOf(0.32f to 0.42f, 0.54f to 0.66f, 0.82f to 0.84f)
            )
        ),
        CharacterStrokeGuide(
            character = '山',
            pinyin = "shān",
            zhuyin = PinyinToZhuyinConverter.convert("shān"),
            hanViet = "Sơn",
            radical = "山",
            radicalMeaning = "mountain",
            components = listOf("山 (three mountain peaks)"),
            meaningEn = "mountain; hill",
            meaningVi = "núi",
            strokes = listOf(
                listOf(0.50f to 0.16f, 0.50f to 0.78f),
                listOf(0.22f to 0.40f, 0.22f to 0.78f, 0.78f to 0.78f),
                listOf(0.78f to 0.38f, 0.78f to 0.82f)
            )
        ),
        CharacterStrokeGuide(
            character = '火',
            pinyin = "huǒ",
            zhuyin = PinyinToZhuyinConverter.convert("huǒ"),
            hanViet = "Hỏa",
            radical = "火",
            radicalMeaning = "fire",
            components = listOf("火 (flames rising)"),
            meaningEn = "fire; flame",
            meaningVi = "lửa",
            strokes = listOf(
                listOf(0.26f to 0.36f, 0.20f to 0.50f),
                listOf(0.78f to 0.32f, 0.62f to 0.48f),
                listOf(0.50f to 0.16f, 0.48f to 0.54f, 0.20f to 0.84f),
                listOf(0.50f to 0.52f, 0.66f to 0.70f, 0.84f to 0.84f)
            )
        ),
        CharacterStrokeGuide(
            character = '木',
            pinyin = "mù",
            zhuyin = PinyinToZhuyinConverter.convert("mù"),
            hanViet = "Mộc",
            radical = "木",
            radicalMeaning = "tree / wood",
            components = listOf("木 (trunk, branches & roots)"),
            meaningEn = "tree; wood; timber",
            meaningVi = "cây; gỗ",
            strokes = listOf(
                listOf(0.18f to 0.38f, 0.82f to 0.38f),
                listOf(0.50f to 0.14f, 0.50f to 0.86f),
                listOf(0.50f to 0.38f, 0.34f to 0.62f, 0.18f to 0.80f),
                listOf(0.50f to 0.38f, 0.66f to 0.62f, 0.84f to 0.80f)
            )
        ),
        CharacterStrokeGuide(
            character = '日',
            pinyin = "rì",
            zhuyin = PinyinToZhuyinConverter.convert("rì"),
            hanViet = "Nhật",
            radical = "日",
            radicalMeaning = "sun / day",
            components = listOf("日 (pictograph of the sun)"),
            meaningEn = "sun; day; date",
            meaningVi = "mặt trời; ngày",
            strokes = listOf(
                listOf(0.28f to 0.20f, 0.28f to 0.80f),
                listOf(0.28f to 0.20f, 0.72f to 0.20f, 0.72f to 0.80f),
                listOf(0.28f to 0.50f, 0.72f to 0.50f),
                listOf(0.28f to 0.78f, 0.72f to 0.78f)
            )
        ),
        CharacterStrokeGuide(
            character = '月',
            pinyin = "yuè",
            zhuyin = PinyinToZhuyinConverter.convert("yuè"),
            hanViet = "Nguyệt",
            radical = "月",
            radicalMeaning = "moon / month",
            components = listOf("月 (crescent moon)"),
            meaningEn = "moon; month",
            meaningVi = "mặt trăng; tháng",
            strokes = listOf(
                listOf(0.32f to 0.18f, 0.32f to 0.58f, 0.22f to 0.84f),
                listOf(0.32f to 0.18f, 0.70f to 0.18f, 0.70f to 0.84f, 0.60f to 0.78f),
                listOf(0.34f to 0.42f, 0.68f to 0.42f),
                listOf(0.32f to 0.62f, 0.68f to 0.62f)
            )
        ),
        CharacterStrokeGuide(
            character = '心',
            pinyin = "xīn",
            zhuyin = PinyinToZhuyinConverter.convert("xīn"),
            hanViet = "Tâm",
            radical = "心",
            radicalMeaning = "heart / mind",
            components = listOf("心 (pictograph of the heart)"),
            meaningEn = "heart; mind; feeling",
            meaningVi = "tim; tâm; lòng",
            strokes = listOf(
                listOf(0.22f to 0.46f, 0.16f to 0.64f),
                listOf(0.34f to 0.36f, 0.36f to 0.72f, 0.68f to 0.74f, 0.74f to 0.60f),
                listOf(0.48f to 0.26f, 0.56f to 0.40f),
                listOf(0.76f to 0.36f, 0.86f to 0.52f)
            )
        ),
        CharacterStrokeGuide(
            character = '天',
            pinyin = "tiān",
            zhuyin = PinyinToZhuyinConverter.convert("tiān"),
            hanViet = "Thiên",
            radical = "大",
            radicalMeaning = "big",
            components = listOf("一 (sky above)", "大 (person)"),
            meaningEn = "sky; heaven; day",
            meaningVi = "trời; ngày",
            strokes = listOf(
                listOf(0.24f to 0.24f, 0.76f to 0.24f),
                listOf(0.18f to 0.48f, 0.82f to 0.48f),
                listOf(0.50f to 0.26f, 0.46f to 0.56f, 0.20f to 0.84f),
                listOf(0.50f to 0.50f, 0.66f to 0.70f, 0.84f to 0.84f)
            )
        ),
        CharacterStrokeGuide(
            character = '好',
            pinyin = "hǎo",
            zhuyin = PinyinToZhuyinConverter.convert("hǎo"),
            hanViet = "Hảo",
            radical = "女",
            radicalMeaning = "woman",
            components = listOf("女 (woman)", "子 (child)"),
            meaningEn = "good; well; nice",
            meaningVi = "tốt; khỏe; hay",
            strokes = listOf(
                listOf(0.30f to 0.18f, 0.22f to 0.56f, 0.42f to 0.74f), // 女 1
                listOf(0.42f to 0.34f, 0.36f to 0.62f, 0.18f to 0.80f), // 女 2
                listOf(0.14f to 0.46f, 0.46f to 0.40f),                 // 女 3
                listOf(0.54f to 0.22f, 0.82f to 0.22f, 0.68f to 0.40f), // 子 1
                listOf(0.68f to 0.40f, 0.68f to 0.84f, 0.58f to 0.78f), // 子 2
                listOf(0.48f to 0.52f, 0.88f to 0.52f)                  // 子 3
            )
        ),
        CharacterStrokeGuide(
            character = '永',
            pinyin = "yǒng",
            zhuyin = PinyinToZhuyinConverter.convert("yǒng"),
            hanViet = "Vĩnh",
            radical = "水",
            radicalMeaning = "water",
            components = listOf("丶 (dot)", "水 (water — contains all 8 basic calligraphy strokes)"),
            meaningEn = "forever; eternal; always",
            meaningVi = "vĩnh viễn; mãi mãi",
            strokes = listOf(
                listOf(0.46f to 0.14f, 0.54f to 0.22f),
                listOf(0.32f to 0.32f, 0.52f to 0.32f, 0.52f to 0.84f, 0.42f to 0.76f),
                listOf(0.20f to 0.50f, 0.40f to 0.50f, 0.18f to 0.76f),
                listOf(0.78f to 0.34f, 0.56f to 0.50f),
                listOf(0.54f to 0.50f, 0.84f to 0.80f)
            )
        ),
        CharacterStrokeGuide(
            character = '明',
            pinyin = "míng",
            zhuyin = PinyinToZhuyinConverter.convert("míng"),
            hanViet = "Minh",
            radical = "日",
            radicalMeaning = "sun",
            components = listOf("日 (sun)", "月 (moon)"),
            meaningEn = "bright; clear; tomorrow",
            meaningVi = "sáng; rõ; ngày mai",
            strokes = listOf(
                listOf(0.18f to 0.26f, 0.18f to 0.74f),
                listOf(0.18f to 0.26f, 0.42f to 0.26f, 0.42f to 0.74f),
                listOf(0.18f to 0.50f, 0.42f to 0.50f),
                listOf(0.18f to 0.72f, 0.42f to 0.72f),
                listOf(0.56f to 0.18f, 0.56f to 0.60f, 0.48f to 0.84f),
                listOf(0.56f to 0.18f, 0.84f to 0.18f, 0.84f to 0.84f, 0.74f to 0.78f),
                listOf(0.58f to 0.42f, 0.82f to 0.42f),
                listOf(0.56f to 0.62f, 0.82f to 0.62f)
            )
        )
    )

    private val guideByChar: Map<Char, CharacterStrokeGuide> = guidedCharacters.associateBy { it.character }

    fun findGuide(character: Char): CharacterStrokeGuide? = guideByChar[character]

    fun getOrFallback(character: Char): CharacterStrokeGuide {
        guideByChar[character]?.let { return it }
        val hv = HanVietDictionary.lookup(character.toString()) ?: "—"
        return CharacterStrokeGuide(
            character = character,
            pinyin = "",
            zhuyin = "",
            hanViet = hv,
            radical = character.toString(),
            radicalMeaning = "Traditional character",
            components = listOf("Practice writing $character freely on the Mizige grid"),
            meaningEn = "Tap Dictionary to view full definition",
            meaningVi = "Mở Từ điển để xem nghĩa đầy đủ",
            strokes = emptyList()
        )
    }

    /**
     * Evaluates whether a user's drawn stroke matches the expected normalized stroke path
     * in both starting position and ending direction.
     */
    fun evaluateStroke(
        drawnPoints: List<DrawnPoint>,
        expectedStroke: List<Pair<Float, Float>>,
        canvasWidth: Float,
        canvasHeight: Float,
        tolerance: Float = 0.28f
    ): Boolean {
        if (drawnPoints.isEmpty() || expectedStroke.size < 2 || canvasWidth <= 0f || canvasHeight <= 0f) {
            return false
        }
        val userStartX = drawnPoints.first().x / canvasWidth
        val userStartY = drawnPoints.first().y / canvasHeight
        val userEndX = drawnPoints.last().x / canvasWidth
        val userEndY = drawnPoints.last().y / canvasHeight

        val expStart = expectedStroke.first()
        val expEnd = expectedStroke.last()

        val startDist = hypot(userStartX - expStart.first, userStartY - expStart.second)
        val endDist = hypot(userEndX - expEnd.first, userEndY - expEnd.second)

        return startDist <= tolerance && endDist <= tolerance
    }
}
