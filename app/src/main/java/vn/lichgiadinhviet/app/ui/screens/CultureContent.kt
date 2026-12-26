package vn.lichgiadinhviet.app.ui.screens

/** Locally bundled Vietnamese culture library. No network is needed. */
object CultureContent {
    data class Section(val id: String, val title: String, val paragraphs: List<Pair<String, String>>)

    private val solarTerms = listOf(
        "Tiểu hàn (~5–7/1)", "Đại hàn (~19–21/1)", "Lập xuân (~3–5/2)", "Vũ thủy (~18–20/2)",
        "Kinh trập (~5–7/3)", "Xuân phân (~20–22/3)", "Thanh minh (~4–6/4)", "Cốc vũ (~19–21/4)",
        "Lập hạ (~5–7/5)", "Tiểu mãn (~20–22/5)", "Mang chủng (~5–7/6)", "Hạ chí (~20–22/6)",
        "Tiểu thử (~6–8/7)", "Đại thử (~22–24/7)", "Lập thu (~7–9/8)", "Xử thử (~22–24/8)",
        "Bạch lộ (~7–9/9)", "Thu phân (~22–24/9)", "Hàn lộ (~7–9/10)", "Sương giáng (~23–24/10)",
        "Lập đông (~7–8/11)", "Tiểu tuyết (~21–23/11)", "Đại tuyết (~6–8/12)", "Đông chí (~21–23/12)",
    )

    val sections: List<Section> = listOf(
        Section(
            id = "tet",
            title = "Tết Nguyên Đán",
            paragraphs = listOf(
                "Tết Nguyên Đán" to "Tết Nguyên Đán là thời điểm chuyển giao giữa năm cũ và năm mới theo âm lịch Việt Nam. Ngày mùng 1 tháng Giêng là ngày đầu năm, thường rơi vào cuối tháng 1 hoặc tháng 2 dương lịch.",
                "Sắm Tết và bánh chưng" to "Nhiều gia đình gói bánh chưng, bánh tét, chuẩn bị mâm ngũ quả và dọn dẹp nhà cửa để tiễn năm cũ, đón năm mới.",
                "Giao thừa" to "Đêm Giao thừa là thời khắc cuối cùng của năm cũ theo âm lịch. Ứng dụng đánh dấu ngày cuối tháng Chạp là Giao thừa.",
                "Lì xì và chúc Tết" to "Người lớn thường mừng tuổi trẻ nhỏ bằng phong bao đỏ, cả nhà chúc nhau sức khỏe, bình an.",
            ),
        ),
        Section(
            id = "tietkhi",
            title = "24 tiết khí",
            paragraphs = listOf(
                "Tiết khí là gì?" to "Tiết khí là 24 mốc chia năm theo vị trí của Mặt Trời trên hoàng đạo, mỗi mốc cách nhau 15°. Đây là cách chia thời tiết trong lịch cổ phương Đông, có cơ sở thiên văn.",
                "Tên 24 tiết khí" to solarTerms.joinToString(" • ") + ".",
                "Cách dùng" to "Ngày giao tiết thay đổi mỗi năm. Ứng dụng tính thời điểm giao tiết theo thuật toán thiên văn và giờ Việt Nam (UTC+7). Các tiết trùng khí (cách nhau 30°) được dùng để xác định tháng nhuận.",
            ),
        ),
        Section(
            id = "le",
            title = "Ngày lễ Việt Nam",
            paragraphs = listOf(
                "Ngày lễ chính thức" to "Tết Dương lịch (1/1), Tết Nguyên Đán, Giỗ Tổ Hùng Vương (10/3 âm lịch), Ngày Giải phóng miền Nam (30/4), Ngày Quốc tế Lao động (1/5), Quốc khánh (2/9).",
                "Lễ truyền thống khác" to "Lễ Phật Đản (15/4 âm lịch), Tết Đoan Ngọ (5/5 âm lịch), Lễ Vu Lan (15/7 âm lịch), Tết Trung Thu (15/8 âm lịch), ngày Ông Công Ông Táo (23/12 âm lịch).",
                "Tết Đoan Ngọ" to "Theo phong tục dân gian, ngày 5/5 âm lịch nhiều gia đình chuẩn bị cơm rượu, trái cây và làm lễ cúng, gọi là Tết Đoan Ngọ.",
                "Tết Trung Thu" to "Ngày 15/8 âm lịch là dịp trăng tròn mùa thu, nhiều gia đình tổ chức cho trẻ em rước đèn, phá cỗ.",
                "Lễ Vu Lan" to "Ngày 15/7 âm lịch là dịp báo hiếu, tưởng nhớ ông bà, cha mẹ theo truyền thống Phật giáo Việt Nam.",
            ),
        ),
        Section(
            id = "phongtuc",
            title = "Phong tục gia đình",
            paragraphs = listOf(
                "Ngày giỗ" to "Ngày giỗ là ngày tưởng nhớ người đã khuất, thường được tính theo ngày mất âm lịch. Con cháu quây quần dâng hương, làm mâm cơm dâng cơm cúng.",
                "Mùng 1 và ngày Rằm" to "Nhiều gia đình thắp hương vào mùng 1 (đầu tháng) và ngày Rằm (15 âm lịch) âm lịch. Ứng dụng đánh dấu hai ngày này trên lịch.",
                "Tảo mộ và Thanh minh" to "Tiết Thanh minh (khoảng 4–6/4) là dịp nhiều gia đình đi tảo mộ, thăm phần mộ tổ tiên.",
                "Giờ hoàng đạo" to "Bảng giờ hoàng đạo và hắc đạo trong ứng dụng theo quy tắc lịch pháp truyền thống tham chiếu hai nguồn Việt ngữ. Đây là quan niệm dân gian, chưa có bằng chứng khoa học; ứng dụng hiển thị để tham khảo.",
            ),
        ),
        Section(
            id = "tucngu",
            title = "Tục ngữ",
            paragraphs = listOf(
                "Về thời tiết" to "“Mau sao thì nắng, vắng sao thì mưa.”",
                "Về mùa màng" to "“Tốt lúa thì phải tốt phân, tốt dân thì phải tốt mùa.”",
                "Về gia đình" to "“Anh em như thể tay chân, rách lành đùm bọc dở hay đỡ đần.”",
                "Về hiếu nghĩa" to "“Uống nước nhớ nguồn.”",
                "Về tết" to "“Tháng Giêng là tháng ăn chơi.”",
            ),
        ),
    )
}
