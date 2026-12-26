package vn.lichgiadinhviet.calendar

import java.lang.Math.floorMod

/** Can Chi (sexagenary cycle) rules for Vietnamese calendar days, months and years. */
object CanChiRules {
    val CAN: List<String> = listOf(
        "Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý",
    )

    val CHI: List<String> = listOf(
        "Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi",
    )

    /**
     * Index 0..59 of the sexagenary cycle for a day with Julian day number [jdn].
     * Calendar date 2024-02-10 (JDN 2460351) is Giáp Thìn (index 40).
     */
    fun dayCycleIndex(jdn: Long): Int = floorMod(jdn + 49, 60L).toInt()

    fun fromCycleIndex(index: Int): CanChi {
        val i = floorMod(index, 60)
        return CanChi(CAN[i % 10], CHI[i % 12])
    }

    fun day(jdn: Long): CanChi = fromCycleIndex(dayCycleIndex(jdn))

    /** Year Can Chi from the lunar year number (4 CE = Giáp Tý, index 0). */
    fun year(lunarYear: Int): CanChi {
        val i = floorMod(lunarYear - 4, 60)
        return CanChi(CAN[i % 10], CHI[i % 12])
    }

    /**
     * Month Can Chi. [lunarMonth] is 1..12. A leap month carries the same
     * Can Chi as the regular month it repeats. Tháng Giêng (month 1) is Dần.
     * Year stem of [lunarYear] determines the month stem:
     * Giáp/Kỷ -> Bính Dần, Ất/Canh -> Mậu Dần, Bính/Tân -> Canh Dần,
     * Đinh/Nhâm -> Nhâm Dần, Mậu/Quý -> Giáp Dần.
     */
    fun month(lunarYear: Int, lunarMonth: Int): CanChi {
        val yearCan = floorMod(lunarYear - 4, 10)
        val canIndex = (yearCan * 2 + lunarMonth + 1) % 10
        val chiIndex = (lunarMonth + 1) % 12
        return CanChi(CAN[canIndex], CHI[chiIndex])
    }
}
