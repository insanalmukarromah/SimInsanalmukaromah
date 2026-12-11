package com.example.domain

data class IqroLine(
    val lineNumber: Int,
    val arabicText: String,
    val latinGuide: String
)

data class IqroPage(
    val volume: Int,
    val pageNumber: Int,
    val topic: String,
    val instruction: String,
    val lines: List<IqroLine>
)

data class IqroVolumeInfo(
    val volume: Int,
    val title: String,
    val focusSummary: String,
    val totalPages: Int = 32
)

/**
 * Kurikulum & Materi Standar Buku Iqro' (Cara Cepat Belajar Membaca Al-Qur'an)
 * Karya KH. As'ad Humam — Jilid 1 s/d Jilid 6 (tertanam luring dalam aplikasi).
 */
object IqroCurriculum {

    const val MAX_PAGES_PER_VOLUME = 32
    const val MAX_LINES_PER_PAGE = 8

    val volumes: List<IqroVolumeInfo> = listOf(
        IqroVolumeInfo(
            volume = 1,
            title = "Iqro Jilid 1",
            focusSummary = "Huruf Hijaiyah Tunggal Berharakat Fathah (اَ – يَ)"
        ),
        IqroVolumeInfo(
            volume = 2,
            title = "Iqro Jilid 2",
            focusSummary = "Huruf Sambung Berharakat Fathah & Mad Thabi'i Alif (بَا تَا ثَا)"
        ),
        IqroVolumeInfo(
            volume = 3,
            title = "Iqro Jilid 3",
            focusSummary = "Harakat Kasrah (إِ), Dhommah (أُ), & Mad Kasrah/Dhommah (بِيْ بُوْ)"
        ),
        IqroVolumeInfo(
            volume = 4,
            title = "Iqro Jilid 4",
            focusSummary = "Tanwin (اً اٍ اٌ), Ya'/Wawu Sukun, Mim/Nun Sukun & Qalqalah"
        ),
        IqroVolumeInfo(
            volume = 5,
            title = "Iqro Jilid 5",
            focusSummary = "Alif Lam, Tasydid, Idgham Bighunnah/Bilaghunnah & Cara Waqaf"
        ),
        IqroVolumeInfo(
            volume = 6,
            title = "Iqro Jilid 6",
            focusSummary = "Iqlab, Ikhfa Haqiqi, Tanda Waqaf Lanjutan & Ayat Muqatha'ah"
        )
    )

    fun volumeInfo(volume: Int): IqroVolumeInfo =
        volumes.firstOrNull { it.volume == volume } ?: volumes.first()

    fun formatHancaLabel(volume: Int, page: Int, line: Int): String =
        "Iqro Jilid $volume Hal. $page Baris $line"

    fun getPage(volume: Int, pageNumber: Int): IqroPage {
        val safeVol = volume.coerceIn(1, 6)
        val safePage = pageNumber.coerceIn(1, MAX_PAGES_PER_VOLUME)
        return when (safeVol) {
            1 -> buildJilid1Page(safePage)
            2 -> buildJilid2Page(safePage)
            3 -> buildJilid3Page(safePage)
            4 -> buildJilid4Page(safePage)
            5 -> buildJilid5Page(safePage)
            else -> buildJilid6Page(safePage)
        }
    }

