package com.purnapatro.app.domain.jyotish

import com.purnapatro.app.domain.panchanga.*
import kotlin.math.*

enum class GrahaId(val abbrNp: String, val nameNp: String) {
    SUN("सू", "सूर्य"),
    MOON("चं", "चन्द्र"),
    MARS("मं", "मंगल"),
    MERCURY("बु", "बुध"),
    JUPITER("बृ", "बृहस्पति"),
    VENUS("शु", "शुक्र"),
    SATURN("श", "शनि"),
    RAHU("रा", "राहु"),
    KETU("के", "केतु")
}

data class PlanetPlacement(
    val id: GrahaId,
    val deg: Double,
    val rashiIdx: Int,
    val rashiNp: String,
    val house: Int
)

data class DailyDressColor(
    val dayNp: String,
    val colorNp: String,
    val swatchHex: Long,
    val benefitNp: String
)

data class DashaSummary(
    val mahadashaNp: String,
    val antardashaNp: String,
    val periodLabelNp: String,
    val affectedPhaseNp: String,
    val actionNp: String,
    val remedyMantraNp: String
)

data class DoshaSummary(
    val titleNp: String,
    val statusNp: String,
    val durationNp: String,
    val affectedPhaseNp: String,
    val guidanceNp: String,
    val mantraRemedyNp: String
)

data class GemstoneGuide(
    val stoneNp: String,
    val weightRattiCarat: String,
    val metalNp: String,
    val fingerAndDayNp: String,
    val purificationStepsNp: List<String>,
    val mantraNp: String
)

data class KundaliReport(
    val fullName: String,
    val birthBsFormatted: String,
    val birthAdFormatted: String,
    val birthTimeFormatted: String,
    val birthPlaceLabel: String,
    val coordinatesLabel: String,
    val lagnaIdx: Int,
    val lagnaNp: String,
    val lagnaEn: String,
    val chandraRashiIdx: Int,
    val chandraRashiNp: String,
    val chandraRashiEn: String,
    val suryaRashiNp: String,
    val nakshatraNp: String,
    val nakshatraEn: String,
    val nakshatraPada: Int,
    val placements: List<PlanetPlacement>,
    val housePlanets: Map<Int, List<String>>,
    val luckyObjectsNp: String,
    val luckyNumbersDaysNp: String,
    val dailyDressColors: List<DailyDressColor>,
    val preventiveGuidanceNp: List<String>,
    val currentDasha: DashaSummary,
    val grahaDoshas: List<DoshaSummary>,
    val gemstoneGuide: GemstoneGuide,
    val careerNp: String,
    val ishtaDevataNp: String,
    val marriageWindowNp: String,
    val childrenIndicationNp: String
)

object JyotishEngine {
    private data class DashaLordInfo(
        val lordNp: String,
        val years: Int,
        val phaseNp: String,
        val actionNp: String,
        val mantraNp: String
    )

    private val VIMSHOTTARI_ORDER = listOf(
        DashaLordInfo("केतु", 7, "आध्यात्मिक चिन्तन, स्वास्थ्य तथा पारिवारिक सन्तुलन", "दैनिक प्राणायाम, गणेश आराधना र सात्त्विक जीवनशैली अपनाउनुहोस्।", "ॐ केतवे नमः (दैनिक १०८ जप)"),
        DashaLordInfo("शुक्र", 20, "सुख-सुविधा, कला, पारिवारिक प्रेम र आर्थिक समृद्धि", "परिवारसँग सद्भाव, रचनात्मक कार्य र सन्तुलित खर्च कायम राख्नुहोस्।", "ॐ शुं शुक्राय नमः (शुक्रबार १०८ जप)"),
        DashaLordInfo("सूर्य", 6, "नेतृत्व, मान-सम्मान, सरकारी/प्रशासनिक सफलता र आत्मविश्वास", "बिहान सूर्योदयमा अर्घ्य चढाउनुहोस् र लक्ष्यमा अनुशासित रहनुहोस्।", "ॐ घृणि सूर्याय नमः (दैनिक ११ वा १०८ जप)"),
        DashaLordInfo("चन्द्र", 10, "मनोबल, भावनात्मक स्थिरता, यात्रा र मातृपक्षीय सहयोग", "ध्यान, जल दान र सकारात्मक सोचको अभ्यास गर्नुहोस्।", "ॐ सों सोमाय नमः (सोमबार १०८ जप)"),
        DashaLordInfo("मंगल", 7, "साहस, भूमि-सम्पत्ति, पराक्रम र प्राविधिक प्रगति", "निर्णयमा धैर्यता र नियमित शारीरिक व्यायामलाई निरन्तरता दिनुहोस्।", "ॐ अं अङ्गारकाय नमः (मंगलबार १०८ जप)"),
        DashaLordInfo("राहु", 18, "नयाँ अवसर, वैदेशिक यात्रा, प्रविधि र अनुसन्धान क्षेत्र", "अपरिचित लगानीमा सावधानी र स्पष्ट योजना बनाएर काम गर्नुहोस्।", "ॐ रां राहवे नमः (शनिबार १०८ जप)"),
        DashaLordInfo("बृहस्पति (गुरु)", 16, "ज्ञान, धर्म, शिक्षा, उच्च पद र सन्तान-सुख", "गुरुजनको सम्मान, अध्ययन र परोपकारी कार्यमा संलग्न रहनुहोस्।", "ॐ बृं बृहस्पतये नमः (बिहीबार १०८ जप)"),
        DashaLordInfo("शनि", 19, "कर्मशीलता, दीर्घकालीन स्थायित्व, न्याय र परिश्रमको फल", "नियमित श्रम, इमान्दारिता र असहायलाई सेवा गर्नुहोस्।", "ॐ शं शनैश्चराय नमः (शनिबार १०८ जप)"),
        DashaLordInfo("बुध", 17, "बुद्धिमत्ता, व्यापार, संवाद कौशल र बौद्धिक उन्नति", "सही विश्लेषण, लेखन तथा वाणीमा मधुरता कायम राख्नुहोस्।", "ॐ बुं बुधाय नमः (बुधबार १०८ जप)")
    )

