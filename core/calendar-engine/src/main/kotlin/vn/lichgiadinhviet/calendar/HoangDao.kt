package vn.lichgiadinhviet.calendar

import java.lang.Math.floorMod

/**
 * Giờ hoàng đạo / giờ hắc đạo rules by day branch.
 *
 * Source: traditional Vietnamese calendar rule table as published by
 * thientue.vn ("Cách tính giờ hoàng đạo") and giohoangdao.vn; both sources
 * agree on the six auspicious hour branches for every day branch.
 * The remaining six branches of the day are hắc đạo.
 * These are folk calendar conventions, not astronomical facts.
 */
object HoangDaoRules {
    private val HOUR_BRANCHES = CanChiRules.CHI

    /** Indexed by day branch (0 = Tý .. 11 = Hợi): the six hoàng đạo hour branches. */
    private val GOOD_BRANCHES: Array<IntArray> = arrayOf(
        intArrayOf(0, 1, 3, 6, 8, 9),    // ngày Tý, Ngọ
        intArrayOf(2, 3, 5, 8, 10, 11),  // ngày Sửu, Mùi
        intArrayOf(0, 1, 4, 5, 7, 10),   // ngày Dần, Thân
        intArrayOf(0, 2, 3, 6, 7, 9),    // ngày Mão, Dậu
        intArrayOf(2, 4, 5, 8, 9, 11),   // ngày Thìn, Tuất
        intArrayOf(1, 4, 6, 7, 10, 11),  // ngày Tỵ, Hợi
    )

    fun hourBranchForDay(dayBranch: Int): IntArray = GOOD_BRANCHES[dayBranch % 6]

    fun toHour(branch: Int): HoangDaoHour {
        val start = (23 + 2 * branch) % 24
        val end = (start + 2) % 24
        val label = "%02d:00–%02d:00".format(start, end)
        return HoangDaoHour(
            branch = HOUR_BRANCHES[branch],
            startHour = start,
            endHour = end,
            rangeLabel = label,
        )
    }

    fun hoangDaoHours(jdn: Long): List<HoangDaoHour> {
        val dayBranch = floorMod(jdn + 1, 12L).toInt()
        return GOOD_BRANCHES[dayBranch % 6].map { toHour(it) }
    }

    fun hacDaoHours(jdn: Long): List<HoangDaoHour> {
        val dayBranch = floorMod(jdn + 1, 12L).toInt()
        val good = GOOD_BRANCHES[dayBranch % 6].toSet()
        return (0 until 12).filter { it !in good }.map { toHour(it) }
    }
}
