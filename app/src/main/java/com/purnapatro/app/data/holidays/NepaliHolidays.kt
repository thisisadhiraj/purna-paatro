package com.purnapatro.app.data.holidays

import com.purnapatro.app.domain.panchanga.AdDate
import com.purnapatro.app.domain.panchanga.BsDate

enum class HolidayCategory { NATIONAL, CULTURAL, FESTIVAL }

data class NepaliHoliday(
    val nameNp: String,
    val nameEn: String,
    val isPublicHoliday: Boolean,
    val category: HolidayCategory
)

data class InternationalDay(
    val nameNp: String,
    val nameEn: String
)

object NepaliHolidays {
    private val BS_HOLIDAYS: Map<String, NepaliHoliday> = mapOf(
        // ===== 2083 BS (2026-2027 AD) =====
        "2083-1-1" to NepaliHoliday("नयाँ वर्ष २०८३", "Nepali New Year 2083", true, HolidayCategory.NATIONAL),
        "2083-1-11" to NepaliHoliday("लोकतन्त्र दिवस", "Loktantra Diwas", false, HolidayCategory.NATIONAL),
        "2083-1-18" to NepaliHoliday("बुद्ध जयन्ती / उभौली / मजदुर दिवस", "Buddha Jayanti / Ubhauli / Labour Day", true, HolidayCategory.FESTIVAL),
        "2083-2-15" to NepaliHoliday("गणतन्त्र दिवस", "Republic Day", true, HolidayCategory.NATIONAL),
        "2083-4-13" to NepaliHoliday("जनै पूर्णिमा / रक्षाबन्धन", "Janai Purnima / Raksha Bandhan", true, HolidayCategory.FESTIVAL),
        "2083-4-14" to NepaliHoliday("गाईजात्रा", "Gai Jatra (Kathmandu Valley)", true, HolidayCategory.CULTURAL),
        "2083-5-19" to NepaliHoliday("श्रीकृष्ण जन्माष्टमी", "Shree Krishna Janmashtami", true, HolidayCategory.FESTIVAL),
        "2083-5-29" to NepaliHoliday("हरितालिका तीज", "Haritalika Teej (Women Holiday)", true, HolidayCategory.FESTIVAL),
        "2083-6-3" to NepaliHoliday("संविधान दिवस", "Constitution Day", true, HolidayCategory.NATIONAL),
        "2083-6-9" to NepaliHoliday("इन्द्रजात्रा", "Indra Jatra (Kathmandu Valley)", true, HolidayCategory.CULTURAL),
        "2083-6-25" to NepaliHoliday("घटस्थापना (दशैं सुरु)", "Ghatasthapana (Dashain Begins)", true, HolidayCategory.FESTIVAL),
        "2083-7-1" to NepaliHoliday("फूलपाती (बडादशैं)", "Fulpati (Dashain Holiday)", true, HolidayCategory.FESTIVAL),
        "2083-7-2" to NepaliHoliday("महाअष्टमी (बडादशैं)", "Maha Ashtami (Dashain Holiday)", true, HolidayCategory.FESTIVAL),
        "2083-7-3" to NepaliHoliday("महानवमी (बडादशैं)", "Maha Navami (Dashain Holiday)", true, HolidayCategory.FESTIVAL),
        "2083-7-4" to NepaliHoliday("विजयादशमी (दशैं टीका)", "Vijaya Dashami / Dashain Tika", true, HolidayCategory.FESTIVAL),
        "2083-7-5" to NepaliHoliday("दशैं एकादशी बिदा", "Dashain Ekadashi Holiday", true, HolidayCategory.FESTIVAL),
        "2083-7-23" to NepaliHoliday("लक्ष्मी पूजा (दीपावली)", "Laxmi Puja / Deepawali", true, HolidayCategory.FESTIVAL),
        "2083-7-24" to NepaliHoliday("गोवर्धन पूजा / म्हः पूजा / ने.सं. ११४७", "Govardhan Puja / Mha Puja / Nepal Sambat", true, HolidayCategory.FESTIVAL),
        "2083-7-25" to NepaliHoliday("भाइटीका (तिहार)", "Bhai Tika (Tihar)", true, HolidayCategory.FESTIVAL),
        "2083-7-29" to NepaliHoliday("छठ पर्व", "Chhath Parva", true, HolidayCategory.FESTIVAL),
        "2083-8-8" to NepaliHoliday("उधौली पर्व / योमरी पुन्हि", "Udhauli Parva / Yomari Punhi", true, HolidayCategory.CULTURAL),
        "2083-9-15" to NepaliHoliday("तमु ल्होसार", "Tamu Lhosar", true, HolidayCategory.CULTURAL),
        "2083-9-27" to NepaliHoliday("पृथ्वी जयन्ती (राष्ट्रिय एकता दिवस)", "Prithvi Jayanti / National Unity Day", true, HolidayCategory.NATIONAL),
        "2083-10-1" to NepaliHoliday("माघे संक्रान्ति / माघी पर्व", "Maghe Sankranti / Maghi Parva", true, HolidayCategory.FESTIVAL),
        "2083-10-16" to NepaliHoliday("सहिद दिवस", "Martyrs' Day", true, HolidayCategory.NATIONAL),
        "2083-10-25" to NepaliHoliday("सोनाम ल्होसार", "Sonam Lhosar", true, HolidayCategory.CULTURAL),
        "2083-11-7" to NepaliHoliday("राष्ट्रिय प्रजातन्त्र दिवस", "National Democracy Day", true, HolidayCategory.NATIONAL),
        "2083-11-23" to NepaliHoliday("महाशिवरात्रि", "Maha Shivaratri", true, HolidayCategory.FESTIVAL),
        "2083-11-24" to NepaliHoliday("अन्तर्राष्ट्रिय महिला दिवस", "International Women's Day", true, HolidayCategory.NATIONAL),
        "2083-11-25" to NepaliHoliday("ग्याल्पो ल्होसार", "Gyalpo Lhosar", true, HolidayCategory.CULTURAL),
        "2083-12-3" to NepaliHoliday("रामनवमी", "Ram Nawami", true, HolidayCategory.FESTIVAL),
        "2083-12-8" to NepaliHoliday("फागु पूर्णिमा (होली)", "Fagu Purnima (Holi)", true, HolidayCategory.FESTIVAL),
        "2083-12-23" to NepaliHoliday("घोडे जात्रा", "Ghode Jatra (Kathmandu Valley)", true, HolidayCategory.CULTURAL),

        // ===== 2084 BS (2027-2028 AD) =====
        "2084-1-1" to NepaliHoliday("नयाँ वर्ष २०८४", "Nepali New Year 2084", true, HolidayCategory.NATIONAL),
        "2084-1-7" to NepaliHoliday("बुद्ध जयन्ती / उभौली पर्व", "Buddha Jayanti / Ubhauli Parva", true, HolidayCategory.FESTIVAL),
        "2084-1-11" to NepaliHoliday("लोकतन्त्र दिवस", "Loktantra Diwas", false, HolidayCategory.NATIONAL),
        "2084-1-18" to NepaliHoliday("अन्तर्राष्ट्रिय श्रमिक दिवस", "International Labour Day (May 1)", true, HolidayCategory.NATIONAL),
        "2084-2-15" to NepaliHoliday("गणतन्त्र दिवस", "Republic Day", true, HolidayCategory.NATIONAL),
        "2084-4-32" to NepaliHoliday("जनै पूर्णिमा / रक्षाबन्धन", "Janai Purnima / Raksha Bandhan", true, HolidayCategory.FESTIVAL),
        "2084-5-1" to NepaliHoliday("गाईजात्रा", "Gai Jatra (Kathmandu Valley)", true, HolidayCategory.CULTURAL),
        "2084-5-8" to NepaliHoliday("श्रीकृष्ण जन्माष्टमी", "Shree Krishna Janmashtami", true, HolidayCategory.FESTIVAL),
        "2084-5-17" to NepaliHoliday("हरितालिका तीज", "Haritalika Teej (Women Holiday)", true, HolidayCategory.FESTIVAL),
        "2084-5-28" to NepaliHoliday("इन्द्रजात्रा", "Indra Jatra (Kathmandu Valley)", true, HolidayCategory.CULTURAL),
        "2084-6-3" to NepaliHoliday("संविधान दिवस", "Constitution Day", true, HolidayCategory.NATIONAL),
        "2084-6-13" to NepaliHoliday("घटस्थापना (दशैं सुरु)", "Ghatasthapana (Dashain Begins)", true, HolidayCategory.FESTIVAL),
        "2084-6-19" to NepaliHoliday("फूलपाती (बडादशैं)", "Fulpati (Dashain Holiday)", true, HolidayCategory.FESTIVAL),
        "2084-6-20" to NepaliHoliday("महाअष्टमी (बडादशैं)", "Maha Ashtami (Dashain Holiday)", true, HolidayCategory.FESTIVAL),
        "2084-6-22" to NepaliHoliday("महानवमी (बडादशैं)", "Maha Navami (Dashain Holiday)", true, HolidayCategory.FESTIVAL),
        "2084-6-23" to NepaliHoliday("विजयादशमी (दशैं टीका)", "Vijaya Dashami / Dashain Tika", true, HolidayCategory.FESTIVAL),
        "2084-6-24" to NepaliHoliday("दशैं एकादशी बिदा", "Dashain Ekadashi Holiday", true, HolidayCategory.FESTIVAL),
        "2084-7-12" to NepaliHoliday("लक्ष्मी पूजा (दीपावली)", "Laxmi Puja / Deepawali", true, HolidayCategory.FESTIVAL),
        "2084-7-13" to NepaliHoliday("गोवर्धन पूजा / म्हः पूजा / ने.सं. ११४८", "Govardhan Puja / Mha Puja / Nepal Sambat", true, HolidayCategory.FESTIVAL),
        "2084-7-14" to NepaliHoliday("भाइटीका (तिहार)", "Bhai Tika (Tihar)", true, HolidayCategory.FESTIVAL),
        "2084-7-18" to NepaliHoliday("छठ पर्व", "Chhath Parva", true, HolidayCategory.FESTIVAL),
        "2084-8-27" to NepaliHoliday("उधौली पर्व / योमरी पुन्हि", "Udhauli Parva / Yomari Punhi", true, HolidayCategory.CULTURAL),
        "2084-9-15" to NepaliHoliday("तमु ल्होसार", "Tamu Lhosar", true, HolidayCategory.CULTURAL),
        "2084-9-27" to NepaliHoliday("पृथ्वी जयन्ती (राष्ट्रिय एकता दिवस)", "Prithvi Jayanti / National Unity Day", true, HolidayCategory.NATIONAL),
        "2084-10-1" to NepaliHoliday("माघे संक्रान्ति / माघी पर्व", "Maghe Sankranti / Maghi Parva", true, HolidayCategory.FESTIVAL),
        "2084-10-14" to NepaliHoliday("सोनाम ल्होसार", "Sonam Lhosar", true, HolidayCategory.CULTURAL),
        "2084-10-16" to NepaliHoliday("सहिद दिवस", "Martyrs' Day", true, HolidayCategory.NATIONAL),
        "2084-11-7" to NepaliHoliday("राष्ट्रिय प्रजातन्त्र दिवस", "National Democracy Day", true, HolidayCategory.NATIONAL),
        "2084-11-11" to NepaliHoliday("महाशिवरात्रि", "Maha Shivaratri", true, HolidayCategory.FESTIVAL),
        "2084-11-13" to NepaliHoliday("ग्याल्पो ल्होसार", "Gyalpo Lhosar", true, HolidayCategory.CULTURAL),
        "2084-11-24" to NepaliHoliday("अन्तर्राष्ट्रिय महिला दिवस", "International Women's Day (Mar 8)", true, HolidayCategory.NATIONAL),
        "2084-11-27" to NepaliHoliday("फागु पूर्णिमा (होली)", "Fagu Purnima (Holi)", true, HolidayCategory.FESTIVAL),
        "2084-12-13" to NepaliHoliday("घोडे जात्रा", "Ghode Jatra (Kathmandu Valley)", true, HolidayCategory.CULTURAL),
        "2084-12-22" to NepaliHoliday("रामनवमी", "Ram Nawami", true, HolidayCategory.FESTIVAL),

        // ===== 2085 BS (2028-2029 AD) =====
        "2085-1-1" to NepaliHoliday("नयाँ वर्ष २०८५", "Nepali New Year 2085", true, HolidayCategory.NATIONAL),
        "2085-1-11" to NepaliHoliday("लोकतन्त्र दिवस", "Loktantra Diwas", false, HolidayCategory.NATIONAL),
        "2085-1-19" to NepaliHoliday("अन्तर्राष्ट्रिय श्रमिक दिवस", "International Labour Day (May 1)", true, HolidayCategory.NATIONAL),
        "2085-1-25" to NepaliHoliday("बुद्ध जयन्ती / उभौली पर्व", "Buddha Jayanti / Ubhauli Parva", true, HolidayCategory.FESTIVAL),
        "2085-2-15" to NepaliHoliday("गणतन्त्र दिवस", "Republic Day", true, HolidayCategory.NATIONAL),
        "2085-4-20" to NepaliHoliday("जनै पूर्णिमा / रक्षाबन्धन", "Janai Purnima / Raksha Bandhan", true, HolidayCategory.FESTIVAL),
        "2085-4-21" to NepaliHoliday("गाईजात्रा", "Gai Jatra (Kathmandu Valley)", true, HolidayCategory.CULTURAL),
        "2085-5-16" to NepaliHoliday("हरितालिका तीज", "Haritalika Teej (Women Holiday)", true, HolidayCategory.FESTIVAL),
        "2085-5-27" to NepaliHoliday("श्रीकृष्ण जन्माष्टमी", "Shree Krishna Janmashtami", true, HolidayCategory.FESTIVAL),
        "2085-6-3" to NepaliHoliday("घटस्थापना तथा संविधान दिवस", "Ghatasthapana & Constitution Day", true, HolidayCategory.NATIONAL),
        "2085-6-9" to NepaliHoliday("फूलपाती (बडादशैं)", "Fulpati (Dashain Holiday)", true, HolidayCategory.FESTIVAL),
        "2085-6-10" to NepaliHoliday("महाअष्टमी (बडादशैं)", "Maha Ashtami (Dashain Holiday)", true, HolidayCategory.FESTIVAL),
        "2085-6-11" to NepaliHoliday("महानवमी (बडादशैं)", "Maha Navami (Dashain Holiday)", true, HolidayCategory.FESTIVAL),
        "2085-6-12" to NepaliHoliday("विजयादशमी (दशैं टीका)", "Vijaya Dashami / Dashain Tika", true, HolidayCategory.FESTIVAL),
        "2085-6-13" to NepaliHoliday("दशैं एकादशी बिदा", "Dashain Ekadashi Holiday", true, HolidayCategory.FESTIVAL),
        "2085-7-2" to NepaliHoliday("लक्ष्मी पूजा (दीपावली)", "Laxmi Puja / Deepawali", true, HolidayCategory.FESTIVAL),
        "2085-7-3" to NepaliHoliday("भाइटीका / म्हः पूजा / ने.सं. ११४९", "Bhai Tika / Mha Puja / Nepal Sambat", true, HolidayCategory.FESTIVAL),
        "2085-7-7" to NepaliHoliday("छठ पर्व", "Chhath Parva", true, HolidayCategory.FESTIVAL),
        "2085-8-17" to NepaliHoliday("उधौली पर्व / योमरी पुन्हि", "Udhauli Parva / Yomari Punhi", true, HolidayCategory.CULTURAL),
        "2085-9-15" to NepaliHoliday("तमु ल्होसार", "Tamu Lhosar", true, HolidayCategory.CULTURAL),
        "2085-9-27" to NepaliHoliday("पृथ्वी जयन्ती (राष्ट्रिय एकता दिवस)", "Prithvi Jayanti / National Unity Day", true, HolidayCategory.NATIONAL),
        "2085-10-1" to NepaliHoliday("माघे संक्रान्ति / माघी पर्व", "Maghe Sankranti / Maghi Parva", true, HolidayCategory.FESTIVAL),
        "2085-10-16" to NepaliHoliday("सहिद दिवस", "Martyrs' Day", true, HolidayCategory.NATIONAL),
        "2085-11-2" to NepaliHoliday("सोनाम ल्होसार", "Sonam Lhosar", true, HolidayCategory.CULTURAL),
        "2085-11-7" to NepaliHoliday("राष्ट्रिय प्रजातन्त्र दिवस", "National Democracy Day", true, HolidayCategory.NATIONAL),
        "2085-11-16" to NepaliHoliday("फागु पूर्णिमा (होली)", "Fagu Purnima (Holi)", true, HolidayCategory.FESTIVAL),
        "2085-11-25" to NepaliHoliday("अन्तर्राष्ट्रिय महिला दिवस", "International Women's Day (Mar 8)", true, HolidayCategory.NATIONAL),
        "2085-11-29" to NepaliHoliday("महाशिवरात्रि", "Maha Shivaratri", true, HolidayCategory.FESTIVAL),
        "2085-12-1" to NepaliHoliday("घोडे जात्रा", "Ghode Jatra (Kathmandu Valley)", true, HolidayCategory.CULTURAL),
        "2085-12-10" to NepaliHoliday("रामनवमी", "Ram Nawami", true, HolidayCategory.FESTIVAL)
    )

