package com.celikgames.mesaiol

import kotlinx.serialization.Serializable

/**
 * Basit PDF çizim listesi: yerleşim burada (ortak kod), çizim telefonda (Android PdfDocument · iPhone UIGraphicsPDFRenderer).
 * Koordinatlar punto, sol üst köşe (0,0), A4 = 595 × 842.
 */
@Serializable
data class PdfOp(
    /** "y" yazı · "k" dolu kutu · "c" çizgi */
    val t: String,
    val x: Float, val y: Float,
    val g: Float = 0f,
    val h: Float = 0f,
    val s: String = "",
    val boyut: Float = 10f,
    val kalin: Boolean = false,
    val renk: Long = 0xFF1F2937,
    /** 0 sol · 1 orta · 2 sağ (x = sağ kenar) */
    val hiza: Int = 0,
    val yaricap: Float = 0f,
)

@Serializable
data class PdfBelge(val sayfalar: List<List<PdfOp>>, val gen: Float = 595f, val yuk: Float = 842f)

private const val KOYU = 0xFF1F2937
private const val SOLUK = 0xFF6B7280
private const val CIZGI = 0xFFE5E7EB
private const val ANA = 0xFF4338CA
private const val ANA_ACIK = 0xFFEEF0FF
private const val ZEBRA = 0xFFF8F9FC
private const val KIRMIZI = 0xFFD9363E
private const val YESIL = 0xFF12A150
private const val BEYAZ = 0xFFFFFFFF
private const val GEN = 595f
private const val YUK = 842f
private const val KENAR = 36f
private const val ALT_SINIR = YUK - 60f

private class Cizim {
    val sayfalar = mutableListOf<MutableList<PdfOp>>()
    private var s = mutableListOf<PdfOp>()
    fun yeniSayfa() { s = mutableListOf(); sayfalar += s }
    fun yazi(x: Float, y: Float, metin: String, boyut: Float = 10f, kalin: Boolean = false, renk: Long = KOYU, hiza: Int = 0, gen: Float = 0f) {
        if (metin.isNotEmpty()) s += PdfOp("y", x, y, gen, 0f, metin, boyut, kalin, renk, hiza)
    }
    fun kutu(x: Float, y: Float, g: Float, h: Float, renk: Long, yaricap: Float = 0f) { s += PdfOp("k", x, y, g, h, renk = renk, yaricap = yaricap) }
    fun cizgi(x1: Float, y1: Float, x2: Float, y2: Float, renk: Long = CIZGI, kalinlik: Float = 0.6f) { s += PdfOp("c", x1, y1, x2, y2, boyut = kalinlik, renk = renk) }
}

/** Dönem raporu: özet + gün gün kayıtlar (işverene göstermek ya da saklamak için) */
fun donemRaporu(i: Is, d: Donem): PdfBelge {
    val c = Cizim(); c.yeniSayfa()
    val o = i.ozet(d)
    var y = KENAR
    c.kutu(0f, 0f, GEN, 86f, ANA)
    c.yazi(KENAR, 22f, "Mesai Raporu", 22f, true, BEYAZ)
    c.yazi(KENAR, 52f, "${i.ad} · ${d.ad} (${Tarih.noktali(d.bas)} – ${Tarih.noktali(d.bit)})", 11f, false, BEYAZ)
    c.yazi(GEN - KENAR, 26f, "Mesai Ol", 11f, true, BEYAZ, hiza = 2)
    y = 104f

    // Özet kutuları
    val kutular = listOf(
        "Toplam mesai" to saatYaz(o.mesaiDk),
        "Mesai ücreti" to Para.yaz(o.mesai),
        "Tahmini ele geçen" to Para.yaz(o.net),
    )
    val kg = (GEN - 2 * KENAR - 2 * 10f) / 3
    kutular.forEachIndexed { n, (a, b) ->
        val x = KENAR + n * (kg + 10f)
        c.kutu(x, y, kg, 54f, ANA_ACIK, 8f)
        c.yazi(x + 10f, y + 9f, a, 9f, false, SOLUK)
        c.yazi(x + 10f, y + 25f, b, 15f, true, KOYU, gen = kg - 16f)
    }
    y += 70f

    // Hesap dökümü
    c.yazi(KENAR, y, "Hesap dökümü", 12f, true); y += 20f
    val satirlar = hesapSatirlari(i, o)
    satirlar.forEach { (a, b) ->
        c.yazi(KENAR, y, a, 10f, false, SOLUK, gen = 380f)
        c.yazi(GEN - KENAR, y, b, 10f, true, if (b.startsWith("-")) KIRMIZI else KOYU, hiza = 2)
        y += 15f
    }
    c.cizgi(KENAR, y + 2f, GEN - KENAR, y + 2f); y += 10f

    // Kayıtlar tablosu
    y += 8f
    c.yazi(KENAR, y, "Kayıtlar", 12f, true); y += 20f
    val sutun = floatArrayOf(KENAR, KENAR + 70f, KENAR + 130f, KENAR + 330f)
    fun baslikSatiri() {
        c.kutu(KENAR, y - 4f, GEN - 2 * KENAR, 20f, ANA_ACIK, 4f)
        c.yazi(sutun[0] + 4f, y, "Tarih", 9f, true); c.yazi(sutun[1], y, "Gün", 9f, true)
        c.yazi(sutun[2], y, "Kayıt", 9f, true); c.yazi(sutun[3], y, "Not", 9f, true)
        c.yazi(GEN - KENAR - 4f, y, "Tutar", 9f, true, hiza = 2)
        y += 22f
    }
    baslikSatiri()
    val kayitlar = i.kayitlar.filter { it.gun in d }
    if (kayitlar.isEmpty()) { c.yazi(KENAR + 4f, y, "Bu dönemde kayıt yok.", 10f, false, SOLUK); y += 16f }
    kayitlar.forEachIndexed { n, k ->
        if (y > ALT_SINIR) { c.yeniSayfa(); y = KENAR; baslikSatiri() }
        if (n % 2 == 1) c.kutu(KENAR, y - 3f, GEN - 2 * KENAR, 17f, ZEBRA)
        c.yazi(sutun[0] + 4f, y, Tarih.noktali(k.gun), 9f)
        c.yazi(sutun[1], y, Tarih.GUN_KISA[Tarih.haftaGunu(k.gun) - 1], 9f, false, SOLUK)
        c.yazi(sutun[2], y, i.kayitBaslik(k), 9f, gen = 190f)
        c.yazi(sutun[3], y, if (k.tur == KayitTuru.EK || k.tur == KayitTuru.KESINTI) "" else k.not, 9f, false, SOLUK, gen = 120f)
        i.kayitEtkisi(k)?.let { e -> c.yazi(GEN - KENAR - 4f, y, Para.yaz(e, isaret = true), 9f, true, if (e < 0) KIRMIZI else YESIL, hiza = 2) }
        y += 17f
    }
    // Alt bilgi
    c.sayfalar.forEachIndexed { n, s ->
        s += PdfOp("y", KENAR, YUK - 34f, 0f, 0f, "Mesai Ol ile hazırlandı · ${Tarih.noktali(Tarih.bugun())} · Tutarlar tahminidir; kesin tutar bordronuzdadır.", 8f, false, SOLUK)
        s += PdfOp("y", GEN - KENAR, YUK - 34f, 0f, 0f, "${n + 1}/${c.sayfalar.size}", 8f, false, SOLUK, 2)
    }
    return PdfBelge(c.sayfalar)
}

