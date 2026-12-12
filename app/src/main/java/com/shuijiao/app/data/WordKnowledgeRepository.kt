package com.shuijiao.app.data

import com.shuijiao.app.model.CompoundWordInfo
import com.shuijiao.app.model.UsageExample
import com.shuijiao.app.model.WordExplanation
import com.shuijiao.app.phonetics.HanVietDictionary

/**
 * Rich Hanzii-style character & word knowledge base:
 * provides usage nuance, etymology/memory tips, polyphone/tone-shift alerts,
 * synonyms/antonyms, compound word shifts, and bilingual contextual examples.
 */
object WordKnowledgeRepository {

    private val knowledgeMap: Map<String, WordExplanation> = mapOf(
        "睡覺" to WordExplanation(
            usageNote = "Separable verb (離合詞): 睡 (sleep) + 覺 (a sleep/nap). Because it is separable, time durations go in the middle — e.g. 睡了八個小時的覺 (slept for 8 hours). Used in everyday conversation.",
            etymologyOrTip = "睡 = 目 (eye) + 垂 (droop) → eyelids drooping. 覺 = seeing/awakening from sleep.",
            polyphoneNote = "覺 is a polyphone (多音字): read jiào (ㄐㄧㄠˋ) in 睡覺 (sleep) and 午覺 (nap), but read jué (ㄐㄩㄝˊ) in 覺得 (to feel/think) and 感覺 (sensation).",
            synonyms = listOf("入睡", "就寢"),
            antonyms = listOf("起床", "醒來"),
            compounds = listOf(
                CompoundWordInfo("睡著", "shuì zháo", "Thụy Trước", "to fall asleep", "ngủ thiếp đi", "Adding 著 marks the result: successfully falling asleep"),
                CompoundWordInfo("睡不著", "shuì bù zháo", "Thụy Bất Trước", "unable to sleep", "không ngủ được", "Inserting 不著 expresses inability to fall asleep"),
                CompoundWordInfo("午覺", "wǔ jiào", "Ngọ Giác", "afternoon nap", "giấc ngủ trưa", "Combining 午 (noon) + 覺 (sleep) means a midday nap"),
                CompoundWordInfo("賴床", "lài chuáng", "Lại Sàng", "to stay in bed / sleep in", "ngủ nướng", "Related daily expression for not wanting to get up")
            ),
            contextualExamples = listOf(
                UsageExample("Daily Routine", "我每天晚上十一點準時睡覺。", "Wǒ měitiān wǎnshàng shíyī diǎn zhǔnshí shuìjiào.", "I go to sleep on time at 11 PM every night.", "Tôi đi ngủ đúng giờ lúc 11 giờ tối mỗi ngày."),
                UsageExample("Separable Verb", "昨晚我睡了一個好覺。", "Zuówǎn wǒ shuìle yīgè hǎo jiào.", "I had a great night's sleep last night.", "Tối qua tôi đã ngủ một giấc thật ngon.")
            )
        ),
        "睡" to WordExplanation(
            usageNote = "Core verb meaning 'to sleep'. Often combines with result complements (著, 飽, 過頭) or nouns (衣, 袋, 眠) to describe sleep states and items.",
            etymologyOrTip = "目 (eye) + 垂 (hang down/droop): when your eyes droop, it's time to sleep.",
            synonyms = listOf("眠", "休憩"),
            antonyms = listOf("醒"),
            compounds = listOf(
                CompoundWordInfo("睡覺", "shuì jiào", "Thụy Giác", "to sleep", "ngủ", "Standard everyday verb for going to sleep"),
                CompoundWordInfo("睡衣", "shuì yī", "Thụy Y", "pajamas", "đồ ngủ", "睡 + 衣 (clothes) → sleepwear"),
                CompoundWordInfo("睡過頭", "shuì guò tóu", "Thụy Quá Đầu", "to oversleep", "ngủ quên / ngủ quá giờ", "睡 + 過頭 (past the mark) → oversleeping"),
                CompoundWordInfo("睡眠", "shuì mián", "Thụy Miên", "sleep (noun, formal)", "giấc ngủ", "Formal/medical noun for sleep quality")
            ),
            contextualExamples = listOf(
                UsageExample("Morning", "糟糕，我今天睡過頭了！", "Zāogāo, wǒ jīntiān shuì guòtóu le!", "Oh no, I overslept today!", "Chết rồi, hôm nay tôi ngủ quên mất!")
            )
        ),
        "覺" to WordExplanation(
            usageNote = "Important two-reading character: expresses 'feeling/awareness' when read jué, and 'sleep/nap' when read jiào.",
            etymologyOrTip = "Contains 見 (to see) at the bottom — sensing or becoming aware of something.",
            polyphoneNote = "多音字: jué (ㄐㄩㄝˊ) = feel/realize (覺得, 感覺, 覺醒) vs. jiào (ㄐㄧㄠˋ) = sleep (睡覺, 午覺).",
            compounds = listOf(
                CompoundWordInfo("覺得", "jué de", "Giác Đắc", "to think; to feel", "cảm thấy; nghĩ là", "Read jué — expressing an opinion or feeling"),
                CompoundWordInfo("感覺", "gǎn jué", "Cảm Giác", "feeling; sensation", "cảm giác", "Read jué — sensory or emotional feeling"),
                CompoundWordInfo("睡覺", "shuì jiào", "Thụy Giác", "to sleep", "ngủ", "Shifts to jiào — means a bout of sleep"),
                CompoundWordInfo("發覺", "fā jué", "Phát Giác", "to discover; realize", "phát hiện ra", "Read jué — noticing something hidden")
            ),
            contextualExamples = listOf(
                UsageExample("Opinion (jué)", "我覺得繁體字很有藝術感。", "Wǒ juéde fántǐzì hěn yǒu yìshù gǎn.", "I think Traditional Chinese characters feel very artistic.", "Tôi cảm thấy chữ phồn thể rất có tính nghệ thuật.")
            )
        ),
        "喜歡" to WordExplanation(
            usageNote = "Warm, natural everyday verb for liking people, foods, hobbies, or activities. Lighter and more versatile than 愛 (love). Takes both nouns and verb phrases.",
            etymologyOrTip = "喜 (joy/happiness) + 歡 (cheerful/delighted) → feeling joy toward something.",
            synonyms = listOf("喜愛", "愛好", "愛"),
            antonyms = listOf("討厭", "不喜歡"),
            compounds = listOf(
                CompoundWordInfo("喜愛", "xǐ ài", "Hỷ Ái", "to be fond of (literary)", "yêu thích", "Slightly more formal/written than 喜歡"),
                CompoundWordInfo("歡喜", "huān xǐ", "Hoan Hỷ", "joyful; delighted", "hoan hỷ; vui mừng", "Reversing the characters shifts it to an adjective meaning 'overjoyed'"),
                CompoundWordInfo("恭喜", "gōng xǐ", "Cung Hỷ", "congratulations", "chúc mừng", "恭 (respect) + 喜 (joy) → wishing congratulations"),
                CompoundWordInfo("歡迎", "huān yíng", "Hoan Nghênh", "to welcome", "chào mừng", "歡 (joyful) + 迎 (greet) → warmly welcoming someone")
            ),
            contextualExamples = listOf(
                UsageExample("Hobbies", "我最喜歡週末去逛台灣的夜市。", "Wǒ zuì xǐhuān zhōumò qù guàng Táiwān de yèshì.", "I love visiting Taiwan's night markets on weekends.", "Tôi thích nhất là đi dạo chợ đêm Đài Loan vào cuối tuần."),
                UsageExample("Food", "你喜歡吃辣嗎？", "Nǐ xǐhuān chī là ma?", "Do you like eating spicy food?", "Bạn có thích ăn cay không?")
            )
        ),
        "好" to WordExplanation(
            usageNote = "One of the most versatile characters in Chinese! Works as an adjective ('good'), adverb ('very'), verb-prefix ('easy/pleasant to...'), and completion marker ('done').",
            etymologyOrTip = "女 (woman) + 子 (child) → originally symbolized family harmony, auspiciousness, and goodness.",
            polyphoneNote = "多音字: hǎo (ㄏㄠˇ) = good/well/very vs. hào (ㄏㄠˋ) = to be fond of (愛好 hobby, 好奇 curious).",
            synonyms = listOf("佳", "棒", "不錯"),
            antonyms = listOf("壞", "差"),
            compounds = listOf(
                CompoundWordInfo("好吃", "hǎo chī", "Hảo Ngật", "delicious", "ngon", "好 + action verb → 'pleasant/good to [verb]'"),
                CompoundWordInfo("好學", "hǎo xué / hào xué", "Hảo Học / Hiếu Học", "easy to learn / studious", "dễ học / hiếu học", "Tone changes meaning! hǎo xué = easy to learn; hào xué = eager to learn"),
                CompoundWordInfo("做好", "zuò hǎo", "Tố Hảo", "to finish doing well", "làm xong tốt đẹp", "After a verb, 好 means 'completed satisfactorily'"),
                CompoundWordInfo("好奇", "hào qí", "Hiếu Kỳ", "curious", "tò mò", "Shifts to 4th tone hào — 'fond of the unusual'")
            ),
            contextualExamples = listOf(
                UsageExample("Compliment", "這家餐廳的牛肉麵真的很好吃！", "Zhè jiā cāntīng de niúròumiàn zhēn de hěn hǎochī!", "The beef noodles at this restaurant are really delicious!", "Mì bò ở nhà hàng này thực sự rất ngon!"),
                UsageExample("Completion", "作業已經寫好了。", "Zuòyè yǐjīng xiě hǎo le.", "The homework is already finished.", "Bài tập đã làm xong rồi.")
            )
        ),
        "水" to WordExplanation(
            usageNote = "Noun for 'water' and liquids, and a major semantic radical (氵) found in hundreds of characters related to liquids, rivers, washing, and soup.",
            etymologyOrTip = "Pictograph of a flowing river with splashes on both sides. When placed on the left of a character, it becomes 氵(three drops of water).",
            antonyms = listOf("火"),
            compounds = listOf(
                CompoundWordInfo("水果", "shuǐ guǒ", "Thủy Quả", "fruit", "trái cây", "水 (juicy) + 果 (fruit) → fresh fruit"),
                CompoundWordInfo("水餃", "shuǐ jiǎo", "Thủy Giảo", "boiled dumplings", "sủi cảo", "水 (boiled in water) + 餃 (dumpling)"),
                CompoundWordInfo("水準", "shuǐ zhǔn", "Thủy Chuẩn", "standard; level (Taiwan)", "trình độ; tiêu chuẩn", "Figurative shift: level of quality or skill"),
                CompoundWordInfo("香水", "xiāng shuǐ", "Hương Thủy", "perfume", "nước hoa", "香 (fragrant) + 水 (liquid) → perfume")
            ),
            contextualExamples = listOf(
                UsageExample("Health", "天氣很熱，記得多喝水。", "Tiānqì hěn rè, jìde duō hē shuǐ.", "It's hot today, remember to drink plenty of water.", "Trời rất nóng, nhớ uống nhiều nước nhé.")
            )
        ),
        "學習" to WordExplanation(
            usageNote = "Standard verb & noun for 'to study / to learn'. Slightly more structured than single-character 學; ideal for languages, skills, and coursework.",
            etymologyOrTip = "學 (to study/imitate) + 習 (a young bird flapping wings repeatedly to practice flying) → learning through repeated practice.",
            synonyms = listOf("研習", "進修", "讀書"),
            compounds = listOf(
                CompoundWordInfo("學生", "xué shēng", "Học Sinh", "student", "học sinh; sinh viên", "學 + 生 (person/youth) → student"),
                CompoundWordInfo("學校", "xué xiào", "Học Hiệu", "school", "trường học", "學 + 校 (institution) → school"),
                CompoundWordInfo("練習", "liàn xí", "Luyện Tập", "to practice", "luyện tập", "練 (drill) + 習 (practice) → active practice"),
                CompoundWordInfo("複習", "fù xí", "Phúc Tập", "to review", "ôn tập", "複 (again) + 習 (practice) → reviewing learned material")
            ),
            contextualExamples = listOf(
                UsageExample("Study", "每天花十五分鐘學習新單字。", "Měitiān huā shíwǔ fēnzhōng xuéxí xīn dānzì.", "Spend 15 minutes every day learning new vocabulary.", "Mỗi ngày dành 15 phút học từ vựng mới.")
            )
        ),
        "加油" to WordExplanation(
            usageNote = "Literally 'add oil/fuel' — has two completely different everyday meanings depending on context: (1) encouraging someone ('You can do it!'), or (2) refueling a vehicle at a gas station.",
            etymologyOrTip = "加 (add) + 油 (oil/gasoline) → giving extra fuel or energy!",
            synonyms = listOf("努力", "打氣"),
            compounds = listOf(
                CompoundWordInfo("加油站", "jiā yóu zhàn", "Gia Du Trạm", "gas station", "trạm xăng", "Adding 站 (station) shifts to the literal vehicle meaning"),
                CompoundWordInfo("參加", "cān jiā", "Tham Gia", "to participate; join", "tham gia", "參 + 加 → joining an activity or event"),
                CompoundWordInfo("加班", "jiā bān", "Gia Ban", "to work overtime", "tăng ca", "加 (add) + 班 (shift) → working overtime")
            ),
            contextualExamples = listOf(
                UsageExample("Encouragement", "明天考試，加油喔！", "Míngtiān kǎoshì, jiāyóu o!", "Good luck on tomorrow's exam, you've got this!", "Ngày mai thi rồi, cố lên nhé!"),
                UsageExample("Driving", "車子快沒油了，我們去加油吧。", "Chēzi kuài méi yóu le, wǒmen qù jiāyóu ba.", "The car is almost out of gas, let's refuel.", "Xe sắp hết xăng rồi, chúng ta đi đổ xăng thôi.")
            )
        ),
        "中" to WordExplanation(
            usageNote = "Means 'middle/center' or 'China/Chinese', and after a verb means 'in progress' (e.g. 學習中 = currently studying). Changes tone to 4th tone zhòng when meaning 'to hit a target / win'.",
            etymologyOrTip = "Pictograph of a flagpole or arrow piercing right through the center of a target.",
            polyphoneNote = "多音字: zhōng (ㄓㄨㄥ) = center/middle/Chinese vs. zhòng (ㄓㄨㄥˋ) = hit target / win (中獎 win a prize, 中暑 heatstroke).",
            compounds = listOf(
                CompoundWordInfo("中文", "zhōng wén", "Trung Văn", "Chinese language", "tiếng Trung", "中 + 文 (language/script)"),
                CompoundWordInfo("中間", "zhōng jiān", "Trung Gian", "middle; between", "ở giữa", "Spatial position in the center"),
                CompoundWordInfo("中獎", "zhòng jiǎng", "Trúng Thưởng", "to win a prize/lottery", "trúng thưởng", "Shifts to 4th tone zhòng — 'hit the prize'"),
                CompoundWordInfo("進行中", "jìn xíng zhōng", "Tiến Hành Trung", "in progress", "đang diễn ra", "Suffix 中 marks an ongoing action")
            ),
            contextualExamples = listOf(
                UsageExample("Ongoing Action", "系統更新中，請稍候。", "Xìtǒng gēngxīn zhōng, qǐng shāohòu.", "System updating, please wait.", "Hệ thống đang cập nhật, vui lòng đợi.")
            )
        ),
        "明" to WordExplanation(
            usageNote = "Means 'bright', 'clear/understand', and 'next' (as in tomorrow / next year).",
            etymologyOrTip = "日 (sun) + 月 (moon) placed together → double light = bright and clear!",
            antonyms = listOf("暗"),
            compounds = listOf(
                CompoundWordInfo("明天", "míng tiān", "Minh Thiên", "tomorrow", "ngày mai", "明 (next/bright) + 天 (day) → tomorrow"),
                CompoundWordInfo("明白", "míng bái", "Minh Bạch", "to understand; clear", "hiểu rõ; minh bạch", "明 (bright) + 白 (white/clear) → crystal clear"),
                CompoundWordInfo("說明", "shuō míng", "Thuyết Minh", "to explain; instructions", "giải thích; hướng dẫn", "說 (speak) + 明 (clear) → explaining clearly"),
                CompoundWordInfo("聰明", "cōng míng", "Thông Minh", "clever; smart", "thông minh", "聰 (sharp hearing) + 明 (bright sight) → intelligent")
            ),
            contextualExamples = listOf(
                UsageExample("Conversation", "我完全明白你的意思了。", "Wǒ wánquán míngbái nǐ de yìsi le.", "I completely understand what you mean.", "Tôi hoàn toàn hiểu ý của bạn rồi.")
            )
        )
    )