    private fun buildJilid1Page(page: Int): IqroPage {
        val letterBlocks = listOf(
            Triple("اَ • بَ", "A - Ba", "Huruf Alif & Ba berharakat Fathah (dibaca pendek dan tegas)"),
            Triple("تَ • ثَ", "Ta - Tsa", "Huruf Ta & Tsa berharakat Fathah (Tsa ujung lidah di gigi atas)"),
            Triple("جَ • حَ • خَ", "Ja - Ha - Kho", "Kelompok huruf Jim, Ha (bersih tenggorokan), dan Kho"),
            Triple("دَ • ذَ • رَ • زَ", "Da - Dza - Ro - Za", "Huruf Dal, Dzal, Ro, dan Zay tidak menyambung ke kiri"),
            Triple("سَ • شَ • صَ • ضَ", "Sa - Sya - Sho - Dho", "Membedakan Sin/Syin tipis dan Shod/Dhod tebal"),
            Triple("طَ • ظَ • عَ • غَ", "Tho - Zho - 'A - Gho", "Huruf Tho, Zho, 'Ain tenggorokan tengah, dan Ghain"),
            Triple("فَ • قَ • كَ • لَ", "Fa - Qo - Ka - La", "Huruf Fa, Qaf pangkal lidah, Kaf, dan Lam"),
            Triple("مَ • نَ • وَ • هَ • يَ", "Ma - Na - Wa - Ha - Ya", "Huruf Mim, Nun, Wawu, Ha bulat, dan Ya penutup")
        )
        val stageIndex = ((page - 1) * letterBlocks.size) / MAX_PAGES_PER_VOLUME
        val currentBlock = letterBlocks[stageIndex.coerceIn(0, letterBlocks.lastIndex)]
        val drillTemplates = when {
            page <= 4 -> listOf(
                IqroLine(1, "اَ   بَ   اَ   بَ   بَ   اَ", "A  Ba  A  Ba  Ba  A"),
                IqroLine(2, "بَ   اَ   بَ   بَ   اَ   بَ", "Ba  A  Ba  Ba  A  Ba"),
                IqroLine(3, "اَ بَ   •   بَ اَ   •   اَ اَ   •   بَ بَ", "A Ba • Ba A • A A • Ba Ba"),
                IqroLine(4, "اَ   بَ   تَ   •   تَ   بَ   اَ", "A Ba Ta • Ta Ba A"),
                IqroLine(5, "بَ   تَ   ثَ   •   ثَ   تَ   بَ", "Ba Ta Tsa • Tsa Ta Ba"),
                IqroLine(6, "تَ   ثَ   اَ   •   بَ   ثَ   تَ", "Ta Tsa A • Ba Tsa Ta"),
                IqroLine(7, "اَ بَ تَ   •   بَ تَ ثَ   •   ثَ بَ اَ", "A Ba Ta • Ba Ta Tsa • Tsa Ba A"),
                IqroLine(8, "اَ  بَ  تَ  ثَ  •  بَ  تَ  ثَ  اَ", "Uji Lancar Hal. $page: A Ba Ta Tsa")
            )
            page <= 12 -> listOf(
                IqroLine(1, "جَ   حَ   خَ   •   خَ   حَ   جَ", "Ja Ha Kho • Kho Ha Ja"),
                IqroLine(2, "اَ جَ   •   بَ حَ   •   تَ خَ", "A Ja • Ba Ha • Ta Kho"),
                IqroLine(3, "دَ   ذَ   •   جَ دَ   •   حَ ذَ", "Da Dza • Ja Da • Ha Dza"),
                IqroLine(4, "رَ   زَ   •   دَ رَ   •   ذَ زَ", "Ro Za • Da Ro • Dza Za"),
                IqroLine(5, "خَ دَ ذَ   •   جَ رَ زَ   •   ثَ حَ خَ", "Kho Da Dza • Ja Ro Za • Tsa Ha Kho"),
                IqroLine(6, "بَ تَ ثَ جَ   •   حَ خَ دَ ذَ", "Ba Ta Tsa Ja • Ha Kho Da Dza"),
                IqroLine(7, "رَ زَ خَ حَ   •   دَ ذَ جَ ثَ", "Ro Za Kho Ha • Da Dza Ja Tsa"),
                IqroLine(8, "اَ بَ تَ ثَ جَ حَ خَ دَ ذَ رَ زَ", "Evaluasi Hal. $page: Alif s/d Zay")
            )
            page <= 22 -> listOf(
                IqroLine(1, "سَ   شَ   •   صَ   ضَ", "Sa Sya • Sho Dho"),
                IqroLine(2, "سَ شَ صَ   •   شَ صَ ضَ", "Sa Sya Sho • Sya Sho Dho"),
                IqroLine(3, "طَ   ظَ   •   عَ   غَ", "Tho Zho • 'A Gho"),
                IqroLine(4, "ضَ طَ ظَ   •   عَ غَ سَ", "Dho Tho Zho • 'A Gho Sa"),
                IqroLine(5, "جَ سَ عَ   •   حَ صَ طَ", "Ja Sa 'A • Ha Sho Tho"),
                IqroLine(6, "خَ غَ ظَ   •   شَ ضَ ذَ", "Kho Gho Zho • Sya Dho Dza"),
                IqroLine(7, "سَ شَ صَ ضَ   •   طَ ظَ عَ غَ", "Sa Sya Sho Dho • Tho Zho 'A Gho"),
                IqroLine(8, "دَ ذَ رَ زَ سَ شَ صَ ضَ طَ ظَ عَ غَ", "Evaluasi Hal. $page: Makhraj Tepat")
            )
            else -> listOf(
                IqroLine(1, "فَ   قَ   كَ   لَ", "Fa Qo Ka La"),
                IqroLine(2, "مَ   نَ   وَ   هَ   يَ", "Ma Na Wa Ha Ya"),
                IqroLine(3, "كَ تَ بَ   •   قَ رَ اَ", "Ka Ta Ba • Qo Ro A"),
                IqroLine(4, "فَ عَ لَ   •   نَ ظَ رَ", "Fa 'A La • Na Zho Ro"),
                IqroLine(5, "ذَ هَ بَ   •   وَعَ دَ", "Dza Ha Ba • Wa 'A Da"),
                IqroLine(6, "جَ مَ عَ   •   شَ كَ رَ", "Ja Ma 'A • Sya Ka Ro"),
                IqroLine(7, "خَ لَ قَ   •   صَ دَ قَ", "Kho La Qo • Sho Da Qo"),
                IqroLine(8, "اَ بَ تَ ثَ جَ حَ خَ ... لَ مَ نَ وَ هَ يَ", "EBTA Jilid 1 (Hal. $page): Lulus semua huruf Fathah")
            )
        }
        return IqroPage(
            volume = 1,
            pageNumber = page,
            topic = "Hal. $page — ${currentBlock.first} (${currentBlock.second})",
            instruction = "${currentBlock.third}. Ketuk baris sebagai Tanda Hanca santri.",
            lines = drillTemplates
        )
    }