    private data class RashiGuidance(
        val luckyObjects: String,
        val luckyDaysNums: String,
        val stoneNp: String,
        val weight: String,
        val metal: String,
        val fingerDay: String,
        val mantra: String,
        val career: String,
        val ishta: String,
        val marriage: String,
        val children: String
    )

    private val RASHI_GUIDANCE = listOf(
        RashiGuidance(
            "तामाको सिक्का, रातो चन्दन, मूंगा (Coral), सानो त्रिशूल वा स्वस्तिक",
            "मंगलबार, आइतबार, बिहीबार • शुभ अंक: १, ९",
            "रातो मूंगा (Red Coral / प्रवाल)", "५ देखि ७ रत्ती (४.५ – ६.५ क्यारेट)",
            "सुन वा तामा (Gold / Copper)", "अनामिका औंला • मंगलबार बिहान",
            "ॐ क्रां क्रीं क्रौं सः भौमाय नमः (१०८ जप)",
            "प्रशासन, सुरक्षा सेवा, इन्जिनियरिङ, शल्यचिकित्सा, खेलकुद र उद्यमशीलता",
            "श्री हनुमान जी तथा श्री गणेश भगवान्",
            "२४ देखि २९ वर्षभित्र शुभ योग • ऊर्जावान् र सहयोगी जीवनसाथी",
            "सन्तान सुख उत्तम र तेजस्वी, उच्च शिक्षामा सफलताको योग"
        ),
        RashiGuidance(
            "चाँदीको सिक्का, सेतो शंख, स्फटिक माला, सुगन्धित चन्दन",
            "शुक्रबार, बुधबार, शनिबार • शुभ अंक: २, ६, ७",
            "ओपल वा हीरा (Opal / Diamond)", "ओपल ६–८ रत्ती (वा हीरा ०.५–१ क्यारेट)",
            "चाँदी वा सेतो सुन (Silver / Platinum)", "अनामिका वा मध्यमा औंला • शुक्रबार बिहान",
            "ॐ द्रां द्रीं द्रौं सः शुक्राय नमः (१०८ जप)",
            "वित्त, बैंकिङ, कला, डिजाइन, संगीत, आतिथ्य व्यवसाय र कृषि",
            "माता महालक्ष्मी तथा भगवान् शिव",
            "२३ देखि २८ वर्ष उत्तम • मधुर र स्थायित्वपूर्ण दाम्पत्य जीवन",
            "सन्तानबाट सम्मान, कलात्मक तथा सुसंस्कृत स्वभावको योग"
        ),
        RashiGuidance(
            "तुलसीको पात, हरियो रुमाल, बुध यन्त्र, चाँदीको कलम",
            "बुधबार, शुक्रबार, सोमबार • शुभ अंक: ३, ५",
            "पन्ना (Natural Emerald / मरकत)", "४ देखि ६ रत्ती (३.५ – ५.५ क्यारेट)",
            "सुन वा चाँदी (Gold / Silver)", "कान्छी औंला • बुधबार बिहान",
            "ॐ ब्रां ब्रीं ब्रौं सः बुधाय नमः (१०८ जप)",
            "सञ्चार, पत्रकारिता, सूचना प्रविधि, लेखन, शिक्षण, लेखापरीक्षण र व्यापार",
            "भगवान् श्री विष्णु तथा श्री गणेश जी",
            "२५ देखि ३० वर्ष अनुकूल • बौद्धिक र समझदार जीवनसाथीको योग",
            "बुद्धिमान् र बहुमुखी प्रतिभाशाली सन्तान प्राप्तिको संकेत"
        ),
        RashiGuidance(
            "चाँदीको भाँडो, मोती, शंख, सेतो फूल",
            "सोमबार, बिहीबार, मंगलबार • शुभ अंक: २, ४, ९",
            "सच्चा मोती (Natural Pearl / मुक्ता)", "५ देखि ७ रत्ती (४.५ – ६.५ क्यारेट)",
            "शुद्ध चाँदी (Pure Silver)", "कान्छी औंला • सोमबार बिहान",
            "ॐ श्रां श्रीं श्रौं सः चन्द्रमसे नमः (१०८ जप)",
            "स्वास्थ्य सेवा, नर्सिङ, शिक्षा, आतिथ्य, मनोविज्ञान र जनसम्पर्क",
            "भगवान् शिव (आशुतोष) तथा माता पार्वती",
            "२३ देखि २८ वर्ष शुभ • भावनात्मक निकटता र पारिवारिक सुमधुरता",
            "आज्ञाकारी र स्नेही सन्तानको योग, पारिवारिक उन्नति"
        ),
        RashiGuidance(
            "तामाको सूर्य प्रतीक, पहेँलो चन्दन, रुद्राक्ष, सुनको औंठी",
            "आइतबार, मंगलबार, बिहीबार • शुभ अंक: १, ५, ९",
            "माणिक्य (Ruby / पद्मराग)", "४ देखि ६ रत्ती (३.५ – ५.५ क्यारेट)",
            "सुन वा तामा (Gold / Copper)", "अनामिका औंला • आइतबार बिहान सूर्योदयपछि",
            "ॐ ह्रां ह्रीं ह्रौं सः सूर्याय नमः (१०८ जप)",
            "सरकारी सेवा, नेतृत्व, व्यवस्थापन, राजनीति, औषधि विज्ञान र उच्च शिक्षा",
            "भगवान् सूर्य नारायण तथा श्री रामचन्द्र",
            "२५ देखि ३० वर्ष अनुकूल • प्रतिष्ठित परिवार र स्वाभिमानी जीवनसाथी",
            "तेजस्वी, नेतृत्वदायी र सफलता हासिल गर्ने सन्तानको योग"
        ),
        RashiGuidance(
            "हरियो दूबो, गणेश प्रतिमा, चाँदीको सिक्का, पन्ना रत्न",
            "बुधबार, शुक्रबार, शनिबार • शुभ अंक: ५, ६",
            "पन्ना (Natural Emerald / मरकत)", "४ देखि ६ रत्ती (३.५ – ५.५ क्यारेट)",
            "सुन वा पञ्चधातु (Gold / Panchadhatu)", "कान्छी औंला • बुधबार बिहान",
            "ॐ ब्रां ब्रीं ब्रौं सः बुधाय नमः (१०८ जप)",
            "विश्लेषण, डेटा विज्ञान, स्वास्थ्य, लेखा, कानून, अनुसन्धान र वाणिज्य",
            "श्री गणेश भगवान् तथा माता दुर्गा",
            "२४ देखि २९ वर्ष शुभ • व्यावहारिक र कर्तव्यनिष्ठ जीवनसाथी",
            "अनुशासित, विद्यावान् र परिश्रमी सन्तान सुखको संकेत"
        ),
        RashiGuidance(
            "सेतो चन्दन, चाँदीको सिक्का, सुगन्धित इत्र, स्फटिक",
            "शुक्रबार, शनिबार, बुधबार • शुभ अंक: ६, ७",
            "सेतो ओपल वा जिरकन (Opal / Zircon)", "६ देखि ८ रत्ती (५.५ – ७.५ क्यारेट)",
            "चाँदी वा सेतो सुन (Silver / White Gold)", "अनामिका वा मध्यमा औंला • शुक्रबार बिहान",
            "ॐ द्रां द्रीं द्रौं सः शुक्राय नमः (१०८ जप)",
            "कानून, कूटनीति, वास्तुकला, फेसन, जनसम्पर्क, कला र अन्तर्राष्ट्रिय व्यापार",
            "माता भगवती दुर्गा तथा श्री लक्ष्मी नारायण",
            "२४ देखि २९ वर्ष उत्तम • सन्तुलित र सहयोगी दाम्पत्य सम्बन्ध",
            "सन्तान सुख उत्तम, कला तथा सामाजिक क्षेत्रमा प्रगति"
        ),
        RashiGuidance(
            "तामाको घडा, रातो चन्दन, पञ्चमुखी रुद्राक्ष, केसर",
            "मंगलबार, बिहीबार, आइतबार • शुभ अंक: १, ३, ९",
            "रातो मूंगा (Red Coral / प्रवाल)", "५ देखि ७ रत्ती (४.५ – ६.५ क्यारेट)",
            "तामा वा सुन (Copper / Gold)", "अनामिका औंला • मंगलबार बिहान",
            "ॐ क्रां क्रीं क्रौं सः भौमाय नमः (१०८ जप)",
            "अनुसन्धान, चिकित्सा, रसायन, सुरक्षा, रक्षा सेवा, खनिज र प्रविधि",
            "श्री हनुमान जी तथा भगवान् भैरव/शिव",
            "२५ देखि ३० वर्ष अनुकूल • गहिरो विश्वास र दृढ दाम्पत्य जीवन",
            "साहसी, आत्मनिर्भर र उच्च लक्ष्य राख्ने सन्तानको योग"
        ),
        RashiGuidance(
            "बेसार/पहेँलो चन्दन, गीता पुस्तक, पहेँलो रुमाल, सुनौलो सिक्का",
            "बिहीबार, आइतबार, मंगलबार • शुभ अंक: ३, १, ९",
            "पहेँलो पुखराज (Yellow Sapphire)", "४ देखि ६ रत्ती (३.५ – ५.५ क्यारेट)",
            "सुन वा पञ्चधातु (Gold / Panchadhatu)", "चोर औंला (Index Finger) • बिहीबार बिहान",
            "ॐ ग्रां ग्रीं ग्रौं सः गुरवे नमः (१०८ जप)",
            "शिक्षा, अध्यापन, कानून/न्याय, प्रशासन, परामर्श, पर्यटन र अर्थशास्त्र",
            "भगवान् श्री विष्णु (दत्तात्रेय / श्रीकृष्ण)",
            "२४ देखि २९ वर्ष शुभ • संस्कारवान्, ज्ञानी र भाग्यवर्द्धक जीवनसाथी",
            "उत्तम सन्तान सुख, विद्या र सद्गुणमा विशिष्ट प्रगति"
        ),
        RashiGuidance(
            "नीलो रुमाल, फलाम वा पञ्चधातुको औंठी, शमीको पात",
            "शनिबार, शुक्रबार, बुधबार • शुभ अंक: ४, ६, ८",
            "नीलम वा जमुनिया (Amethyst / Blue Sapphire)", "५ देखि ७ रत्ती (जमुनिया सुरक्षित विकल्प)",
            "चाँदी वा पञ्चधातु (Silver / Panchadhatu)", "माझी औंला • शनिबार बिहान वा साँझ",
            "ॐ प्रां प्रीं प्रौं सः शनैश्चराय नमः (१०८ जप)",
            "इन्जिनियरिङ, निर्माण, उद्योग, प्रशासन, कानून, खनिज र कृषि",
            "भगवान् शिव तथा श्री हनुमान जी",
            "२६ देखि ३१ वर्ष अनुकूल • परिपक्व, स्थिर र दीर्घस्थायी दाम्पत्य जीवन",
            "परिश्रमी, उत्तरदायी र परिवारको नाम राख्ने सन्तानको योग"
        ),
        RashiGuidance(
            "लापिस लाजुली, चाँदीको बाला, रुद्राक्ष, नीलो वस्त्र",
            "शनिबार, शुक्रबार, बुधबार • शुभ अंक: ४, ७, ८",
            "इन्द्रनील वा जमुनिया (Amethyst / Blue Sapphire)", "५ देखि ७ रत्ती",
            "चाँदी वा पञ्चधातु (Silver / Panchadhatu)", "माझी औंला • शनिबार बिहान",
            "ॐ प्रां प्रीं प्रौं सः शनैश्चराय नमः (१०८ जप)",
            "विज्ञान, प्रविधि, समाजसेवा, उड्डयन, अनुसन्धान, ऊर्जा र नवीन उद्यम",
            "भगवान् महादेव तथा श्री कालभैरव/हनुमान",
            "२५ देखि ३० वर्ष शुभ • मैत्रीपूर्ण र सहयोगी जीवनसाथी",
            "आधुनिक सोच, वैज्ञानिक रुचि र सृजनशील सन्तान सुख"
        ),
        RashiGuidance(
            "पहेँलो चन्दन, शंख, सुनौलो रेशमी कपडा, गुरु यन्त्र",
            "बिहीबार, सोमबार, मंगलबार • शुभ अंक: ३, २, ७",
            "पहेँलो पुखराज (Yellow Sapphire)", "४ देखि ६ रत्ती (३.५ – ५.५ क्यारेट)",
            "सुन (Gold)", "चोर औंला (Index Finger) • बिहीबार बिहान",
            "ॐ ग्रां ग्रीं ग्रौं सः गुरवे नमः (१०८ जप)",
            "अध्यात्म, चिकित्सा, कला, संगीत, शिक्षा, परामर्श र साहित्य",
            "भगवान् श्री नारायण (विष्णु) तथा माता सरस्वती",
            "२३ देखि २८ वर्ष उत्तम • संवेदनशील र आध्यात्मिक जीवनसाथी",
            "सौम्य, प्रतिभाशाली र माता-पिताप्रति श्रद्धावान् सन्तान सुख"
        )
    )

