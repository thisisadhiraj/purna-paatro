package com.purnapatro.app.data.sait

import com.purnapatro.app.domain.panchanga.BsDate
import com.purnapatro.app.domain.panchanga.ChoghadiyaQuality
import com.purnapatro.app.domain.panchanga.PanchangaDetails
import com.purnapatro.app.domain.panchanga.PanchangaEngine

enum class SaitCategory(val labelNp: String, val labelEn: String) {
    ALL("सबै", "All"),
    BIBAHA("विवाह", "Bibaha"),
    BRATABANDHA("व्रतबन्ध", "Bratabandha"),
    PASNI("पास्नी", "Pasni"),
    GRIHA_PRAVESH("गृह प्रवेश", "Griha Pravesh"),
    RUDRI("रुद्री", "Rudri"),
    GARBHADHAN("गर्भाधान", "Garbhadhan"),
    SHOP_OFFICE("पसल / अफिस", "Shop / Office Opening"),
    OTHER("अन्य साइत", "Other Saits");

    val pillTitle: String get() = "$labelNp ($labelEn)"
}

data class SaitEntry(
    val id: String,
    val category: SaitCategory,
    val subTitleNp: String,
    val bs: BsDate,
    val bsFormatted: String,
    val adFormatted: String,
    val weekdayNp: String,
    val tithiFullNp: String,
    val nakshatraNp: String,
    val favorableLagnaNp: String,
    val muhuratWindow: String
)

object SaitRepository {
    private val BIBAHA_NAK = setOf(3, 4, 9, 11, 12, 14, 16, 18, 20, 25, 26)
    private val BRATA_NAK = setOf(0, 3, 4, 6, 7, 12, 13, 14, 21, 22, 23, 26)
    private val PASNI_NAK = setOf(0, 3, 4, 6, 7, 11, 12, 13, 14, 16, 21, 22, 23, 25, 26)
    private val GRIHA_NAK = setOf(3, 4, 11, 13, 20, 22, 25, 26)
    private val SHOP_NAK = setOf(0, 3, 7, 12, 13, 14, 16, 26)
    private val GARBHADHAN_NAK = setOf(3, 4, 11, 12, 14, 16, 20, 21, 22, 23, 25, 26)

    private val RIKTA_OR_AMAVASYA = setOf(3, 8, 13, 18, 23, 28, 29)
    private val SHUBHA_TITHI = setOf(1, 2, 4, 6, 9, 10, 11, 12, 16, 17, 19, 21, 24, 25, 26)

    fun getUpcomingSaits(startBs: BsDate, horizonDays: Int = 240): List<SaitEntry> {
        val startJd = PanchangaEngine.bsToJd(startBs)
        val entries = mutableListOf<SaitEntry>()
        val counts = HashMap<SaitCategory, Int>()

        for (d in 0 until horizonDays) {
            val bs = PanchangaEngine.jdToBs(startJd + d)
            val p = PanchangaEngine.getPanchangaForBs(bs)
            for (item in evaluateDay(p)) {
                val c = counts[item.category] ?: 0
                if (c < 18) {
                    entries.add(item)
                    counts[item.category] = c + 1
                }
            }
        }
        return entries
    }