    private fun buildJilid2Page(page: Int): IqroPage {
        val isMadSection = page >= 15
        val lines = if (!isMadSection) {
            listOf(
                IqroLine(1, "بَتَ   •   تَبَ   •   ثَبَ   •   نَبَتَ", "Ba-ta • Ta-ba • Tsa-ba • Na-ba-ta"),
                IqroLine(2, "جَحَ   •   خَجَ   •   سَجَدَ   •   حَشَرَ", "Ja-ha • Kho-ja • Sa-ja-da • Ha-sya-ro"),
                IqroLine(3, "صَبَرَ   •   ضَرَبَ   •   طَلَبَ   •   ظَلَمَ", "Sho-ba-ro • Dho-ro-ba • Tho-la-ba • Zho-la-ma"),
                IqroLine(4, "عَلِمَ -> عَلَمَ   •   غَفَرَ   •   فَتَحَ", "'A-la-ma • Gho-fa-ro • Fa-ta-ha"),
                IqroLine(5, "قَتَلَ   •   كَسَبَ   •   لَبِسَ -> لَبَسَ", "Qo-ta-la • Ka-sa-ba • La-ba-sa"),
                IqroLine(6, "مَلَكَ   •   نَصَرَ   •   هَجَرَ   •   يَسَرَ", "Ma-la-ka • Na-sho-ro • Ha-ja-ro • Ya-sa-ro"),
                IqroLine(7, "كَتَبَ بَشَرَ   •   وَجَدَ مَلَكَ", "Ka-ta-ba Ba-sya-ro • Wa-ja-da Ma-la-ka"),
                IqroLine(8, "حَسَدَ غَسَقَ وَقَبَ   •   Hal. $page", "Ha-sa-da Gho-sa-qo Wa-qo-ba (Huruf Sambung Pendek)")
            )
        } else {
            listOf(
                IqroLine(1, "بَا   تَا   ثَا   •   بَ بَا   تَ تَا", "Baa Taa Tsaa (Panjang 2 ketukan) • Ba-baa Ta-taa"),
                IqroLine(2, "جَا   حَا   خَا   •   جَ جَا   حَ حَا", "Jaa Haa Khoo • Ja-jaa Ha-haa"),
                IqroLine(3, "دَا   ذَا   رَا   زَا   •   سَا   شَا", "Daa Dzaa Roo Zaa • Saa Syaa"),
                IqroLine(4, "صَا   ضَا   طَا   ظَا   •   عَا   غَا", "Shoo Dhoo Thoo Zhoo • 'Aa Ghoo"),
                IqroLine(5, "فَا   قَا   كَا   لَا   •   مَا   نَا   هَا   يَا", "Faa Qoo Kaa Laa • Maa Naa Haa Yaa"),
                IqroLine(6, "قَالَ   •   كَانَ   •   جَاءَ -> جَاهَ", "Qoo-la • Kaa-na • Jaa-ha (Bedakan panjang & pendek)"),
                IqroLine(7, "خَافَ   •   طَافَ   •   صَامَ   •   قَامَ", "Khoo-fa • Thoo-fa • Shoo-ma • Qoo-ma"),
                IqroLine(8, "مَا نَافَ عَادَ   •   كَانَ تَابَ ذَاقَ", "Evaluasi Hal. $page: Ketepatan Mad Thabi'i Alif")
            )
        }
        return IqroPage(
            volume = 2,
            pageNumber = page,
            topic = if (isMadSection) "Hal. $page — Huruf Sambung & Mad Alif (Panjang 2 Harakat)" else "Hal. $page — Perubahan Bentuk Huruf Sambung",
            instruction = "Jaga bacaan pendek (1 ketuk) dan Mad Alif panjang konsisten 2 ketuk.",
            lines = lines
        )
    }

