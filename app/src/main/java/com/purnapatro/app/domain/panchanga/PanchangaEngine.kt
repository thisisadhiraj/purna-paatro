package com.purnapatro.app.domain.panchanga

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.*

data class BsDate(val year: Int, val month: Int, val day: Int)
data class AdDate(val year: Int, val month: Int, val day: Int)

enum class ChoghadiyaQuality { GOOD, NEUTRAL, BAD }

data class ChoghadiyaSlot(
    val nameNp: String,
    val nameEn: String,
    val quality: ChoghadiyaQuality,
    val qualityLabelNp: String,
    val startTime: String,
    val endTime: String,
    val startMinutes: Int,
    val endMinutes: Int,
    val isCurrent: Boolean
)

data class DurationBreakdown(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Int,
    val isFuture: Boolean
)

data class PanchangaDetails(
    val bs: BsDate,
    val ad: AdDate,
    val jd: Double,
    val weekdayIndex: Int,
    val weekdayNp: String,
    val weekdayEn: String,
    val nepalSambat: Int,
    val pakshaNp: String,
    val pakshaEn: String,
    val tithiIndex: Int,
    val tithiNp: String,
    val tithiEn: String,
    val tithiGhadiPala: String,
    val tithiEndTime: String,
    val isMajorParva: Boolean,
    val parvaLabelNp: String?,
    val nakshatraIndex: Int,
    val nakshatraNp: String,
    val nakshatraEn: String,
    val nakshatraGhadiPala: String,
    val nakshatraEndTime: String,
    val yogaNp: String,
    val yogaGhadiPala: String,
    val yogaEndTime: String,
    val karana1Np: String,
    val karana1GhadiPala: String,
    val karana1EndTime: String,
    val karana2Np: String,
    val karana2GhadiPala: String,
    val karana2EndTime: String,
    val anandadiYogaNp: String,
    val chandraRashiNp: String,
    val chandraRashiEn: String,
    val chandraRashiDetailNp: String,
    val suryaRashiNp: String,
    val lagnaNp: String,
    val lagnaEn: String,
    val sunrise: String,
    val sunset: String,
    val sunriseMinutes: Int,
    val sunsetMinutes: Int,
    val dinamaanNp: String,
    val rahuKaal: String,
    val bhadraDetailNp: String,
    val vratParvaSummaryNp: String,
    val dayChoghadiya: List<ChoghadiyaSlot>,
    val nightChoghadiya: List<ChoghadiyaSlot>,
    val currentChoghadiya: ChoghadiyaSlot?
)

/**
 * Self-contained Surya Siddhanta / Astronomical Panchanga & Bikram Sambat Engine.
 * Calibrated so Nov 29, 2026 AD = Mangsir 13, 2083 BS and covers BS 2000-3000 offline.
 */
object PanchangaEngine {
    const val KATHMANDU_LAT = 27.7172
    const val KATHMANDU_LON = 85.3240
    const val NST_OFFSET_HOURS = 5.75
    const val BS_MIN_YEAR = 2000
    const val BS_MAX_YEAR = 3000

    val BS_MONTHS_NP = listOf(
        "वैशाख", "जेठ", "असार", "साउन", "भदौ", "असोज",
        "कात्तिक", "मंसिर", "पुस", "माघ", "फागुन", "चैत"
    )

    val BS_MONTHS_EN = listOf(
        "Baishakh", "Jestha", "Ashadh", "Shrawan", "Bhadra", "Ashwin",
        "Kartik", "Mangsir", "Poush", "Magh", "Falgun", "Chaitra"
    )