    private val INTERNATIONAL_DAYS: Map<String, InternationalDay> = mapOf(
        "1-1" to InternationalDay("अन्तर्राष्ट्रिय नयाँ वर्ष", "International New Year's Day"),
        "1-24" to InternationalDay("अन्तर्राष्ट्रिय शिक्षा दिवस", "International Day of Education"),
        "2-4" to InternationalDay("विश्व क्यान्सर दिवस", "World Cancer Day"),
        "2-14" to InternationalDay("प्रणय दिवस", "Valentine's Day"),
        "2-21" to InternationalDay("अन्तर्राष्ट्रिय मातृभाषा दिवस", "International Mother Language Day"),
        "3-8" to InternationalDay("अन्तर्राष्ट्रिय महिला दिवस", "International Women's Day"),
        "3-21" to InternationalDay("अन्तर्राष्ट्रिय वन दिवस", "International Day of Forests"),
        "3-22" to InternationalDay("विश्व पानी दिवस", "World Water Day"),
        "4-7" to InternationalDay("विश्व स्वास्थ्य दिवस", "World Health Day"),
        "4-22" to InternationalDay("विश्व पृथ्वी दिवस", "Earth Day"),
        "5-1" to InternationalDay("अन्तर्राष्ट्रिय श्रमिक (मजदुर) दिवस", "International Labour Day (May Day)"),
        "5-3" to InternationalDay("विश्व प्रेस स्वतन्त्रता दिवस", "World Press Freedom Day"),
        "5-8" to InternationalDay("विश्व रेडक्रस दिवस", "World Red Cross Day"),
        "5-15" to InternationalDay("अन्तर्राष्ट्रिय परिवार दिवस", "International Day of Families"),
        "5-31" to InternationalDay("विश्व धुम्रपानरहित दिवस", "World No Tobacco Day"),
        "6-5" to InternationalDay("विश्व वातावरण दिवस", "World Environment Day"),
        "6-14" to InternationalDay("विश्व रक्तदाता दिवस", "World Blood Donor Day"),
        "6-21" to InternationalDay("अन्तर्राष्ट्रिय योग दिवस", "International Yoga Day"),
        "7-11" to InternationalDay("विश्व जनसंख्या दिवस", "World Population Day"),
        "8-9" to InternationalDay("विश्व आदिवासी दिवस", "International Day of the World's Indigenous Peoples"),
        "8-12" to InternationalDay("अन्तर्राष्ट्रिय युवा दिवस", "International Youth Day"),
        "9-8" to InternationalDay("अन्तर्राष्ट्रिय साक्षरता दिवस", "International Literacy Day"),
        "9-15" to InternationalDay("अन्तर्राष्ट्रिय प्रजातन्त्र दिवस", "International Day of Democracy"),
        "9-21" to InternationalDay("अन्तर्राष्ट्रिय शान्ति दिवस", "International Day of Peace"),
        "9-27" to InternationalDay("विश्व पर्यटन दिवस", "World Tourism Day"),
        "10-1" to InternationalDay("अन्तर्राष्ट्रिय ज्येष्ठ नागरिक दिवस", "International Day of Older Persons"),
        "10-2" to InternationalDay("अन्तर्राष्ट्रिय अहिंसा दिवस", "International Day of Non-Violence"),
        "10-5" to InternationalDay("विश्व शिक्षक दिवस", "World Teachers' Day"),
        "10-10" to InternationalDay("विश्व मानसिक स्वास्थ्य दिवस", "World Mental Health Day"),
        "10-16" to InternationalDay("विश्व खाद्य दिवस", "World Food Day"),
        "10-24" to InternationalDay("संयुक्त राष्ट्रसंघ दिवस", "United Nations Day"),
        "11-14" to InternationalDay("विश्व मधुमेह दिवस", "World Diabetes Day"),
        "11-20" to InternationalDay("विश्व बाल दिवस", "World Children's Day"),
        "12-1" to InternationalDay("विश्व एड्स दिवस", "World AIDS Day"),
        "12-3" to InternationalDay("अन्तर्राष्ट्रिय अपाङ्गता दिवस", "International Day of Persons with Disabilities"),
        "12-10" to InternationalDay("अन्तर्राष्ट्रिय मानव अधिकार दिवस", "Human Rights Day"),
        "12-25" to InternationalDay("क्रिसमस डे", "Christmas Day")
    )