    private fun buildJilid3Page(page: Int): IqroPage {
        val lines = when {
            page <= 12 -> listOf(
                IqroLine(1, "اِ   بِ   تِ   ثِ   •   جِ   حِ   خِ", "I  Bi  Ti  Tsi  •  Ji  Hi  Khi"),
                IqroLine(2, "دِ   ذِ   رِ   زِ   •   سِ   شِ   صِ", "Di  Dzi  Ri  Zi  •  Si  Syi  Shi"),
                IqroLine(3, "ضِ   طِ   ظِ   عِ   •   غِ   فِ   قِ", "Dhi  Thi  Zhi  'I  •  Ghi  Fi  Qi"),
                IqroLine(4, "كِ   لِ   مِ   نِ   •   وِ   هِ   يِ", "Ki  Li  Mi  Ni  •  Wi  Hi  Yi"),
                IqroLine(5, "عَلِمَ   •   سَمِعَ   •   شَهِدَ", "'A-li-ma  •  Sa-mi-'a  •  Sya-hi-da"),
                IqroLine(6, "حَسِبَ   •   رَحِمَ   •   نَدِمَ", "Ha-si-ba  •  Ro-hi-ma  •  Na-di-ma"),
                IqroLine(7, "فِيْ   بِيْ   تِيْ   •   قِيْلَ   •   سِيْقَ", "Fii  Bii  Tii  •  Qii-la  •  Sii-qo (Mad Ya' Sukun)"),
                IqroLine(8, "مَجِيْدٌ -> مَجِيْدَ   •   كَرِيْمَ   •   عَلِيْمَ", "Ma-jii-da  •  Ka-rii-ma  •  'A-lii-ma (Hal. $page)")
            )
            else -> listOf(
                IqroLine(1, "اُ   بُ   تُ   ثُ   •   جُ   حُ   خُ", "U  Bu  Tu  Tsu  •  Ju  Hu  Khu"),
                IqroLine(2, "كُتِبَ   •   خُلِقَ   •   ذُكِرَ", "Ku-ti-ba  •  Khu-li-qo  •  Dzu-ki-ro"),
                IqroLine(3, "حُشِرَ   •   سُئِلَ   •   رُزِقَ", "Hu-syi-ro  •  Su-i-la  •  Ru-zi-qo"),
                IqroLine(4, "بُوْ   تُوْ   ثُوْ   •   يَقُوْلُ   •   يَكُوْنُ", "Buu  Tuu  Tsuu  •  Ya-quu-lu  •  Ya-kuu-nu"),
                IqroLine(5, "نُوْرُهُ   •   رَسُوْلُهُ   •   غَفُوْرُ", "Nuu-ru-hu  •  Ro-suu-lu-hu  •  Gho-fuu-ru"),
                IqroLine(6, "اُوتِيَ   •   يُؤْمِنُ -> يُوْحِيْ", "Uu-ti-ya  •  Yuu-hii (Mad Dhommah & Kasrah)"),
                IqroLine(7, "شُهُوْدِ   •   قُعُوْدِ   •   وُجُوْهِ", "Syu-huu-di  •  Qu-'uu-di  •  Wu-juu-hi"),
                IqroLine(8, "قُلُوْبُهُمْ -> قُلُوْبُكُمْ • رُحَمَاءُ (Hal. $page)", "Evaluasi Fathah, Kasrah, Dhommah & Mad")
            )
        }
        return IqroPage(
            volume = 3,
            pageNumber = page,
            topic = if (page <= 12) "Hal. $page — Harakat Kasrah & Mad Ya' (بِيْ)" else "Hal. $page — Harakat Dhommah & Mad Wawu (بُوْ)",
            instruction = "Perjelas pengucapan vokal i (Kasrah) dan u (Dhommah) tanpa memanjang kecuali bertanda Mad.",
            lines = lines
        )
    }

