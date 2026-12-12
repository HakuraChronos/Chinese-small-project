package com.shuijiao.app.phonetics

/**
 * Local Simplified <-> Taiwan Traditional Chinese converter.
 * Ensures ML Kit on-device translation (which outputs Simplified Chinese) is converted
 * into natural Taiwan Traditional Chinese (繁體中文) offline.
 */
object SimplifiedToTraditionalConverter {

    // Taiwan-specific & 1-to-many context-aware phrase replacements (applied before char-by-char conversion)
    private val s2twPhrases: List<Pair<String, String>> = listOf(
        "软件" to "軟體",
        "硬件" to "硬體",
        "网络" to "網路",
        "信息" to "資訊",
        "视频" to "影片",
        "地铁" to "捷運",
        "出租车" to "計程車",
        "公交车" to "公車",
        "土豆" to "馬鈴薯",
        "西红柿" to "番茄",
        "方便面" to "泡麵",
        "牛肉面" to "牛肉麵",
        "拉面" to "拉麵",
        "面条" to "麵條",
        "面包" to "麵包",
        "面粉" to "麵粉",
        "意大利面" to "義大利麵",
        "头发" to "頭髮",
        "理发" to "理髮",
        "发现" to "發現",
        "发生" to "發生",
        "发展" to "發展",
        "干净" to "乾淨",
        "饼干" to "餅乾",
        "干嘛" to "幹嘛",
        "干什么" to "幹什麼",
        "皇后" to "皇后",
        "然后" to "然後",
        "以后" to "以後",
        "最后" to "最後",
        "后面" to "後面",
        "里面" to "裡面",
        "这里" to "這裡",
        "那里" to "那裡",
        "哪里" to "哪裡",
        "复习" to "複習",
        "复杂" to "複雜",
        "恢复" to "恢復",
        "回复" to "回覆",
        "日历" to "日曆",
        "历史" to "歷史",
        "轻松" to "輕鬆",
        "打印机" to "印表機",
        "鼠标" to "滑鼠",
        "内存" to "記憶體",
        "服务器" to "伺服器",
        "繁体中文" to "繁體中文",
        "台湾" to "台灣"
    )

