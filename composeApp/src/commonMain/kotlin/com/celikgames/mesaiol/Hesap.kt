package com.celikgames.mesaiol

import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

/* ============================================================ resmî tatiller
 * 2429 sayılı Kanun. Dinî bayramlar Diyanet takvimine göre (2025–2027 doğrulandı, 2026-12-10).
 * Arife ve 28 Ekim öğleden sonra yarım gündür.
 */
object Tatil {
    private val sabit = mapOf(
        101 to "Yılbaşı", 423 to "Ulusal Egemenlik ve Çocuk Bayramı", 501 to "Emek ve Dayanışma Günü",
        519 to "Atatürk'ü Anma, Gençlik ve Spor Bayramı", 715 to "Demokrasi ve Milli Birlik Günü",
        830 to "Zafer Bayramı", 1029 to "Cumhuriyet Bayramı",
    )
    /** yıl → (arife, bayramın ilk günü, gün sayısı) */
    private val ramazan = mapOf(2025 to Triple(329, 330, 3), 2026 to Triple(319, 320, 3), 2027 to Triple(308, 309, 3))
    private val kurban = mapOf(2025 to Triple(605, 606, 4), 2026 to Triple(526, 527, 4), 2027 to Triple(515, 516, 4))

    /** Bilinen son yıl (sonrası için kullanıcıya not gösterilir) */
    const val SON_YIL = 2027

    /** null: tatil değil · (ad, yarım mı) */
    fun bul(g: Int): Pair<String, Boolean>? {
        val t = Tarih.ymd(g); val ag = t[1] * 100 + t[2]; val y = t[0]
        val dini = mutableListOf<Pair<String, Boolean>>()
        fun bayram(b: Triple<Int, Int, Int>?, ad: String) {
            b ?: return
            if (ag == b.first) dini += "$ad arifesi" to true
            val ilk = Tarih.gunNo(y, b.second / 100, b.second % 100)
            if (g - ilk in 0 until b.third) dini += "$ad ${g - ilk + 1}. gün" to false
        }
        bayram(ramazan[y], "Ramazan Bayramı"); bayram(kurban[y], "Kurban Bayramı")
        dini.firstOrNull { !it.second }?.let { return it }
        sabit[ag]?.let { return it to false }
        if (ag == 1028) return "Cumhuriyet Bayramı arifesi" to true
        return dini.firstOrNull()
    }
}

/* ============================================================ maaş dönemi */

data class Donem(val bas: Int, val bit: Int) {
    val ad: String get() {
        val a = Tarih.ymd(bas); val b = Tarih.ymd(bit)
        return if (a[2] == 1 && Tarih.aySonu(Tarih.ayNo(bas)) == bit) Tarih.ayAdi(Tarih.ayNo(bas))
        else "${a[2]} ${Tarih.AYLAR[a[1] - 1].take(3)} – ${b[2]} ${Tarih.AYLAR[b[1] - 1].take(3)} ${b[0]}"
    }
    val gunler: IntRange get() = bas..bit
    operator fun contains(g: Int) = g in bas..bit
}

/** g gününü içeren maaş dönemi (donemGunu: dönemin başladığı ayın günü) */
fun Is.donem(g: Int): Donem {
    fun basGunu(ayNo: Int) = Tarih.ayBasi(ayNo) + min(donemGunu, Tarih.ayGunSayisi(ayNo)) - 1
    val ay = Tarih.ayNo(g)
    val buAyBas = basGunu(ay)
    return if (g >= buAyBas) Donem(buAyBas, basGunu(ay + 1) - 1) else Donem(basGunu(ay - 1), buAyBas - 1)
}

fun Is.oncekiDonem(d: Donem) = donem(d.bas - 1)
fun Is.sonrakiDonem(d: Donem) = donem(d.bit + 1)

/** Günün türüne göre varsayılan mesai zammı */
fun Is.varsayilanOran(g: Int): Int = when {
    Tatil.bul(g) != null -> oranlar.tatil
    Tarih.haftaGunu(g) == 7 -> oranlar.pazar
    Tarih.haftaGunu(g) == 6 -> oranlar.cumartesi
    else -> oranlar.haftaici
}

fun gunTuruAdi(g: Int): String = Tatil.bul(g)?.first ?: when (Tarih.haftaGunu(g)) { 7 -> "Pazar"; 6 -> "Cumartesi"; else -> "Hafta içi" }

/** Saat ücreti (kuruş, ondalıklı) */
fun Is.saatUcreti(): Double = when (ucretTipi) {
    UcretTipi.AYLIK -> if (aylikSaat > 0) ucret.toDouble() / aylikSaat else 0.0
    UcretTipi.SAATLIK -> ucret.toDouble()
    UcretTipi.GUNLUK -> if (gunlukDk > 0) ucret.toDouble() / (gunlukDk / 60.0) else 0.0
}

