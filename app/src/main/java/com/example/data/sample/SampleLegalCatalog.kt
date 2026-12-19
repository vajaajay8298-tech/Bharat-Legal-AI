package com.example.data.sample

import com.example.data.model.AmendmentRecord
import com.example.data.model.JurisdictionEntry
import com.example.data.model.JurisdictionType
import com.example.data.model.LegalCategory
import com.example.data.model.LegalDocument

object SampleLegalCatalog {

    // All 28 States + 8 Union Territories of India (36 Jurisdictions)
    val statesAndUnionTerritories: List<JurisdictionEntry> = listOf(
        JurisdictionEntry("state_ap", "Andhra Pradesh", "आंध्र प्रदेश", "આંધ્ર પ્રદેશ", JurisdictionType.STATE, "Amaravati", "Sample state directory entry"),
        JurisdictionEntry("state_ar", "Arunachal Pradesh", "अरुणाचल प्रदेश", "અરુણાચલ પ્રદેશ", JurisdictionType.STATE, "Itanagar", "Sample state directory entry"),
        JurisdictionEntry("state_as", "Assam", "असम", "આસામ", JurisdictionType.STATE, "Dispur", "Sample state directory entry"),
        JurisdictionEntry("state_br", "Bihar", "बिहार", "બિહાર", JurisdictionType.STATE, "Patna", "Sample state directory entry"),
        JurisdictionEntry("state_cg", "Chhattisgarh", "छत्तीसगढ़", "છત્તીસગઢ", JurisdictionType.STATE, "Raipur", "Sample state directory entry"),
        JurisdictionEntry("state_ga", "Goa", "गोवा", "ગોવા", JurisdictionType.STATE, "Panaji", "Sample state directory entry"),
        JurisdictionEntry("state_gj", "Gujarat", "गुजरात", "ગુજરાત", JurisdictionType.STATE, "Gandhinagar", "Includes sample state entries"),
        JurisdictionEntry("state_hr", "Haryana", "हरियाणा", "હરિયાણા", JurisdictionType.STATE, "Chandigarh", "Sample state directory entry"),
        JurisdictionEntry("state_hp", "Himachal Pradesh", "हिमाचल प्रदेश", "હિમાચલ પ્રદેશ", JurisdictionType.STATE, "Shimla", "Sample state directory entry"),
        JurisdictionEntry("state_jh", "Jharkhand", "झारखंड", "ઝારખંડ", JurisdictionType.STATE, "Ranchi", "Sample state directory entry"),
        JurisdictionEntry("state_ka", "Karnataka", "कर्नाटक", "કર્ણાટક", JurisdictionType.STATE, "Bengaluru", "Includes sample state entries"),
        JurisdictionEntry("state_kl", "Kerala", "केरल", "કેરળ", JurisdictionType.STATE, "Thiruvananthapuram", "Sample state directory entry"),
        JurisdictionEntry("state_mp", "Madhya Pradesh", "मध्य प्रदेश", "મધ્ય પ્રદેશ", JurisdictionType.STATE, "Bhopal", "Sample state directory entry"),
        JurisdictionEntry("state_mh", "Maharashtra", "महाराष्ट्र", "મહારાષ્ટ્ર", JurisdictionType.STATE, "Mumbai", "Includes sample state entries"),
        JurisdictionEntry("state_mn", "Manipur", "मणिपुर", "મણિપુર", JurisdictionType.STATE, "Imphal", "Sample state directory entry"),
        JurisdictionEntry("state_ml", "Meghalaya", "मेघालय", "મેઘાલય", JurisdictionType.STATE, "Shillong", "Sample state directory entry"),
        JurisdictionEntry("state_mz", "Mizoram", "मिजोरम", "મિઝોરમ", JurisdictionType.STATE, "Aizawl", "Sample state directory entry"),
        JurisdictionEntry("state_nl", "Nagaland", "नागालैंड", "નાગાલેન્ડ", JurisdictionType.STATE, "Kohima", "Sample state directory entry"),
        JurisdictionEntry("state_od", "Odisha", "ओडिशा", "ઓડિશા", JurisdictionType.STATE, "Bhubaneswar", "Sample state directory entry"),
        JurisdictionEntry("state_pb", "Punjab", "पंजाब", "પંજાબ", JurisdictionType.STATE, "Chandigarh", "Sample state directory entry"),
        JurisdictionEntry("state_rj", "Rajasthan", "राजस्थान", "રાજસ્થાન", JurisdictionType.STATE, "Jaipur", "Sample state directory entry"),
        JurisdictionEntry("state_sk", "Sikkim", "सिक्किम", "સિક્કિમ", JurisdictionType.STATE, "Gangtok", "Sample state directory entry"),
        JurisdictionEntry("state_tn", "Tamil Nadu", "तमिलनाडु", "તમિલનાડુ", JurisdictionType.STATE, "Chennai", "Includes sample state entries"),
        JurisdictionEntry("state_tg", "Telangana", "तेलंगाना", "તેલંગાણા", JurisdictionType.STATE, "Hyderabad", "Sample state directory entry"),
        JurisdictionEntry("state_tr", "Tripura", "त्रिपुरा", "ત્રિપુરા", JurisdictionType.STATE, "Agartala", "Sample state directory entry"),
        JurisdictionEntry("state_up", "Uttar Pradesh", "उत्तर प्रदेश", "ઉત્તર પ્રદેશ", JurisdictionType.STATE, "Lucknow", "Includes sample state entries"),
        JurisdictionEntry("state_uk", "Uttarakhand", "उत्तराखंड", "ઉત્તરાખંડ", JurisdictionType.STATE, "Dehradun", "Sample state directory entry"),
        JurisdictionEntry("state_wb", "West Bengal", "पश्चिम बंगाल", "પશ્ચિમ બંગાળ", JurisdictionType.STATE, "Kolkata", "Sample state directory entry"),
        // 8 Union Territories
        JurisdictionEntry("ut_an", "Andaman & Nicobar Islands", "अंडमान और निकोबार द्वीप समूह", "આંદામાન અને નિકોબાર ટાપુઓ", JurisdictionType.UNION_TERRITORY, "Sri Vijaya Puram", "Sample UT directory entry"),
        JurisdictionEntry("ut_ch", "Chandigarh", "चंडीगढ़", "ચંદીગઢ", JurisdictionType.UNION_TERRITORY, "Chandigarh", "Sample UT directory entry"),
        JurisdictionEntry("ut_dn", "Dadra & Nagar Haveli and Daman & Diu", "दादरा और नगर हवेली और दमन और दीव", "દાદરા અને નગર હવેલી અને દમણ અને દીવ", JurisdictionType.UNION_TERRITORY, "Daman", "Sample UT directory entry"),
        JurisdictionEntry("ut_dl", "Delhi (NCT)", "दिल्ली (राष्ट्रीय राजधानी क्षेत्र)", "દિલ્હી (NCT)", JurisdictionType.UNION_TERRITORY, "New Delhi", "Includes sample NCT entries"),
        JurisdictionEntry("ut_jk", "Jammu & Kashmir", "जम्मू और कश्मीर", "જમ્મુ અને કાશ્મીર", JurisdictionType.UNION_TERRITORY, "Srinagar / Jammu", "Sample UT directory entry"),
        JurisdictionEntry("ut_la", "Ladakh", "लद्दाख", "લદાખ", JurisdictionType.UNION_TERRITORY, "Leh", "Sample UT directory entry"),
        JurisdictionEntry("ut_ld", "Lakshadweep", "लक्षद्वीप", "લક્ષદ્વીપ", JurisdictionType.UNION_TERRITORY, "Kavaratti", "Sample UT directory entry"),
        JurisdictionEntry("ut_py", "Puducherry", "पुदुचेरी", "પુડુચેરી", JurisdictionType.UNION_TERRITORY, "Puducherry", "Sample UT directory entry")
    )