    private val s2tChars: Map<Char, Char> = mapOf(
        '爱' to '愛', '罢' to '罷', '备' to '備', '贝' to '貝', '笔' to '筆', '毕' to '畢',
        '边' to '邊', '变' to '變', '标' to '標', '表' to '表', '别' to '別', '宾' to '賓',
        '补' to '補', '参' to '參', '餐' to '餐', '层' to '層', '产' to '產', '长' to '長',
        '肠' to '腸', '场' to '場', '厂' to '廠', '车' to '車', '尘' to '塵', '衬' to '襯',
        '称' to '稱', '诚' to '誠', '迟' to '遲', '齿' to '齒', '冲' to '沖', '虫' to '蟲',
        '筹' to '籌', '处' to '處', '触' to '觸', '辞' to '辭', '聪' to '聰', '从' to '從',
        '错' to '錯', '达' to '達', '带' to '帶', '单' to '單', '担' to '擔', '胆' to '膽',
        '当' to '當', '党' to '黨', '导' to '導', '灯' to '燈', '敌' to '敵', '递' to '遞',
        '点' to '點', '电' to '電', '垫' to '墊', '东' to '東', '栋' to '棟', '动' to '動',
        '独' to '獨', '读' to '讀', '断' to '斷', '对' to '對', '队' to '隊', '吨' to '噸',
        '夺' to '奪', '儿' to '兒', '尔' to '爾', '发' to '發', '罚' to '罰', '繁' to '繁',
        '饭' to '飯', '访' to '訪', '飞' to '飛', '费' to '費', '丰' to '豐', '风' to '風',
        '冯' to '馮', '缝' to '縫', '肤' to '膚', '妇' to '婦', '复' to '複', '该' to '該',
        '盖' to '蓋', '干' to '乾', '赶' to '趕', '个' to '個', '给' to '給', '购' to '購',
        '构' to '構', '够' to '夠', '顾' to '顧', '关' to '關', '观' to '觀', '馆' to '館',
        '惯' to '慣', '广' to '廣', '归' to '歸', '规' to '規', '贵' to '貴', '国' to '國',
        '过' to '過', '还' to '還', '汉' to '漢', '号' to '號', '合' to '合', '轰' to '轟',
        '红' to '紅', '后' to '後', '护' to '護', '划' to '劃', '话' to '話', '怀' to '懷',
        '坏' to '壞', '欢' to '歡', '环' to '環', '换' to '換', '黄' to '黃', '挥' to '揮',
        '会' to '會', '绘' to '繪', '货' to '貨', '获' to '獲', '击' to '擊', '机' to '機',
        '积' to '積', '鸡' to '雞', '极' to '極', '级' to '級', '挤' to '擠', '几' to '幾',
        '计' to '計', '记' to '記', '际' to '際', '继' to '繼', '济' to '濟', '夹' to '夾',
        '价' to '價', '驾' to '駕', '间' to '間', '简' to '簡', '见' to '見', '舰' to '艦',
        '剑' to '劍', '将' to '將', '讲' to '講', '奖' to '獎', '酱' to '醬', '胶' to '膠',
        '饺' to '餃', '觉' to '覺', '阶' to '階', '节' to '節', '结' to '結', '洁' to '潔',
        '届' to '屆', '紧' to '緊', '锦' to '錦', '进' to '進', '尽' to '盡', '劲' to '勁',
        '经' to '經', '惊' to '驚', '竞' to '競', '镜' to '鏡', '旧' to '舊', '举' to '舉',
        '剧' to '劇', '据' to '據', '绝' to '絕', '军' to '軍', '开' to '開', '壳' to '殼',
        '课' to '課', '恳' to '懇', '库' to '庫', '裤' to '褲', '块' to '塊', '宽' to '寬',
        '矿' to '礦', '亏' to '虧', '困' to '困', '扩' to '擴', '蜡' to '蠟', '来' to '來',
        '兰' to '蘭', '拦' to '攔', '栏' to '欄', '蓝' to '藍', '篮' to '籃', '览' to '覽',
        '懒' to '懶', '烂' to '爛', '劳' to '勞', '乐' to '樂', '泪' to '淚', '类' to '類',
        '离' to '離', '礼' to '禮', '丽' to '麗', '励' to '勵', '历' to '歷', '厉' to '厲',
        '立' to '立', '连' to '連', '联' to '聯', '怜' to '憐', '帘' to '簾', '莲' to '蓮',
        '脸' to '臉', '练' to '練', '炼' to '煉', '恋' to '戀', '粮' to '糧', '两' to '兩',
        '辆' to '輛', '疗' to '療', '辽' to '遼', '邻' to '鄰', '临' to '臨', '灵' to '靈',
        '岭' to '嶺', '龄' to '齡', '领' to '領', '刘' to '劉', '龙' to '龍', '楼' to '樓',
        '录' to '錄', '陆' to '陸', '虑' to '慮', '绿' to '綠', '轮' to '輪', '论' to '論',
        '罗' to '羅', '逻' to '邏', '妈' to '媽', '马' to '馬', '吗' to '嗎', '码' to '碼',
        '买' to '買', '卖' to '賣', '迈' to '邁', '麦' to '麥', '满' to '滿', '猫' to '貓',
        '贸' to '貿', '么' to '麼', '没' to '沒', '门' to '門', '们' to '們', '梦' to '夢',
        '弥' to '彌', '谜' to '謎', '绵' to '綿', '灭' to '滅', '鸣' to '鳴',
        '铭' to '銘', '亩' to '畝', '难' to '難', '脑' to '腦', '闹' to '鬧', '拟' to '擬',
        '酿' to '釀', '鸟' to '鳥', '宁' to '寧', '农' to '農', '浓' to '濃', '欧' to '歐',
        '盘' to '盤', '庞' to '龐', '赔' to '賠', '喷' to '噴', '鹏' to '鵬', '骗' to '騙',
        '飘' to '飄', '频' to '頻', '贫' to '貧', '评' to '評', '凭' to '憑', '泼' to '潑',
        '颇' to '頗', '扑' to '撲', '铺' to '鋪', '朴' to '樸', '谱' to '譜', '栖' to '棲',
        '齐' to '齊', '骑' to '騎', '岂' to '豈', '启' to '啟', '气' to '氣', '弃' to '棄',
        '签' to '簽', '千' to '千', '迁' to '遷', '钱' to '錢', '潜' to '潛', '浅' to '淺',
        '枪' to '槍', '强' to '強', '墙' to '牆', '抢' to '搶', '桥' to '橋', '乔' to '喬',
        '侨' to '僑', '翘' to '翹', '窃' to '竊', '钦' to '欽', '亲' to '親', '轻' to '輕',
        '倾' to '傾', '请' to '請', '庆' to '慶', '穷' to '窮', '区' to '區', '趋' to '趨',
        '驱' to '驅', '权' to '權', '劝' to '勸', '却' to '卻', '确' to '確', '让' to '讓',
        '饶' to '饒', '扰' to '擾', '热' to '熱', '认' to '認', '荣' to '榮', '融' to '融',
        '软' to '軟', '锐' to '銳', '润' to '潤', '洒' to '灑', '萨' to '薩', '赛' to '賽',
        '伞' to '傘', '丧' to '喪', '扫' to '掃', '涩' to '澀', '杀' to '殺', '纱' to '紗',
        '筛' to '篩', '晒' to '曬', '闪' to '閃', '伤' to '傷', '赏' to '賞', '烧' to '燒',
        '设' to '設', '摄' to '攝', '绅' to '紳', '审' to '審', '婶' to '嬸', '肾' to '腎',
        '渗' to '滲', '声' to '聲', '胜' to '勝', '圣' to '聖', '绳' to '繩', '师' to '師',
        '狮' to '獅', '湿' to '濕', '诗' to '詩', '时' to '時', '实' to '實', '识' to '識',
        '驶' to '駛', '势' to '勢', '视' to '視', '饰' to '飾', '试' to '試', '寿' to '壽',
        '兽' to '獸', '书' to '書', '输' to '輸', '枢' to '樞', '赎' to '贖', '属' to '屬',
        '术' to '術', '树' to '樹', '竖' to '豎', '数' to '數', '帅' to '帥', '双' to '雙',
        '谁' to '誰', '税' to '稅', '顺' to '順', '说' to '說', '硕' to '碩', '丝' to '絲',
        '饲' to '飼', '耸' to '聳', '颂' to '頌', '诵' to '誦', '苏' to '蘇', '诉' to '訴',
        '肃' to '肅', '虽' to '雖', '随' to '隨', '岁' to '歲', '孙' to '孫', '损' to '損',
        '缩' to '縮', '锁' to '鎖', '台' to '台', '态' to '態', '摊' to '攤', '贪' to '貪',
        '瘫' to '癱', '坛' to '壇', '谈' to '談', '叹' to '嘆', '汤' to '湯', '烫' to '燙',
        '涛' to '濤', '讨' to '討', '套' to '套', '腾' to '騰', '体' to '體', '条' to '條',
        '贴' to '貼', '铁' to '鐵', '厅' to '廳', '听' to '聽', '烃' to '烴', '铜' to '銅',
        '统' to '統', '头' to '頭', '图' to '圖', '涂' to '塗', '团' to '團', '脱' to '脫',
        '袜' to '襪', '弯' to '彎', '湾' to '灣', '顽' to '頑', '万' to '萬', '网' to '網',
        '韦' to '韋', '违' to '違', '围' to '圍', '为' to '為', '维' to '維', '伟' to '偉',
        '伪' to '偽', '纬' to '緯', '卫' to '衛', '谓' to '謂', '温' to '溫', '闻' to '聞',
        '纹' to '紋', '稳' to '穩', '问' to '問', '翁' to '翁', '涡' to '渦', '窝' to '窩',
        '卧' to '臥', '乌' to '烏', '污' to '污', '无' to '無', '吴' to '吳', '务' to '務',
        '误' to '誤', '雾' to '霧', '习' to '習', '袭' to '襲', '铣' to '銑', '戏' to '戲',
        '细' to '細', '虾' to '蝦', '辖' to '轄', '峡' to '峽', '侠' to '俠', '狭' to '狹',
        '厦' to '廈', '吓' to '嚇', '纤' to '纖', '鲜' to '鮮', '闲' to '閒', '贤' to '賢',
        '咸' to '鹹', '衔' to '銜', '嫌' to '嫌', '显' to '顯', '险' to '險', '现' to '現',
        '献' to '獻', '县' to '縣', '馅' to '餡', '宪' to '憲', '线' to '線', '厢' to '廂',
        '乡' to '鄉', '详' to '詳', '响' to '響', '项' to '項', '萧' to '蕭', '销' to '銷',
        '晓' to '曉', '啸' to '嘯', '协' to '協', '胁' to '脅', '谐' to '諧', '写' to '寫',
        '泄' to '洩', '泻' to '瀉', '谢' to '謝', '锌' to '鋅', '衅' to '釁', '兴' to '興',
        '须' to '須', '虚' to '虛', '许' to '許', '叙' to '敘', '绪' to '緒', '续' to '續',
        '轩' to '軒', '悬' to '懸', '选' to '選', '癣' to '癬', '绚' to '絢', '学' to '學',
        '勋' to '勳', '询' to '詢', '寻' to '尋', '驯' to '馴', '训' to '訓', '讯' to '訊',
        '逊' to '遜', '压' to '壓', '鸦' to '鴉', '鸭' to '鴨', '哑' to '啞', '亚' to '亞',
        '讶' to '訝', '烟' to '煙', '盐' to '鹽', '严' to '嚴', '颜' to '顏', '阎' to '閻',
        '艳' to '豔', '厌' to '厭', '砚' to '硯', '彦' to '彥', '谚' to '諺', '验' to '驗',
        '鸯' to '鴦', '杨' to '楊', '扬' to '揚', '疡' to '瘍', '阳' to '陽', '痒' to '癢',
        '养' to '養', '样' to '樣', '瑶' to '瑤', '摇' to '搖', '尧' to '堯', '遥' to '遙',
        '窑' to '窯', '谣' to '謠', '药' to '藥', '爷' to '爺', '业' to '業', '叶' to '葉',
        '页' to '頁', '曳' to '曳', '医' to '醫', '铱' to '銥', '仪' to '儀', '夷' to '夷',
        '遗' to '遺', '蚁' to '蟻', '艺' to '藝', '亿' to '億', '忆' to '憶', '义' to '義',
        '议' to '議', '谊' to '誼', '译' to '譯', '异' to '異', '驿' to '驛', '阴' to '陰',
        '银' to '銀', '饮' to '飲', '隐' to '隱', '印' to '印', '应' to '應', '英' to '英',
        '婴' to '嬰', '鹰' to '鷹', '迎' to '迎', '盈' to '盈', '营' to '營', '蝇' to '蠅',
        '赢' to '贏', '颖' to '穎', '映' to '映', '硬' to '硬', '拥' to '擁', '佣' to '傭',
        '踊' to '踴', '咏' to '詠', '涌' to '湧', '优' to '優', '忧' to '憂', '邮' to '郵',
        '犹' to '猶', '游' to '遊', '诱' to '誘', '舆' to '輿', '鱼' to '魚', '渔' to '漁',
        '娱' to '娛', '与' to '與', '屿' to '嶼', '语' to '語', '狱' to '獄', '誉' to '譽',
        '预' to '預', '驭' to '馭', '鸳' to '鴛', '渊' to '淵', '辕' to '轅', '园' to '園',
        '员' to '員', '圆' to '圓', '缘' to '緣', '远' to '遠', '愿' to '願', '约' to '約',
        '跃' to '躍', '钥' to '鑰', '岳' to '岳', '粤' to '粵', '悦' to '悅', '阅' to '閱',
        '云' to '雲', '匀' to '勻', '陨' to '隕', '运' to '運', '蕴' to '蘊', '酝' to '醞',
        '晕' to '暈', '韵' to '韻', '杂' to '雜', '灾' to '災', '载' to '載', '攒' to '攢',
        '暂' to '暫', '赞' to '贊', '赃' to '贓', '脏' to '髒', '凿' to '鑿', '枣' to '棗',
        '责' to '責', '择' to '擇', '则' to '則', '泽' to '澤', '贼' to '賊', '赠' to '贈',
        '扎' to '紮', '轧' to '軋', '闸' to '閘', '诈' to '詐', '斋' to '齋', '债' to '債',
        '毡' to '氈', '盏' to '盞', '斩' to '斬', '展' to '展', '崭' to '嶄', '栈' to '棧',
        '战' to '戰', '绽' to '綻', '张' to '張', '涨' to '漲', '帐' to '帳', '账' to '賬',
        '胀' to '脹', '赵' to '趙', '蛰' to '蟄', '辙' to '轍', '锗' to '鍺', '这' to '這',
        '贞' to '貞', '针' to '針', '侦' to '偵', '诊' to '診', '镇' to '鎮', '阵' to '陣',
        '挣' to '掙', '睁' to '睜', '狰' to '猙', '帧' to '幀', '郑' to '鄭', '证' to '證',
        '织' to '織', '职' to '職', '执' to '執', '纸' to '紙', '挚' to '摯', '掷' to '擲',
        '帜' to '幟', '质' to '質', '滞' to '滯', '钟' to '鐘', '终' to '終', '种' to '種',
        '肿' to '腫', '众' to '眾', '诌' to '謅', '轴' to '軸', '皱' to '皺', '昼' to '晝',
        '骤' to '驟', '猪' to '豬', '诸' to '諸', '诛' to '誅', '烛' to '燭', '瞩' to '矚',
        '嘱' to '囑', '贮' to '貯', '铸' to '鑄', '筑' to '築', '驻' to '駐', '专' to '專',
        '砖' to '磚', '转' to '轉', '赚' to '賺', '桩' to '樁', '庄' to '莊', '装' to '裝',
        '妆' to '妝', '壮' to '壯', '状' to '狀', '锥' to '錐', '赘' to '贅', '坠' to '墜',
        '缀' to '綴', '谆' to '諄', '准' to '準', '着' to '著', '浊' to '濁', '兹' to '茲',
        '资' to '資', '渍' to '漬', '综' to '綜', '总' to '總', '纵' to '縱', '邹' to '鄒',
        '诅' to '詛', '组' to '組', '钻' to '鑽'
    )

    private val t2sChars: Map<Char, Char> by lazy {
        s2tChars.entries.associate { (s, t) -> t to s }
    }

    fun toTraditional(simplifiedText: String): String {
        if (simplifiedText.isBlank()) return simplifiedText
        val sb = StringBuilder(simplifiedText.length)
        var i = 0
        val n = simplifiedText.length
        while (i < n) {
            var matchedPhrase: Pair<String, String>? = null
            for (pair in s2twPhrases) {
                if (simplifiedText.startsWith(pair.first, startIndex = i)) {
                    if (matchedPhrase == null || pair.first.length > matchedPhrase.first.length) {
                        matchedPhrase = pair
                    }
                }
            }
            if (matchedPhrase != null) {
                sb.append(matchedPhrase.second)
                i += matchedPhrase.first.length
            } else {
                val ch = simplifiedText[i]
                sb.append(s2tChars[ch] ?: ch)
                i++
            }
        }
        return sb.toString()
    }

    fun toSimplified(traditionalText: String): String {
        if (traditionalText.isBlank()) return traditionalText
        val sb = StringBuilder(traditionalText.length)
        for (ch in traditionalText) {
            sb.append(t2sChars[ch] ?: ch)
        }
        return sb.toString()
    }
}