    private val DAILY_DRESS_COLORS = listOf(
        DailyDressColor("आइतबार", "रातो, सुन्तला वा सुनौलो", 0xFFE57373, "आत्मविश्वास र ऊर्जा वृद्धि"),
        DailyDressColor("सोमबार", "सेतो, मोती वा हल्का क्रिम", 0xFFF8F1E5, "मानसिक शान्ति र एकाग्रता"),
        DailyDressColor("मंगलबार", "गहिरो रातो वा केसरिया", 0xFFEF5350, "साहस र कार्यक्षमता वृद्धि"),
        DailyDressColor("बुधबार", "हरियो वा हल्का पिस्ता", 0xFF66BB6A, "बुद्धि, संवाद र व्यापार लाभ"),
        DailyDressColor("बिहीबार", "पहेँलो वा गेरु सुनौलो", 0xFFE5B869, "सौभाग्य, ज्ञान र समृद्धि"),
        DailyDressColor("शुक्रबार", "चम्किलो सेतो, गुलाबी वा सिल्भर", 0xFFF48FB1, "सौन्दर्य, प्रेम र सुख-समृद्धि"),
        DailyDressColor("शनिबार", "गाढा नीलो, कालो वा बैजनी", 0xFF7986CB, "स्थिरता, अनुशासन र कर्मफल")
    )

