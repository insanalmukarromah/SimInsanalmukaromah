package com.example.domain

import com.example.data.model.HancaStatus
import com.example.data.model.YaumiyahLog

object NarrativeFormatter {

    const val CLOSING_PRAYER_MESSAGE =
        "Terima kasih Ayah/Bunda, semoga segala upaya kita dalam mendidik anak-anak kita menjadi jariyah dan memperingan hisab kita di akhirat nanti. Semoga anak kita, Allah jadikan anak yang Soleh/Solehah."

    fun formatHancaNarrative(
        studentName: String,
        materialDetail: String,
        status: HancaStatus
    ): String {
        return when (status) {
            HancaStatus.LANCAR ->
                "Alhamdulillah ananda bernama $studentName membaca Iqro/Al-Qur’an $materialDetail dengan baik dan lancar. Lanjutkan latihan bersama Ayah/Bunda di rumah ya."
            HancaStatus.BELUM_LANCAR ->
                "Ananda bernama $studentName membaca Iqro/Al-Qur’an $materialDetail belum lancar. Tingkatkan latihan bersama Ayah/Bunda di rumah ya."
            HancaStatus.DIULANGI ->
                "Ananda bernama $studentName membaca Iqro/Al-Qur’an $materialDetail harus diulangi. Tingkatkan latihan intensif bersama Ayah/Bunda di rumah ya."
            HancaStatus.PERLU_BIMBINGAN ->
                "Ananda bernama $studentName membaca Iqro/Al-Qur’an $materialDetail harus diulangi. Harus mendapatkan bimbingan secara intensif bersama Ayah/Bunda di rumah ya."
        }
    }

    fun formatMemorizationNarrative(studentName: String, topic: String): String {
        return "Ananda bernama $studentName sedang menghafal $topic, mohon dampingi prosesnya ya Ayah Bunda."
    }

    fun formatYaumiyahNarrative(studentName: String, log: YaumiyahLog): String {
        val prayerComplete = log.subuh && log.dzuhur && log.ashar && log.maghrib && log.isya
        val allComplete = if (log.shaumActive) prayerComplete && log.shaumDone else prayerComplete
        return if (allComplete) {
            "Alhamdulillah Ayah Bunda sudah mendampingi ibadah ananda $studentName dengan baik."
        } else {
            "Ayah/Bunda tetap semangat untuk terus mengingatkan dan mendampingi ibadah ananda $studentName ya..!"
        }
    }
}