/** Bir günlük ücret (eksik gün düşümü için): aylık ÷ 30 */
fun Is.gunUcreti(): Double = when (ucretTipi) {
    UcretTipi.AYLIK -> ucret / 30.0
    UcretTipi.SAATLIK -> ucret.toDouble() * aylikSaat / 30.0
    UcretTipi.GUNLUK -> ucret.toDouble()
}

/** Bir mesai kaydının tutarı (kuruş) */
fun Is.mesaiTutari(k: Kayit): Long = round(k.dakika / 60.0 * saatUcreti() * (100 + k.oran) / 100.0).toLong()

/* ============================================================ bordro (brüt → net) */

/** Yıllık bordro değerleri. 2027 açıklanınca eklenecek; bilinmeyen yıl için en yakın bilinen kullanılır. */
data class BordroYili(val yil: Int, val asgariBrut: Double, val dilimler: List<Pair<Double, Int>>)

object Bordro {
    // Ücret gelirleri tarifesi (Resmî Gazete 31.12.2025 / 2024 sonu), asgari ücret (TL)
    private val yillar = listOf(
        BordroYili(2025, 26_005.50, listOf(158_000.0 to 15, 330_000.0 to 20, 1_200_000.0 to 27, 4_300_000.0 to 35, Double.MAX_VALUE to 40)),
        BordroYili(2026, 33_030.00, listOf(190_000.0 to 15, 400_000.0 to 20, 1_500_000.0 to 27, 5_300_000.0 to 35, Double.MAX_VALUE to 40)),
    )
    const val SGK = 0.14
    const val ISSIZLIK = 0.01
    const val DAMGA = 0.00759

    fun yil(y: Int): BordroYili = yillar.lastOrNull { it.yil <= y } ?: yillar.first()
    fun guncelMi(y: Int) = yillar.any { it.yil == y }

    /** Kümülatif matraha göre vergi (TL) */
    fun vergi(matrah: Double, b: BordroYili): Double {
        var kalan = matrah; var alt = 0.0; var v = 0.0
        for ((ust, oran) in b.dilimler) {
            if (kalan <= 0) break
            val dilim = min(kalan, ust - alt)
            v += dilim * oran / 100.0
            kalan -= dilim; alt = ust
        }
        return v
    }

    data class Sonuc(
        val brut: Double, val sgk: Double, val issizlik: Double, val gelirVergisi: Double, val damga: Double, val net: Double,
        val yil: Int, val kumulatif: Double,
    )

    /** brüt (TL) → net. ay: 1..12, onceki: yıl başından bu aya kadarki gelir vergisi matrahı (TL) */
    fun hesapla(brut: Double, y: Int, ay: Int, onceki: Double): Sonuc {
        val b = yil(y)
        val sgk = brut * SGK; val iss = brut * ISSIZLIK
        val matrah = brut - sgk - iss
        val gv = vergi(onceki + matrah, b) - vergi(onceki, b)
        // Asgari ücrete isabet eden vergi istisnası (asgari ücretin kümülatif matrahı üzerinden)
        val am = b.asgariBrut * (1 - SGK - ISSIZLIK)
        val istisna = vergi(am * ay, b) - vergi(am * (ay - 1), b)
        val gvSon = max(0.0, gv - istisna)
        val damga = max(0.0, (brut - b.asgariBrut) * DAMGA)
        return Sonuc(brut, sgk, iss, gvSon, damga, brut - sgk - iss - gvSon - damga, y, onceki + matrah)
    }
}

/* ============================================================ dönem özeti */

data class MesaiSatir(val oran: Int, val dakika: Int, val tutar: Long)

data class Ozet(
    val donem: Donem,
    val saatUcreti: Double,
    val temel: Long,
    val mesaiDk: Int,
    val mesai: Long,
    val mesaiSatirlar: List<MesaiSatir>,
    val eksikGun: Int, val eksikGunTutar: Long,
    val raporGun: Int, val raporTutar: Long,
    val eksikDk: Int, val eksikSaatTutar: Long,
    val izinGun: Int, val calismaGun: Int,
    val ek: Long, val kesinti: Long,
    /** brüt ücretliyse: maaş + mesai − düşümler (brüt) ve bordro */
    val brutToplam: Long, val bordro: Bordro.Sonuc?,
    /** eline geçecek (yaklaşık) */
    val net: Long,
) {
    val dusum: Long get() = eksikGunTutar + raporTutar + eksikSaatTutar
}

private fun tl(k: Double) = k / 100.0
private fun kr(t: Double) = round(t * 100).toLong()