    private fun degToRad(d: Double): Double = d * PI / 180.0
    private fun radToDeg(r: Double): Double = r * 180.0 / PI

    private fun computePlanetarySiderealLongitudes(jd: Double): Map<GrahaId, Double> {
        val d = jd - 2451545.0
        val ayanamsa = PanchangaEngine.getAyanamsa(jd)

        val sunLonSid = PanchangaEngine.getSolarLongitudeSidereal(jd)
        val moonLonSid = PanchangaEngine.getLunarLongitudeSidereal(jd)

        val mEarth = degToRad(PanchangaEngine.normDeg(357.5291 + 0.98560028 * d))
        val lEarth = degToRad(PanchangaEngine.normDeg(100.4664 + 0.98564736 * d + 1.9146 * sin(mEarth) + 0.02 * sin(2 * mEarth)))
        val rEarth = 1.00014 - 0.01671 * cos(mEarth) - 0.00014 * cos(2 * mEarth)
        val xE = rEarth * cos(lEarth)
        val yE = rEarth * sin(lEarth)

        fun geocentricLonSid(
            a: Double, e: Double, iDeg: Double, omegaBarDeg: Double,
            nodeDeg: Double, l0Deg: Double, nRate: Double
        ): Double {
            val m = degToRad(PanchangaEngine.normDeg(l0Deg + nRate * d - omegaBarDeg))
            val ecc = m + e * sin(m) * (1.0 + e * cos(m))
            val xv = a * (cos(ecc) - e)
            val yv = a * sqrt(1.0 - e * e) * sin(ecc)
            val v = atan2(yv, xv)
            val r = hypot(xv, yv)
            val n = degToRad(nodeDeg)
            val w = degToRad(omegaBarDeg - nodeDeg)
            val inc = degToRad(iDeg)
            val xh = r * (cos(n) * cos(v + w) - sin(n) * sin(v + w) * cos(inc))
            val yh = r * (sin(n) * cos(v + w) + cos(n) * sin(v + w) * cos(inc))
            val tropLon = PanchangaEngine.normDeg(radToDeg(atan2(yh - yE, xh - xE)))
            return PanchangaEngine.normDeg(tropLon - ayanamsa)
        }

        val mercury = geocentricLonSid(0.387098, 0.20563, 7.005, 77.456, 48.331, 252.251, 4.09233445)
        val venus = geocentricLonSid(0.723332, 0.00677, 3.395, 131.564, 76.680, 181.980, 1.60213034)
        val mars = geocentricLonSid(1.523679, 0.09340, 1.850, 336.060, 49.558, 355.433, 0.52402068)
        val jupiter = geocentricLonSid(5.20260, 0.04849, 1.303, 14.331, 100.464, 34.351, 0.08309121)
        val saturn = geocentricLonSid(9.55491, 0.05551, 2.489, 93.057, 113.665, 50.077, 0.03345965)
        val rahu = PanchangaEngine.normDeg(PanchangaEngine.normDeg(125.04452 - 0.05295377 * d) - ayanamsa)
        val ketu = PanchangaEngine.normDeg(rahu + 180.0)

        return mapOf(
            GrahaId.SUN to sunLonSid,
            GrahaId.MOON to moonLonSid,
            GrahaId.MARS to mars,
            GrahaId.MERCURY to mercury,
            GrahaId.JUPITER to jupiter,
            GrahaId.VENUS to venus,
            GrahaId.SATURN to saturn,
            GrahaId.RAHU to rahu,
            GrahaId.KETU to ketu
        )
    }

