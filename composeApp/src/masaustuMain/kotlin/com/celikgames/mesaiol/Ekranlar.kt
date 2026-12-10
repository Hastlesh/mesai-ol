package com.celikgames.mesaiol

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.jetbrains.skia.EncodedImageFormat
import java.io.File

/**
 * Başsız ekran görüntüsü üretici: her senaryo için uygulamayı kurar, bir ekrana götürür, PNG kaydeder.
 * Telefon boyutu 412x915 dp, yoğunluk 2.5 → 1030x2288 px. Çıktı: ekran/<ad>.png
 * "_uzun" ile biten senaryolar 5200 px yüksekliğinde (kaydırmadan tamamı).
 */
fun main(args: Array<String>) {
    val klasor = File("ekran").apply { mkdirs() }
    val b = Tarih.bugun()
    val senaryolar = linkedMapOf<String, Pair<Veri?, (UygulamaDurum) -> Unit>>(
        "01_karsilama_uzun" to (null to { _ -> }),
        "02_buay_uzun" to (Ornek.veri() to { _ -> }),
        "03_buay" to (Ornek.veri() to { _ -> }),
        "04_mesai_ekle" to (Ornek.veri() to { d -> d.git(Ekran.KayitDuzen(null, b, KayitTuru.MESAI)) }),
        "05_mesai_saatli" to (Ornek.veri() to { d ->
            val e = Ekran.KayitDuzen(null, b, KayitTuru.MESAI)
            e.bellek["saatleGir"] = mutableStateOf(true); e.bellek["bas"] = mutableStateOf("22:00"); e.bellek["bit"] = mutableStateOf("02:30")
            d.git(e)
        }),
        "06_hesaplama_uzun" to (Ornek.veri() to { d -> d.git(Ekran.Hesaplama) }),
        "07_hesaplama_brut_uzun" to (Ornek.veri(brut = true) to { d -> d.git(Ekran.Hesaplama) }),
        "08_kayitlar" to (Ornek.veri() to { d -> d.sekme = Sekme.Kayitlar }),
        "09_rapor_uzun" to (Ornek.veri() to { d -> d.sekme = Sekme.Rapor }),
        "10_ayarlar_uzun" to (Ornek.veri() to { d -> d.sekme = Sekme.Ayarlar }),
        "11_is_ayar_uzun" to (Ornek.veri() to { d -> d.git(Ekran.IsAyar(1)) }),
        "12_gun" to (Ornek.veri() to { d -> d.git(Ekran.GunE(d.isim.kayitlar.last { it.tur == KayitTuru.MESAI }.gun)) }),
        "13_izin_ekle" to (Ornek.veri() to { d -> d.git(Ekran.KayitDuzen(null, b, KayitTuru.IZIN)) }),
        "14_ek_odeme" to (Ornek.veri() to { d -> d.git(Ekran.KayitDuzen(null, b, KayitTuru.EK)) }),
        "15_isler" to (Ornek.veri() to { d -> d.git(Ekran.Isler) }),
        "16_koyu" to (Ornek.veri("koyu") to { _ -> }),
        "17_bos_buay" to (Veri(ayar = Ayarlar(karsilamaGoruldu = true)) to { _ -> }),
        "18_saatlik_is" to (Ornek.veri() to { d -> d.isSec(2) }),
        "19_pdf" to (Ornek.veri() to { d -> Cihaz.pdfYaz(donemRaporu(d.isim, d.donem), "rapor.pdf"); Cihaz.pdfYaz(donemRaporu(d.isim, d.isim.oncekiDonem(d.donem)), "gecen.pdf") }),
        "20_yevmiye" to (Veri(isler = listOf(Is(1, "İnşaat", UcretTipi.GUNLUK, 1_500_00, kayitlar = (b - 12..b).filter { Tarih.haftaGunu(it) != 7 }.mapIndexed { n, g -> Kayit(100 + n, g, KayitTuru.CALISMA, yarimGun = if (n == 3) 1 else 2) } + Kayit(200, b - 2, KayitTuru.MESAI, 120, 50))), ayar = Ayarlar(karsilamaGoruldu = true), sonId = 300) to { _ -> }),
    )
    val sec = args.firstOrNull() ?: "hepsi"
    senaryolar.filterKeys { sec == "hepsi" || it.contains(sec) }.forEach { (ad, s) ->
        Depo.harita.clear()
        s.first?.let { Depo.yaz("veri", JSON.encodeToString(Veri.serializer(), it)) }
        val d = UygulamaDurum(CoroutineScope(Dispatchers.Unconfined))
        s.second(d)
        d.mesaj = null
        val sahne = ImageComposeScene(1030, if (ad.endsWith("_uzun")) 5200 else 2288, Density(2.5f)) { App(d) }
        var t = 0L
        repeat(30) { sahne.render(t); t += 100_000_000L }
        val resim = sahne.render(t)
        File(klasor, "$ad.png").writeBytes(resim.encodeToData(EncodedImageFormat.PNG)!!.bytes)
        sahne.close()
        println("ekran/$ad.png")
    }
    kotlin.system.exitProcess(0)
}