    private fun evaluateDay(p: PanchangaDetails): List<SaitEntry> {
        val list = mutableListOf<SaitEntry>()
        val t = p.tithiIndex
        val n = p.nakshatraIndex
        val w = p.weekdayIndex
        val m = p.bs.month

        val bsFmt = "${PanchangaEngine.toDevanagari(p.bs.year)} ${PanchangaEngine.BS_MONTHS_NP[m - 1]} ${PanchangaEngine.toDevanagari(p.bs.day)}"
        val adFmt = "${PanchangaEngine.AD_MONTHS_SHORT[p.ad.month - 1]} ${p.ad.day}, ${p.ad.year}"
        val tithiFull = "${p.pakshaNp} ${p.tithiNp}"

        fun pickGoodWindow(preferNight: Boolean): Pair<String, String> {
            val slots = if (preferNight) p.nightChoghadiya else p.dayChoghadiya
            val good = slots.firstOrNull { it.quality == ChoghadiyaQuality.GOOD } ?: slots[1]
            val midMin = (good.startMinutes + good.endMinutes) / 2
            val lagnaIdx = PanchangaEngine.getLagnaIndex(
                p.jd + (midMin - PanchangaEngine.NST_OFFSET_HOURS * 60.0) / 1440.0
            )
            return "${good.startTime} – ${good.endTime}" to PanchangaEngine.RASHI_NAMES_NP[lagnaIdx]
        }

        if (m in listOf(1, 2, 3, 8, 10, 11) && n in BIBAHA_NAK && t in SHUBHA_TITHI && w != 2 && w != 6) {
            val (window, lagna) = pickGoodWindow(false)
            list.add(
                SaitEntry("bibaha-${p.jd}", SaitCategory.BIBAHA, "शुभ विवाह लग्न मुहूर्त",
                    p.bs, bsFmt, adFmt, p.weekdayNp, tithiFull, p.nakshatraNp, lagna, window)
            )
        }

        if (m in listOf(10, 11, 12, 1, 2, 3) && n in BRATA_NAK && t < 15 && t in SHUBHA_TITHI && w in listOf(1, 3, 4, 5)) {
            val mid = p.sunriseMinutes + 135
            val lagna = PanchangaEngine.RASHI_NAMES_NP[
                PanchangaEngine.getLagnaIndex(p.jd + (mid - PanchangaEngine.NST_OFFSET_HOURS * 60.0) / 1440.0)
            ]
            val window = "${PanchangaEngine.formatMinutesToTime(p.sunriseMinutes + 90)} – ${PanchangaEngine.formatMinutesToTime(p.sunriseMinutes + 185)}"
            list.add(
                SaitEntry("brata-${p.jd}", SaitCategory.BRATABANDHA, "उपनयन / व्रतबन्ध साइत",
                    p.bs, bsFmt, adFmt, p.weekdayNp, tithiFull, p.nakshatraNp, lagna, window)
            )
        }

        if (n in PASNI_NAK && t !in RIKTA_OR_AMAVASYA && w in listOf(1, 3, 4, 5)) {
            val (window, lagna) = pickGoodWindow(false)
            list.add(
                SaitEntry("pasni-${p.jd}", SaitCategory.PASNI, "अन्नप्राशन (पास्नी) शुभ साइत",
                    p.bs, bsFmt, adFmt, p.weekdayNp, tithiFull, p.nakshatraNp, lagna, window)
            )
        }

        if (n in GRIHA_NAK && t in SHUBHA_TITHI && w != 0 && w != 2) {
            val mid = p.sunriseMinutes + 110
            val lagna = PanchangaEngine.RASHI_NAMES_NP[
                PanchangaEngine.getLagnaIndex(p.jd + (mid - PanchangaEngine.NST_OFFSET_HOURS * 60.0) / 1440.0)
            ]
            val window = "${PanchangaEngine.formatMinutesToTime(p.sunriseMinutes + 65)} – ${PanchangaEngine.formatMinutesToTime(p.sunriseMinutes + 165)}"
            list.add(
                SaitEntry("griha-${p.jd}", SaitCategory.GRIHA_PRAVESH, "नवगृह प्रवेश / वास्तु पूजा",
                    p.bs, bsFmt, adFmt, p.weekdayNp, tithiFull, p.nakshatraNp, lagna, window)
            )
        }

        if ((w == 1 || t in listOf(10, 12, 25, 27, 28)) && t != 29) {
            val (_, lagna) = pickGoodWindow(false)
            val window = "${PanchangaEngine.formatMinutesToTime(p.sunriseMinutes + 45)} – ${PanchangaEngine.formatMinutesToTime(p.sunriseMinutes + 165)}"
            list.add(
                SaitEntry("rudri-${p.jd}", SaitCategory.RUDRI, "रुद्राभिषेक / शिववास योग",
                    p.bs, bsFmt, adFmt, p.weekdayNp, tithiFull, p.nakshatraNp, lagna, window)
            )
        }

        if (n in GARBHADHAN_NAK && t in SHUBHA_TITHI && w in listOf(1, 3, 4, 5)) {
            val (window, lagna) = pickGoodWindow(true)
            list.add(
                SaitEntry("garbha-${p.jd}", SaitCategory.GARBHADHAN, "रात्रि शुभ संस्कार साइत",
                    p.bs, bsFmt, adFmt, p.weekdayNp, tithiFull, p.nakshatraNp, lagna, window)
            )
        }

        if (n in SHOP_NAK && t !in RIKTA_OR_AMAVASYA && w in listOf(1, 3, 4, 5)) {
            val (window, lagna) = pickGoodWindow(false)
            list.add(
                SaitEntry("shop-${p.jd}", SaitCategory.SHOP_OFFICE, "व्यापार / कार्यालय शुभारम्भ",
                    p.bs, bsFmt, adFmt, p.weekdayNp, tithiFull, p.nakshatraNp, lagna, window)
            )
        }

        if (n in listOf(7, 0, 3, 12, 21, 26) && t !in RIKTA_OR_AMAVASYA && w != 2) {
            val (window, lagna) = pickGoodWindow(false)
            val label = when (n) {
                7 -> "पुष्य नक्षत्र • सवारी / स्वर्ण खरिद"
                0, 21 -> "नामकरण / विद्यारम्भ साइत"
                else -> "शुभ यात्रा / भूमि पूजन"
            }
            list.add(
                SaitEntry("other-${p.jd}", SaitCategory.OTHER, label,
                    p.bs, bsFmt, adFmt, p.weekdayNp, tithiFull, p.nakshatraNp, lagna, window)
            )
        }

        return list
    }
}
