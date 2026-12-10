package com.purnapatro.app.data.jyotish

data class NepalDistrict(
    val nameNp: String,
    val nameEn: String,
    val lat: Double,
    val lon: Double
)

object NepalDistricts {
    val ALL_77: List<NepalDistrict> = listOf(
        // Bagmati Province (13)
        NepalDistrict("काठमाडौं", "Kathmandu", 27.7172, 85.3240),
        NepalDistrict("ललितपुर", "Lalitpur", 27.6644, 85.3188),
        NepalDistrict("भक्तपुर", "Bhaktapur", 27.6710, 85.4298),
        NepalDistrict("चितवन", "Chitwan", 27.5291, 84.3542),
        NepalDistrict("मकवानपुर", "Makwanpur", 27.4287, 85.0322),
        NepalDistrict("धादिङ", "Dhading", 27.9114, 84.9044),
        NepalDistrict("काभ्रेपलाञ्चोक", "Kavrepalanchok", 27.6249, 85.5523),
        NepalDistrict("नुवाकोट", "Nuwakot", 27.9175, 85.1642),
        NepalDistrict("रसुवा", "Rasuwa", 28.1069, 85.2912),
        NepalDistrict("सिन्धुपाल्चोक", "Sindhupalchok", 27.9512, 85.6846),
        NepalDistrict("दोलखा", "Dolakha", 27.6783, 86.0772),
        NepalDistrict("रामेछाप", "Ramechhap", 27.3256, 86.0877),
        NepalDistrict("सिन्धुली", "Sindhuli", 27.2569, 85.9711),

        // Koshi Province (14)
        NepalDistrict("मोरङ", "Morang", 26.4525, 87.2718),
        NepalDistrict("सुनसरी", "Sunsari", 26.6637, 87.2797),
        NepalDistrict("झापा", "Jhapa", 26.6453, 87.9912),
        NepalDistrict("इलाम", "Ilam", 26.9112, 87.9261),
        NepalDistrict("पाँचथर", "Panchthar", 27.1436, 87.7656),
        NepalDistrict("ताप्लेजुङ", "Taplejung", 27.3536, 87.6675),
        NepalDistrict("धनकुटा", "Dhankuta", 26.9833, 87.3333),
        NepalDistrict("तेह्रथुम", "Terhathum", 27.1257, 87.5511),
        NepalDistrict("संखुवासभा", "Sankhuwasabha", 27.3765, 87.2039),
        NepalDistrict("भोजपुर", "Bhojpur", 27.1715, 87.0493),
        NepalDistrict("खोटाङ", "Khotang", 27.2104, 86.7924),
        NepalDistrict("ओखलढुङ्गा", "Okhaldhunga", 27.3125, 86.5042),
        NepalDistrict("सोलुखुम्बु", "Solukhumbu", 27.5150, 86.5858),
        NepalDistrict("उदयपुर", "Udayapur", 26.7918, 86.6990),

        // Madhesh Province (8)
        NepalDistrict("सप्तरी", "Saptari", 26.5419, 86.7460),
        NepalDistrict("सिराहा", "Siraha", 26.6540, 86.2089),
        NepalDistrict("धनुषा", "Dhanusha", 26.7271, 85.9407),
        NepalDistrict("महोत्तरी", "Mahottari", 26.6471, 85.8007),
        NepalDistrict("सर्लाही", "Sarlahi", 26.8639, 85.5612),
        NepalDistrict("रौतहट", "Rautahat", 26.7644, 85.2784),
        NepalDistrict("बारा", "Bara", 27.0372, 85.0044),
        NepalDistrict("पर्सा", "Parsa", 27.0104, 84.8770),

        // Gandaki Province (11)
        NepalDistrict("कास्की", "Kaski (Pokhara)", 28.2096, 83.9856),
        NepalDistrict("गोरखा", "Gorkha", 28.0000, 84.6333),
        NepalDistrict("लमजुङ", "Lamjung", 28.2333, 84.3833),
        NepalDistrict("तनहुँ", "Tanahun", 27.9756, 84.2650),
        NepalDistrict("स्याङ्जा", "Syangja", 28.0969, 83.8717),
        NepalDistrict("मनाङ", "Manang", 28.6667, 84.0167),
        NepalDistrict("मुस्ताङ", "Mustang", 28.7844, 83.7294),
        NepalDistrict("म्याग्दी", "Myagdi", 28.3447, 83.5625),
        NepalDistrict("पर्वत", "Parbat", 28.2233, 83.6797),
        NepalDistrict("बागलुङ", "Baglung", 28.2719, 83.5898),
        NepalDistrict("नवलपुर (पूर्वी)", "Nawalparasi (East)", 27.6461, 84.1225),

        // Lumbini Province (12)
        NepalDistrict("रुपन्देही", "Rupandehi (Butwal)", 27.6866, 83.4323),
        NepalDistrict("कपिलवस्तु", "Kapilvastu", 27.5484, 83.0537),
        NepalDistrict("परासी (पश्चिमी)", "Parasi (Nawalparasi West)", 27.5300, 83.6700),
        NepalDistrict("पाल्पा", "Palpa", 27.8686, 83.5467),
        NepalDistrict("अर्घाखाँची", "Arghakhanchi", 27.9689, 83.1339),
        NepalDistrict("गुल्मी", "Gulmi", 28.0672, 83.2558),
        NepalDistrict("प्यूठान", "Pyuthan", 28.0972, 82.8744),
        NepalDistrict("रोल्पा", "Rolpa", 28.3086, 82.6514),
        NepalDistrict("पूर्वी रुकुम", "Rukum (East)", 28.6131, 82.6186),
        NepalDistrict("दाङ", "Dang", 28.0374, 82.4879),
        NepalDistrict("बाँके", "Banke (Nepalgunj)", 28.0500, 81.6167),
        NepalDistrict("बर्दिया", "Bardiya", 28.3106, 81.3358),

        // Karnali Province (10)
        NepalDistrict("सुर्खेत", "Surkhet", 28.6000, 81.6333),
        NepalDistrict("दैलेख", "Dailekh", 28.8442, 81.7103),
        NepalDistrict("जाजरकोट", "Jajarkot", 28.7000, 82.1981),
        NepalDistrict("पश्चिम रुकुम", "Rukum (West)", 28.6347, 82.4733),
        NepalDistrict("सल्यान", "Salyan", 28.3750, 82.1619),
        NepalDistrict("जुम्ला", "Jumla", 29.2747, 82.1838),
        NepalDistrict("कालिकोट", "Kalikot", 29.1525, 81.6175),
        NepalDistrict("मुगु", "Mugu", 29.5469, 82.1408),
        NepalDistrict("हुम्ला", "Humla", 29.9694, 81.8256),
        NepalDistrict("डोल्पा", "Dolpa", 28.9936, 82.8975),

        // Sudurpashchim Province (9)
        NepalDistrict("कैलाली", "Kailali (Dhangadhi)", 28.6850, 80.6216),
        NepalDistrict("कञ्चनपुर", "Kanchanpur", 28.9639, 80.1772),
        NepalDistrict("डोटी", "Doti", 29.2672, 80.9350),
        NepalDistrict("अछाम", "Achham", 29.1153, 81.2581),
        NepalDistrict("बाजुरा", "Bajura", 29.4606, 81.4728),
        NepalDistrict("बझाङ", "Bajhang", 29.5553, 81.1942),
        NepalDistrict("डडेल्धुरा", "Dadeldhura", 29.2986, 80.5836),
        NepalDistrict("बैतडी", "Baitadi", 29.5389, 80.4189),
        NepalDistrict("दार्चुला", "Darchula", 29.8478, 80.5419)
    )
}
