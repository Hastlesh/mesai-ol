package com.celikgames.mesaiol

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

val JSON = Json { ignoreUnknownKeys = true; explicitNulls = false; encodeDefaults = true; coerceInputValues = true }

/** Ücret şekli: aylık maaş · saat ücreti (ayda X saat) · yevmiye (çalışılan gün başına) */
enum class UcretTipi(val ad: String, val soru: String) {
    AYLIK("Aylık maaş", "Aylık maaşın ne kadar?"),
    SAATLIK("Saat ücreti", "Saat ücretin ne kadar?"),
    GUNLUK("Yevmiye (günlük)", "Günlük ücretin (yevmiye) ne kadar?"),
}

/**
 * Bir günün kaydı. Bir güne birden çok kayıt girilebilir (ör. 2 saat mesai + yol parası).
 * MESAI: dakika × saat ücreti × (1 + oran/100) · EKSIK_GUN: maaştan gün düşer (gun yarım = 0.5)
 * EKSIK_SAAT: geç kalma / erken çıkma, saat ücreti kadar düşer · IZIN: yıllık izin (ücretli, düşmez)
 * RAPOR: raporlu gün (ayara göre maaştan düşer) · CALISMA: yevmiyecinin çalıştığı gün · EK: prim, ikramiye, yol, yemek (eklenir)
 * KESINTI: avans, ceza, diğer (düşer)
 */
enum class KayitTuru(val ad: String, val emoji: String) {
    MESAI("Fazla mesai", "⏱️"),
    CALISMA("Çalıştığım gün", "🧱"),
    IZIN("Yıllık izin", "🏖️"),
    RAPOR("Raporlu", "🩺"),
    EKSIK_GUN("Eksik gün / ücretsiz izin", "🚫"),
    EKSIK_SAAT("Geç kalma / eksik saat", "⏰"),
    EK("Ek ödeme (prim, yol, yemek…)", "🎁"),
    KESINTI("Avans / kesinti", "💸"),
}

@Serializable
data class Kayit(
    val id: Int,
    val gun: Int,
    val tur: KayitTuru,
    /** MESAI / EKSIK_SAAT: dakika */
    val dakika: Int = 0,
    /** MESAI: zam yüzdesi (50 = %50 zamlı, saat ücretinin 1,5 katı) */
    val oran: Int = 50,
    /** EKSIK_GUN / IZIN / RAPOR / CALISMA: gün × 2 (yarım gün = 1, tam gün = 2) */
    val yarimGun: Int = 2,
    /** EK / KESINTI: kuruş */
    val tutar: Long = 0,
    /** Başlangıç-bitiş saati girildiyse (dakika, gece yarısını geçebilir), yoksa -1 */
    val bas: Int = -1,
    val bit: Int = -1,
    val not: String = "",
)

/** Mesai zam oranları (yüzde): hafta içi, cumartesi, pazar, resmî tatil */
@Serializable
data class Oranlar(val haftaici: Int = 50, val cumartesi: Int = 50, val pazar: Int = 100, val tatil: Int = 100)

/** Bir iş / çalışan: ayarları ve kayıtları ayrı tutulur (ikinci iş ya da işverenin çalışanları için) */
@Serializable
data class Is(
    val id: Int,
    val ad: String = "İşim",
    val ucretTipi: UcretTipi = UcretTipi.AYLIK,
    /** aylık maaş / saat ücreti / yevmiye (kuruş) */
    val ucret: Long = 0,
    /** ücret brüt mü (true) net mi (false) */
    val brut: Boolean = false,
    /** Aylıkçının saat ücreti böleni (yasal 225) — saat ücretlide aylık normal çalışma saati */
    val aylikSaat: Int = 225,
    /** Yevmiyecinin bir günlük normal çalışma süresi (dakika); saat ücreti = yevmiye ÷ bu */
    val gunlukDk: Int = 450,
    val oranlar: Oranlar = Oranlar(),
    /** Maaş dönemi başlangıç günü (1 = ayın 1'i — 31'i; 15 = 15'inden ertesi ayın 14'üne) */
    val donemGunu: Int = 1,
    /** Raporlu günler maaştan düşülsün mü (SGK ödeneği ayrıca gelir) */
    val raporDus: Boolean = true,
    /** Yıllık izin hakkı (gün), kalan izin için */
    val izinHakki: Int = 14,
    val kayitlar: List<Kayit> = emptyList(),
    /** Gece vardiyası gibi düzenli mesaiye özel hazır seçimler: (dakika, oran) */
    val sonKullanilan: List<Int> = emptyList(),
)