    val AD_MONTHS_SHORT = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    val WEEKDAYS_NP_SHORT = listOf("आइत", "सोम", "मंगल", "बुध", "बिही", "शुक्र", "शनि")
    val WEEKDAYS_NP_FULL = listOf(
        "आइतबार", "सोमबार", "मंगलबार", "बुधबार", "बिहीबार", "शुक्रबार", "शनिबार"
    )
    val WEEKDAYS_EN_FULL = listOf(
        "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    )

    val TITHI_NAMES_NP = listOf(
        "प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पञ्चमी",
        "षष्ठी", "सप्तमी", "अष्टमी", "नवमी", "दशमी",
        "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी", "पूर्णिमा",
        "प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पञ्चमी",
        "षष्ठी", "सप्तमी", "अष्टमी", "नवमी", "दशमी",
        "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी", "औंसी"
    )

    val TITHI_NAMES_EN = listOf(
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
        "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
        "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Purnima",
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
        "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
        "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Aunsi"
    )

    val NAKSHATRA_NAMES_NP = listOf(
        "अश्विनी", "भरणी", "कृत्तिका", "रोहिणी", "मृगशिरा", "आर्द्रा",
        "पुनर्वसु", "पुष्य", "अश्लेषा", "मघा", "पूर्व फाल्गुनी", "उत्तर फाल्गुनी",
        "हस्त", "चित्रा", "स्वाती", "विशाखा", "अनुराधा", "ज्येष्ठा",
        "मूल", "पूर्वाषाढा", "उत्तराषाढा", "श्रवण", "धनिष्ठा", "शतभिषा",
        "पूर्व भाद्रपद", "उत्तर भाद्रपद", "रेवती"
    )

    val NAKSHATRA_NAMES_EN = listOf(
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra",
        "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni",
        "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha",
        "Moola", "Purva Ashadha", "Uttara Ashadha", "Shravana", "Dhanistha", "Shatabhisha",
        "Purva Bhadrapada", "Uttara Bhadrapada", "Revati"
    )

    val YOGA_NAMES_NP = listOf(
        "विष्कम्भ", "प्रीति", "आयुष्मान्", "सौभाग्य", "शोभन", "अतिगण्ड",
        "सुकर्मा", "धृति", "शूल", "गण्ड", "वृद्धि", "ध्रुव",
        "व्याघात", "हर्षण", "वज्र", "सिद्धि", "व्यतिपात", "वरीयान्",
        "परिघ", "शिव", "सिद्ध", "साध्य", "शुभ", "शुक्ल",
        "ब्रह्म", "ऐन्द्र", "वैधृति"
    )

    val KARANA_NAMES_NP = listOf(
        "बव", "बालव", "कौलव", "तैतिल", "गर", "वणिज", "विष्टि (भद्रा)",
        "शकुनि", "चतुष्पद", "नाग", "किंस्तुघ्न"
    )

    val ANANDADI_YOGAS_NP = listOf(
        "आनन्द", "कालदण्ड", "धूम्र", "धाता", "सौम्य", "ध्वाङ्क्ष", "ध्वज",
        "श्रीवत्स", "वज्र", "मुद्गर", "छत्र", "मित्र", "मानस", "पद्म",
        "लुम्बक", "उत्पात", "मृत्यु", "काण", "सिद्धि", "शुभ", "अमृत",
        "मुसल", "गद", "मातङ्ग", "राक्षस", "चर", "स्थिर", "वर्धमान"
    )

    val RASHI_NAMES_NP = listOf(
        "मेष", "वृषभ", "मिथुन", "कर्कट", "सिंह", "कन्या",
        "तुला", "वृश्चिक", "धनु", "मकर", "कुम्भ", "मीन"
    )

    val RASHI_NAMES_EN = listOf(
        "Mesha", "Vrishabha", "Mithuna", "Karkata", "Simha", "Kanya",
        "Tula", "Vrischika", "Dhanu", "Makara", "Kumbha", "Meena"
    )

    private val DEVANAGARI_DIGITS = charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')
    private val RAHU_KAAL_OCTANT = intArrayOf(7, 1, 6, 4, 5, 3, 2)
    private val ANANDADI_SUN_OFFSETS = intArrayOf(0, 7, 14, 21, 2, 9, 16)

    private const val OFFICIAL_TABLE_START_YEAR = 2000
    private const val OFFICIAL_TABLE_END_YEAR = 2090

    // Verified official Nepal Panchanga Nirnayak Samiti month lengths for BS 2000–2090 (AD 1943–2034).
    // Each digit represents (days - 29): '0'=29, '1'=30, '2'=31, '3'=32.
    // Anchor: 1 Baishakh 2000 BS = April 14, 1943 AD => 2050-04-20 BS = Aug 4, 1993 AD, 2083-08-13 BS = Nov 29, 2026 AD.
    private val OFFICIAL_BS_MONTHS_PACKED = listOf(
        "132321110102", // 2000
        "223222101011", // 2001
        "223321101011", // 2002
        "232321110012", // 2003
        "132321110102", // 2004
        "223222101011", // 2005
        "223321101011", // 2006
        "232321110012", // 2007
        "222322011002", // 2008
        "223222101011", // 2009
        "223321101011", // 2010
        "232321110012", // 2011
        "222322011011", // 2012
        "223222101011", // 2013
        "223321101011", // 2014
        "232321110012", // 2015
        "222322011011", // 2016
        "223222101011", // 2017
        "232321101011", // 2018
        "232321110102", // 2019
        "222322101011", // 2020
        "223222101011", // 2021
        "232321110011", // 2022
        "232321110102", // 2023
        "222322101011", // 2024
        "223222101011", // 2025
        "232321110012", // 2026
        "132321110102", // 2027
        "223222101011", // 2028
        "223231101011", // 2029
        "232321110012", // 2030
        "132321110102", // 2031
        "223222101011", // 2032
        "223321101011", // 2033
        "232321110012", // 2034
        "132322011002", // 2035
        "223222101011", // 2036
        "223321101011", // 2037
        "232321110012", // 2038
        "222322011011", // 2039
        "223222101011", // 2040
        "223321101011", // 2041
        "232321110012", // 2042
        "222322011011", // 2043
        "223222101011", // 2044
        "232321101011", // 2045
        "232321110012", // 2046
        "222322101011", // 2047
        "223222101011", // 2048
        "232321110011", // 2049
        "232321110102", // 2050
        "222322101011", // 2051
        "223222101011", // 2052
        "232321110011", // 2053
        "232321110102", // 2054
        "223222101011", // 2055
        "223231101011", // 2056
        "232321110012", // 2057
        "132321110102", // 2058
        "223222101011", // 2059
        "223321101011", // 2060
        "232321110012", // 2061
        "132322010102", // 2062
        "223222101011", // 2063
        "223321101011", // 2064
        "232321110012", // 2065
        "222322011002", // 2066
        "223222101011", // 2067
        "223321101011", // 2068
        "232321110012", // 2069
        "222322011011", // 2070
        "223222101011", // 2071
        "232321101011", // 2072
        "232321110012", // 2073
        "222322101011", // 2074
        "223222101011", // 2075
        "232321110011", // 2076
        "232321110102", // 2077
        "222322101011", // 2078
        "223222101011", // 2079
        "232321110011", // 2080
        "232321110102", // 2081
        "223222101011", // 2082
        "223222101011", // 2083
        "223221110111", // 2084
        "232312110111", // 2085
        "132321110111", // 2086
        "223222110111", // 2087
        "123312110111", // 2088
        "132321110111", // 2089
        "132321110111"  // 2090
    )

    private data class BsYearMeta(
        val year: Int,
        val startJd: Double,
        val monthDays: IntArray,
        val totalDays: Int
    )

    private val bsYearCache = HashMap<Int, BsYearMeta>()

    fun toDevanagari(value: Any): String {
        val str = value.toString()
        val sb = StringBuilder(str.length)
        for (c in str) {
            if (c in '0'..'9') sb.append(DEVANAGARI_DIGITS[c - '0']) else sb.append(c)
        }
        return sb.toString()
    }

    fun normDeg(deg: Double): Double {
        val r = deg % 360.0
        return if (r < 0.0) r + 360.0 else r
    }

    private fun degToRad(deg: Double): Double = deg * PI / 180.0
    private fun radToDeg(rad: Double): Double = rad * 180.0 / PI

    fun adToJd(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    fun jdToAd(jd: Double): AdDate {
        val z = floor(jd + 0.5)
        val f = jd + 0.5 - z
        var a = z
        if (z >= 2299161.0) {
            val alpha = floor((z - 1867216.25) / 36524.25)
            a = z + 1.0 + alpha - floor(alpha / 4.0)
        }
        val b = a + 1524.0
        val c = floor((b - 122.1) / 365.25)
        val d = floor(365.25 * c)
        val e = floor((b - d) / 30.6001)
        val day = floor(b - d - floor(30.6001 * e) + f).toInt()
        val month = (if (e < 14.0) e - 1.0 else e - 13.0).toInt()
        val year = (if (month > 2) c - 4716.0 else c - 4715.0).toInt()
        return AdDate(year, month, day)
    }

    fun weekdayFromJd(jd: Double): Int {
        val w = (floor(jd + 1.5).toInt()) % 7
        return if (w < 0) w + 7 else w
    }

    fun getAyanamsa(jd: Double): Double {
        val yearsSince2000 = (jd - 2451545.0) / 365.25
        return 23.853056 + (50.290966 / 3600.0) * yearsSince2000
    }

    fun getSolarLongitudeTropical(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val l0 = normDeg(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
        val m = normDeg(357.52911 + 35999.05029 * t - 0.0001537 * t * t)
        val mRad = degToRad(m)
        val c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * sin(mRad) +
                (0.019993 - 0.000101 * t) * sin(2.0 * mRad) +
                0.000289 * sin(3.0 * mRad)
        val omega = degToRad(125.04 - 1934.136 * t)
        return normDeg(l0 + c - 0.00569 - 0.00478 * sin(omega))
    }

    fun getSolarLongitudeSidereal(jd: Double): Double =
        normDeg(getSolarLongitudeTropical(jd) - getAyanamsa(jd))

    fun getLunarLongitudeTropical(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val lp = normDeg(218.3164477 + 481267.88123421 * t - 0.0015786 * t * t + t * t * t / 538841.0)
        val d = normDeg(297.8501921 + 445267.1114034 * t - 0.0018819 * t * t)
        val m = normDeg(357.5291092 + 35999.0502909 * t - 0.0001536 * t * t)
        val mp = normDeg(134.9633964 + 477198.8675055 * t + 0.0087414 * t * t)
        val f = normDeg(93.272095 + 483202.0175233 * t - 0.0036539 * t * t)

        val dR = degToRad(d)
        val mR = degToRad(m)
        val mpR = degToRad(mp)
        val fR = degToRad(f)

        var sigmaL =
            6.288774 * sin(mpR) +
            1.274027 * sin(2 * dR - mpR) +
            0.658314 * sin(2 * dR) +
            0.213618 * sin(2 * mpR) -
            0.185116 * sin(mR) -
            0.114332 * sin(2 * fR) +
            0.058793 * sin(2 * dR - 2 * mpR) +
            0.057066 * sin(2 * dR - mR - mpR) +
            0.053322 * sin(2 * dR + mpR) +
            0.045758 * sin(2 * dR - mR) -
            0.040923 * sin(mR - mpR) -
            0.034720 * sin(dR) -
            0.030383 * sin(mR + mpR) +
            0.015327 * sin(2 * dR - 2 * fR) -
            0.012528 * sin(mpR + 2 * fR) +
            0.010980 * sin(mpR - 2 * fR) +
            0.010675 * sin(4 * dR - mpR) +
            0.010034 * sin(3 * mpR) +
            0.008548 * sin(4 * dR - 2 * mpR) -
            0.007888 * sin(2 * dR + mR - mpR)

        val omega = degToRad(125.04452 - 1934.136261 * t)
        sigmaL -= 0.00478 * sin(omega)

        return normDeg(lp + sigmaL)
    }

    fun getLunarLongitudeSidereal(jd: Double): Double =
        normDeg(getLunarLongitudeTropical(jd) - getAyanamsa(jd))

    private fun signedAngleDiff(a: Double, b: Double): Double {
        var d = (a - b) % 360.0
        if (d > 180.0) d -= 360.0
        if (d < -180.0) d += 360.0
        return d
    }

    private fun findSankrantiJd(targetDeg: Double, approxJd: Double): Double {
        var jd = approxJd
        for (i in 0 until 8) {
            val lon = getSolarLongitudeSidereal(jd)
            val diff = signedAngleDiff(targetDeg, lon)
            if (abs(diff) < 1e-6) break
            jd += diff / 0.985647
        }
        return jd
    }

    private fun sankrantiToCivilJd(sankrantiJd: Double): Double =
        floor(sankrantiJd + NST_OFFSET_HOURS / 24.0 + 0.5) - 0.5

    private fun initOfficialAnchorYears() {
        if (bsYearCache.containsKey(OFFICIAL_TABLE_START_YEAR)) return
        var cursor = adToJd(1943, 4, 14)
        for (i in OFFICIAL_BS_MONTHS_PACKED.indices) {
            val year = OFFICIAL_TABLE_START_YEAR + i
            val packed = OFFICIAL_BS_MONTHS_PACKED[i]
            val md = IntArray(12) { m -> 29 + (packed[m] - '0') }
            val tot = md.sum()
            bsYearCache[year] = BsYearMeta(year, cursor, md, tot)
            cursor += tot
        }
    }

    private fun computeAstronomicalYear(bsYear: Int): BsYearMeta {
        val adStartYear = bsYear - 57
        val approxMeshaJd = adToJd(adStartYear, 4, 14)
        val sankrantiJds = DoubleArray(13)
        for (m in 0..12) {
            val targetDeg = ((m * 30) % 360).toDouble()
            val approxJd = approxMeshaJd + m * 30.436875
            sankrantiJds[m] = sankrantiToCivilJd(findSankrantiJd(targetDeg, approxJd))
        }
        val monthDays = IntArray(12)
        var totalDays = 0
        for (m in 0 until 12) {
            val len = (sankrantiJds[m + 1] - sankrantiJds[m]).roundToInt()
            monthDays[m] = len
            totalDays += len
        }
        return BsYearMeta(bsYear, sankrantiJds[0], monthDays, totalDays)
    }

    private fun getBsYearMeta(bsYear: Int): BsYearMeta {
        initOfficialAnchorYears()
        bsYearCache[bsYear]?.let { return it }

        if (bsYear < OFFICIAL_TABLE_START_YEAR) {
            for (y in (OFFICIAL_TABLE_START_YEAR - 1) downTo bsYear) {
                if (!bsYearCache.containsKey(y)) {
                    val nextMeta = bsYearCache.getValue(y + 1)
                    val raw = computeAstronomicalYear(y)
                    val desiredTotal = (nextMeta.startJd - raw.startJd).roundToInt()
                    val md = raw.monthDays.copyOf()
                    val diff = desiredTotal - raw.totalDays
                    if (diff != 0) md[11] = (md[11] + diff).coerceIn(29, 31)
                    val tot = md.sum()
                    bsYearCache[y] = BsYearMeta(y, nextMeta.startJd - tot, md, tot)
                }
            }
            return bsYearCache.getValue(bsYear)
        }

        for (y in (OFFICIAL_TABLE_END_YEAR + 1)..bsYear) {
            if (!bsYearCache.containsKey(y)) {
                val prevMeta = bsYearCache.getValue(y - 1)
                val startJd = prevMeta.startJd + prevMeta.totalDays
                val raw = computeAstronomicalYear(y)
                val nextRaw = computeAstronomicalYear(y + 1)
                val desiredTotal = (nextRaw.startJd - startJd).roundToInt()
                val md = raw.monthDays.copyOf()
                val diff = desiredTotal - raw.totalDays
                if (diff != 0) md[11] = (md[11] + diff).coerceIn(29, 31)
                val tot = md.sum()
                bsYearCache[y] = BsYearMeta(y, startJd, md, tot)
            }
        }
        return bsYearCache.getValue(bsYear)
    }

    fun getBsMonthDays(bsYear: Int, bsMonth: Int): Int =
        getBsYearMeta(bsYear).monthDays[bsMonth - 1]

    fun bsToJd(bs: BsDate): Double {
        val meta = getBsYearMeta(bs.year)
        var offset = 0
        for (m in 1 until bs.month) offset += meta.monthDays[m - 1]
        return meta.startJd + offset + (bs.day - 1)
    }

    fun bsToAd(bs: BsDate): AdDate = jdToAd(bsToJd(bs))

    fun jdToBs(jd: Double): BsDate {
        val approxAd = jdToAd(jd)
        var bsYear = approxAd.year + 57
        while (jd < getBsYearMeta(bsYear).startJd) bsYear -= 1
        while (jd >= getBsYearMeta(bsYear + 1).startJd) bsYear += 1

        val meta = getBsYearMeta(bsYear)
        var remaining = (jd - meta.startJd).roundToInt()
        var month = 1
        for (m in 0 until 12) {
            if (remaining < meta.monthDays[m]) {
                month = m + 1
                break
            }
            remaining -= meta.monthDays[m]
        }
        return BsDate(bsYear, month, remaining + 1)
    }

    fun adToBs(ad: AdDate): BsDate = jdToBs(adToJd(ad.year, ad.month, ad.day))

    fun getTodayAd(): AdDate {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kathmandu"))
        return AdDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun getTodayBs(): BsDate = adToBs(getTodayAd())

    fun getCurrentNstMinutes(): Int {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kathmandu"))
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun getSunriseSunsetMinutes(
        jd0Utc: Double,
        lat: Double = KATHMANDU_LAT,
        lon: Double = KATHMANDU_LON,
        tzHours: Double = NST_OFFSET_HOURS
    ): Pair<Int, Int> {
        val jdNoon = jd0Utc + 0.26
        val t = (jdNoon - 2451545.0) / 36525.0
        val m = normDeg(357.52911 + 35999.05029 * t)
        val l0 = normDeg(280.46646 + 36000.76983 * t)
        val e = 0.016708634 - 0.000042037 * t
        val obliq = 23.439291 - 0.0130042 * t

        val sunLong = getSolarLongitudeTropical(jdNoon)
        val decl = asin(sin(degToRad(obliq)) * sin(degToRad(sunLong)))

        val y = tan(degToRad(obliq) / 2.0).pow(2.0)
        val l0R = degToRad(l0)
        val mR = degToRad(m)
        val eotRad = y * sin(2 * l0R) -
                2 * e * sin(mR) +
                4 * e * y * sin(mR) * cos(2 * l0R) -
                0.5 * y * y * sin(4 * l0R) -
                1.25 * e * e * sin(2 * mR)
        val eotMin = 4.0 * radToDeg(eotRad)

        val latR = degToRad(lat)
        val zenithR = degToRad(90.833)
        val cosHa = (cos(zenithR) / (cos(latR) * cos(decl)) - tan(latR) * tan(decl)).coerceIn(-1.0, 1.0)
        val haDeg = radToDeg(acos(cosHa))

        val solarNoonMin = 720.0 - 4.0 * lon - eotMin + tzHours * 60.0
        val sunriseMin = (solarNoonMin - 4.0 * haDeg).roundToInt()
        val sunsetMin = (solarNoonMin + 4.0 * haDeg).roundToInt()
        return sunriseMin to sunsetMin
    }

    fun formatMinutesToTime(totalMin: Int): String {
        var m = totalMin % 1440
        if (m < 0) m += 1440
        val hh = m / 60
        val mm = m % 60
        val period = if (hh >= 12) "PM" else "AM"
        val h12 = if (hh % 12 == 0) 12 else hh % 12
        return String.format("%02d:%02d %s", h12, mm, period)
    }

    fun formatMinutesToGhadiPala(minutes: Int): String {
        val safeMin = max(0, minutes)
        val totalPalas = (safeMin * 2.5).roundToInt()
        val ghadi = totalPalas / 60
        val pala = totalPalas % 60
        return "${toDevanagari(String.format("%02d", ghadi))} घडी ${toDevanagari(String.format("%02d", pala))} पला"
    }

    fun getLagnaDeg(jd: Double, lat: Double = KATHMANDU_LAT, lon: Double = KATHMANDU_LON): Double {
        val t = (jd - 2451545.0) / 36525.0
        val gmst = normDeg(
            280.46061837 + 360.98564736629 * (jd - 2451545.0) + 0.000387933 * t * t
        )
        val lst = normDeg(gmst + lon)
        val lstR = degToRad(lst)
        val epsR = degToRad(23.439291 - 0.0130042 * t)
        val latR = degToRad(lat)

        val y = cos(lstR)
        val x = -(sin(lstR) * cos(epsR) + tan(latR) * sin(epsR))
        val tropAsc = normDeg(radToDeg(atan2(y, x)))
        return normDeg(tropAsc - getAyanamsa(jd))
    }

    fun getLagnaIndex(jd: Double, lat: Double = KATHMANDU_LAT, lon: Double = KATHMANDU_LON): Int =
        (floor(getLagnaDeg(jd, lat, lon) / 30.0).toInt()) % 12

    private data class CrossingInfo(
        val endTime: String,
        val ghadiPala: String,
        val crossingJd: Double
    )

    private fun findCrossingDetails(
        startJd: Double,
        targetDeg: Double,
        angleFn: (Double) -> Double,
        referenceDayJd0Utc: Double,
        sunriseMin: Int
    ): CrossingInfo {
        var lo = startJd
        var hi = startJd + 1.45
        val v0 = angleFn(lo)
        val needed = normDeg(targetDeg - v0)
        var prev = lo
        var found = false

        for (step in 1..24) {
            val cur = startJd + step * (1.5 / 24.0)
            if (normDeg(angleFn(cur) - v0) >= needed) {
                lo = prev
                hi = cur
                found = true
                break
            }
            prev = cur
        }
        if (!found) hi = startJd + 1.25

        for (i in 0 until 16) {
            val mid = (lo + hi) / 2.0
            if (normDeg(angleFn(mid) - v0) >= needed) hi = mid else lo = mid
        }

        val exactJd = (lo + hi) / 2.0
        val nstJd = exactJd + NST_OFFSET_HOURS / 24.0
        val minsFromMidnight = ((nstJd - referenceDayJd0Utc) * 24.0 * 60.0).roundToInt()
        val minsFromSunrise = max(1, minsFromMidnight - sunriseMin)
        val suffix = if (minsFromMidnight >= 1440) " (+१ दिन)" else ""
        return CrossingInfo(
            endTime = formatMinutesToTime(minsFromMidnight) + suffix,
            ghadiPala = formatMinutesToGhadiPala(minsFromSunrise),
            crossingJd = exactJd
        )
    }

    private fun karanaIndexFromHalfTithi(halfTithi: Int): Int {
        val h = ((halfTithi % 60) + 60) % 60
        return when {
            h == 0 -> 10
            h >= 57 -> 7 + (h - 57)
            else -> (h - 1) % 7
        }
    }

    private fun getAnandadiYogaName(weekdayIdx: Int, moonLonSidereal: Double): String {
        val nak27 = (floor(moonLonSidereal / (360.0 / 27.0)).toInt()) % 27
        val nak28 = when {
            moonLonSidereal >= 276.6667 && moonLonSidereal < 280.8889 -> 21
            nak27 >= 21 -> nak27 + 1
            else -> nak27
        }
        val idx = (ANANDADI_SUN_OFFSETS[weekdayIdx] + nak28) % 28
        return ANANDADI_YOGAS_NP[idx]
    }

    private data class ChoghadiyaMeta(
        val nameNp: String,
        val nameEn: String,
        val quality: ChoghadiyaQuality,
        val qualityLabelNp: String
    )

    private val CHOGHADIYA_META = mapOf(
        "Amrit" to ChoghadiyaMeta("अमृत", "Amrit", ChoghadiyaQuality.GOOD, "उत्तम"),
        "Shubh" to ChoghadiyaMeta("शुभ", "Shubha", ChoghadiyaQuality.GOOD, "शुभ"),
        "Labh" to ChoghadiyaMeta("लाभ", "Labha", ChoghadiyaQuality.GOOD, "लाभदायक"),
        "Char" to ChoghadiyaMeta("चर", "Char", ChoghadiyaQuality.NEUTRAL, "मध्यम"),
        "Rog" to ChoghadiyaMeta("रोग", "Rog", ChoghadiyaQuality.BAD, "अशुभ"),
        "Kaal" to ChoghadiyaMeta("काल", "Kaal", ChoghadiyaQuality.BAD, "त्याज्य"),
        "Udveg" to ChoghadiyaMeta("उद्वेग", "Udveg", ChoghadiyaQuality.BAD, "अशुभ")
    )

    private val DAY_CYCLE = listOf("Udveg", "Char", "Labh", "Amrit", "Kaal", "Shubh", "Rog")
    private val DAY_START = intArrayOf(0, 3, 6, 2, 5, 1, 4)

    private val NIGHT_CYCLE = listOf("Shubh", "Amrit", "Char", "Rog", "Kaal", "Labh", "Udveg")
    private val NIGHT_START = intArrayOf(0, 2, 4, 1, 3, 5, 6)

    private fun buildChoghadiya(
        weekdayIndex: Int,
        sunriseMin: Int,
        sunsetMin: Int,
        nextSunriseMin: Int,
        isToday: Boolean,
        currentMin: Int
    ): Triple<List<ChoghadiyaSlot>, List<ChoghadiyaSlot>, ChoghadiyaSlot?> {
        val daySlotLen = (sunsetMin - sunriseMin) / 8.0
        val nightSlotLen = (1440 + nextSunriseMin - sunsetMin) / 8.0
        val evalMin = if (isToday && currentMin < sunriseMin) currentMin + 1440 else currentMin
        var currentSlot: ChoghadiyaSlot? = null

        val daySlots = ArrayList<ChoghadiyaSlot>(8)
        val dayStart = DAY_START[weekdayIndex]
        for (i in 0 until 8) {
            val meta = CHOGHADIYA_META.getValue(DAY_CYCLE[(dayStart + i) % 7])
            val s = (sunriseMin + i * daySlotLen).roundToInt()
            val e = (sunriseMin + (i + 1) * daySlotLen).roundToInt()
            val active = isToday && evalMin in s until e
            val slot = ChoghadiyaSlot(
                meta.nameNp, meta.nameEn, meta.quality, meta.qualityLabelNp,
                formatMinutesToTime(s), formatMinutesToTime(e), s, e, active
            )
            if (active) currentSlot = slot
            daySlots.add(slot)
        }

        val nightSlots = ArrayList<ChoghadiyaSlot>(8)
        val nightStart = NIGHT_START[weekdayIndex]
        for (i in 0 until 8) {
            val meta = CHOGHADIYA_META.getValue(NIGHT_CYCLE[(nightStart + i) % 7])
            val s = (sunsetMin + i * nightSlotLen).roundToInt()
            val e = (sunsetMin + (i + 1) * nightSlotLen).roundToInt()
            val active = isToday && evalMin in s until e
            val slot = ChoghadiyaSlot(
                meta.nameNp, meta.nameEn, meta.quality, meta.qualityLabelNp,
                formatMinutesToTime(s), formatMinutesToTime(e), s, e, active
            )
            if (active) currentSlot = slot
            nightSlots.add(slot)
        }

        return Triple(daySlots, nightSlots, currentSlot)
    }

    fun getPanchangaForBs(bs: BsDate): PanchangaDetails {
        val jd = bsToJd(bs)
        val ad = jdToAd(jd)
        val weekdayIndex = weekdayFromJd(jd)

        val (sunriseMin, sunsetMin) = getSunriseSunsetMinutes(jd)
        val (nextSunriseMin, _) = getSunriseSunsetMinutes(jd + 1.0)
        val sunriseJdUtc = jd + (sunriseMin - NST_OFFSET_HOURS * 60.0) / 1440.0
        val nextSunriseJdUtc = jd + 1.0 + (nextSunriseMin - NST_OFFSET_HOURS * 60.0) / 1440.0

        val sunLon = getSolarLongitudeSidereal(sunriseJdUtc)
        val moonLon = getLunarLongitudeSidereal(sunriseJdUtc)

        val tithiAngle = normDeg(moonLon - sunLon)
        val tithiIndex = (floor(tithiAngle / 12.0).toInt()) % 30
        val pakshaNp = if (tithiIndex < 15) "शुक्ल पक्ष" else "कृष्ण पक्ष"
        val pakshaEn = if (tithiIndex < 15) "Shukla Paksha" else "Krishna Paksha"
        val tithiCross = findCrossingDetails(
            sunriseJdUtc,
            ((tithiIndex + 1) * 12.0) % 360.0,
            { j -> normDeg(getLunarLongitudeSidereal(j) - getSolarLongitudeSidereal(j)) },
            jd,
            sunriseMin
        )

        val nakSpan = 360.0 / 27.0
        val nakshatraIndex = (floor(moonLon / nakSpan).toInt()) % 27
        val nakCross = findCrossingDetails(
            sunriseJdUtc,
            ((nakshatraIndex + 1) * nakSpan) % 360.0,
            { j -> getLunarLongitudeSidereal(j) },
            jd,
            sunriseMin
        )

        val yogaAngle = normDeg(sunLon + moonLon)
        val yogaIndex = (floor(yogaAngle / nakSpan).toInt()) % 27
        val yogaCross = findCrossingDetails(
            sunriseJdUtc,
            ((yogaIndex + 1) * nakSpan) % 360.0,
            { j -> normDeg(getSolarLongitudeSidereal(j) + getLunarLongitudeSidereal(j)) },
            jd,
            sunriseMin
        )

        val karanaHalf1 = (floor(tithiAngle / 6.0).toInt()) % 60
        val karana1Idx = karanaIndexFromHalfTithi(karanaHalf1)
        val karana1Cross = findCrossingDetails(
            sunriseJdUtc,
            ((karanaHalf1 + 1) * 6.0) % 360.0,
            { j -> normDeg(getLunarLongitudeSidereal(j) - getSolarLongitudeSidereal(j)) },
            jd,
            sunriseMin
        )

        val karanaHalf2 = (karanaHalf1 + 1) % 60
        val karana2Idx = karanaIndexFromHalfTithi(karanaHalf2)
        val karana2Cross = findCrossingDetails(
            karana1Cross.crossingJd + 0.001,
            ((karanaHalf2 + 1) * 6.0) % 360.0,
            { j -> normDeg(getLunarLongitudeSidereal(j) - getSolarLongitudeSidereal(j)) },
            jd,
            sunriseMin
        )

        val anandadiYogaNp = getAnandadiYogaName(weekdayIndex, moonLon)

        val chandraRashiIdx = (floor(moonLon / 30.0).toInt()) % 12
        val nextDayMoonLon = getLunarLongitudeSidereal(nextSunriseJdUtc)
        val nextChandraRashiIdx = (floor(nextDayMoonLon / 30.0).toInt()) % 12
        val chandraRashiDetailNp = if (nextChandraRashiIdx != chandraRashiIdx) {
            val rc = findCrossingDetails(
                sunriseJdUtc,
                ((chandraRashiIdx + 1) * 30.0) % 360.0,
                { j -> getLunarLongitudeSidereal(j) },
                jd,
                sunriseMin
            )
            "${RASHI_NAMES_NP[chandraRashiIdx]} (${rc.endTime} पछि ${RASHI_NAMES_NP[nextChandraRashiIdx]})"
        } else {
            "${RASHI_NAMES_NP[chandraRashiIdx]} (दिनभर)"
        }

        val suryaRashiIdx = (floor(sunLon / 30.0).toInt()) % 12

        val todayBs = getTodayBs()
        val currentMin = getCurrentNstMinutes()
        val isToday = bs == todayBs

        val lagnaEvalJd = if (isToday) {
            jd + (currentMin - NST_OFFSET_HOURS * 60.0) / 1440.0
        } else {
            sunriseJdUtc
        }
        val lagnaIdx = getLagnaIndex(lagnaEvalJd)

        val dayDurationMin = sunsetMin - sunriseMin
        val dinamaanNp = "${formatMinutesToGhadiPala(dayDurationMin)} (${toDevanagari(dayDurationMin / 60)} घण्टा ${toDevanagari(dayDurationMin % 60)} मिनेट)"

        val octantLen = dayDurationMin / 8.0
        val rahuIdx = RAHU_KAAL_OCTANT[weekdayIndex]
        val rahuKaal = "${formatMinutesToTime((sunriseMin + rahuIdx * octantLen).roundToInt())} – ${
            formatMinutesToTime((sunriseMin + (rahuIdx + 1) * octantLen).roundToInt())
        }"

        val bhadraDetailNp = when {
            karana1Idx == 6 -> "सूर्योदयदेखि ${karana1Cross.endTime} सम्म भद्रा"
            karana2Idx == 6 -> "${karana1Cross.endTime} देखि ${karana2Cross.endTime} सम्म भद्रा"
            else -> "भद्रा छैन"
        }

        val (dayChog, nightChog, currentChog) = buildChoghadiya(
            weekdayIndex, sunriseMin, sunsetMin, nextSunriseMin, isToday, currentMin
        )

        val parvaLabelNp = when {
            tithiIndex == 14 -> "पूर्णिमा"
            tithiIndex == 29 -> "औंसी"
            tithiIndex == 10 || tithiIndex == 25 -> "एकादशी व्रत"
            bs.day == 1 -> "${BS_MONTHS_NP[bs.month - 1]} संक्रान्ति"
            else -> null
        }

        val vratParts = mutableListOf<String>()
        if (parvaLabelNp != null) vratParts.add(parvaLabelNp)
        if (tithiIndex == 3 || tithiIndex == 18) vratParts.add("चतुर्थी / गणेश व्रत")
        if (tithiIndex == 7 || tithiIndex == 22) vratParts.add("अष्टमी")
        if (tithiIndex == 12 || tithiIndex == 27) vratParts.add("प्रदोष व्रत")
        if (bhadraDetailNp != "भद्रा छैन") vratParts.add(bhadraDetailNp)
        val vratParvaSummaryNp = if (vratParts.isNotEmpty()) vratParts.joinToString(" • ") else "सामान्य पञ्चाङ्ग दिन • भद्रा छैन"

        val nepalSambat = if (bs.month > 8 || (bs.month == 7 && tithiIndex < 15 && bs.day > 10) || bs.month == 8) {
            bs.year - 936
        } else {
            bs.year - 937
        }

        return PanchangaDetails(
            bs = bs,
            ad = ad,
            jd = jd,
            weekdayIndex = weekdayIndex,
            weekdayNp = WEEKDAYS_NP_FULL[weekdayIndex],
            weekdayEn = WEEKDAYS_EN_FULL[weekdayIndex],
            nepalSambat = nepalSambat,
            pakshaNp = pakshaNp,
            pakshaEn = pakshaEn,
            tithiIndex = tithiIndex,
            tithiNp = TITHI_NAMES_NP[tithiIndex],
            tithiEn = TITHI_NAMES_EN[tithiIndex],
            tithiGhadiPala = tithiCross.ghadiPala,
            tithiEndTime = tithiCross.endTime,
            isMajorParva = parvaLabelNp != null,
            parvaLabelNp = parvaLabelNp,
            nakshatraIndex = nakshatraIndex,
            nakshatraNp = NAKSHATRA_NAMES_NP[nakshatraIndex],
            nakshatraEn = NAKSHATRA_NAMES_EN[nakshatraIndex],
            nakshatraGhadiPala = nakCross.ghadiPala,
            nakshatraEndTime = nakCross.endTime,
            yogaNp = YOGA_NAMES_NP[yogaIndex],
            yogaGhadiPala = yogaCross.ghadiPala,
            yogaEndTime = yogaCross.endTime,
            karana1Np = KARANA_NAMES_NP[karana1Idx],
            karana1GhadiPala = karana1Cross.ghadiPala,
            karana1EndTime = karana1Cross.endTime,
            karana2Np = KARANA_NAMES_NP[karana2Idx],
            karana2GhadiPala = karana2Cross.ghadiPala,
            karana2EndTime = karana2Cross.endTime,
            anandadiYogaNp = anandadiYogaNp,
            chandraRashiNp = RASHI_NAMES_NP[chandraRashiIdx],
            chandraRashiEn = RASHI_NAMES_EN[chandraRashiIdx],
            chandraRashiDetailNp = chandraRashiDetailNp,
            suryaRashiNp = RASHI_NAMES_NP[suryaRashiIdx],
            lagnaNp = RASHI_NAMES_NP[lagnaIdx],
            lagnaEn = RASHI_NAMES_EN[lagnaIdx],
            sunrise = formatMinutesToTime(sunriseMin),
            sunset = formatMinutesToTime(sunsetMin),
            sunriseMinutes = sunriseMin,
            sunsetMinutes = sunsetMin,
            dinamaanNp = dinamaanNp,
            rahuKaal = rahuKaal,
            bhadraDetailNp = bhadraDetailNp,
            vratParvaSummaryNp = vratParvaSummaryNp,
            dayChoghadiya = dayChog,
            nightChoghadiya = nightChog,
            currentChoghadiya = currentChog
        )
    }

    fun computeDurationBetween(fromAd: AdDate, toAd: AdDate): DurationBreakdown {
        val jd1 = adToJd(fromAd.year, fromAd.month, fromAd.day)
        val jd2 = adToJd(toAd.year, toAd.month, toAd.day)
        val totalDays = abs(jd2 - jd1).roundToInt()
        val isFuture = jd1 > jd2

        val start = if (isFuture) toAd else fromAd
        val end = if (isFuture) fromAd else toAd

        var years = end.year - start.year
        var months = end.month - start.month
        var days = end.day - start.day

        if (days < 0) {
            months -= 1
            val prevMonth = if (end.month == 1) 12 else end.month - 1
            val prevYear = if (end.month == 1) end.year - 1 else end.year
            days += daysInAdMonth(prevYear, prevMonth)
        }
        if (months < 0) {
            years -= 1
            months += 12
        }

        return DurationBreakdown(years, months, days, totalDays, isFuture)
    }

    fun daysInAdMonth(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) 29 else 28
        else -> 30
    }
}