/** "Nasıl hesaplandı" satırları (ekranda ve PDF'te aynı) */
fun hesapSatirlari(i: Is, o: Ozet): List<Pair<String, String>> {
    val l = mutableListOf<Pair<String, String>>()
    val saatU = Para.yaz(kotlin.math.round(o.saatUcreti).toLong(), kurusGoster = true)
    when (i.ucretTipi) {
        UcretTipi.AYLIK -> l += "Aylık ${if (i.brut) "brüt" else "net"} maaş" to Para.yaz(o.temel)
        UcretTipi.SAATLIK -> l += "Saat ücreti × ${i.aylikSaat} saat" to Para.yaz(o.temel)
        UcretTipi.GUNLUK -> l += "Yevmiye × ${gunYaz(o.calismaGun + (if (o.izinGun > 0) o.izinGun else 0))}" to Para.yaz(o.temel)
    }
    o.mesaiSatirlar.forEach { m ->
        l += "Mesai %${m.oran} zamlı: ${saatYaz(m.dakika)} × $saatU × ${(100 + m.oran) / 100.0}".replace('.', ',') to Para.yaz(m.tutar, isaret = true)
    }
    if (o.eksikGunTutar > 0) l += "Eksik gün: ${gunYaz(o.eksikGun)} × günlük ücret" to Para.yaz(-o.eksikGunTutar)
    if (o.raporTutar > 0) l += "Raporlu: ${gunYaz(o.raporGun)} × günlük ücret" to Para.yaz(-o.raporTutar)
    if (o.eksikSaatTutar > 0) l += "Eksik çalışma: ${saatYaz(o.eksikDk)}" to Para.yaz(-o.eksikSaatTutar)
    o.bordro?.let { b ->
        l += "Brüt toplam" to Para.yaz(o.brutToplam)
        l += "SGK işçi payı (%14)" to Para.yaz(-kotlin.math.round(b.sgk * 100).toLong())
        l += "İşsizlik sigortası (%1)" to Para.yaz(-kotlin.math.round(b.issizlik * 100).toLong())
        if (b.gelirVergisi > 0.005) l += "Gelir vergisi (asgari ücret istisnası düşüldü)" to Para.yaz(-kotlin.math.round(b.gelirVergisi * 100).toLong())
        if (b.damga > 0.005) l += "Damga vergisi" to Para.yaz(-kotlin.math.round(b.damga * 100).toLong())
    }
    if (o.ek > 0) l += "Ek ödemeler" to Para.yaz(o.ek, isaret = true)
    if (o.kesinti > 0) l += "Avans / kesintiler" to Para.yaz(-o.kesinti)
    l += "Tahmini ele geçen" to Para.yaz(o.net)
    return l
}
