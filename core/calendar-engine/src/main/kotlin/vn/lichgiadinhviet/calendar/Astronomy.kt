package vn.lichgiadinhviet.calendar

import kotlin.math.floor
import kotlin.math.sin

/**
 * Astronomical helper routines for the Vietnamese calendar.
 *
 * The formulas follow Jean Meeus, "Astronomical Algorithms" (2nd ed., 1998),
 * chapters 25 (solar coordinates) and 49 (phases of the Moon), in the same
 * truncated form that Ho Ngoc Duc published in his well-known "amlich"
 * reference implementation (2006, permission granted for use with attribution).
 * They are accurate to a few minutes for 1900..2100.
 */
internal object Astronomy {
    const val TZ_HOURS: Double = 7.0
    private const val PI = Math.PI
    private const val RAD = PI / 180.0
    private const val SYNODIC_MONTH = 29.530588853

    /** JDN of 1970-01-01. */
    const val JDN_UNIX_EPOCH: Long = 2440588L

    fun newMoonJulianDay(k: Int): Double {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * RAD)
        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mPrim = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
        var correction = (0.1734 - 0.000393 * t) * sin(m * RAD) + 0.0021 * sin(2.0 * m * RAD)
        correction -= 0.4068 * sin(mPrim * RAD)
        correction += 0.0161 * sin(2.0 * mPrim * RAD)
        correction -= 0.0004 * sin(3.0 * mPrim * RAD)
        correction += 0.0104 * sin(2.0 * f * RAD)
        correction -= 0.0051 * sin((m + mPrim) * RAD)
        correction -= 0.0074 * sin((m - mPrim) * RAD)
        correction += 0.0004 * sin((2.0 * f + m) * RAD)
        correction -= 0.0004 * sin((2.0 * f - m) * RAD)
        correction -= 0.0006 * sin((2.0 * f + mPrim) * RAD)
        correction += 0.0010 * sin((2.0 * f - mPrim) * RAD)
        correction += 0.0005 * sin((2.0 * mPrim + m) * RAD)
        val deltaT = if (t < -11) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        return jd1 + correction - deltaT
    }

    /** Apparent-ish solar longitude in radians, normalised to [0, 2π). */
    fun sunLongitudeRad(jdn: Double): Double {
        val t = (jdn - 2451545.0) / 36525.0
        val t2 = t * t
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(RAD * m)
        dl += (0.019993 - 0.000101 * t) * sin(RAD * 2 * m) + 0.000290 * sin(RAD * 3 * m)
        var l = (l0 + dl) * RAD
        l -= 2 * PI * floor(l / (2 * PI))
        return l
    }

    fun sunLongitudeDeg(jd: Double): Double = sunLongitudeRad(jd) / RAD

    /** Local Julian day number (integer) in which the k-th new moon falls at UTC+7. */
    fun newMoonLocalDay(k: Int, tzHours: Double = TZ_HOURS): Long =
        floor(newMoonJulianDay(k) + 0.5 + tzHours / 24.0).toLong()

    /**
     * Quarter index 0..11 of the solar longitude sampled at local midnight of
     * [localJdn]: 0 = 0..30° (after Xuân phân major term), ..., 9 = 270..300°
     * (starts at Đông chí).
     */
    fun majorTermIndexAtLocalDay(localJdn: Long, tzHours: Double = TZ_HOURS): Int {
        val jd = localJdn - 0.5 - tzHours / 24.0
        val deg = sunLongitudeDeg(jd).let { if (it < 0) it + 360 else it }
        return floor(deg / 30.0).toInt() % 12
    }

    /** Approximate k index for the new moon cycle that contains [localJdn]. */
    fun newMoonK(localJdn: Long): Int =
        floor((localJdn - 2415021.076998695) / SYNODIC_MONTH).toInt()

    fun jdnFromEpochDay(epochDay: Long): Long = epochDay + JDN_UNIX_EPOCH

    fun epochDayFromJdn(jdn: Long): Long = jdn - JDN_UNIX_EPOCH
}