    fun getInternationalDay(ad: AdDate): InternationalDay? {
        return INTERNATIONAL_DAYS["${ad.month}-${ad.day}"]
    }

    fun getHoliday(bs: BsDate, ad: AdDate? = null): NepaliHoliday? {
        BS_HOLIDAYS["${bs.year}-${bs.month}-${bs.day}"]?.let { return it }
        return when {
            bs.month == 1 && bs.day == 1 -> NepaliHoliday("नयाँ वर्ष", "Nepali New Year", true, HolidayCategory.NATIONAL)
            bs.month == 2 && bs.day == 15 -> NepaliHoliday("गणतन्त्र दिवस", "Republic Day", true, HolidayCategory.NATIONAL)
            bs.month == 6 && bs.day == 3 -> NepaliHoliday("संविधान दिवस", "Constitution Day", true, HolidayCategory.NATIONAL)
            bs.month == 9 && bs.day == 27 -> NepaliHoliday("पृथ्वी जयन्ती", "Prithvi Jayanti", true, HolidayCategory.NATIONAL)
            bs.month == 10 && bs.day == 1 -> NepaliHoliday("माघे संक्रान्ति", "Maghe Sankranti", true, HolidayCategory.FESTIVAL)
            bs.month == 10 && bs.day == 16 -> NepaliHoliday("सहिद दिवस", "Martyrs' Day", true, HolidayCategory.NATIONAL)
            bs.month == 11 && bs.day == 7 -> NepaliHoliday("प्रजातन्त्र दिवस", "Democracy Day", true, HolidayCategory.NATIONAL)
            ad != null && ad.month == 12 && ad.day == 25 -> NepaliHoliday("क्रिसमस डे", "Christmas Day", true, HolidayCategory.CULTURAL)
            ad != null && ad.month == 5 && ad.day == 1 -> NepaliHoliday("अन्तर्राष्ट्रिय श्रमिक दिवस", "International Labour Day", true, HolidayCategory.NATIONAL)
            ad != null && ad.month == 3 && ad.day == 8 -> NepaliHoliday("अन्तर्राष्ट्रिय महिला दिवस", "International Women's Day", true, HolidayCategory.NATIONAL)
            else -> null
        }
    }
}
