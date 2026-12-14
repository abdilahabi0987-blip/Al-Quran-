package com.example.data.doa

enum class DoaCategory(val label: String) {
    ALL("Semua"),
    FAVORITES("Favorit"),
    MORNING_EVENING("Pagi & Petang"),
    PRAYER("Sholat & Wudhu"),
    DAILY("Aktivitas Harian"),
    TRAVEL_MOSQUE("Masjid & Safar"),
    PROTECTION("Perlindungan"),
    QURANIC("Doa Al-Qur'an")
}

data class DoaItem(
    val id: String,
    val title: String,
    val category: DoaCategory,
    val arabic: String,
    val latin: String,
    val translation: String,
    val source: String
)

object DoaRepository {
    val allDoas: List<DoaItem> = listOf(
        DoaItem(
            id = "doa_sapu_jagat",
            title = "Doa Sapu Jagat (Kebaikan Dunia & Akhirat)",
            category = DoaCategory.QURANIC,
            arabic = "رَبَّنَآ اٰتِنَا فِى الدُّنْيَا حَسَنَةً وَّفِى الْاٰخِرَةِ حَسَنَةً وَّقِنَا عَذَابَ النَّارِ",
            latin = "Rabbanā ātinā fid-dun-yā ḥasanatan wa fil-ākhirati ḥasanatan wa qinā 'ażāban-nār.",
            translation = "Ya Tuhan kami, berilah kami kebaikan di dunia dan kebaikan di akhirat, dan lindungilah kami dari azab neraka.",
            source = "QS. Al-Baqarah: 201"
        ),
        DoaItem(
            id = "doa_bangun_tidur",
            title = "Doa Bangun Tidur",
            category = DoaCategory.DAILY,
            arabic = "اَلْحَمْدُ لِلّٰهِ الَّذِيْ أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُوْرُ",
            latin = "Alḥamdulillāhillażī aḥyānā ba'da mā amātanā wa ilaihin-nusyūr.",
            translation = "Segala puji bagi Allah yang telah menghidupkan kami kembali setelah mematikan (menidurkan) kami, dan hanya kepada-Nya kami akan dibangkitkan.",
            source = "HR. Bukhari No. 6312"
        ),
        DoaItem(
            id = "doa_sebelum_tidur",
            title = "Doa Sebelum Tidur",
            category = DoaCategory.DAILY,
            arabic = "بِاسْمِكَ اللّٰهُمَّ أَحْيَا وَبِاسْمِكَ أَمُوْتُ",
            latin = "Bismikallāhumma aḥyā wa bismika amūt.",
            translation = "Dengan menyebut nama-Mu ya Allah, aku hidup dan dengan menyebut nama-Mu aku mati.",
            source = "HR. Bukhari No. 6324"
        ),
        DoaItem(
            id = "doa_sebelum_makan",
            title = "Doa Sebelum Makan",
            category = DoaCategory.DAILY,
            arabic = "اَللّٰهُمَّ بَارِكْ لَنَا فِيْمَا رَزَقْتَنَا وَقِنَا عَذَابَ النَّارِ",
            latin = "Allāhumma bārik lanā fīmā razaqtanā wa qinā 'ażāban-nār. Bismillāh.",
            translation = "Ya Allah, berkahilah rezeki yang telah Engkau berikan kepada kami dan peliharalah kami dari siksa neraka. Dengan menyebut nama Allah.",
            source = "HR. Malik & Ibnu Sunni"
        ),
        DoaItem(
            id = "doa_sesudah_makan",
            title = "Doa Sesudah Makan",
            category = DoaCategory.DAILY,
            arabic = "اَلْحَمْدُ لِلّٰهِ الَّذِيْ أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مِنَ الْمُسْلِمِيْنَ",
            latin = "Alḥamdulillāhillażī aṭ'amanā wa saqānā wa ja'alanā minal-muslimīn.",
            translation = "Segala puji bagi Allah yang telah memberi kami makan dan minum serta menjadikan kami termasuk golongan orang-orang muslim.",
            source = "HR. Abu Dawud & Tirmidzi"
        ),
        DoaItem(
            id = "doa_pagi_syukur",
            title = "Dzikir Pagi Hari (Sayyidul Istighfar)",
            category = DoaCategory.MORNING_EVENING,
            arabic = "اَللّٰهُمَّ أَنْتَ رَبِّيْ لَا إِلٰهَ إِلَّا أَنْتَ خَلَقْتَنِيْ وَأَنَا عَبْدُكَ وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ أَعُوْذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ أَبُوْءُ لَكَ بِنِعْمَتِكَ عَلَيَّ وَأَبُوْءُ بِذَنْبِيْ فَاغْفِرْ لِيْ فَإِنَّهُ لَا يَغْفِرُ الذُّنُوْبَ إِلَّا أَنْتَ",
            latin = "Allāhumma anta rabbī lā ilāha illā anta khalaqtanī wa ana 'abduka wa ana 'alā 'ahdika wa wa'dika mastaṭa'tu, a'ūżu bika min syarri mā ṣana'tu, abū'u laka bini'matika 'alayya wa abū'u biżambī fagfir lī fa innahū lā yagfiruż-żunūba illā anta.",
            translation = "Ya Allah, Engkau adalah Tuhanku, tidak ada tuhan yang berhak disembah selain Engkau. Engkau menciptakanku dan aku adalah hamba-Mu. Aku berada di atas perjanjian dan janji-Mu semampuku. Aku berlindung kepada-Mu dari keburukan yang kuperbuat. Aku mengakui nikmat-Mu kepadaku dan mengakui dosaku, maka ampunilah aku karena tidak ada yang dapat mengampuni dosa selain Engkau.",
            source = "HR. Bukhari No. 6306"
        ),
        DoaItem(
            id = "doa_pagi_ilmu",
            title = "Doa Pagi Memohon Ilmu, Rezeki & Amal",
            category = DoaCategory.MORNING_EVENING,
            arabic = "اَللّٰهُمَّ إِنِّيْ أَسْأَلُكَ عِلْمًا نَافِعًا وَرِزْقًا طَيِّبًا وَعَمَلًا مُتَقَبَّلًا",
            latin = "Allāhumma innī as'aluka 'ilman nāfi'an wa rizqan ṭayyiban wa 'amalan mutaqabbalā.",
            translation = "Ya Allah, sesungguhnya aku memohon kepada-Mu ilmu yang bermanfaat, rezeki yang baik dan halal, serta amal ibadah yang diterima.",
            source = "HR. Ibnu Majah No. 925"
        ),
        DoaItem(
            id = "doa_petang",
            title = "Dzikir Memasuki Waktu Petang",
            category = DoaCategory.MORNING_EVENING,
            arabic = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلّٰهِ وَالْحَمْدُ لِلّٰهِ لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيْكَ لَهُ",
            latin = "Amsainā wa amsal-mulku lillāhi walḥamdu lillāhi lā ilāha illallāhu waḥdahū lā syarīka lah.",
            translation = "Kami telah memasuki waktu petang dan kerajaan seluruhnya milik Allah, segala puji bagi Allah, tiada tuhan selain Allah Yang Maha Esa dan tiada sekutu bagi-Nya.",
            source = "HR. Muslim No. 2723"
        ),
        DoaItem(
            id = "doa_perlindungan_harian",
            title = "Doa Perlindungan Pagi & Petang",
            category = DoaCategory.MORNING_EVENING,
            arabic = "بِسْمِ اللّٰهِ الَّذِيْ لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيْعُ الْعَلِيْمُ",
            latin = "Bismillāhillażī lā yaḍurru ma'asmihī syai'un fil-arḍi wa lā fis-samā'i wa huwas-samī'ul-'alīm.",
            translation = "Dengan nama Allah yang bersama nama-Nya tidak ada sesuatu pun di bumi maupun di langit yang dapat membahayakan, dan Dialah Yang Maha Mendengar lagi Maha Mengetahui.",
            source = "HR. Abu Dawud & Tirmidzi"
        ),
        DoaItem(
            id = "doa_sebelum_wudhu",
            title = "Niat & Doa Sebelum Wudhu",
            category = DoaCategory.PRAYER,
            arabic = "نَوَيْتُ الْوُضُوْءَ لِرَفْعِ الْحَدَثِ الْأَصْغَرِ فَرْضًا لِلّٰهِ تَعَالَى",
            latin = "Nawaitul-wuḍū'a liraf'il-ḥadaṡil-aṣgari farḍan lillāhi ta'ālā.",
            translation = "Aku niat berwudhu untuk menghilangkan hadas kecil fardhu karena Allah Ta'ala.",
            source = "Kitab Fiqih Syafi'iyah"
        ),
        DoaItem(
            id = "doa_sesudah_wudhu",
            title = "Doa Sesudah Wudhu",
            category = DoaCategory.PRAYER,
            arabic = "أَشْهَدُ أَنْ لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيْكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُوْلُهُ اَللّٰهُمَّ اجْعَلْنِيْ مِنَ التَّوَّابِيْنَ وَاجْعَلْنِيْ مِنَ الْمُتَطَهِّرِيْنَ",
            latin = "Asyhadu an lā ilāha illallāhu waḥdahū lā syarīka lahū wa asyhadu anna Muḥammadan 'abduhū wa rasūluh. Allāhummaj'alnī minat-tawwābīna waj'alnī minal-mutaṭahhirīn.",
            translation = "Aku bersaksi bahwa tiada Tuhan selain Allah Yang Maha Esa dan tiada sekutu bagi-Nya, dan aku bersaksi bahwa Nabi Muhammad adalah hamba dan utusan-Nya. Ya Allah, jadikanlah aku termasuk orang-orang yang bertaubat dan jadikanlah aku termasuk orang-orang yang menyucikan diri.",
            source = "HR. Muslim & Tirmidzi"
        ),
        DoaItem(
            id = "doa_sesudah_adzan",
            title = "Doa Sesudah Mendengar Adzan",
            category = DoaCategory.PRAYER,
            arabic = "اَللّٰهُمَّ رَبَّ هٰذِهِ الدَّعْوَةِ التَّامَّةِ وَالصَّلَاةِ الْقَائِمَةِ آتِ مُحَمَّدًا الْوَسِيْلَةَ وَالْفَضِيْلَةَ وَابْعَثْهُ مَقَامًا مَحْمُوْدًا الَّذِيْ وَعَدْتَهُ",
            latin = "Allāhumma rabba hāżihid-da'watit-tāmmah waṣ-ṣalātil-qā'imah, āti Muḥammadanil-wasīlata wal-faḍīlah wab'aṡhu maqāman maḥmūdanillażī wa'adtah.",
            translation = "Ya Allah, Tuhan pemilik seruan yang sempurna ini dan sholat yang akan ditegakkan, berilah kepada Nabi Muhammad wasilah dan keutamaan, serta bangkitkanlah beliau pada kedudukan terpuji yang telah Engkau janjikan.",
            source = "HR. Bukhari No. 614"
        ),
        DoaItem(
            id = "doa_iftitah",
            title = "Doa Iftitah dalam Sholat",
            category = DoaCategory.PRAYER,
            arabic = "اَللّٰهُ أَكْبَرُ كَبِيْرًا وَالْحَمْدُ لِلّٰهِ كَثِيْرًا وَسُبْحَانَ اللّٰهِ بُكْرَةً وَأَصِيْلًا",
            latin = "Allāhu akbar kabīrā, walḥamdu lillāhi kaṡīrā, wa subḥānallāhi bukrataw wa aṣīlā.",
            translation = "Allah Mahabesar dengan segala kebesaran-Nya, segala puji bagi Allah dengan pujian yang banyak, dan Mahasuci Allah di waktu pagi dan petang.",
            source = "HR. Muslim No. 601"
        ),
        DoaItem(
            id = "doa_duduk_dua_sujud",
            title = "Doa Duduk di Antara Dua Sujud",
            category = DoaCategory.PRAYER,
            arabic = "رَبِّ اغْفِرْ لِيْ وَارْحَمْنِيْ وَاجْبُرْنِيْ وَارْفَعْنِيْ وَارْزُقْنِيْ وَاهْدِنِيْ وَعَافِنِيْ وَاعْفُ عَنِّيْ",
            latin = "Rabbigfir lī warḥamnī wajburnī warfa'nī warzuqnī wahdinī wa 'āfinī wa'fu 'annī.",
            translation = "Ya Tuhanku, ampunilah aku, rahmatilah aku, cukupkanlah kekuranganku, angkatlah derajatku, berilah aku rezeki, berilah aku petunjuk, sehatkanlah aku, dan maafkanlah aku.",
            source = "HR. Abu Dawud & Tirmidzi"
        ),
        DoaItem(
            id = "doa_dzikir_setelah_sholat",
            title = "Doa Memohon Pertolongan Ibadah (Setelah Sholat)",
            category = DoaCategory.PRAYER,
            arabic = "اَللّٰهُمَّ أَعِنِّيْ عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ",
            latin = "Allāhumma a'innī 'alā żikrika wa syukrika wa ḥusni 'ibādatik.",
            translation = "Ya Allah, tolonglah aku agar selalu berdzikir mengingat-Mu, bersyukur kepada-Mu, dan memperbagus ibadah kepada-Mu.",
            source = "HR. Abu Dawud No. 1522"
        ),
        DoaItem(
            id = "doa_masuk_masjid",
            title = "Doa Masuk Masjid",
            category = DoaCategory.TRAVEL_MOSQUE,
            arabic = "اَللّٰهُمَّ افْتَحْ لِيْ أَبْوَابَ رَحْمَتِكَ",
            latin = "Allāhummaftaḥ lī abwāba raḥmatik.",
            translation = "Ya Allah, bukakanlah untukku pintu-pintu rahmat-Mu.",
            source = "HR. Muslim No. 713"
        ),
        DoaItem(
            id = "doa_keluar_masjid",
            title = "Doa Keluar Masjid",
            category = DoaCategory.TRAVEL_MOSQUE,
            arabic = "اَللّٰهُمَّ إِنِّيْ أَسْأَلُكَ مِنْ فَضْلِكَ",
            latin = "Allāhumma innī as'aluka min faḍlik.",
            translation = "Ya Allah, sesungguhnya aku memohon kepada-Mu sebagian dari karunia-Mu.",
            source = "HR. Muslim No. 713"
        ),
        DoaItem(
            id = "doa_keluar_rumah",
            title = "Doa Keluar Rumah",
            category = DoaCategory.TRAVEL_MOSQUE,
            arabic = "بِسْمِ اللّٰهِ تَوَكَّلْتُ عَلَى اللّٰهِ لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللّٰهِ",
            latin = "Bismillāhi tawakkaltu 'alallāhi lā ḥaula wa lā quwwata illā billāh.",
            translation = "Dengan nama Allah, aku bertawakal kepada Allah; tidak ada daya dan upaya melainkan dengan pertolongan Allah.",
            source = "HR. Abu Dawud & Tirmidzi"
        ),
        DoaItem(
            id = "doa_naik_kendaraan",
            title = "Doa Naik Kendaraan & Safar",
            category = DoaCategory.TRAVEL_MOSQUE,
            arabic = "سُبْحَانَ الَّذِيْ سَخَّرَ لَنَا هٰذَا وَمَا كُنَّا لَهُ مُقْرِنِيْنَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُوْنَ",
            latin = "Subḥānallażī sakhkhara lanā hāżā wa mā kunnā lahū muqrinīna wa innā ilā rabbinā lamunqalibūn.",
            translation = "Mahasuci Allah yang telah menundukkan semua ini bagi kami, padahal kami sebelumnya tidak mampu menguasainya, dan sesungguhnya hanya kepada Tuhan kamilah kami akan kembali.",
            source = "QS. Az-Zukhruf: 13-14"
        ),
        DoaItem(
            id = "doa_masuk_rumah",
            title = "Doa Masuk Rumah",
            category = DoaCategory.DAILY,
            arabic = "بِسْمِ اللّٰهِ وَلَجْنَا وَبِسْمِ اللّٰهِ خَرَجْنَا وَعَلَى رَبِّنَا تَوَكَّلْنَا",
            latin = "Bismillāhi walajnā wa bismillāhi kharajnā wa 'alā rabbinā tawakkalnā.",
            translation = "Dengan nama Allah kami masuk, dengan nama Allah kami keluar, dan kepada Tuhan kami bertawakal.",
            source = "HR. Abu Dawud No. 5096"
        ),
        DoaItem(
            id = "doa_kamar_mandi_masuk",
            title = "Doa Masuk Kamar Mandi / WC",
            category = DoaCategory.DAILY,
            arabic = "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنَ الْخُبُثِ وَالْخَبَائِثِ",
            latin = "Allāhumma innī a'ūżu bika minal-khubuṡi wal-khabā'iṡ.",
            translation = "Ya Allah, sesungguhnya aku berlindung kepada-Mu dari gangguan setan laki-laki dan setan perempuan.",
            source = "HR. Bukhari & Muslim"
        ),
        DoaItem(
            id = "doa_kamar_mandi_keluar",
            title = "Doa Keluar Kamar Mandi / WC",
            category = DoaCategory.DAILY,
            arabic = "غُفْرَانَكَ الْحَمْدُ لِلّٰهِ الَّذِيْ أَذْهَبَ عَنِّي الْأَذَى وَعَافَانِيْ",
            latin = "Gufrānaka alḥamdulillāhillażī ażhaba 'annil-ażā wa 'āfānī.",
            translation = "Aku memohon ampunan-Mu. Segala puji bagi Allah yang telah menghilangkan kotoran dariku dan menyehatkanku.",
            source = "HR. Abu Dawud & Ibnu Majah"
        ),
        DoaItem(
            id = "doa_kedua_orangtua",
            title = "Doa untuk Kedua Orang Tua",
            category = DoaCategory.QURANIC,
            arabic = "رَبِّ اغْفِرْ لِيْ وَلِوَالِدَيَّ وَارْحَمْهُمَا كَمَا رَبَّيَانِيْ صَغِيْرًا",
            latin = "Rabbigfir lī wa liwālidayya warḥamhumā kamā rabbayānī ṣagīrā.",
            translation = "Ya Tuhanku, ampunilah aku dan kedua orang tuaku, serta sayangilah keduanya sebagaimana mereka berdua telah mendidikku di waktu kecil.",
            source = "QS. Al-Isra': 24 & Nuh: 28"
        ),
        DoaItem(
            id = "doa_keluarga_sakinah",
            title = "Doa Memohon Keturunan & Keluarga Penyejuk Hati",
            category = DoaCategory.QURANIC,
            arabic = "رَبَّنَا هَبْ لَنَا مِنْ اَزْوَاجِنَا وَذُرِّيّٰتِنَا قُرَّةَ اَعْيُنٍ وَّاجْعَلْنَا لِلْمُتَّقِيْنَ اِمَامًا",
            latin = "Rabbanā hab lanā min azwājinā wa żurriyyātinā qurrata a'yuniw waj'alnā lil-muttaqīna imāmā.",
            translation = "Ya Tuhan kami, anugerahkanlah kepada kami pasangan kami dan keturunan kami sebagai penyenang hati (kami), dan jadikanlah kami pemimpin bagi orang-orang yang bertakwa.",
            source = "QS. Al-Furqan: 74"
        ),
        DoaItem(
            id = "doa_ketetapan_hati",
            title = "Doa Agar Ditetapkan Hati dalam Ketaatan",
            category = DoaCategory.QURANIC,
            arabic = "رَبَّنَا لَا تُزِغْ قُلُوْبَنَا بَعْدَ اِذْ هَدَيْتَنَا وَهَبْ لَنَا مِنْ لَّدُنْكَ رَحْمَةً ۚاِنَّكَ اَنْتَ الْوَهَّابُ",
            latin = "Rabbanā lā tuzig qulūbanā ba'da iż hadaitanā wa hab lanā mil ladunka raḥmah, innaka antal-wahhāb.",
            translation = "Ya Tuhan kami, janganlah Engkau palingkan hati kami setelah Engkau memberi petunjuk kepada kami, dan karuniakanlah kepada kami rahmat dari sisi-Mu. Sesungguhnya Engkau Maha Pemberi.",
            source = "QS. Ali 'Imran: 8"
        ),
        DoaItem(
            id = "doa_kesembuhan",
            title = "Doa Kesembuhan Penyakit",
            category = DoaCategory.PROTECTION,
            arabic = "اَللّٰهُمَّ رَبَّ النَّاسِ أَذْهِبِ الْبَأْسَ اشْفِ أَنْتَ الشَّافِيْ لَا شِفَاءَ إِلَّا شِفَاؤُكَ شِفَاءً لَا يُغَادِرُ سَقَمًا",
            latin = "Allāhumma rabban-nās ażhibil-ba'sa isyfi antasy-syāfī lā syifā'a illā syifā'uka syifā'an lā yugādiru saqamā.",
            translation = "Ya Allah, Tuhan seluruh manusia, hilangkanlah penyakit ini dan sembuhkanlah. Engkaulah Maha Penyembuh, tidak ada kesembuhan melainkan kesembuhan dari-Mu, kesembuhan yang tidak meninggalkan rasa sakit lagi.",
            source = "HR. Bukhari & Muslim"
        ),
        DoaItem(
            id = "doa_hilang_sedih",
            title = "Doa Penghilang Gelisah, Sedih & Lilitan Utang",
            category = DoaCategory.PROTECTION,
            arabic = "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ وَأَعُوْذُ بِكَ مِنَ الْعَجْزِ وَالْكَسَلِ وَأَعُوْذُ بِكَ مِنَ الْجُبْنِ وَالْبُخْلِ وَأَعُوْذُ بِكَ مِنْ غَلَبَةِ الدَّيْنِ وَقَهْرِ الرِّجَالِ",
            latin = "Allāhumma innī a'ūżu bika minal-hammi wal-ḥazan, wa a'ūżu bika minal-'ajzi wal-kasal, wa a'ūżu bika minal-jubni wal-bukhl, wa a'ūżu bika min galabatid-daini wa qahrir-rijāl.",
            translation = "Ya Allah, sesungguhnya aku berlindung kepada-Mu dari rasa gelisah dan sedih, dari kelemahan dan kemalasan, dari sifat pengecut dan kikir, serta dari lilitan utang dan penindasan orang.",
            source = "HR. Abu Dawud No. 1555"
        ),
        DoaItem(
            id = "doa_nabi_yunus",
            title = "Doa Nabi Yunus Ketika dalam Kesulitan",
            category = DoaCategory.QURANIC,
            arabic = "لَآ اِلٰهَ اِلَّآ اَنْتَ سُبْحٰنَكَ اِنِّيْ كُنْتُ مِنَ الظّٰلِمِيْنَ",
            latin = "Lā ilāha illā anta subḥānaka innī kuntu minaẓ-ẓālimīn.",
            translation = "Tidak ada tuhan selain Engkau. Mahasuci Engkau, sesungguhnya aku termasuk orang-orang yang zalim.",
            source = "QS. Al-Anbiya': 87"
        ),
        DoaItem(
            id = "doa_kafaratul_majelis",
            title = "Doa Penutup Majelis (Kafaratul Majelis)",
            category = DoaCategory.PROTECTION,
            arabic = "سُبْحَانَكَ اللّٰهُمَّ وَبِحَمْدِكَ أَشْهَدُ أَنْ لَا إِلٰهَ إِلَّا أَنْتَ أَسْتَغْفِرُكَ وَأَتُوْبُ إِلَيْكَ",
            latin = "Subḥānakallāhumma wa biḥamdika asyhadu an lā ilāha illā anta astagfiruka wa atūbu ilaik.",
            translation = "Mahasuci Engkau ya Allah dan dengan memuji-Mu, aku bersaksi bahwa tidak ada tuhan selain Engkau, aku memohon ampunan-Mu dan bertaubat kepada-Mu.",
            source = "HR. Tirmidzi No. 3433"
        ),
        DoaItem(
            id = "doa_berbuka_puasa",
            title = "Doa Berbuka Puasa",
            category = DoaCategory.DAILY,
            arabic = "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوْقُ وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللّٰهُ",
            latin = "Żahabaẓ-ẓama'u wabtallatil-'urūqu wa ṡabatal-ajru in syā'allāh.",
            translation = "Telah hilang rasa haus, urat-urat telah basah, dan pahala telah ditetapkan insyaAllah.",
            source = "HR. Abu Dawud No. 2357"
        )
    )
}