    // All 25 High Courts of India
    val highCourts: List<JurisdictionEntry> = listOf(
        JurisdictionEntry("hc_allahabad", "Allahabad High Court", "इलाहाबाद उच्च न्यायालय", "અલાહાબાદ હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Prayagraj", "Jurisdiction: Uttar Pradesh"),
        JurisdictionEntry("hc_ap", "Andhra Pradesh High Court", "आंध्र प्रदेश उच्च न्यायालय", "આંધ્ર પ્રદેશ હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Amaravati", "Jurisdiction: Andhra Pradesh"),
        JurisdictionEntry("hc_bombay", "Bombay High Court", "बॉम्बे उच्च न्यायालय", "બોમ્બે હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Mumbai", "Jurisdiction: Maharashtra, Goa, DNH & DD"),
        JurisdictionEntry("hc_calcutta", "Calcutta High Court", "कलकत्ता उच्च न्यायालय", "કલકત્તા હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Kolkata", "Jurisdiction: West Bengal & A&N Islands"),
        JurisdictionEntry("hc_chhattisgarh", "Chhattisgarh High Court", "छत्तीसगढ़ उच्च न्यायालय", "છત્તીસગઢ હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Bilaspur", "Jurisdiction: Chhattisgarh"),
        JurisdictionEntry("hc_delhi", "Delhi High Court", "दिल्ली उच्च न्यायालय", "દિલ્હી હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "New Delhi", "Jurisdiction: NCT of Delhi"),
        JurisdictionEntry("hc_gauhati", "Gauhati High Court", "गुवाहाटी उच्च न्यायालय", "ગુવાહાટી હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Guwahati", "Jurisdiction: Assam, Nagaland, Mizoram, Arunachal Pradesh"),
        JurisdictionEntry("hc_gujarat", "Gujarat High Court", "गुजरात उच्च न्यायालय", "ગુજરાત હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Ahmedabad", "Jurisdiction: Gujarat"),
        JurisdictionEntry("hc_hp", "Himachal Pradesh High Court", "हिमाचल प्रदेश उच्च न्यायालय", "હિમાચલ પ્રદેશ હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Shimla", "Jurisdiction: Himachal Pradesh"),
        JurisdictionEntry("hc_jk", "High Court of J&K and Ladakh", "जम्मू-कश्मीर एवं लद्दाख उच्च न्यायालय", "જમ્મુ-કાશ્મીર અને લદાખ હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Srinagar / Jammu", "Jurisdiction: Jammu & Kashmir, Ladakh"),
        JurisdictionEntry("hc_jharkhand", "Jharkhand High Court", "झारखंड उच्च न्यायालय", "ઝારખંડ હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Ranchi", "Jurisdiction: Jharkhand"),
        JurisdictionEntry("hc_karnataka", "Karnataka High Court", "कर्नाटक उच्च न्यायालय", "કર્ણાટક હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Bengaluru", "Jurisdiction: Karnataka"),
        JurisdictionEntry("hc_kerala", "Kerala High Court", "केरल उच्च न्यायालय", "કેરળ હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Ernakulam (Kochi)", "Jurisdiction: Kerala & Lakshadweep"),
        JurisdictionEntry("hc_mp", "Madhya Pradesh High Court", "मध्य प्रदेश उच्च न्यायालय", "મધ્ય પ્રદેશ હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Jabalpur", "Jurisdiction: Madhya Pradesh"),
        JurisdictionEntry("hc_madras", "Madras High Court", "मद्रास उच्च न्यायालय", "મદ્રાસ હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Chennai", "Jurisdiction: Tamil Nadu & Puducherry"),
        JurisdictionEntry("hc_manipur", "Manipur High Court", "मणिपुर उच्च न्यायालय", "મણિપુર હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Imphal", "Jurisdiction: Manipur"),
        JurisdictionEntry("hc_meghalaya", "Meghalaya High Court", "मेघालय उच्च न्यायालय", "મેઘાલય હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Shillong", "Jurisdiction: Meghalaya"),
        JurisdictionEntry("hc_orissa", "Orissa High Court", "उड़ीसा उच्च न्यायालय", "ઓડિશા હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Cuttack", "Jurisdiction: Odisha"),
        JurisdictionEntry("hc_patna", "Patna High Court", "पटना उच्च न्यायालय", "પટના હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Patna", "Jurisdiction: Bihar"),
        JurisdictionEntry("hc_punjab_haryana", "Punjab & Haryana High Court", "पंजाब और हरियाणा उच्च न्यायालय", "પંજાબ અને હરિયાણા હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Chandigarh", "Jurisdiction: Punjab, Haryana & Chandigarh"),
        JurisdictionEntry("hc_rajasthan", "Rajasthan High Court", "राजस्थान उच्च न्यायालय", "રાજસ્થાન હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Jodhpur", "Jurisdiction: Rajasthan"),
        JurisdictionEntry("hc_sikkim", "Sikkim High Court", "सिक्किम उच्च न्यायालय", "સિક્કિમ હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Gangtok", "Jurisdiction: Sikkim"),
        JurisdictionEntry("hc_telangana", "Telangana High Court", "तेलंगाना उच्च न्यायालय", "તેલંગાણા હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Hyderabad", "Jurisdiction: Telangana"),
        JurisdictionEntry("hc_tripura", "Tripura High Court", "त्रिपुरा उच्च न्यायालय", "ત્રિપુરા હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Agartala", "Jurisdiction: Tripura"),
        JurisdictionEntry("hc_uttarakhand", "Uttarakhand High Court", "उत्तराखंड उच्च न्यायालय", "ઉત્તરાખંડ હાઈકોર્ટ", JurisdictionType.HIGH_COURT, "Nainital", "Jurisdiction: Uttarakhand")
    )

    val otherCourtsAndTribunals: List<JurisdictionEntry> = listOf(
        JurisdictionEntry("oc_district", "District & Sessions Courts", "जिला एवं सत्र न्यायालय", "જિલ્લા અને સેશન્સ કોર્ટ", JurisdictionType.OTHER_COURT, "All Districts", "Civil & Criminal trial courts"),
        JurisdictionEntry("oc_consumer", "Consumer Commissions (NCDRC / SCDRC)", "उपभोक्ता विवाद निवारण आयोग", "ગ્રાહક તકરાર નિવારણ આયોગ", JurisdictionType.OTHER_COURT, "National / State / District", "Consumer Protection Act, 2019"),
        JurisdictionEntry("oc_nclt", "National Company Law Tribunal (NCLT)", "राष्ट्रीय कंपनी विधि अधिकरण", "નેશનલ કંપની લૉ ટ્રિબ્યુનલ", JurisdictionType.OTHER_COURT, "Principal Bench, New Delhi", "Companies Act & IBC 2016"),
        JurisdictionEntry("oc_ngt", "National Green Tribunal (NGT)", "राष्ट्रीय हरित अधिकरण", "નેશનલ ગ્રીન ટ્રિબ્યુનલ", JurisdictionType.OTHER_COURT, "New Delhi & Zonal Benches", "Environmental protection disputes"),
        JurisdictionEntry("oc_cat", "Central Administrative Tribunal (CAT)", "केंद्रीय प्रशासनिक अधिकरण", "સેન્ટ્રલ એડમિનિસ્ટ્રેટિવ ટ્રિબ્યુનલ", JurisdictionType.OTHER_COURT, "New Delhi & Circuit Benches", "Public service matters"),
        JurisdictionEntry("oc_family", "Family Courts", "कुटुम्ब न्यायालय", "ફેમિલી કોર્ટ", JurisdictionType.OTHER_COURT, "District Centers", "Family & matrimonial matters")
    )

    val sampleDocuments: List<LegalDocument> = listOf(
        // --- INDIAN CONSTITUTION ---
        LegalDocument(
            id = "const_preamble",
            category = LegalCategory.CONSTITUTION,
            jurisdictionId = "union",
            jurisdictionName = "Union of India",
            titleEn = "Preamble to the Constitution of India",
            titleHi = "भारतीय संविधान की प्रस्तावना",
            titleGu = "ભારતીય બંધારણનું આમુખ",
            citation = "Constitution of India • Preamble (Adopted 26 Nov 1949)",
            effectiveOrJudgmentDate = "26 Jan 1950 (Amended 1976)",
            summaryEn = "[SAMPLE DATA] Declares India to be a Sovereign, Socialist, Secular, Democratic Republic committed to Justice, Liberty, Equality, and Fraternity.",
            summaryHi = "[नमूना डेटा] भारत को एक संप्रभु, समाजवादी, धर्मनिरपेक्ष, लोकतांत्रिक गणराज्य घोषित करता है जो न्याय, स्वतंत्रता, समानता और बंधुत्व के लिए समर्पित है।",
            summaryGu = "[નમૂના ડેટા] ભારતને ન્યાય, સ્વતંત્રતા, સમાનતા અને બંધુત્વ માટે પ્રતિબદ્ધ સાર્વભૌમ, સમાજવાદી, બિનસાંપ્રદાયિક, લોકશાહી પ્રજાસત્તાક જાહેર કરે છે.",
            fullTextEn = """
                [SAMPLE EDUCATIONAL ENTRY — VERIFY WITH OFFICIAL GAZETTE]
                
                WE, THE PEOPLE OF INDIA, having solemnly resolved to constitute India into a SOVEREIGN, SOCIALIST, SECULAR, DEMOCRATIC REPUBLIC and to secure to all its citizens:
                
                • JUSTICE, social, economic and political;
                • LIBERTY of thought, expression, belief, faith and worship;
                • EQUALITY of status and of opportunity; and to promote among them all
                • FRATERNITY assuring the dignity of the individual and the unity and integrity of the Nation;
                
                IN OUR CONSTITUENT ASSEMBLY this twenty-sixth day of November, 1949, do HEREBY ADOPT, ENACT AND GIVE TO OURSELVES THIS CONSTITUTION.
                
                Note: The words "Socialist", "Secular", and "integrity" were added by the Constitution (Forty-second Amendment) Act, 1976.
            """.trimIndent(),
            fullTextHi = """
                [नमूना शैक्षिक प्रविष्टि — आधिकारिक राजपत्र से सत्यापित करें]
                
                हम, भारत के लोग, भारत को एक संपूर्ण प्रभुत्व-संपन्न, समाजवादी, पंथनिरपेक्ष, लोकतंत्रात्मक गणराज्य बनाने के लिए तथा उसके समस्त नागरिकों को सामाजिक, आर्थिक और राजनीतिक न्याय; विचार, अभिव्यक्ति, विश्वास, धर्म और उपासना की स्वतंत्रता; प्रतिष्ठा और अवसर की समता प्राप्त कराने के लिए तथा उन सब में व्यक्ति की गरिमा और राष्ट्र की एकता और अखंडता सुनिश्चित करने वाली बंधुता बढ़ाने के लिए दृढ़ संकल्प होकर अपनी इस संविधान सभा में आज तारीख 26 नवंबर, 1949 ई. को एतद्द्वारा इस संविधान को अंगीकृत, अधिनियमित और आत्मार्पित करते हैं।
            """.trimIndent(),
            fullTextGu = """
                [નમૂના શૈક્ષણિક નોંધ — સત્તાવાર ગેઝેટ સાથે ચકાસો]
                
                આપણે ભારતના લોકો, ભારતને એક સાર્વભૌમ, સમાજવાદી, બિનસાંપ્રદાયિક, લોકશાહી પ્રજાસત્તાક તરીકે સ્થાપિત કરવાનો અને તેના તમામ નાગરિકોને સામાજિક, આર્થિક અને રાજકીય ન્યાય; વિચાર, અભિવ્યક્તિ, માન્યતા, શ્રદ્ધા અને ઉપાસનાની સ્વતંત્રતા; દરજ્જા અને તકની સમાનતા પ્રાપ્ત કરાવવાનો તથા વ્યક્તિનું ગૌરવ અને રાષ્ટ્રની એકતા અને અખંડિતતા સુનિશ્ચિત કરતું બંધુત્વ વિકસાવવાનો ગંભીર સંકલ્પ કરીને 26 નવેમ્બર, 1949ના રોજ આ બંધારણ અપનાવીએ છીએ.
            """.trimIndent(),
            tags = listOf("Constitution", "Preamble", "Fundamental Values", "Sample")
        ),
        LegalDocument(
            id = "const_art_14",
            category = LegalCategory.CONSTITUTION,
            jurisdictionId = "union",
            jurisdictionName = "Union of India",
            titleEn = "Article 14 — Equality Before Law",
            titleHi = "अनुच्छेद 14 — विधि के समक्ष समता",
            titleGu = "અનુચ્છેદ 14 — કાયદા સમક્ષ સમાનતા",
            citation = "Constitution of India • Part III, Article 14",
            effectiveOrJudgmentDate = "26 Jan 1950",
            summaryEn = "[SAMPLE DATA] Guarantees that the State shall not deny to any person equality before the law or the equal protection of the laws within India.",
            summaryHi = "[नमूना डेटा] राज्य भारत के राज्यक्षेत्र में किसी व्यक्ति को विधि के समक्ष समता से या विधियों के समान संरक्षण से वंचित नहीं करेगा।",
            summaryGu = "[નમૂના ડેટા] રાજ્ય ભારતના પ્રદેશમાં કોઈપણ વ્યક્તિને કાયદા સમક્ષ સમાનતા અથવા કાયદાઓના સમાન રક્ષણથી વંચિત રાખશે નહીં.",
            fullTextEn = """
                [SAMPLE EDUCATIONAL ENTRY]
                
                Article 14: "The State shall not deny to any person equality before the law or the equal protection of the laws within the territory of India."
                
                Key Citizen Takeaways:
                1. Applies to all persons (citizens and non-citizens) within India.
                2. Prohibits arbitrary State action and unreasonable discrimination.
                3. Permits reasonable classification based on intelligible differentia having a rational nexus to the objective sought.
            """.trimIndent(),
            fullTextHi = """
                [नमूना शैक्षिक प्रविष्टि]
                
                अनुच्छेद 14: राज्य, भारत के राज्यक्षेत्र में किसी व्यक्ति को विधि के समक्ष समता से या विधियों के समान संरक्षण से वंचित नहीं करेगा।
                
                प्रमुख बिंदु:
                1. यह अधिकार भारत में सभी व्यक्तियों पर लागू होता है।
                2. राज्य की मनमानी और भेदभावपूर्ण कार्रवाई पर रोक लगाता है।
            """.trimIndent(),
            fullTextGu = """
                [નમૂના શૈક્ષણિક નોંધ]
                
                અનુચ્છેદ 14: રાજ્ય ભારતના પ્રદેશમાં કોઈપણ વ્યક્તિને કાયદા સમક્ષ સમાનતા કે કાયદાના સમાન રક્ષણથી વંચિત રાખશે નહીં.
                
                મુખ્ય મુદ્દા:
                1. ભારતમાં રહેતા તમામ વ્યક્તિઓને લાગુ પડે છે.
                2. મનસ્વી અને ગેરવાજબી ભેદભાવ સામે રક્ષણ આપે છે.
            """.trimIndent(),
            tags = listOf("Article 14", "Equality", "Fundamental Rights")
        ),
        LegalDocument(
            id = "const_art_21",
            category = LegalCategory.CONSTITUTION,
            jurisdictionId = "union",
            jurisdictionName = "Union of India",
            titleEn = "Article 21 — Protection of Life & Personal Liberty",
            titleHi = "अनुच्छेद 21 — प्राण और दैहिक स्वतंत्रता का संरक्षण",
            titleGu = "અનુચ્છેદ 21 — જીવન અને વ્યક્તિગત સ્વતંત્રતાનું રક્ષણ",
            citation = "Constitution of India • Part III, Article 21",
            effectiveOrJudgmentDate = "26 Jan 1950",
            summaryEn = "[SAMPLE DATA] No person shall be deprived of his life or personal liberty except according to procedure established by law.",
            summaryHi = "[नमूना डेटा] किसी व्यक्ति को, उसके प्राण या दैहिक स्वतंत्रता से विधि द्वारा स्थापित प्रक्रिया के अनुसार ही वंचित किया जाएगा, अन्यथा नहीं।",
            summaryGu = "[નમૂના ડેટા] કાયદા દ્વારા સ્થાપિત પ્રક્રિયા સિવાય કોઈપણ વ્યક્તિને તેના જીવન કે વ્યક્તિગત સ્વતંત્રતાથી વંચિત રાખી શકાશે નહીં.",
            fullTextEn = """
                [SAMPLE EDUCATIONAL ENTRY — NOT VERIFIED OFFICIAL LEGAL INFORMATION]
                
                Article 21: "No person shall be deprived of his life or personal liberty except according to procedure established by law."
                
                Clear Distinction — Article 21 vs. Article 21A & Other Provisions:
                • Article 21 protects life and personal liberty for all persons (fair, just, and reasonable procedure, human dignity, privacy, clean environment, livelihood, and speedy trial).
                • Article 21A is a distinct provision inserted by the Constitution (86th Amendment) Act, 2002 guaranteeing free and compulsory education for all children aged 6 to 14 years.
                • Compare with Article 14 (Equality), Article 19 (Six Freedoms for citizens), Article 20 (Protection in respect of conviction for offences), and Article 22 (Protection against arrest and detention).
                
                Official Source Verification: https://www.indiacode.nic.in (verify official constitutional text before legal reliance).
            """.trimIndent(),
            fullTextHi = """
                [नमूना शैक्षिक प्रविष्टि — सत्यापित आधिकारिक कानूनी जानकारी नहीं]
                
                अनुच्छेद 21: किसी व्यक्ति को, उसके प्राण या दैहिक स्वतंत्रता से विधि द्वारा स्थापित प्रक्रिया के अनुसार ही वंचित किया जाएगा, अन्यथा नहीं।
                
                स्पष्ट अंतर — अनुच्छेद 21 बनाम अनुच्छेद 21A एवं अन्य प्रावधान:
                • अनुच्छेद 21 सभी व्यक्तियों के लिए प्राण, दैहिक स्वतंत्रता, मानवीय गरिमा, निजता और स्वच्छ पर्यावरण की रक्षा करता है।
                • अनुच्छेद 21A एक अलग प्रावधान है (86वां संविधान संशोधन अधिनियम, 2002 द्वारा जोड़ा गया), जो 6 से 14 वर्ष के बच्चों को निःशुल्क और अनिवार्य शिक्षा का अधिकार देता है।
                • इसे अनुच्छेद 14 (समानता), अनुच्छेद 19 (स्वतंत्रता), अनुच्छेद 20 व 22 से अलग समझा जाना चाहिए।
                
                आधिकारिक पाठ सत्यापन: https://www.indiacode.nic.in
            """.trimIndent(),
            fullTextGu = """
                [નમૂના શૈક્ષણિક નોંધ — ચકાસાયેલ સત્તાવાર કાનૂની માહિતી નથી]
                
                અનુચ્છેદ 21: કાયદા દ્વારા સ્થાપિત પ્રક્રિયા મુજબ જ કોઈ વ્યક્તિને તેના જીવન કે વ્યક્તિગત સ્વતંત્રતાથી વંચિત રાખી શકાય.
                
                સ્પષ્ટ તફાવત — અનુચ્છેદ 21 અને અનુચ્છેદ 21A તથા અન્ય જોગવાઈઓ:
                • અનુચ્છેદ 21 દરેક વ્યક્તિને જીવન, વ્યક્તિગત સ્વતંત્રતા, ગૌરવપૂર્ણ જીવન, ગોપનીયતા અને સ્વચ્છ પર્યાવરણનું રક્ષણ આપે છે.
                • અનુચ્છેદ 21A એક અલગ જોગવાઈ છે (86મો બંધારણીય સુધારો, 2002 દ્વારા ઉમેરાયેલ), જે 6 થી 14 વર્ષના બાળકોને મફત અને ફરજિયાત શિક્ષણનો અધિકાર આપે છે.
                • તેને અનુચ્છેદ 14 (સમાનતા), અનુચ્છેદ 19, 20 અને 22 થી અલગ સમજવો જોઈએ.
                
                સત્તાવાર ચકાસણી માટે: https://www.indiacode.nic.in
            """.trimIndent(),
            tags = listOf("Article 21", "Article 21A", "Right to Life", "Right to Education")
        ),
        LegalDocument(
            id = "const_art_32",
            category = LegalCategory.CONSTITUTION,
            jurisdictionId = "union",
            jurisdictionName = "Union of India",
            titleEn = "Article 32 — Right to Constitutional Remedies",
            titleHi = "अनुच्छेद 32 — संवैधानिक उपचारों का अधिकार",
            titleGu = "અનુચ્છેદ 32 — બંધારણીય ઉપાયોનો અધિકાર",
            citation = "Constitution of India • Part III, Article 32",
            effectiveOrJudgmentDate = "26 Jan 1950",
            summaryEn = "[SAMPLE DATA] Empowers citizens to directly move the Supreme Court via writs (Habeas Corpus, Mandamus, Prohibition, Quo Warranto, Certiorari) to enforce Fundamental Rights.",
            summaryHi = "[नमूना डेटा] नागरिकों को मौलिक अधिकारों के प्रवर्तन के लिए सीधे सर्वोच्च न्यायालय में रिट याचिका दायर करने का अधिकार देता है।",
            summaryGu = "[નમૂના ડેટા] મૂળભૂત અધિકારોના અમલ માટે નાગરિકોને સીધા સુપ્રીમ કોર્ટમાં રિટ અરજી કરવાનો અધિકાર આપે છે.",
            fullTextEn = """
                [SAMPLE EDUCATIONAL ENTRY]
                
                Article 32 guarantees the right to move the Supreme Court by appropriate proceedings for the enforcement of Fundamental Rights conferred by Part III.
                
                Five Constitutional Writs:
                1. Habeas Corpus — produce a detained person before the court.
                2. Mandamus — command a public authority to perform a legal duty.
                3. Prohibition — restrain a lower court/tribunal from exceeding jurisdiction.
                4. Certiorari — quash an order passed without jurisdiction or with error of law.
                5. Quo Warranto — inquire into the legality of a claim to a public office.
            """.trimIndent(),
            fullTextHi = """
                [नमूना शैक्षिक प्रविष्टि]
                
                अनुच्छेद 32 मौलिक अधिकारों के संरक्षण हेतु सर्वोच्च न्यायालय जाने का अधिकार सुनिश्चित करता है। इसमें बंदी प्रत्यक्षीकरण, परमादेश, प्रतिषेध, उत्प्रेषण और अधिकार पृच्छा जैसी पाँच रिट शामिल हैं।
            """.trimIndent(),
            fullTextGu = """
                [નમૂના શૈક્ષણિક નોંધ]
                
                અનુચ્છેદ 32 મૂળભૂત અધિકારોના રક્ષણ માટે સુપ્રીમ કોર્ટમાં જવાનો અધિકાર આપે છે, જેમાં પાંચ મુખ્ય રિટ (હેબિયસ કોર્પસ, મેન્ડેમસ વગેરે)નો સમાવેશ થાય છે.
            """.trimIndent(),
            tags = listOf("Article 32", "Writs", "Supreme Court", "Remedies")
        ),

        // --- CENTRAL LAWS ---
        LegalDocument(
            id = "central_bns_2023",
            category = LegalCategory.CENTRAL_LAW,
            jurisdictionId = "union",
            jurisdictionName = "Union of India (Central Act)",
            titleEn = "Bharatiya Nyaya Sanhita (BNS), 2023 — Overview",
            titleHi = "भारतीय न्याय संहिता (BNS), 2023 — संक्षिप्त परिचय",
            titleGu = "ભારતીય ન્યાય સંહિતા (BNS), 2023 — સારાંશ",
            citation = "Act No. 45 of 2023 • Ministry of Law & Justice",
            effectiveOrJudgmentDate = "01 Jul 2024",
            summaryEn = "[SAMPLE DATA] Replaced the Indian Penal Code (1860) as India's primary substantive criminal code, introducing community service and updated offences.",
            summaryHi = "[नमूना डेटा] भारतीय दंड संहिता (1860) के स्थान पर भारत की प्रमुख आपराधिक संहिता, जिसमें सामुदायिक सेवा और आधुनिक अपराध शामिल हैं।",
            summaryGu = "[નમૂના ડેટા] ભારતીય દંડ સંહિતા (1860)ના સ્થાને અમલી બનેલ મુખ્ય ફોજદારી સંહિતા, જેમાં સામુદાયિક સેવા અને નવા ગુનાઓનો સમાવેશ થાય છે.",
            fullTextEn = """
                [SAMPLE EDUCATIONAL SUMMARY — FULL ACT NOT IMPORTED]
                
                The Bharatiya Nyaya Sanhita, 2023 (Act No. 45 of 2023) came into force on 1 July 2024, replacing the colonial-era Indian Penal Code, 1860.
                
                Key Structural Highlights (Sample):
                • Streamlines 511 IPC sections into 358 sections.
                • Introduces "Community Service" as a form of punishment for select minor offences.
                • Defines organised crime, petty organised crime, and terrorist acts explicitly.
                • Updates provisions for offences against women, children, and electronic/digital offences.
                
                Always consult the official India Code Gazette text for exact section numbering.
            """.trimIndent(),
            fullTextHi = """
                [नमूना शैक्षिक सारांश — संपूर्ण अधिनियम आयात नहीं है]
                
                भारतीय न्याय संहिता, 2023 (2023 का अधिनियम सं. 45) 1 जुलाई 2024 से लागू हुई, जिसने भारतीय दंड संहिता, 1860 का स्थान लिया। इसमें 358 धाराएँ हैं और छोटे अपराधों के लिए सामुदायिक सेवा का प्रावधान है।
            """.trimIndent(),
            fullTextGu = """
                [નમૂના શૈક્ષણિક સારાંશ — સંપૂર્ણ કાયદો આયાત થયેલ નથી]
                
                ભારતીય ન્યાય સંહિતા, 2023 1 જુલાઈ 2024 થી અમલમાં આવી છે, જેણે IPC 1860 નું સ્થાન લીધું છે. તેમાં 358 કલમો અને સામુદાયિક સેવાની જોગવાઈ છે.
            """.trimIndent(),
            tags = listOf("BNS 2023", "Criminal Law", "Central Act")
        ),
        LegalDocument(
            id = "central_rti_2005",
            category = LegalCategory.CENTRAL_LAW,
            jurisdictionId = "union",
            jurisdictionName = "Union of India (Central Act)",
            titleEn = "Right to Information (RTI) Act, 2005 — Citizen Guide",
            titleHi = "सूचना का अधिकार (RTI) अधिनियम, 2005 — नागरिक मार्गदर्शिका",
            titleGu = "માહિતી અધિકાર (RTI) અધિનિયમ, 2005 — નાગરિક માર્ગદર્શિકા",
            citation = "Act No. 22 of 2005 • Central Statute",
            effectiveOrJudgmentDate = "12 Oct 2005",
            summaryEn = "[SAMPLE DATA] Empowers every Indian citizen to request information from public authorities within 30 days (48 hours for life or liberty).",
            summaryHi = "[नमूना डेटा] प्रत्येक भारतीय नागरिक को लोक प्राधिकरणों से 30 दिनों के भीतर (जीवन/स्वतंत्रता से जुड़े मामलों में 48 घंटे) जानकारी मांगने का अधिकार देता है।",
            summaryGu = "[નમૂના ડેટા] દરેક ભારતીય નાગરિકને જાહેર સત્તામંડળ પાસેથી 30 દિવસમાં (જીવન/સ્વતંત્રતા માટે 48 કલાકમાં) માહિતી મેળવવાનો અધિકાર આપે છે.",
            fullTextEn = """
                [SAMPLE EDUCATIONAL SUMMARY]
                
                Key Citizen Provisions under the RTI Act, 2005:
                1. Section 3: All citizens have the right to information.
                2. Section 6: File a written or online request to the Public Information Officer (PIO) with prescribed nominal fee (exempt for BPL applicants).
                3. Section 7(1): Reply timeline is 30 days from receipt; 48 hours if the information concerns the life or liberty of a person.
                4. Section 8: Lists specific exemptions (national security, cabinet papers, personal privacy without public interest, etc.).
                5. Section 19: First Appeal before senior officer within 30 days; Second Appeal before CIC/SIC within 90 days.
            """.trimIndent(),
            fullTextHi = """
                [नमूना शैक्षिक सारांश]
                
                RTI अधिनियम, 2005 की मुख्य बातें:
                • धारा 3: सभी नागरिकों को सूचना का अधिकार।
                • धारा 6: लोक सूचना अधिकारी (PIO) को आवेदन।
                • धारा 7(1): सामान्यतः 30 दिन और जीवन या स्वतंत्रता से जुड़े मामलों में 48 घंटे में उत्तर।
                • धारा 19: प्रथम और द्वितीय अपील की व्यवस्था।
            """.trimIndent(),
            fullTextGu = """
                [નમૂના શૈક્ષણિક સારાંશ]
                
                RTI અધિનિયમ, 2005 ના મુખ્ય મુદ્દા:
                • કલમ 3: તમામ નાગરિકોને માહિતીનો અધિકાર.
                • કલમ 6: જાહેર માહિતી અધિકારી (PIO) ને અરજી.
                • કલમ 7(1): 30 દિવસમાં જવાબ, જીવન કે સ્વતંત્રતાના પ્રશ્નમાં 48 કલાકમાં.
                • કલમ 19: પ્રથમ અને બીજી અપીલની સુવિધા.
            """.trimIndent(),
            tags = listOf("RTI", "Transparency", "Citizen Rights")
        ),
        LegalDocument(
            id = "central_cpa_2019",
            category = LegalCategory.CENTRAL_LAW,
            jurisdictionId = "union",
            jurisdictionName = "Union of India (Central Act)",
            titleEn = "Consumer Protection Act, 2019 — Key Rights",
            titleHi = "उपभोक्ता संरक्षण अधिनियम, 2019 — मुख्य अधिकार",
            titleGu = "ગ્રાહક સુરક્ષા અધિનિયમ, 2019 — મુખ્ય અધિકારો",
            citation = "Act No. 35 of 2019 • Central Statute",
            effectiveOrJudgmentDate = "20 Jul 2020",
            summaryEn = "[SAMPLE DATA] Protects consumers against defective goods, deficient services, unfair trade practices, and e-commerce violations with e-filing support.",
            summaryHi = "[नमूना डेटा] दोषपूर्ण वस्तुओं, सेवाओं में कमी, अनुचित व्यापार प्रथाओं और ई-कॉमर्स उल्लंघनों से उपभोक्ताओं की रक्षा करता है।",
            summaryGu = "[નમૂના ડેટા] ખામીયુક્ત માલ, સેવાની ખામી, અયોગ્ય વેપાર પદ્ધતિઓ અને ઈ-કોમર્સ ઉલ્લંઘનો સામે ગ્રાહકોનું રક્ષણ કરે છે.",
            fullTextEn = """
                [SAMPLE EDUCATIONAL SUMMARY]
                
                Six Core Consumer Rights recognized under the Act:
                1. Right to Safety against hazardous goods/services.
                2. Right to be Informed about quality, quantity, potency, purity, standard, and price.
                3. Right to Choose at competitive prices.
                4. Right to be Heard at appropriate forums.
                5. Right to Seek Redressal against unfair trade practices.
                6. Right to Consumer Education.
                
                Provides District, State, and National Consumer Disputes Redressal Commissions plus mediation cells and e-Daakhil online filing.
            """.trimIndent(),
            fullTextHi = """
                [नमूना शैक्षिक सारांश]
                
                उपभोक्ता संरक्षण अधिनियम, 2019 सुरक्षा, सूचना, चयन, सुनवाई, निवारण और उपभोक्ता जागरूकता के अधिकार सुनिश्चित करता है तथा जिला, राज्य और राष्ट्रीय आयोगों के माध्यम से ई-दाखिल की सुविधा देता है।
            """.trimIndent(),
            fullTextGu = """
                [નમૂના શૈક્ષણિક સારાંશ]
                
                ગ્રાહક સુરક્ષા અધિનિયમ, 2019 સલામતી, માહિતી, પસંદગી, રજૂઆત, નિવારણ અને જાગૃતિના અધિકારો સાથે ઓનલાઇન ફરિયાદ (e-Daakhil) ની સુવિધા આપે છે.
            """.trimIndent(),
            tags = listOf("Consumer", "E-Commerce", "Central Act")
        ),

        // --- STATE & UT SAMPLE LAWS ---
        LegalDocument(
            id = "state_gj_rera_sample",
            category = LegalCategory.STATE_LAW,
            jurisdictionId = "state_gj",
            jurisdictionName = "Gujarat",
            titleEn = "Gujarat RERA Rules & Homebuyer Protections (Sample)",
            titleHi = "गुजरात RERA नियम एवं घर खरीदार सुरक्षा (नमूना)",
            titleGu = "ગુજરાત RERA નિયમો અને ઘર ખરીદનાર સુરક્ષા (નમૂનો)",
            citation = "Gujarat Real Estate Rules • Sample State Entry",
            effectiveOrJudgmentDate = "2017 (Sample)",
            summaryEn = "[SAMPLE DATA] State-level rules implementing RERA 2016 in Gujarat for project registration, escrow accounts, and GujRERA dispute adjudication.",
            summaryHi = "[नमूना डेटा] गुजरात में परियोजना पंजीकरण और GujRERA विवाद निवारण हेतु राज्य स्तरीय RERA नियम।",
            summaryGu = "[નમૂના ડેટા] ગુજરાતમાં પ્રોજેક્ટ નોંધણી અને GujRERA તકરાર નિવારણ માટેના રાજ્ય સ્તરીય નિયમો.",
            fullTextEn = "[SAMPLE DATA — NOT OFFICIAL GAZETTE TEXT]\n\nGujarat Real Estate (Regulation and Development) Rules govern registration of residential/commercial projects in Gujarat, disclosure of sanctioned plans, and grievance redressal before GujRERA.",
            fullTextHi = "[नमूना डेटा — आधिकारिक राजपत्र नहीं]\n\nगुजरात रियल एस्टेट नियम राज्य में परियोजना पंजीकरण और घर खरीदारों की शिकायतों के निवारण से संबंधित हैं।",
            fullTextGu = "[નમૂના ડેટા — સત્તાવાર ગેઝેટ નથી]\n\nગુજરાત રિયલ એસ્ટેટ નિયમો રાજ્યમાં પ્રોજેક્ટ નોંધણી અને ઘર ખરીદદારોની ફરિયાદોના નિવારણ માટે છે.",
            tags = listOf("Gujarat", "RERA", "State Law")
        ),
        LegalDocument(
            id = "state_mh_rent_sample",
            category = LegalCategory.STATE_LAW,
            jurisdictionId = "state_mh",
            jurisdictionName = "Maharashtra",
            titleEn = "Maharashtra Rent Control & Leave-and-License Overview (Sample)",
            titleHi = "महाराष्ट्र किराया नियंत्रण एवं लीव-एंड-लाइसेंस परिचय (नमूना)",
            titleGu = "મહારાષ્ટ્ર ભાડા નિયંત્રણ અને લીવ-એન્ડ-લાયસન્સ સારાંશ (નમૂનો)",
            citation = "Maharashtra Rent Control Act, 1999 • Sample State Entry",
            effectiveOrJudgmentDate = "31 Mar 2000 (Sample)",
            summaryEn = "[SAMPLE DATA] Regulates standard rent, written leave-and-license agreements, and tenant/landlord protections across Maharashtra.",
            summaryHi = "[नमूना डेटा] महाराष्ट्र में मानक किराया, लिखित लीव-एंड-लाइसेंस अनुबंध और किरायेदार-मकान मालिक अधिकारों का नियमन।",
            summaryGu = "[નમૂના ડેટા] મહારાષ્ટ્રમાં ભાડા નિયમન અને લેખિત લીવ-એન્ડ-લાયસન્સ કરાર અંગેની જોગવાઈઓ.",
            fullTextEn = "[SAMPLE DATA — EDUCATIONAL OVERVIEW]\n\nThe Maharashtra Rent Control Act, 1999 requires residential leave-and-license agreements to be in writing and registered, balancing fair rent with recovery of possession rules.",
            fullTextHi = "[नमूना डेटा — शैक्षिक परिचय]\n\nमहाराष्ट्र किराया नियंत्रण अधिनियम, 1999 के तहत लीव-एंड-लाइसेंस अनुबंध का लिखित और पंजीकृत होना आवश्यक है।",
            fullTextGu = "[નમૂના ડેટા — શૈક્ષણિક પરિચય]\n\nમહારાષ્ટ્ર ભાડા નિયંત્રણ અધિનિયમ, 1999 હેઠળ લીવ-એન્ડ-લાયસન્સ કરાર લેખિત અને નોંધાયેલ હોવો જરૂરી છે.",
            tags = listOf("Maharashtra", "Rent", "State Law")
        ),
        LegalDocument(
            id = "ut_dl_lokayukta_sample",
            category = LegalCategory.STATE_LAW,
            jurisdictionId = "ut_dl",
            jurisdictionName = "Delhi (NCT)",
            titleEn = "Delhi Citizen Charter & Public Grievance Mechanism (Sample)",
            titleHi = "दिल्ली नागरिक चार्टर एवं जन शिकायत प्रणाली (नमूना)",
            titleGu = "દિલ્હી નાગરિક ચાર્ટર અને જાહેર ફરિયાદ વ્યવસ્થા (નમૂનો)",
            citation = "NCT of Delhi Governance Framework • Sample UT Entry",
            effectiveOrJudgmentDate = "Sample Reference",
            summaryEn = "[SAMPLE DATA] Illustrative overview of time-bound public service delivery and grievance redressal in NCT of Delhi.",
            summaryHi = "[नमूना डेटा] दिल्ली (NCT) में समयबद्ध लोक सेवा वितरण और शिकायत निवारण का नमूना परिचय।",
            summaryGu = "[નમૂના ડેટા] દિલ્હી (NCT) માં સમયબદ્ધ જાહેર સેવા અને ફરિયાદ નિવારણનો નમૂના પરિચય.",
            fullTextEn = "[SAMPLE DATA]\n\nIllustrative sample entry for NCT of Delhi citizen service timelines and administrative grievance mechanisms. Full Delhi state enactments are not imported yet.",
            fullTextHi = "[नमूना डेटा]\n\nदिल्ली के नागरिक सेवा नियमों की नमूना प्रविष्टि। सभी कानून अभी आयात नहीं किए गए हैं।",
            fullTextGu = "[નમૂના ડેટા]\n\nદિલ્હીની નાગરિક સેવા વ્યવસ્થાની નમૂના નોંધ. બધા કાયદા હજુ આયાત થયા નથી.",
            tags = listOf("Delhi", "Union Territory", "Governance")
        ),

        // --- SUPREME COURT SAMPLE JUDGMENTS ---
        LegalDocument(
            id = "sc_kesavananda_1973",
            category = LegalCategory.SUPREME_COURT,
            jurisdictionId = "sc_india",
            jurisdictionName = "Supreme Court of India",
            titleEn = "Kesavananda Bharati v. State of Kerala (Basic Structure Doctrine)",
            titleHi = "केशवानंद भारती बनाम केरल राज्य (मूल संरचना सिद्धांत)",
            titleGu = "કેશવાનંદ ભારતી વિ. કેરળ રાજ્ય (મૂળભૂત માળખાનો સિદ્ધાંત)",
            citation = "(1973) 4 SCC 225 • 13-Judge Constitution Bench [SAMPLE SUMMARY]",
            effectiveOrJudgmentDate = "24 Apr 1973",
            summaryEn = "[SAMPLE DATA] Held by a 13-judge bench that Parliament's amending power under Article 368 cannot alter or destroy the 'Basic Structure' of the Constitution.",
            summaryHi = "[नमूना डेटा] 13 न्यायाधीशों की पीठ ने निर्णय दिया कि अनुच्छेद 368 के तहत संसद संविधान की 'मूल संरचना' को नष्ट नहीं कर सकती।",
            summaryGu = "[નમૂના ડેટા] 13 ન્યાયાધીશોની બેન્ચે ઠરાવ્યું કે સંસદ અનુચ્છેદ 368 હેઠળ બંધારણના 'મૂળભૂત માળખા'ને નષ્ટ કરી શકે નહીં.",
            fullTextEn = """
                [SAMPLE EDUCATIONAL SUMMARY — NOT VERIFIED OFFICIAL JUDGMENT TEXT]
                
                Case: Kesavananda Bharati Sripadagalvaru v. State of Kerala
                Court: Supreme Court of India (13-Judge Constitution Bench)
                Citation: (1973) 4 SCC 225 | Decided: 24 April 1973
                Official Portal for Verification: https://www.sci.gov.in
                
                Core Constitutional Principle:
                While Parliament holds wide power to amend the Constitution under Article 368, it cannot abrogate or alter its "Basic Structure" — including supremacy of the Constitution, republican & democratic form of government, secular character, separation of powers, federalism, and judicial review.
                
                Note: This is a sample educational summary only. Always verify full judgment text on official court portals.
            """.trimIndent(),
            fullTextHi = """
                [नमूना शैक्षिक सारांश — सत्यापित आधिकारिक निर्णय पाठ नहीं]
                
                प्रकरण: केशवानंद भारती बनाम केरल राज्य | न्यायालय: भारत का सर्वोच्च न्यायालय
                उद्धरण: (1973) 4 SCC 225 | निर्णय तिथि: 24 अप्रैल 1973
                आधिकारिक सत्यापन पोर्टल: https://www.sci.gov.in
                निर्णय सिद्धांत: अनुच्छेद 368 के तहत संविधान संशोधन की शक्ति असीमित नहीं है; संविधान की मूल संरचना (लोकतंत्र, धर्मनिरपेक्षता, न्यायिक समीक्षा आदि) अक्षुण्ण रहेगी।
            """.trimIndent(),
            fullTextGu = """
                [નમૂના શૈક્ષણિક સારાંશ — ચકાસાયેલ સત્તાવાર ચુકાદો નથી]
                
                કેસ: કેશવાનંદ ભારતી વિ. કેરળ રાજ્ય | કોર્ટ: ભારતની સુપ્રીમ કોર્ટ
                સાઇટેશન: (1973) 4 SCC 225 | ચુકાદાની તારીખ: 24 એપ્રિલ 1973
                સત્તાવાર ચકાસણી પોર્ટલ: https://www.sci.gov.in
                સિદ્ધાંત: સંસદ બંધારણમાં સુધારો કરી શકે છે પરંતુ બંધારણના 'મૂળભૂત માળખા' (લોકશાહી, બિનસાંપ્રદાયિકતા, ન્યાયિક સમીક્ષા) ને બદલી કે નષ્ટ કરી શકે નહીં.
            """.trimIndent(),
            tags = listOf("Supreme Court", "Basic Structure", "Article 368")
        ),
        LegalDocument(
            id = "sc_puttaswamy_2017",
            category = LegalCategory.SUPREME_COURT,
            jurisdictionId = "sc_india",
            jurisdictionName = "Supreme Court of India",
            titleEn = "Justice K.S. Puttaswamy (Retd.) v. Union of India (Right to Privacy)",
            titleHi = "न्यायमूर्ति के.एस. पुट्टस्वामी बनाम भारत संघ (निजता का अधिकार)",
            titleGu = "જસ્ટિસ કે.એસ. પુટ્ટાસ્વામી વિ. ભારત સંઘ (ગોપનીયતાનો અધિકાર)",
            citation = "(2017) 10 SCC 1 • 9-Judge Constitution Bench [SAMPLE SUMMARY]",
            effectiveOrJudgmentDate = "24 Aug 2017",
            summaryEn = "[SAMPLE DATA] Unanimously affirmed by 9 judges that the Right to Privacy is an intrinsic Fundamental Right protected under Article 21.",
            summaryHi = "[नमूना डेटा] 9 न्यायाधीशों की पीठ ने सर्वसम्मति से निजता के अधिकार को अनुच्छेद 21 के तहत मौलिक अधिकार घोषित किया।",
            summaryGu = "[નમૂના ડેટા] 9 ન્યાયાધીશોની બેન્ચે સર્વસંમતિથી ગોપનીયતાના અધિકારને અનુચ્છેદ 21 હેઠળ મૂળભૂત અધિકાર જાહેર કર્યો.",
            fullTextEn = """
                [SAMPLE EDUCATIONAL SUMMARY — NOT VERIFIED OFFICIAL JUDGMENT TEXT]
                
                Case: Justice K.S. Puttaswamy (Retd.) & Anr. v. Union of India
                Court: Supreme Court of India (9-Judge Constitution Bench)
                Citation: (2017) 10 SCC 1 | Decided: 24 August 2017
                Official Portal for Verification: https://www.sci.gov.in
                
                Key Holdings:
                1. Right to Privacy is protected as an intrinsic part of the right to life and personal liberty under Article 21 (distinct from Article 21A Right to Education).
                2. Any State restriction on privacy must satisfy three tests: legality (backed by law), legitimate State aim, and proportionality.
                
                Note: This is a sample educational summary only. Always verify full judgment text on official court portals.
            """.trimIndent(),
            fullTextHi = """
                [नमूना शैक्षिक सारांश — सत्यापित आधिकारिक निर्णय पाठ नहीं]
                
                प्रकरण: न्यायमूर्ति के.एस. पुट्टस्वामी बनाम भारत संघ | न्यायालय: भारत का सर्वोच्च न्यायालय
                उद्धरण: (2017) 10 SCC 1 | निर्णय तिथि: 24 अगस्त 2017
                आधिकारिक सत्यापन पोर्टल: https://www.sci.gov.in
                निर्णय सिद्धांत: निजता का अधिकार अनुच्छेद 21 (जीवन व दैहिक स्वतंत्रता, अनुच्छेद 21A शिक्षा के अधिकार से अलग) का अभिन्न अंग है। किसी भी प्रतिबंध के लिए वैध कानून, वैध उद्देश्य और आनुपातिकता आवश्यक है।
            """.trimIndent(),
            fullTextGu = """
                [નમૂના શૈક્ષણિક સારાંશ — ચકાસાયેલ સત્તાવાર ચુકાદો નથી]
                
                કેસ: જસ્ટિસ કે.એસ. પુટ્ટાસ્વામી વિ. ભારત સંઘ | કોર્ટ: ભારતની સુપ્રીમ કોર્ટ
                સાઇટેશન: (2017) 10 SCC 1 | ચુકાદાની તારીખ: 24 ઓગસ્ટ 2017
                સત્તાવાર ચકાસણી પોર્ટલ: https://www.sci.gov.in
                ચુકાદો: ગોપનીયતાનો અધિકાર અનુચ્છેદ 21 (જીવન અને વ્યક્તિગત સ્વતંત્રતા — જે અનુચ્છેદ 21A શિક્ષણના અધિકારથી અલગ છે) હેઠળ મૂળભૂત અધિકાર છે.
            """.trimIndent(),
            tags = listOf("Supreme Court", "Privacy", "Article 21")
        ),

        // --- HIGH COURTS & OTHER COURTS SAMPLES ---
        LegalDocument(
            id = "hc_gujarat_sample",
            category = LegalCategory.HIGH_COURT,
            jurisdictionId = "hc_gujarat",
            jurisdictionName = "Gujarat High Court",
            titleEn = "Gujarat High Court Writ Jurisdiction Overview (Sample Entry)",
            titleHi = "गुजरात उच्च न्यायालय रिट अधिकारिता परिचय (नमूना)",
            titleGu = "ગુજરાત હાઈકોર્ટ રિટ અધિકારક્ષેત્ર પરિચય (નમૂનો)",
            citation = "Article 226 / 227 Practice Overview • [SAMPLE DATA]",
            effectiveOrJudgmentDate = "Sample Reference",
            summaryEn = "[SAMPLE DATA] Explains how citizens file writ petitions under Article 226 before the High Court of Gujarat at Sola, Ahmedabad.",
            summaryHi = "[नमूना डेटा] गुजरात उच्च न्यायालय (अहमदाबाद) के समक्ष अनुच्छेद 226 के तहत रिट याचिका प्रक्रिया का नमूना परिचय।",
            summaryGu = "[નમૂના ડેટા] ગુજરાત હાઈકોર્ટ (અમદાવાદ) સમક્ષ અનુચ્છેદ 226 હેઠળ રિટ અરજીની પ્રક્રિયાનો નમૂના પરિચય.",
            fullTextEn = "[SAMPLE DATA — FULL HIGH COURT JUDGMENTS NOT IMPORTED]\n\nUnder Article 226 of the Constitution, the Gujarat High Court (principal seat at Ahmedabad) exercises writ jurisdiction for enforcement of Fundamental Rights and other legal rights within Gujarat.",
            fullTextHi = "[नमूना डेटा — सभी उच्च न्यायालय निर्णय आयात नहीं हैं]\n\nअनुच्छेद 226 के तहत गुजरात उच्च न्यायालय (अहमदाबाद) मौलिक और अन्य कानूनी अधिकारों के प्रवर्तन हेतु रिट जारी कर सकता है।",
            fullTextGu = "[નમૂના ડેટા — તમામ હાઈકોર્ટ ચુકાદા આયાત થયા નથી]\n\nઅનુચ્છેદ 226 હેઠળ ગુજરાત હાઈકોર્ટ (અમદાવાદ) મૂળભૂત અને અન્ય કાનૂની અધિકારોના રક્ષણ માટે રિટ જારી કરી શકે છે.",
            tags = listOf("Gujarat High Court", "Article 226", "Writ")
        ),
        LegalDocument(
            id = "hc_delhi_sample",
            category = LegalCategory.HIGH_COURT,
            jurisdictionId = "hc_delhi",
            jurisdictionName = "Delhi High Court",
            titleEn = "Delhi High Court Public Interest & Writ Guide (Sample Entry)",
            titleHi = "दिल्ली उच्च न्यायालय जनहित एवं रिट मार्गदर्शिका (नमूना)",
            titleGu = "દિલ્હી હાઈકોર્ટ જાહેર હિત અને રિટ માર્ગદર્શિકા (નમૂનો)",
            citation = "Delhi High Court Practice • [SAMPLE DATA]",
            effectiveOrJudgmentDate = "Sample Reference",
            summaryEn = "[SAMPLE DATA] Overview of original civil, commercial, and Article 226 writ proceedings before the High Court of Delhi.",
            summaryHi = "[नमूना डेटा] दिल्ली उच्च न्यायालय के समक्ष सिविल, वाणिज्यिक और अनुच्छेद 226 रिट कार्यवाहियों का नमूना परिचय।",
            summaryGu = "[નમૂના ડેટા] દિલ્હી હાઈકોર્ટ સમક્ષ સિવિલ, કોમર્શિયલ અને અનુચ્છેદ 226 રિટ કાર્યવાહીનો નમૂના પરિચય.",
            fullTextEn = "[SAMPLE DATA — NOT AN OFFICIAL JUDGMENT]\n\nSample educational reference describing Delhi High Court appellate, commercial division, and constitutional writ procedures.",
            fullTextHi = "[नमूना डेटा — आधिकारिक निर्णय नहीं]\n\nदिल्ली उच्च न्यायालय की प्रक्रियाओं का शैक्षिक नमूना संदर्भ।",
            fullTextGu = "[નમૂના ડેટા — સત્તાવાર ચુકાદો નથી]\n\nદિલ્હી હાઈકોર્ટની કાર્યવાહીનો શૈક્ષણિક નમૂના સંદર્ભ.",
            tags = listOf("Delhi High Court", "PIL", "Article 226")
        ),
        LegalDocument(
            id = "oc_consumer_sample",
            category = LegalCategory.OTHER_COURT,
            jurisdictionId = "oc_consumer",
            jurisdictionName = "Consumer Commissions (NCDRC / SCDRC)",
            titleEn = "How Consumer Commissions Adjudicate Complaints (Sample Entry)",
            titleHi = "उपभोक्ता आयोग शिकायत निवारण प्रक्रिया (नमूना)",
            titleGu = "ગ્રાહક આયોગ ફરિયાદ નિવારણ પ્રક્રિયા (નમૂનો)",
            citation = "NCDRC / SCDRC / DCDRC • [SAMPLE DATA]",
            effectiveOrJudgmentDate = "Sample Reference",
            summaryEn = "[SAMPLE DATA] Explains pecuniary jurisdiction tiers across District, State, and National Consumer Commissions.",
            summaryHi = "[नमूना डेटा] जिला, राज्य और राष्ट्रीय उपभोक्ता आयोगों के आर्थिक क्षेत्राधिकार स्तरों का नमूना विवरण।",
            summaryGu = "[નમૂના ડેટા] જિલ્લા, રાજ્ય અને રાષ્ટ્રીય ગ્રાહક આયોગોના આર્થિક અધિકારક્ષેત્રનું નમૂના વર્ણન.",
            fullTextEn = "[SAMPLE DATA — FULL TRIBUNAL ORDERS NOT IMPORTED]\n\nConsumer complaints are adjudicated by District Commissions (up to ₹50 lakh consideration), State Commissions (₹50 lakh to ₹2 crore), and NCDRC (above ₹2 crore), subject to statutory notifications.",
            fullTextHi = "[नमूना डेटा — सभी अधिकरण आदेश आयात नहीं हैं]\n\nउपभोक्ता शिकायतें जिला (₹50 लाख तक), राज्य (₹50 लाख से ₹2 करोड़) और राष्ट्रीय आयोग (₹2 करोड़ से अधिक) में दायर की जाती हैं।",
            fullTextGu = "[નમૂના ડેટા — તમામ ટ્રિબ્યુનલ આદેશો આયાત થયા નથી]\n\nગ્રાહક ફરિયાદો જિલ્લા (₹50 લાખ સુધી), રાજ્ય (₹50 લાખ થી ₹2 કરોડ) અને રાષ્ટ્રીય આયોગ (₹2 કરોડથી વધુ) સમક્ષ દાખલ થાય છે.",
            tags = listOf("Consumer Commission", "NCDRC", "Tribunal")
        ),

        // --- TRADITIONAL STOTRAS & JUSTICE MAXIMS (CULTURAL SAMPLE ENTRIES) ---
        LegalDocument(
            id = "stotra_satyameva_jayate",
            category = LegalCategory.STOTRA,
            jurisdictionId = "cultural_india",
            jurisdictionName = "Traditional Heritage • Stotra",
            titleEn = "Satyameva Jayate — Truth Alone Triumphs",
            titleHi = "सत्यमेव जयते — सत्य की ही विजय होती है",
            titleGu = "સત્યમેવ જયતે — સત્યનો જ વિજય થાય છે",
            citation = "Mundaka Upanishad 3.1.6 • National Motto [CULTURAL SAMPLE]",
            effectiveOrJudgmentDate = "Adopted 26 Jan 1950",
            summaryEn = "[SAMPLE DATA] Traditional Vedic invocation inscribed beneath the State Emblem of India. Cultural reference — not a statutory law.",
            summaryHi = "[नमूना डेटा] भारत के राजचिह्न के नीचे अंकित पारंपरिक उपनिषद वाक्य। सांस्कृतिक संदर्भ — वैधानिक कानून नहीं।",
            summaryGu = "[નમૂના ડેટા] ભારતના રાષ્ટ્રીય પ્રતીક નીચે અંકિત પારંપરિક ઉપનિષદ મંત્ર. સાંસ્કૃતિક સંદર્ભ — કાયદાકીય જોગવાઈ નથી.",
            fullTextEn = """
                [CULTURAL & EDUCATIONAL SAMPLE ENTRY — NOT A STATUTE OR COURT JUDGMENT]
                
                सत्यमेव जयते नानृतं सत्येन पन्था विततो देवयानः।
                Satyameva Jayate Nanritam, Satyena Pantha Vitato Devayanah.
                
                Meaning:
                "Truth alone triumphs, not falsehood. Through truth the divine path is laid out."
                
                Context:
                Drawn from the Mundaka Upanishad (3.1.6), the phrase "Satyameva Jayate" was adopted as the national motto of India beneath the Lion Capital of Ashoka. It reflects the ethical ideal of truthfulness in civic life and justice.
            """.trimIndent(),
            fullTextHi = """
                [सांस्कृतिक एवं शैक्षिक नमूना प्रविष्टि — यह कोई अधिनियम या न्यायालय निर्णय नहीं है]
                
                सत्यमेव जयते नानृतं सत्येन पन्था विततो देवयानः।
                
                अर्थ:
                "सत्य की ही विजय होती है, असत्य की नहीं। सत्य के मार्ग से ही श्रेष्ठ पथ प्रशस्त होता है।"
                
                यह वाक्य मुंडक उपनिषद (3.1.6) से लिया गया है और भारत के राष्ट्रीय प्रतीक के नीचे आदर्श वाक्य के रूप में अंकित है।
            """.trimIndent(),
            fullTextGu = """
                [સાંસ્કૃતિક અને શૈક્ષણિક નમૂના નોંધ — આ કોઈ કાયદો કે કોર્ટ ચુકાદો નથી]
                
                सत्यमेव जयते नानृतं सत्येन पन्था विततो देवयानः।
                (સત્યમેવ જયતે નાનૃતં સત્યેન પન્થા વિતતો દેવયાનઃ।)
                
                અર્થ:
                "સત્યનો જ વિજય થાય છે, અસત્યનો નહીં. સત્ય દ્વારા જ શ્રેષ્ઠ માર્ગ ખૂલે છે."
                
                મુંડક ઉપનિષદ (3.1.6) માંથી લેવાયેલું આ સૂત્ર ભારતના રાષ્ટ્રીય પ્રતીક નીચે રાષ્ટ્રીય આદર્શ વાક્ય તરીકે સ્વીકારવામાં આવ્યું છે.
            """.trimIndent(),
            tags = listOf("Stotra", "Satyameva Jayate", "Heritage", "Gujarati", "English")
        ),
        LegalDocument(
            id = "stotra_sarve_bhavantu",
            category = LegalCategory.STOTRA,
            jurisdictionId = "cultural_india",
            jurisdictionName = "Traditional Heritage • Shanti Path",
            titleEn = "Sarve Bhavantu Sukhinah — Peace Invocation",
            titleHi = "सर्वे भवन्तु सुखिनः — शांति पाठ",
            titleGu = "સર્વે ભવન્તુ સુખિનઃ — શાંતિ પાઠ",
            citation = "Traditional Sanskrit Prayer • Shanti Stotra [CULTURAL SAMPLE]",
            effectiveOrJudgmentDate = "Traditional Reference",
            summaryEn = "[SAMPLE DATA] Classical Indian prayer wishing happiness, health, and harmony for all beings. Cultural reference — not a statutory law.",
            summaryHi = "[नमूना डेटा] सभी प्राणियों के सुख, स्वास्थ्य और कल्याण की कामना करने वाला पारंपरिक शांति पाठ।",
            summaryGu = "[નમૂના ડેટા] સર્વ જીવોના સુખ, આરોગ્ય અને કલ્યાણની પ્રાર્થના કરતો પારંપરિક શાંતિ પાઠ.",
            fullTextEn = """
                [CULTURAL & EDUCATIONAL SAMPLE ENTRY — NOT A STATUTE OR COURT JUDGMENT]
                
                सर्वे भवन्तु सुखिनः सर्वे सन्तु निरामयाः।
                सर्वे भद्राणि पश्यन्तु मा कश्चिद्दुःखभाग्भवेत्।
                ॐ शान्तिः शान्तिः शान्तिः॥
                
                Meaning:
                "May all be happy, may all be free from illness.
                May all see what is auspicious, may no one suffer sorrow.
                Om Peace, Peace, Peace."
            """.trimIndent(),
            fullTextHi = """
                [सांस्कृतिक एवं शैक्षिक नमूना प्रविष्टि — यह कोई अधिनियम या न्यायालय निर्णय नहीं है]
                
                सर्वे भवन्तु सुखिनः सर्वे सन्तु निरामयाः।
                सर्वे भद्राणि पश्यन्तु मा कश्चिद्दुःखभाग्भवेत्।
                ॐ शान्तिः शान्तिः शान्तिः॥
                
                अर्थ:
                "सभी सुखी हों, सभी निरोगी हों, सभी शुभ देखें और कोई भी दुःखी न हो।"
            """.trimIndent(),
            fullTextGu = """
                [સાંસ્કૃતિક અને શૈક્ષણિક નમૂના નોંધ — આ કોઈ કાયદો કે કોર્ટ ચુકાદો નથી]
                
                સર્વે ભવન્તુ સુખિનઃ સર્વે સન્તુ નિરામયાઃ।
                સર્વે ભદ્રાણિ પશ્યન્તુ મા કશ્ચિદ્દુઃખભાગ્ભવેત્।
                ૐ શાંતિઃ શાંતિઃ શાંતિઃ॥
                
                અર્થ:
                "સૌ સુખી થાય, સૌ નિરોગી રહે, સૌ મંગલમય જુએ અને કોઈને પણ દુઃખ ન થાય. ૐ શાંતિઃ શાંતિઃ શાંતિઃ."
            """.trimIndent(),
            tags = listOf("Stotra", "Shanti Path", "Prayer", "Heritage")
        ),
        LegalDocument(
            id = "stotra_dharmo_rakshati",
            category = LegalCategory.STOTRA,
            jurisdictionId = "cultural_india",
            jurisdictionName = "Traditional Heritage • Justice Maxim",
            titleEn = "Dharmo Rakshati Rakshitah — Righteousness Protects",
            titleHi = "धर्मो रक्षति रक्षितः — धर्म रक्षा करता है",
            titleGu = "ધર્મો રક્ષતિ રક્ષિતઃ — ધર્મ રક્ષિતની રક્ષા કરે છે",
            citation = "Classical Sanskrit Maxim [CULTURAL SAMPLE]",
            effectiveOrJudgmentDate = "Traditional Reference",
            summaryEn = "[SAMPLE DATA] Traditional Indian maxim emphasizing that upholding duty, fairness, and justice protects society in return.",
            summaryHi = "[नमूना डेटा] पारंपरिक सूत्र जो बताता है कि न्याय और कर्तव्य की रक्षा करने से समाज की भी रक्षा होती है।",
            summaryGu = "[નમૂના ડેટા] ન્યાય, ફરજ અને સત્યનું રક્ષણ કરવાથી સમાજ અને વ્યક્તિની રક્ષા થાય છે તે દર્શાવતો પારંપરિક શ્લોક.",
            fullTextEn = """
                [CULTURAL & EDUCATIONAL SAMPLE ENTRY — NOT A STATUTE OR COURT JUDGMENT]
                
                धर्मो रक्षति रक्षितः।
                Dharmo Rakshati Rakshitah.
                
                Meaning:
                "Righteousness (dharma / duty / justice) protects those who uphold and protect it."
                
                Context:
                Widely revered across Indian legal heritage as a reminder of civic duty, fairness, and ethical governance. Note that this is a cultural maxim and not an enforceable statutory provision.
            """.trimIndent(),
            fullTextHi = """
                [सांस्कृतिक एवं शैक्षिक नमूना प्रविष्टि — यह कोई अधिनियम या न्यायालय निर्णय नहीं है]
                
                धर्मो रक्षति रक्षितः।
                
                अर्थ:
                "जो न्याय, कर्तव्य और धर्म की रक्षा करता है, धर्म उसकी रक्षा करता है।"
            """.trimIndent(),
            fullTextGu = """
                [સાંસ્કૃતિક અને શૈક્ષણિક નમૂના નોંધ — આ કોઈ કાયદો કે કોર્ટ ચુકાદો નથી]
                
                ધર્મો રક્ષતિ રક્ષિતઃ।
                
                અર્થ:
                "જે વ્યક્તિ ન્યાય, ફરજ અને ધર્મનું રક્ષણ કરે છે, ધર્મ તેની રક્ષા કરે છે."
                
                આ એક સાંસ્કૃતિક અને નૈતિક સૂત્ર છે; કોઈ કાયદાકીય કલમ નથી.
            """.trimIndent(),
            tags = listOf("Stotra", "Dharma", "Justice Maxim", "Heritage")
        )
    )

    val sampleAmendments: List<AmendmentRecord> = listOf(
        AmendmentRecord(
            id = "amend_106_const",
            titleEn = "Constitution (106th Amendment) Act, 2023 — Nari Shakti Vandan Adhiniyam",
            titleHi = "संविधान (106वां संशोधन) अधिनियम, 2023 — नारी शक्ति वंदन अधिनियम",
            titleGu = "બંધારણ (106મો સુધારો) અધિનિયમ, 2023 — નારી શક્તિ વંદન અધિનિયમ",
            amendmentNumberOrAct = "106th Constitutional Amendment [SAMPLE]",
            effectiveDate = "28 Sep 2023 (Assent)",
            status = "Enacted",
            summaryEn = "[SAMPLE DATA] Reserves one-third of seats for women in the Lok Sabha, State Legislative Assemblies, and the Legislative Assembly of NCT of Delhi.",
            summaryHi = "[नमूना डेटा] लोकसभा, राज्य विधानसभाओं और दिल्ली विधानसभा में महिलाओं के लिए एक-तिहाई सीटें आरक्षित करता है।",
            summaryGu = "[નમૂના ડેટા] લોકસભા, રાજ્ય વિધાનસભાઓ અને દિલ્હી વિધાનસભામાં મહિલાઓ માટે એક-તૃતીયાંશ બેઠકો અનામત રાખે છે.",
            impactedProvisions = listOf("Art. 239AA", "Art. 330A", "Art. 332A", "Art. 334A"),
            linkedDocumentId = "const_preamble"
        ),
        AmendmentRecord(
            id = "amend_criminal_laws_2023",
            titleEn = "Criminal Law Reforms (BNS, BNSS, BSA 2023)",
            titleHi = "आपराधिक कानून सुधार (BNS, BNSS, BSA 2023)",
            titleGu = "ફોજદારી કાયદા સુધારા (BNS, BNSS, BSA 2023)",
            amendmentNumberOrAct = "Acts 45, 46, 47 of 2023 [SAMPLE]",
            effectiveDate = "01 Jul 2024",
            status = "In Force",
            summaryEn = "[SAMPLE DATA] Replaced IPC 1860, CrPC 1973, and Indian Evidence Act 1872 with Bharatiya Nyaya Sanhita, Bharatiya Nagarik Suraksha Sanhita, and Bharatiya Sakshya Adhiniyam.",
            summaryHi = "[नमूना डेटा] IPC, CrPC और साक्ष्य अधिनियम के स्थान पर BNS, BNSS और BSA लागू किए गए।",
            summaryGu = "[નમૂના ડેટા] IPC, CrPC અને પુરાવા અધિનિયમના સ્થાને BNS, BNSS અને BSA અમલમાં મૂકાયા.",
            impactedProvisions = listOf("BNS 2023", "BNSS 2023", "BSA 2023"),
            linkedDocumentId = "central_bns_2023"
        ),
        AmendmentRecord(
            id = "amend_103_ews",
            titleEn = "Constitution (103rd Amendment) Act, 2019 — EWS Reservation",
            titleHi = "संविधान (103वां संशोधन) अधिनियम, 2019 — आर्थिक रूप से कमजोर वर्ग आरक्षण",
            titleGu = "બંધારણ (103મો સુધારો) અધિનિયમ, 2019 — EWS અનામત",
            amendmentNumberOrAct = "103rd Constitutional Amendment [SAMPLE]",
            effectiveDate = "14 Jan 2019",
            status = "In Force (Upheld SC 2022)",
            summaryEn = "[SAMPLE DATA] Inserted Articles 15(6) and 16(6) enabling up to 10% reservation for Economically Weaker Sections in education and public employment.",
            summaryHi = "[नमूना डेटा] अनुच्छेद 15(6) और 16(6) जोड़कर आर्थिक रूप से कमजोर वर्गों के लिए अधिकतम 10% आरक्षण का प्रावधान।",
            summaryGu = "[નમૂના ડેટા] અનુચ્છેદ 15(6) અને 16(6) ઉમેરીને આર્થિક રીતે નબળા વર્ગો માટે 10% સુધી અનામતની જોગવાઈ.",
            impactedProvisions = listOf("Art. 15(6)", "Art. 16(6)"),
            linkedDocumentId = "const_art_14"
        ),
        AmendmentRecord(
            id = "amend_101_gst",
            titleEn = "Constitution (101st Amendment) Act, 2016 — Goods & Services Tax",
            titleHi = "संविधान (101वां संशोधन) अधिनियम, 2016 — वस्तु एवं सेवा कर (GST)",
            titleGu = "બંધારણ (101મો સુધારો) અધિનિયમ, 2016 — ગુડ્સ એન્ડ સર્વિસ ટેક્સ (GST)",
            amendmentNumberOrAct = "101st Constitutional Amendment [SAMPLE]",
            effectiveDate = "01 Jul 2017",
            status = "In Force",
            summaryEn = "[SAMPLE DATA] Introduced Article 246A and the GST Council (Article 279A) to unify indirect taxation across Union and States.",
            summaryHi = "[नमूना डेटा] केंद्र और राज्यों के अप्रत्यक्ष करों को एकीकृत करने हेतु अनुच्छेद 246A और GST परिषद (279A) का प्रावधान।",
            summaryGu = "[નમૂના ડેટા] કેન્દ્ર અને રાજ્યોના પરોક્ષ કરને એકીકૃત કરવા અનુચ્છેદ 246A અને GST કાઉન્સિલ (279A) ની રચના.",
            impactedProvisions = listOf("Art. 246A", "Art. 269A", "Art. 279A"),
            linkedDocumentId = null
        )
    )

    fun findDocumentById(id: String): LegalDocument? =
        sampleDocuments.firstOrNull { it.id == id }
}