@Serializable
data class Ayarlar(
    val tema: String = "",
    val karsilamaGoruldu: Boolean = false,
    val para: String = "₺",
    /** Başlangıç/bitiş saatiyle mi girilsin (true) yoksa süre mi (false) */
    val saatleGir: Boolean = false,
)

@Serializable
data class Veri(
    val surum: Int = 1,
    val isler: List<Is> = listOf(Is(1)),
    val seciliIs: Int = 1,
    val ayar: Ayarlar = Ayarlar(),
    val sonId: Int = 1,
)

/* ------------------------------------------------------------ tarih (gün numarası) */

object Tarih {
    /** yıl/ay/gün → 1970-01-01'den beri gün */
    fun gunNo(y: Int, m: Int, d: Int): Int {
        val yy = if (m <= 2) y - 1 else y
        val era = (if (yy >= 0) yy else yy - 399) / 400
        val yoe = yy - era * 400
        val mp = (m + 9) % 12
        val doy = (153 * mp + 2) / 5 + d - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    /** gün → [yıl, ay, gün] */
    fun ymd(g: Int): IntArray {
        val z = g + 719468
        val era = (if (z >= 0) z else z - 146096) / 146097
        val doe = z - era * 146097
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val d = doy - (153 * mp + 2) / 5 + 1
        val m = if (mp < 10) mp + 3 else mp - 9
        return intArrayOf(yoe + era * 400 + (if (m <= 2) 1 else 0), m, d)
    }

    fun bugun(): Int { val t = yerelTarih(simdiMs()); return gunNo(t[0], t[1], t[2]) }

    /** 1=Pzt .. 7=Paz */
    fun haftaGunu(g: Int): Int = ((g + 3) % 7 + 7) % 7 + 1

    /** ay anahtarı: yıl*12 + (ay-1) */
    fun ayNo(g: Int): Int { val t = ymd(g); return t[0] * 12 + t[1] - 1 }
    fun ayBasi(ayNo: Int): Int = gunNo(ayNo / 12, ayNo % 12 + 1, 1)
    fun aySonu(ayNo: Int): Int = ayBasi(ayNo + 1) - 1
    fun ayGunSayisi(ayNo: Int): Int = aySonu(ayNo) - ayBasi(ayNo) + 1

    val AYLAR = listOf("Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran", "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık")
    val GUNLER = listOf("Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar")
    val GUN_KISA = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")

    fun ayAdi(ayNo: Int) = "${AYLAR[ayNo % 12]} ${ayNo / 12}"
    fun kisa(g: Int): String { val t = ymd(g); return "${t[2]} ${AYLAR[t[1] - 1]}" }
    fun uzun(g: Int): String { val t = ymd(g); return "${t[2]} ${AYLAR[t[1] - 1]} ${t[0]}, ${GUNLER[haftaGunu(g) - 1]}" }
    fun noktali(g: Int): String { val t = ymd(g); return "${t[2].toString().padStart(2, '0')}.${t[1].toString().padStart(2, '0')}.${t[0]}" }

    fun goreli(g: Int): String = when (g - bugun()) {
        0 -> "Bugün"; -1 -> "Dün"; 1 -> "Yarın"; else -> "${kisa(g)} ${GUN_KISA[haftaGunu(g) - 1]}"
    }
}

/** dakika → "2 sa 30 dk" / "45 dk" / "3 sa" */
fun sureYaz(dk: Int): String {
    val s = dk / 60; val d = dk % 60
    return when { s == 0 -> "$d dk"; d == 0 -> "$s sa"; else -> "$s sa $d dk" }
}

/** dakika → "2,5 saat" */
fun saatYaz(dk: Int): String {
    val s = dk / 60.0
    val m = if (dk % 60 == 0) "${dk / 60}" else ((kotlin.math.round(s * 100) / 100.0).toString().replace('.', ','))
    return "$m saat"
}

/** gün içi dakika → "08:30" */
fun saatMetni(dk: Int): String { val x = ((dk % 1440) + 1440) % 1440; return "${(x / 60).toString().padStart(2, '0')}:${(x % 60).toString().padStart(2, '0')}" }

/** "8:30" / "0830" / "8" → dakika; okunamazsa null */
fun saatOku(m: String): Int? {
    val s = m.trim().replace('.', ':').replace(',', ':')
    val (a, b) = when {
        s.contains(':') -> s.substringBefore(':') to s.substringAfter(':')
        s.length == 4 -> s.take(2) to s.drop(2)
        s.length == 3 -> s.take(1) to s.drop(1)
        else -> s to "0"
    }
    val h = a.toIntOrNull() ?: return null; val d = b.ifEmpty { "0" }.toIntOrNull() ?: return null
    if (h !in 0..24 || d !in 0..59 || (h == 24 && d > 0)) return null
    return h * 60 + d
}

/** yarım gün sayısı → "1 gün" / "1,5 gün" / "yarım gün" */
fun gunYaz(yarim: Int): String = when {
    yarim == 1 -> "yarım gün"
    yarim % 2 == 0 -> "${yarim / 2} gün"
    else -> "${yarim / 2},5 gün"
}

/* ------------------------------------------------------------ para */

object Para {
    var simge = "₺"