    private fun buildJilid4Page(page: Int): IqroPage {
        val lines = when {
            page <= 10 -> listOf(
                IqroLine(1, "بً  بٍ  بٌ   •   تً  تٍ  تٌ   •   ثً  ثٍ  ثٌ", "Ban Bin Bun • Tan Tin Tun • Tsan Tsin Tsun"),
                IqroLine(2, "عَلِيْمًا   •   حَكِيْمًا   •   بَصِيْرًا", "'A-lii-man • Ha-kii-man • Ba-shii-ron"),
                IqroLine(3, "عَلِيْمٍ   •   حَكِيْمٍ   •   رَحِيْمٍ", "'A-lii-min • Ha-kii-min • Ro-hii-min"),
                IqroLine(4, "عَلِيْمٌ   •   حَكِيْمٌ   •   غَفُوْرٌ", "'A-lii-mun • Ha-kii-mun • Gho-fuu-run"),
                IqroLine(5, "يَوْمٍ   •   خَوْفٍ   •   بَيْتٍ   •   قَوْمٌ", "Yaw-min • Khaw-fin • Bay-tin • Qow-mun"),
                IqroLine(6, "لَيْلٌ   •   صَيْفٍ   •   عَيْنٌ", "Lay-lun • Shoy-fin • 'Ay-nun"),
                IqroLine(7, "اَلْحَمْدُ   •   اَلْعَالَمِيْنَ   •   اَلْمُفْلِحُوْنَ", "Al-ham-du • Al-'aa-la-mii-na • Al-muf-li-huu-na"),
                IqroLine(8, "نَعْبُدُ   •   نَسْتَعِيْنُ   •   مُسْتَقِيْمٍ (Hal. $page)", "Latihan huruf Sukun & Tanwin Jilid 4")
            )
            else -> listOf(
                IqroLine(1, "اَبْ  اَتْ  اَثْ  •  اَجْ  اَدْ  اَقْ  اَطْ", "Ab At Ats • Aj Ad Aq Ath (Qalqalah: Baju Di Toko)"),
                IqroLine(2, "يَقْطَعُ   •   يَدْخُلُ   •   يَجْعَلُ", "Yaq-tho-'u • Yad-khu-lu • Yaj-'a-lu (Mantul Qalqalah)"),
                IqroLine(3, "اَبْوَابًا   •   اَزْوَاجًا   •   اَوْتَادًا", "Ab-waa-ban • Az-waa-jan • Aw-taa-dan"),
                IqroLine(4, "اَنْعَمْتَ   •   مِنْ خَوْفٍ   •   مِنْ قَبْلُ", "An-'am-ta (Idzhar) • Min khow-fin • Ming-qob-lu"),
                IqroLine(5, "لَهُمْ فِيهَا   •   عَلَيْهِمْ وَلَا", "La-hum fii-haa • 'A-lay-him wa-laa (Mim Sukun jelas)"),
                IqroLine(6, "يَسْتَمِعُوْنَ   •   يَشْكُرُوْنَ   •   يُفْسِدُوْنَ", "Yas-ta-mi-'uu-na • Yasy-ku-ruu-na • Yuf-si-duu-na"),
                IqroLine(7, "قُلْ هُوَ اللّٰهُ اَحَدٌ   •   اَللّٰهُ الصَّمَدُ", "Qul hu-wal-loo-hu a-had • Al-loo-hush-sho-mad"),
                IqroLine(8, "لَمْ يَلِدْ وَلَمْ يُوْلَدْ (Hal. $page)", "Evaluasi Sukun, Qalqalah, Mim & Nun Sukun")
            )
        }
        return IqroPage(
            volume = 4,
            pageNumber = page,
            topic = if (page <= 10) "Hal. $page — Tanwin (ً ٍ ٌ) & Huruf Layyin (يْ / وْ)" else "Hal. $page — Huruf Sukun, Qalqalah & Mim/Nun Sukun",
            instruction = "Perhatikan bunyi mati (Sukun) jangan sampai memantul kecuali huruf Qalqalah (ق ط ب ج د).",
            lines = lines
        )
    }

