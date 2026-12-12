package com.shuijiao.app.phonetics

/**
 * Character-level Sino-Vietnamese (Hán-Việt) lookup table for common Traditional Chinese characters.
 * Used to generate Hán-Việt readings even when a word or sentence is looked up via online API
 * or ML Kit offline translation.
 */
object HanVietDictionary {

    private val charMap: Map<Char, String> = mapOf(
        '一' to "Nhất", '二' to "Nhị", '三' to "Tam", '四' to "Tứ", '五' to "Ngũ",
        '六' to "Lục", '七' to "Thất", '八' to "Bát", '九' to "Cửu", '十' to "Thập",
        '百' to "Bách", '千' to "Thiên", '萬' to "Vạn", '零' to "Linh",
        '人' to "Nhân", '大' to "Đại", '小' to "Tiểu", '中' to "Trung", '國' to "Quốc",
        '台' to "Đài", '臺' to "Đài", '灣' to "Loan", '越' to "Việt", '南' to "Nam",
        '北' to "Bắc", '東' to "Đông", '西' to "Tây", '上' to "Thượng", '下' to "Hạ",
        '左' to "Tả", '右' to "Hữu", '前' to "Tiền", '後' to "Hậu", '內' to "Nội", '外' to "Ngoại",
        '天' to "Thiên", '地' to "Địa", '山' to "Sơn", '水' to "Thủy", '火' to "Hỏa",
        '風' to "Phong", '雨' to "Vũ", '雪' to "Tuyết", '日' to "Nhật", '月' to "Nguyệt",
        '星' to "Tinh", '雲' to "Vân", '海' to "Hải", '河' to "Hà", '江' to "Giang",
        '木' to "Mộc", '林' to "Lâm", '森' to "Sâm", '花' to "Hoa", '草' to "Thảo",
        '樹' to "Thụ", '金' to "Kim", '土' to "Thổ", '石' to "Thạch", '玉' to "Ngọc",
        '你' to "Nhĩ", '我' to "Ngã", '他' to "Tha", '她' to "Tha", '們' to "Môn",
        '好' to "Hảo", '不' to "Bất", '是' to "Thị", '有' to "Hữu", '無' to "Vô",
        '沒' to "Một", '在' to "Tại", '的' to "Đích", '了' to "Liễu", '和' to "Hòa",
        '與' to "Dữ", '或' to "Hoặc", '也' to "Dã", '都' to "Đô", '很' to "Ngận",
        '非' to "Phi", '常' to "Thường", '真' to "Chân", '太' to "Thái", '最' to "Tối",
        '更' to "Cánh", '已' to "Dĩ", '經' to "Kinh", '正' to "Chính", '將' to "Tương",
        '喜' to "Hỷ", '歡' to "Hoan", '愛' to "Ái", '心' to "Tâm", '情' to "Tình",
        '感' to "Cảm", '謝' to "Tạ", '恩' to "Ân", '對' to "Đối", '起' to "Khởi",
        '客' to "Khách", '氣' to "Khí", '請' to "Thỉnh", '問' to "Vấn", '題' to "Đề",
        '學' to "Học", '習' to "Tập", '生' to "Sinh", '老' to "Lão", '師' to "Sư",
        '校' to "Hiệu", '書' to "Thư", '文' to "Văn", '字' to "Tự", '語' to "Ngữ",
        '言' to "Ngôn", '話' to "Thoại", '繁' to "Phồn", '體' to "Thể", '簡' to "Giản",
        '單' to "Đơn", '英' to "Anh", '典' to "Điển", '翻' to "Phiên", '譯' to "Dịch",
        '讀' to "Độc", '寫' to "Tả", '聽' to "Thính", '說' to "Thuyết", '看' to "Khán",
        '見' to "Kiến", '知' to "Tri", '道' to "Đạo", '覺' to "Giác", '得' to "Đắc",
        '想' to "Tưởng", '思' to "Tư", '意' to "Ý", '希' to "Hy", '望' to "Vọng",
        '準' to "Chuẩn", '備' to "Bị", '開' to "Khai", '始' to "Thủy", '結' to "Kết",
        '束' to "Thúc", '完' to "Hoàn", '成' to "Thành", '功' to "Công", '作' to "Tác",
        '業' to "Nghiệp", '休' to "Hưu", '息' to "Tức", '幫' to "Bang", '助' to "Trợ",
        '家' to "Gia", '庭' to "Đình", '父' to "Phụ", '母' to "Mẫu", '兄' to "Huynh",
        '弟' to "Đệ", '姊' to "Tỷ", '妹' to "Muội", '子' to "Tử", '女' to "Nữ",
        '男' to "Nam", '朋' to "Bằng", '友' to "Hữu", '同' to "Đồng", '事' to "Sự",
        '時' to "Thời", '間' to "Gian", '年' to "Niên", '今' to "Kim", '明' to "Minh",
        '昨' to "Tạc", '現' to "Hiện", '早' to "Tảo", '晚' to "Vãn", '午' to "Ngọ",
        '分' to "Phân", '鐘' to "Chung", '秒' to "Miểu", '週' to "Chu", '末' to "Mạt",
        '吃' to "Ngật", '飯' to "Phạn", '喝' to "Hát", '茶' to "Trà", '酒' to "Tửu",
        '奶' to "Nãi", '麵' to "Diện", '餃' to "Giảo", '菜' to "Thái", '肉' to "Nhục",
        '魚' to "Ngư", '果' to "Quả", '甜' to "Điềm", '酸' to "Toan", '苦' to "Khổ", '辣' to "Lạt",
        '高' to "Cao", '興' to "Hưng", '快' to "Khoái", '樂' to "Lạc", '幸' to "Hạnh",
        '福' to "Phúc", '平' to "Bình", '安' to "An", '健' to "Kiện", '康' to "Khang",
        '美' to "Mỹ", '麗' to "Lệ", '漂' to "Phiếu", '亮' to "Lượng", '新' to "Tân",
        '舊' to "Cựu", '長' to "Trường", '短' to "Đoản", '多' to "Đa", '少' to "Thiểu",
        '遠' to "Viễn", '近' to "Cận", '冷' to "Lãnh", '熱' to "Nhiệt", '溫' to "Ôn", '暖' to "Noãn",
        '車' to "Xa", '機' to "Cơ", '飛' to "Phi", '船' to "Thuyền", '路' to "Lộ",
        '站' to "Trạm", '城' to "Thành", '市' to "Thị", '店' to "Điếm", '館' to "Quán",
        '醫' to "Y", '院' to "Viện", '餐' to "Xan", '廳' to "Sảnh", '銀' to "Ngân", '行' to "Hành",
        '電' to "Điện", '腦' to "Não", '手' to "Thủ", '網' to "Võng", '軟' to "Nhuyễn",
        '硬' to "Ngạnh", '資' to "Tư", '訊' to "Tấn", '影' to "Ảnh", '片' to "Phiến",
        '音' to "Âm", '運' to "Vận", '動' to "Động", '旅' to "Lữ", '遊' to "Du",
        '方' to "Phương", '便' to "Tiện", '重' to "Trọng", '要' to "Yếu", '困' to "Khốn",
        '難' to "Nan", '易' to "Dịch", '趣' to "Thú", '特' to "Đặc", '別' to "Biệt",
        '因' to "Nhân", '為' to "Vị", '所' to "Sở", '以' to "Dĩ", '雖' to "Tuy",
        '然' to "Nhiên", '但' to "Đãn", '如' to "Như", '化' to "Hóa", '歷' to "Lịch",
        '史' to "Sử", '濟' to "Tế", '社' to "Xã", '會' to "Hội", '驗' to "Nghiệm",
        '慣' to "Quán", '努' to "Nỗ", '力' to "Lực", '記' to "Ký", '忘' to "Vong",
        '解' to "Giải", '介' to "Giới", '紹' to "Thiệu", '練' to "Luyện", '複' to "Phúc",
        '關' to "Quan", '迎' to "Nghênh", '恭' to "Cung", '加' to "Gia", '油' to "Du",
        '去' to "Khứ", '來' to "Lai", '回' to "Hồi", '出' to "Xuất", '入' to "Nhập",
        '進' to "Tiến", '退' to "Thoái", '買' to "Mãi", '賣' to "Mại", '用' to "Dụng",
        '做' to "Tố", '給' to "Cấp", '拿' to "Nã", '帶' to "Đới", '找' to "Trảo",
        '住' to "Trú", '坐' to "Tọa", '走' to "Tẩu", '跑' to "Bào", '睡' to "Thụy",
        '春' to "Xuân", '夏' to "Hạ", '秋' to "Thu", '冬' to "Đông",
        '紅' to "Hồng", '白' to "Bạch", '黑' to "Hắc", '藍' to "Lam", '綠' to "Lục", '黃' to "Hoàng"
    )

    /**
     * Builds a Hán-Việt reading for a Traditional Chinese word or phrase when at least one
     * character is recognized.
     */
    fun lookup(traditionalText: String): String? {
        if (traditionalText.isBlank()) return null
        val readings = mutableListOf<String>()
        var matchedCount = 0
        for (ch in traditionalText) {
            val hv = charMap[ch]
            if (hv != null) {
                readings.add(hv)
                matchedCount++
            }
        }
        return if (matchedCount > 0) readings.joinToString(" ") else null
    }
}