    /** 123456 kuruş → "1.234,56 ₺" (kuruş 0 ise gösterilmez) */
    fun yaz(kurus: Long, isaret: Boolean = false, kurusGoster: Boolean = false): String {
        val n = if (kurus < 0) -kurus else kurus
        val tl = n / 100; val kr = (n % 100).toInt()
        val tlMetin = tl.toString().reversed().chunked(3).joinToString(".").reversed()
        val govde = if (kr != 0 || kurusGoster) "$tlMetin,${kr.toString().padStart(2, '0')}" else tlMetin
        val on = when { kurus < 0 -> "-"; isaret && kurus > 0 -> "+"; else -> "" }
        return if (simge == "₺") "$on$govde $simge" else "$on$simge$govde"
    }

    /** Kuruşsuz yuvarlak gösterim (büyük kartlar) */
    fun tam(kurus: Long): String = yaz(kotlin.math.round(kurus / 100.0).toLong() * 100)

    /** "1.234,5" / "1234.50" / "12" → kuruş; okunamazsa null */
    fun oku(metin: String): Long? {
        var s = metin.trim().replace(" ", "").replace("₺", "").replace("$", "").replace("€", "")
        if (s.isEmpty()) return null
        s = if (s.contains(',')) s.replace(".", "").replace(',', '.')
        else if (s.count { it == '.' } == 1 && s.substringAfter('.').length in 1..2) s
        else s.replace(".", "")
        val d = s.toDoubleOrNull() ?: return null
        if (d < 0 || d > 1e11) return null
        return kotlin.math.round(d * 100).toLong()
    }

    /** kuruş → düzenleme kutusu metni: "1234,5" */
    fun duzenle(kurus: Long): String {
        if (kurus == 0L) return ""
        val tl = kurus / 100; val kr = kurus % 100
        return if (kr == 0L) "$tl" else "$tl,${kr.toString().padStart(2, '0').trimEnd('0')}"
    }
}

/** Türkçe küçük harf (arama için) */
fun trKucuk(s: String): String = s.replace('I', 'ı').replace('İ', 'i').lowercase()