    private fun buildJilid5Page(page: Int): IqroPage {
        val lines = when {
            page <= 14 -> listOf(
                IqroLine(1, "اَبَّ   اِبِّ   اُبُّ   •   اَتَّ   اِتِّ   اُتُّ", "Ab-ba Ib-bi Ub-bu • At-ta It-ti Ut-tu (Tasydid)"),
                IqroLine(2, "اِنَّ   •   اَنَّ   •   ثُمَّ   •   عَمَّ", "In-na • An-na • Tsum-ma • 'Am-ma (Ghunnah dengung 2 ketuk)"),
                IqroLine(3, "وَالشَّمْسِ   •   وَالضُّحٰى   •   وَاللَّيْلِ", "Wasy-syam-si • Wadh-dhu-haa • Wal-lay-li (Al Syamsiyah)"),
                IqroLine(4, "وَالْقَمَرِ   •   وَالْعَصْرِ   •   وَالْفَجْرِ", "Wal-qo-ma-ri • Wal-'ash-ri • Wal-faj-ri (Al Qamariyah)"),
                IqroLine(5, "مَنْ يَّقُوْلُ   •   مِنْ مَّاءٍ   •   مِنْ نُّوْرٍ", "May-ya-quu-lu • Mim-maa-in • Min-nuu-rin (Idgham Bighunnah)"),
                IqroLine(6, "مِنْ رَّبِّهِمْ   •   مِنْ لَّدُنْهُ   •   غَفُوْرٌ رَّحِيْمٌ", "Mir-rob-bi-him • Mil-la-dun-hu • Gho-fuu-rur-ro-hiim (Bilaghunnah)"),
                IqroLine(7, "عَلَى اللّٰهِ   •   بِسْمِ اللّٰهِ   •   سُبْحَانَ اللّٰهِ", "Tebal 'Alalloo-hi & Tipis Bis-mil-laa-hi (Lafadz Jalalah)"),
                IqroLine(8, "تَبَّتْ يَدَا اَبِيْ لَهَبٍ وَّتَبَّ (Hal. $page)", "Latihan Tasydid, Ghunnah & Idgham Jilid 5")
            )
            else -> listOf(
                IqroLine(1, "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ ۝", "Waqaf: Berhenti di akhir ayat (N menjadi mati: 'Aalamiin)"),
                IqroLine(2, "اَلرَّحْمٰنِ الرَّحِيْمِ ۝   •   مَالِكِ يَوْمِ الدِّيْنِ ۝", "Ar-rohmaa-nir-rohiim • Maa-li-ki yaw-mid-diin"),
                IqroLine(3, "رَحْمَةً -> رَحْمَهْ   •   جَنَّةٍ -> جَنَّهْ", "Ta' Marbuthah (ة) ketika waqaf dibaca Ha' sukun (h)"),
                IqroLine(4, "عَلِيْمًا -> عَلِيْمَا   •   حَكِيْمًا -> حَكِيْمَا", "Mad 'Iwadh: Fathatain ketika waqaf dibaca panjang 2 ketuk"),
                IqroLine(5, "اِهْدِنَا الصِّرَاطَ الْمُسْتَقِيْمَ ۝", "Ih-di-nash-shi-roo-thol mus-ta-qiim"),
                IqroLine(6, "وَالضَّالِّيْنَ ۝", "Wadh-dhooool-liiin (Mad Lazim 6 ketukan ditekan ke Lam)"),
                IqroLine(7, "اِنَّا اَعْطَيْنَاكَ الْكَوْثَرَ ۝", "In-naaa a'-thoy-naa-kal kaw-tsar"),
                IqroLine(8, "فَصَلِّ لِرَبِّكَ وَانْحَرْ ۝ (Hal. $page)", "Evaluasi Cara Waqaf & Mad Panjang Jilid 5")
            )
        }
        return IqroPage(
            volume = 5,
            pageNumber = page,
            topic = if (page <= 14) "Hal. $page — Tasydid, Ghunnah, Alif Lam & Idgham" else "Hal. $page — Cara Waqaf, Ta' Marbuthah & Mad Lazim",
            instruction = "Tahan dengung Ghunnah/Idgham Bighunnah selama 2 ketukan dan latih berhenti (Waqaf) sesuai kaidah.",
            lines = lines
        )
    }