    fun getCurated(text: String): WordExplanation? = knowledgeMap[text.trim()]

    /**
     * Builds a comprehensive explanation for any Traditional Chinese word or character by combining:
     * 1. Curated usage notes, etymology, polyphone alerts, compounds, and bilingual examples
     * 2. Component-character insights (if a multi-char word isn't directly curated)
     * 3. Automatic compound word discovery from the local SQLite dictionary
     */
    fun buildExplanation(
        chineseText: String,
        database: ShuiJiaoDatabase?
    ): WordExplanation? {
        val trimmed = chineseText.trim()
        if (trimmed.isEmpty()) return null

        val direct = knowledgeMap[trimmed]

        // Discover related compound words dynamically from SQLite
        val dbCompounds = database?.findRelatedCompounds(trimmed, limit = 6)
            ?.map { entry ->
                CompoundWordInfo(
                    word = entry.traditional,
                    pinyin = entry.pinyin,
                    hanViet = entry.hanViet,
                    meaningEn = entry.english.substringBefore(';').trim(),
                    meaningVi = entry.vietnamese.substringBefore(';').trim(),
                    shiftNote = "TOCFL ${entry.tocflBand} • ${entry.pos}"
                )
            }
            .orEmpty()

        if (direct != null) {
            val existingWords = direct.compounds.map { it.word }.toSet()
            val mergedCompounds = direct.compounds + dbCompounds.filterNot { it.word in existingWords }
            return direct.copy(compounds = mergedCompounds.take(8))
        }

        // If multi-char word has no direct curated entry, check if any constituent character has insights
        val hanziChars = trimmed.filter { it.code in 0x4E00..0x9FFF }.toList().distinct()
        val charInsights = hanziChars.mapNotNull { knowledgeMap[it.toString()] }
        val polyphone = charInsights.firstOrNull { !it.polyphoneNote.isNullOrBlank() }?.polyphoneNote
        val tip = charInsights.firstOrNull { it.etymologyOrTip.isNotBlank() }?.etymologyOrTip.orEmpty()

        val charCompounds = charInsights.flatMap { it.compounds }
            .filterNot { it.word == trimmed }
            .distinctBy { it.word }

        val mergedCompounds = (charCompounds + dbCompounds)
            .filterNot { it.word == trimmed }
            .distinctBy { it.word }
            .take(6)

        if (mergedCompounds.isEmpty() && polyphone == null && tip.isEmpty()) {
            return null
        }

        val hvBreakdown = if (hanziChars.size >= 2) {
            hanziChars.mapNotNull { ch ->
                HanVietDictionary.lookup(ch.toString())?.let { "$ch ($it)" }
            }.joinToString(" + ")
        } else {
            ""
        }

        val note = buildString {
            if (hvBreakdown.isNotEmpty()) {
                append("Character breakdown: $hvBreakdown. ")
            }
            if (mergedCompounds.isNotEmpty()) {
                append("Tap any compound word below to see how combining these characters shifts the meaning.")
            }
        }.trim()

        return WordExplanation(
            usageNote = note,
            etymologyOrTip = tip,
            polyphoneNote = polyphone,
            compounds = mergedCompounds,
            contextualExamples = charInsights.flatMap { it.contextualExamples }.take(1)
        )
    }
}