    fun generateKundaliReport(
        fullName: String,
        isBsInput: Boolean,
        year: Int,
        month: Int,
        day: Int,
        hour12: Int,
        minute: Int,
        isPm: Boolean,
        placeLabel: String,
        lat: Double,
        lon: Double
    ): KundaliReport {
        val ad: AdDate = if (isBsInput) PanchangaEngine.bsToAd(BsDate(year, month, day)) else AdDate(year, month, day)
        val bs: BsDate = if (isBsInput) BsDate(year, month, day) else PanchangaEngine.adToBs(ad)

        var hour24 = hour12 % 12
        if (isPm) hour24 += 12
        val totalMinLocal = hour24 * 60 + minute
        val birthJdUtc = PanchangaEngine.adToJd(ad.year, ad.month, ad.day) +
            (totalMinLocal / 60.0 - PanchangaEngine.NST_OFFSET_HOURS) / 24.0

        val lagnaDeg = PanchangaEngine.getLagnaDeg(birthJdUtc, lat, lon)
        val lagnaIdx = (floor(lagnaDeg / 30.0).toInt()) % 12

        val lons = computePlanetarySiderealLongitudes(birthJdUtc)
        val housePlanets = (1..12).associateWith { mutableListOf<String>() }

        val placements = GrahaId.entries.map { gid ->
            val deg = lons.getValue(gid)
            val rashiIdx = (floor(deg / 30.0).toInt()) % 12
            val house = ((rashiIdx - lagnaIdx + 12) % 12) + 1
            housePlanets.getValue(house).add(gid.abbrNp)
            PlanetPlacement(gid, deg, rashiIdx, PanchangaEngine.RASHI_NAMES_NP[rashiIdx], house)
        }

        val moonDeg = lons.getValue(GrahaId.MOON)
        val sunDeg = lons.getValue(GrahaId.SUN)
        val chandraRashiIdx = (floor(moonDeg / 30.0).toInt()) % 12
        val suryaRashiIdx = (floor(sunDeg / 30.0).toInt()) % 12

        val nakSpan = 360.0 / 27.0
        val nakIdx = (floor(moonDeg / nakSpan).toInt()) % 27
        val nakFractionElapsed = (moonDeg % nakSpan) / nakSpan
        val nakPada = floor(nakFractionElapsed * 4.0).toInt() + 1

        val todayAd = PanchangaEngine.getTodayAd()
        val todayJd = PanchangaEngine.adToJd(todayAd.year, todayAd.month, todayAd.day)
        val ageYears = max(0.0, (todayJd - birthJdUtc) / 365.2425)

        val startDashaIdx = nakIdx % 9
        val firstBalance = VIMSHOTTARI_ORDER[startDashaIdx].years * (1.0 - nakFractionElapsed)

        var cursorAge = 0.0
        var mahaIdx = startDashaIdx
        var mahaStartAge = 0.0
        var mahaEndAge = firstBalance

        if (ageYears > firstBalance) {
            cursorAge = firstBalance
            var step = 1
            while (step < 27) {
                val idx = (startDashaIdx + step) % 9
                val dur = VIMSHOTTARI_ORDER[idx].years.toDouble()
                if (ageYears <= cursorAge + dur) {
                    mahaIdx = idx
                    mahaStartAge = cursorAge
                    mahaEndAge = cursorAge + dur
                    break
                }
                cursorAge += dur
                step++
            }
        }

        val maha = VIMSHOTTARI_ORDER[mahaIdx]
        val elapsedInMaha = ageYears - mahaStartAge
        var antarIdx = mahaIdx
        var antarCursor = 0.0
        var antarEnd = 0.0
        for (s in 0 until 9) {
            val aIdx = (mahaIdx + s) % 9
            val aDur = (maha.years * VIMSHOTTARI_ORDER[aIdx].years) / 120.0
            if (elapsedInMaha <= antarCursor + aDur || s == 8) {
                antarIdx = aIdx
                antarEnd = antarCursor + aDur
                break
            }
            antarCursor += aDur
        }
        val antar = VIMSHOTTARI_ORDER[antarIdx]

        val currentDasha = DashaSummary(
            mahadashaNp = "${maha.lordNp} महादशा",
            antardashaNp = "${antar.lordNp} अन्तरदशा",
            periodLabelNp = "सन् ${(ad.year + mahaStartAge).roundToInt()} – ${(ad.year + mahaEndAge).roundToInt()} (अन्तरदशा ${(ad.year + mahaStartAge + antarEnd).roundToInt()} सम्म)",
            affectedPhaseNp = "${maha.phaseNp} तथा ${antar.phaseNp}",
            actionNp = "${maha.actionNp} साथै ${antar.actionNp}",
            remedyMantraNp = "${maha.mantraNp} • ${antar.mantraNp}"
        )

        val grahaDoshas = mutableListOf<DoshaSummary>()
        val currentLons = computePlanetarySiderealLongitudes(todayJd)
        val transitSaturnRashi = (floor(currentLons.getValue(GrahaId.SATURN) / 30.0).toInt()) % 12
        val satDiff = (transitSaturnRashi - chandraRashiIdx + 12) % 12
        if (satDiff in listOf(11, 0, 1)) {
            val phaseName = when (satDiff) {
                11 -> "प्रथम चरण (उदय)"
                0 -> "मध्य चरण (शिखर)"
                else -> "अन्तिम चरण (अस्त)"
            }
            grahaDoshas.add(
                DoshaSummary(
                    "शनि साढेसाती ($phaseName)",
                    "सक्रिय चरण — कर्म र धैर्य अभ्यासको समय",
                    "लगभग २.५ वर्ष प्रति चरण",
                    "पेशागत जिम्मेवारी, निर्णय क्षमता र पारिवारिक धैर्यता",
                    "थकाइ वा अनावश्यक खर्चबाट बच्न बजेट र समय व्यवस्थापन अपनाउनुहोस्।",
                    "शनिबार पीपलमा जल अर्पण र \"ॐ शं शनैश्चराय नमः\" १०८ जप तथा हनुमान चालिसा पाठ।"
                )
            )
        }

        val marsHouse = placements.first { it.id == GrahaId.MARS }.house
        if (marsHouse in listOf(1, 4, 7, 8, 12)) {
            grahaDoshas.add(
                DoshaSummary(
                    "मंगल योग / कुजा दोष सन्तुलन",
                    "कुण्डलीको ${PanchangaEngine.toDevanagari(marsHouse)}औं भावमा मंगल स्थित",
                    "युवा तथा दाम्पत्य समन्वय चरण (२४–३५ वर्षमा विशेष सचेतता)",
                    "संवाद शैली, ऊर्जा सन्तुलन र पारिवारिक सामञ्जस्य",
                    "हतार वा आवेशमा निर्णय नगरी शान्त र मधुर संवादको अभ्यास गर्नुहोस्; विवाहअघि गुण-मिलान परामर्श लिनुहोस्।",
                    "मंगलबार हनुमानजीलाई सिन्दूर/चमेली तेल अर्पण र \"ॐ अं अङ्गारकाय नमः\" १०८ जप।"
                )
            )
        }

        val rahuHouse = placements.first { it.id == GrahaId.RAHU }.house
        if (rahuHouse in listOf(1, 5, 7, 8, 12)) {
            grahaDoshas.add(
                DoshaSummary(
                    "राहु–केतु छाया सन्तुलन",
                    "राहु ${PanchangaEngine.toDevanagari(rahuHouse)}औं भाव र केतु विपरीत भावमा",
                    "दशा वा गोचर अवधिभर मानसिक स्पष्टता राख्ने समय",
                    "अध्ययन एकाग्रता, नयाँ योजना र मानसिक शान्ति",
                    "अपरिचित जोखिम वा भ्रमबाट जोगिन अनुभवी गुरु र परिवारको सल्लाह लिनुहोस्।",
                    "सोमबार शिवजीलाई जल अभिषेक र \"ॐ नमः शिवाय\" १०८ पटक जप।"
                )
            )
        }

        if (grahaDoshas.isEmpty()) {
            grahaDoshas.add(
                DoshaSummary(
                    "सन्तुलित ग्रह स्थिति (प्रमुख दोष न्यून)",
                    "शुभ सन्तुलन कायम",
                    "वर्तमान गोचर अनुकूल र प्रगतिशील",
                    "शिक्षा, कर्म र पारिवारिक सद्भाव",
                    "निरन्तर परिश्रम र सकारात्मक दिनचर्याले शुभ फल अझै बलियो बनाउनेछ।",
                    "दैनिक बिहान सूर्यलाई जल अर्घ्य र \"ॐ गणाधिपतये नमः\" २१ पटक जप।"
                )
            )
        }

        val rashiGuide = RASHI_GUIDANCE[lagnaIdx]
        val preventiveGuidance = listOf(
            "स्वास्थ्य र आर्थिक सन्तुलन कायम राख्न बिना योजनाको ऋण वा अनावश्यक खर्चबाट टाढा रहनुहोस्।",
            "कुनै पनि महत्त्वपूर्ण सम्झौता वा निर्णय हतार र क्रोधमा नगरी शान्त मनले परिवारसँग सल्लाह गरेर लिनुहोस्।",
            "राति ढिलासम्म जाग्राम बस्ने र अनियमित खानपान त्यागी सूर्योदयअगाडि उठ्ने बानी बसाल्नुहोस्।",
            "तनाव कम गर्न नियमित प्राणायाम, सात्त्विक भोजन र पर्याप्त पानी सेवन गर्नुहोस्।"
        )

        val gemstoneGuide = GemstoneGuide(
            stoneNp = rashiGuide.stoneNp,
            weightRattiCarat = rashiGuide.weight,
            metalNp = rashiGuide.metal,
            fingerAndDayNp = rashiGuide.fingerDay,
            purificationStepsNp = listOf(
                "१. शुभ दिन बिहान स्नान गरी शुद्ध पहिरन लगाउनुहोस् र पूर्व वा उत्तर फर्केर आसनमा बस्नुहोस्।",
                "२. रत्न जडित औंठीलाई पञ्चामृत (काँचो दूध, गंगाजल, मह र तुलसीजल) ले सफा गरी शुद्ध जलले पखाल्नुहोस्।",
                "३. धूप-दीप बाली फूल-अक्षता चढाउनुहोस् र सम्बन्धित ग्रहको मन्त्र कम्तीमा १०८ पटक जप गर्नुहोस्।",
                "४. भगवानको आशीर्वाद लिई निर्धारित औंलामा श्रद्धापूर्वक धारण गर्नुहोस्।"
            ),
            mantraNp = rashiGuide.mantra
        )

        return KundaliReport(
            fullName = fullName.trim().ifEmpty { "सम्मानित जातक" },
            birthBsFormatted = "${PanchangaEngine.toDevanagari(bs.year)} ${PanchangaEngine.BS_MONTHS_NP[bs.month - 1]} ${PanchangaEngine.toDevanagari(bs.day)}",
            birthAdFormatted = "${PanchangaEngine.AD_MONTHS_SHORT[ad.month - 1]} ${ad.day}, ${ad.year}",
            birthTimeFormatted = String.format("%02d:%02d %s", hour12, minute, if (isPm) "PM" else "AM"),
            birthPlaceLabel = placeLabel,
            coordinatesLabel = String.format("%.4f° N, %.4f° E", lat, lon),
            lagnaIdx = lagnaIdx,
            lagnaNp = PanchangaEngine.RASHI_NAMES_NP[lagnaIdx],
            lagnaEn = PanchangaEngine.RASHI_NAMES_EN[lagnaIdx],
            chandraRashiIdx = chandraRashiIdx,
            chandraRashiNp = PanchangaEngine.RASHI_NAMES_NP[chandraRashiIdx],
            chandraRashiEn = PanchangaEngine.RASHI_NAMES_EN[chandraRashiIdx],
            suryaRashiNp = PanchangaEngine.RASHI_NAMES_NP[suryaRashiIdx],
            nakshatraNp = PanchangaEngine.NAKSHATRA_NAMES_NP[nakIdx],
            nakshatraEn = PanchangaEngine.NAKSHATRA_NAMES_EN[nakIdx],
            nakshatraPada = nakPada,
            placements = placements,
            housePlanets = housePlanets,
            luckyObjectsNp = rashiGuide.luckyObjects,
            luckyNumbersDaysNp = rashiGuide.luckyDaysNums,
            dailyDressColors = DAILY_DRESS_COLORS,
            preventiveGuidanceNp = preventiveGuidance,
            currentDasha = currentDasha,
            grahaDoshas = grahaDoshas,
            gemstoneGuide = gemstoneGuide,
            careerNp = rashiGuide.career,
            ishtaDevataNp = rashiGuide.ishta,
            marriageWindowNp = rashiGuide.marriage,
            childrenIndicationNp = rashiGuide.children
        )
    }
}