    private fun buildJilid6Page(page: Int): IqroPage {
        val lines = when {
            page <= 16 -> listOf(
                IqroLine(1, "مِنْ بَعْدِ   •   اَنْبِئْهُمْ   •   سَمِيْعٌ بَصِيْرٌ", "Mim-ba'-di • Am-bi'-hum • Sa-mii-'um-ba-shiir (Iqlab)"),
                IqroLine(2, "مِنْ شَرِّ   •   اِنْسَانٌ   •   عَنْ صَلَاتِهِمْ", "Ming-syar-ri • Ing-saa-nun • 'Ang-sho-laa-ti-him (Ikhfa)"),
                IqroLine(3, "كُنْتُمْ   •   مِنْ قَبْلُ   •   يَنْطِقُ", "Kung-tum • Ming-qob-lu • Yang-thi-qu (Ikhfa Haqiqi)"),
                IqroLine(4, "هُمْ بِهِ   •   تَرْمِيْهِمْ بِحِجَارَةٍ", "Hum-bi-hi • Tar-mii-him-bi-hi-jaa-ro-tin (Ikhfa Syafawi)"),
                IqroLine(5, "لَهُمْ مَّغْفِرَةٌ   •   كَمْ مِّنْ فِئَةٍ", "La-hum-magh-fi-ro-tun • Kam-min-fi-a-tin (Idgham Mimi)"),
                IqroLine(6, "الم ۝   •   يس ۝   •   حم ۝   •   كهيعص ۝", "Alif Laaam Miiim • Yaa Siiin • Haa Miiim (Muqatha'ah)"),
                IqroLine(7, "لاَ  (Jangan Berhenti)   •   مـ (Wajib Berhenti)   •   قلى / صلى", "Pengenalan Tanda Waqaf Mushaf Al-Qur'an"),
                IqroLine(8, "قُلْ اَعُوْذُ بِرَبِّ النَّاسِ ۝ (Hal. $page)", "Latihan Tartil & Tajwid Jilid 6")
            )
            else -> listOf(
                IqroLine(1, "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ ۝", "Latihan Membaca Surat Pendek Al-Qur'an (Jilid 6)"),
                IqroLine(2, "وَالْعَصْرِ ۝ اِنَّ الْاِنْسَانَ لَفِيْ خُسْرٍ ۝", "Wal-'ashr • In-nal-ing-saa-na la-fii khusr"),
                IqroLine(3, "اِلَّا الَّذِيْنَ اٰمَنُوْا وَعَمِلُوا الصَّالِحَاتِ", "Il-lal-la-dzii-na aa-ma-nuu wa-'a-mi-lush-shoo-li-haat"),
                IqroLine(4, "وَتَوَاصَوْا بِالْحَقِّ ەۙ وَتَوَاصَوْا بِالصَّبْرِ ۝", "Wa-ta-waa-show bil-haqqi wa-ta-waa-show bish-shobr"),
                IqroLine(5, "اَلَمْ نَشْرَحْ لَكَ صَدْرَكَ ۝ وَوَضَعْنَا عَنْكَ وِزْرَكَ ۝", "A-lam nasy-roh la-ka shod-rok • Wa-wa-dho'-naa 'ang-ka wiz-rok"),
                IqroLine(6, "فَاِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ اِنَّ مَعَ الْعُسْرِ يُسْرًا ۝", "Fa-in-na ma-'al-'us-ri yus-roo • In-na ma-'al-'us-ri yus-roo"),
                IqroLine(7, "سَبِّحِ اسْمَ رَبِّكَ الْاَعْلَى ۝ الَّذِيْ خَلَقَ فَسَوّٰى ۝", "Sab-bi-his-ma rob-bi-kal a'-laa"),
                IqroLine(8, "Siap Masuk Al-Qur'an (EBTA Iqro Jilid 6 — Hal. $page)", "Pastikan panjang pendek, dengung, dan waqaf sempurna")
            )
        }
        return IqroPage(
            volume = 6,
            pageNumber = page,
            topic = if (page <= 16) "Hal. $page — Iqlab, Ikhfa, Tanda Waqaf & Huruf Muqatha'ah" else "Hal. $page — Pemantapan Tajwid & Ayat Al-Qur'an",
            instruction = "Siapkan santri membaca langsung Al-Qur'an dengan kaidah tajwid, ghunnah, dan waqaf yang benar.",
            lines = lines
        )
    }
}
