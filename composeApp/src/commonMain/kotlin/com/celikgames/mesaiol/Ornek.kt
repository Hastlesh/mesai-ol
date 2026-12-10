package com.celikgames.mesaiol

/** Mağaza ekran görüntüleri ve masaüstü testi için örnek veri (bugünden geriye 3 ay) */
object Ornek {
    fun veri(tema: String = "", brut: Boolean = false): Veri {
        val b = Tarih.bugun()
        var id = 10
        val k = mutableListOf<Kayit>()
        fun ekle(g: Int, t: KayitTuru, dk: Int = 0, oran: Int = 50, yarim: Int = 2, tutar: Long = 0, not: String = "", bas: Int = -1, bit: Int = -1) {
            k += Kayit(++id, g, t, dk, oran, yarim, tutar, bas, bit, not)
        }
        val is_ = Is(1, "Fabrika", UcretTipi.AYLIK, if (brut) 42_000_00 else 36_000_00, brut, oranlar = Oranlar(50, 50, 100, 100), izinHakki = 14)
        // Son 95 gün: hafta içi bazı akşamlar 2-3 saat, bazı cumartesiler 5 saat, ara sıra pazar
        for (g in b - 95..b) {
            val hg = Tarih.haftaGunu(g)
            val tatil = Tatil.bul(g)
            when {
                tatil != null && !tatil.second -> if (g % 2 == 0) ekle(g, KayitTuru.MESAI, 480, is_.oranlar.tatil, not = "Bayram nöbeti")
                hg in 1..5 && g % 3 == 0 -> ekle(g, KayitTuru.MESAI, if (g % 2 == 0) 120 else 150, 50, bas = 17 * 60 + 30, bit = if (g % 2 == 0) 19 * 60 + 30 else 20 * 60)
                hg == 6 && g % 2 == 0 -> ekle(g, KayitTuru.MESAI, 300, is_.oranlar.cumartesi, not = "Sayım")
                hg == 7 && g % 5 == 0 -> ekle(g, KayitTuru.MESAI, 360, is_.oranlar.pazar)
            }
        }
        // Bu dönem: bir yarım gün izin, bir avans, yol parası
        val don = is_.donem(b)
        ekle(don.bas + 3, KayitTuru.EK, tutar = 1_500_00, not = "Yol parası")
        ekle(minOf(b, don.bas + 6), KayitTuru.KESINTI, tutar = 5_000_00, not = "Avans")
        ekle(minOf(b - 1, don.bas + 1), KayitTuru.IZIN, yarim = 1)
        // Geçen ay: 2 gün rapor
        val gecen = is_.oncekiDonem(don)
        ekle(gecen.bas + 9, KayitTuru.RAPOR); ekle(gecen.bas + 10, KayitTuru.RAPOR)
        ekle(gecen.bas + 4, KayitTuru.IZIN); ekle(gecen.bas + 5, KayitTuru.IZIN)
        ekle(gecen.bit - 2, KayitTuru.EK, tutar = 4_000_00, not = "Prim")
        val ikinci = Is(2, "Hafta sonu kafe", UcretTipi.SAATLIK, 180_00, false, aylikSaat = 40, oranlar = Oranlar(25, 25, 50, 100))
        return Veri(
            isler = listOf(is_.copy(kayitlar = k.sortedBy { it.gun }, sonKullanilan = listOf(120_050, 180_050, 300_050)), ikinci),
            seciliIs = 1, ayar = Ayarlar(tema = tema, karsilamaGoruldu = true), sonId = id,
        )
    }
}