/** Dönemin brüt (ya da net ücretliyse net) kazancı: maaş − düşümler + mesai. Ek ödeme ve kesinti hariç. */
private fun Is.donemKazanci(kayitlar: List<Kayit>): Triple<Long, Long, Long> {
    val gunU = gunUcreti(); val saatU = saatUcreti()
    val mesai = kayitlar.filter { it.tur == KayitTuru.MESAI }.sumOf { mesaiTutari(it) }
    val temel = when (ucretTipi) {
        UcretTipi.AYLIK -> ucret
        UcretTipi.SAATLIK -> ucret * aylikSaat
        UcretTipi.GUNLUK -> round(kayitlar.filter { it.tur == KayitTuru.CALISMA || it.tur == KayitTuru.IZIN }.sumOf { it.yarimGun } / 2.0 * ucret).toLong()
    }
    val gunluk = ucretTipi == UcretTipi.GUNLUK
    val eksikGun = if (gunluk) 0 else kayitlar.filter { it.tur == KayitTuru.EKSIK_GUN }.sumOf { it.yarimGun }
    val rapor = if (gunluk || !raporDus) 0 else kayitlar.filter { it.tur == KayitTuru.RAPOR }.sumOf { it.yarimGun }
    val eksikDk = kayitlar.filter { it.tur == KayitTuru.EKSIK_SAAT }.sumOf { it.dakika }
    val dusum = round(eksikGun / 2.0 * gunU).toLong() + round(rapor / 2.0 * gunU).toLong() + round(eksikDk / 60.0 * saatU).toLong()
    return Triple(temel, mesai, dusum)
}

fun Is.ozet(d: Donem): Ozet {
    val k = kayitlar.filter { it.gun in d }
    val gunU = gunUcreti(); val saatU = saatUcreti()
    val gunluk = ucretTipi == UcretTipi.GUNLUK
    val (temel, mesai, _) = donemKazanci(k)
    val mesaiK = k.filter { it.tur == KayitTuru.MESAI }
    val satirlar = mesaiK.groupBy { it.oran }.map { (o, l) -> MesaiSatir(o, l.sumOf { it.dakika }, l.sumOf { mesaiTutari(it) }) }.sortedBy { it.oran }
    val eksikGun = k.filter { it.tur == KayitTuru.EKSIK_GUN }.sumOf { it.yarimGun }
    val raporGun = k.filter { it.tur == KayitTuru.RAPOR }.sumOf { it.yarimGun }
    val eksikDk = k.filter { it.tur == KayitTuru.EKSIK_SAAT }.sumOf { it.dakika }
    val eksikGunT = if (gunluk) 0 else round(eksikGun / 2.0 * gunU).toLong()
    val raporT = if (gunluk || !raporDus) 0 else round(raporGun / 2.0 * gunU).toLong()
    val eksikSaatT = round(eksikDk / 60.0 * saatU).toLong()
    val ek = k.filter { it.tur == KayitTuru.EK }.sumOf { it.tutar }
    val kesinti = k.filter { it.tur == KayitTuru.KESINTI }.sumOf { it.tutar }
    val brutToplam = max(0L, temel + mesai - eksikGunT - raporT - eksikSaatT)

    var bordro: Bordro.Sonuc? = null
    val net = if (brut) {
        // Vergi yılı ve ayı: maaşın ödendiği dönem sonu
        val t = Tarih.ymd(d.bit)
        var onceki = 0.0
        var p = oncekiDonem(d)
        val onceki_ = mutableListOf<Donem>()
        while (Tarih.ymd(p.bit)[0] == t[0] && onceki_.size < 12) { onceki_ += p; p = oncekiDonem(p) }
        for (od in onceki_.reversed()) {
            val (te, me, du) = donemKazanci(kayitlar.filter { it.gun in od })
            val b = max(0L, te + me - du)
            onceki = Bordro.hesapla(tl(b.toDouble()), t[0], Tarih.ymd(od.bit)[1], onceki).kumulatif
        }
        bordro = Bordro.hesapla(tl(brutToplam.toDouble()), t[0], t[1], onceki)
        kr(bordro.net)
    } else brutToplam
    return Ozet(
        d, saatU, temel, mesaiK.sumOf { it.dakika }, mesai, satirlar,
        eksikGun, eksikGunT, raporGun, raporT, eksikDk, eksikSaatT,
        k.filter { it.tur == KayitTuru.IZIN }.sumOf { it.yarimGun },
        k.filter { it.tur == KayitTuru.CALISMA }.sumOf { it.yarimGun },
        ek, kesinti, brutToplam, bordro, net + ek - kesinti,
    )
}

/** Takvim yılı içindeki toplam mesai (dakika) — yasal sınır yılda 270 saat */
fun Is.yillikMesaiDk(yil: Int): Int = kayitlar.filter { it.tur == KayitTuru.MESAI && Tarih.ymd(it.gun)[0] == yil }.sumOf { it.dakika }

/** Takvim yılında kullanılan yıllık izin (yarım gün sayısı) */
fun Is.kullanilanIzin(yil: Int): Int = kayitlar.filter { it.tur == KayitTuru.IZIN && Tarih.ymd(it.gun)[0] == yil }.sumOf { it.yarimGun }

const val YASAL_MESAI_SINIRI_DK = 270 * 60
