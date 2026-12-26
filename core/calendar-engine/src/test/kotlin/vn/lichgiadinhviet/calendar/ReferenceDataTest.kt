package vn.lichgiadinhviet.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Validates the engine against independently published reference datasets. */
class ReferenceDataTest {
    private val engine = VietnameseCalendarEngineImpl()

    private fun readResource(name: String): String =
        javaClass.classLoader.getResourceAsStream(name)!!.bufferedReader().use { it.readText() }

    /** Minimal parser for the flat "cases" objects used in the reference JSON files. */
    private fun cases(json: String): List<Map<String, String>> {
        val body = json.substringAfter("\"cases\"", "").substringAfter("[", "").substringBeforeLast("]")
        val objects = Regex("\\{[^{}]*\\}").findAll(body)
        return objects.map { m ->
            Regex("\"(\\w+)\"\\s*:\\s*(?:\"([^\"]*)\"|(\\d+))").findAll(m.value).associate {
                it.groupValues[1] to (it.groupValues[2].ifEmpty { it.groupValues[3] })
            }
        }.toList()
    }

    @Test
    fun lunarNewYearReference1900to2050() {
        val files = listOf(
            "lunar-reference-1900-1950.json",
            "lunar-reference-1951-2000.json",
            "lunar-reference-2001-2050.json",
        )
        var checked = 0
        for (file in files) {
            for (case in cases(readResource(file))) {
                val year = case.getValue("lunarYear").toInt()
                val expected = LocalDate.parse(case.getValue("date"))
                assertEquals("Tết $year ($file)", SolarDateResult.Success(expected), engine.lunarToSolar(LunarDate(1, 1, year, false)))
                val lunar = engine.solarToLunar(expected)
                assertEquals("Tết $year reverse ($file)", LunarDate(1, 1, year, false, lunar.monthLength), lunar)
                checked++
            }
        }
        assertTrue("Expected at least 70 reference cases, got $checked", checked >= 70)
    }

    @Test
    fun reference2051to2100IsReportedHonestly() {
        // This dataset is intentionally empty until an independent source is collected.
        assertEquals(0, cases(readResource("lunar-reference-2051-2100.json")).size)
    }

    @Test
    fun leapMonthReferenceCases() {
        val all = cases(readResource("leap-month-cases.json"))
        assertTrue(all.size >= 19)
        for (case in all) {
            val year = case.getValue("year").toInt()
            val month = case.getValue("month").toInt()
            val start = LocalDate.parse(case.getValue("start"))
            val end = LocalDate.parse(case.getValue("end"))
            val info = engine.getLunarMonthInfo(year, month, true)
            assertTrue("Leap month $month/$year must exist", info != null)
            assertEquals("Leap start $month/$year", start, info!!.startDate)
            assertEquals("Leap end $month/$year", end, info.endDate)
            val lunar = engine.solarToLunar(start)
            assertEquals(LunarDate(1, month, year, true, info.length), lunar)
            assertEquals(LunarDate(15, month, year, true, info.length), engine.solarToLunar(start.plusDays(14)))
        }
    }

    @Test
    fun nonLeapYearHasNoLeapMonth() {
        assertTrue(engine.getLunarMonthInfo(2024, 4, true) == null)
        assertTrue(engine.lunarToSolar(LunarDate(1, 4, 2024, true)) is SolarDateResult.InvalidDate)
        assertTrue(engine.lunarToSolar(LunarDate(1, 3, 2023, true)) is SolarDateResult.InvalidDate)
    }

    @Test
    fun solarTermReference2024() {
        val all = cases(readResource("solar-term-cases.json"))
        assertEquals(24, all.size)
        for (case in all) {
            val date = LocalDate.parse(case.getValue("date"))
            val term = engine.getSolarTerms(date)
            assertTrue("Expected term ${case["name"]} on $date", term != null)
            assertEquals(case.getValue("name"), term!!.name)
        }
        assertEquals(24, engine.getSolarTermsInYear(2024).size)
        assertEquals(24, engine.getSolarTermsInYear(2025).size)
    }

    @Test
    fun vietnamTimeZoneDifferences() {
        for (case in cases(readResource("vietnam-timezone-cases.json"))) {
            val year = case.getValue("lunarYear").toInt()
            val expected = LocalDate.parse(case.getValue("date"))
            assertEquals("Tết $year", SolarDateResult.Success(expected), engine.lunarToSolar(LunarDate(1, 1, year, false)))
            val lunar = engine.solarToLunar(expected)
            assertEquals(1, lunar.day)
            assertEquals(1, lunar.month)
            assertEquals(year, lunar.year)
        }
    }
}
