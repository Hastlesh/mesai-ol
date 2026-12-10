package com.celikgames.mesaiol

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class Sekme(val ad: String) { BuAy("Bu ay"), Kayitlar("Kayıtlar"), Rapor("Rapor"), Ayarlar("Ayarlar") }

sealed class Ekran {
    data object Karsilama : Ekran()
    data object Ana : Ekran()
    /** yeni kayıt (gun + tur) ya da düzenleme (kayit) */
    data class KayitDuzen(val kayit: Kayit?, val gun: Int, val tur: KayitTuru? = null) : Ekran() {
        val bellek = mutableMapOf<String, Any>()
    }
    /** İş ayarları: isId null = yeni iş */
    data class IsAyar(val isId: Int?, val ilk: Boolean = false) : Ekran()
    data object Hesaplama : Ekran()
    data object Isler : Ekran()
    data class GunE(val gun: Int) : Ekran()
}

class UygulamaDurum(private val kapsam: CoroutineScope) {
    var v by mutableStateOf(Veri())
        private set
    var sekme by mutableStateOf(Sekme.BuAy)
    val yigin = mutableStateListOf<Ekran>()
    val ekran: Ekran get() = yigin.lastOrNull() ?: Ekran.Ana
    var mesaj by mutableStateOf<String?>(null)
    /** Bu ay ve Kayıtlar sekmesinde gösterilen dönemin içindeki bir gün */
    var gosterilenGun by mutableStateOf(Tarih.bugun())

    init {
        Depo.oku("veri")?.let { s -> runCatching { v = JSON.decodeFromString(Veri.serializer(), s) } }
        Para.simge = v.ayar.para
        if (!v.ayar.karsilamaGoruldu) yigin += Ekran.Karsilama
    }

    val isim: Is get() = v.isler.firstOrNull { it.id == v.seciliIs } ?: v.isler.first()
    val donem: Donem get() = isim.donem(gosterilenGun)
    val ozet: Ozet get() = isim.ozet(donem)

    /* ---------------- gezinme ---------------- */

    fun git(e: Ekran) { yigin += e }
    fun geri(): Boolean {
        if (yigin.isEmpty()) {
            if (sekme != Sekme.BuAy) { sekme = Sekme.BuAy; return true }
            return false
        }
        if (yigin.last() is Ekran.Karsilama) return false
        yigin.removeAt(yigin.lastIndex); return true
    }
    fun anaya() { yigin.clear() }

    fun oncekiDonem() { gosterilenGun = isim.oncekiDonem(donem).bas }
    fun sonrakiDonem() { gosterilenGun = isim.sonrakiDonem(donem).bas }
    fun buDoneme() { gosterilenGun = Tarih.bugun() }

    /* ---------------- kayıt ---------------- */

    private var kaydetIsi: Job? = null
    private fun degistir(f: (Veri) -> Veri) {
        v = f(v)
        kaydetIsi?.cancel()
        kaydetIsi = kapsam.launch { delay(400); hemenKaydet() }
    }
    fun hemenKaydet() { runCatching { Depo.yaz("veri", JSON.encodeToString(Veri.serializer(), v)) } }

    private fun isDegistir(id: Int = isim.id, f: (Is) -> Is) = degistir { it.copy(isler = it.isler.map { i -> if (i.id == id) f(i) else i }) }

    private fun yeniId(): Int { val n = v.sonId + 1; degistir { it.copy(sonId = n) }; return n }

    fun kayitKaydet(k: Kayit): Kayit {
        val id = if (k.id == 0) yeniId() else k.id
        val y = k.copy(id = id)
        isDegistir { i ->
            val son = if (y.tur == KayitTuru.MESAI) (listOf(y.dakika * 1000 + y.oran) + i.sonKullanilan.filter { it != y.dakika * 1000 + y.oran }).take(4) else i.sonKullanilan
            i.copy(kayitlar = (i.kayitlar.filter { it.id != id } + y).sortedWith(compareBy({ it.gun }, { it.id })), sonKullanilan = son)
        }
        gosterilenGun = y.gun
        mesaj = if (k.id == 0) "${y.tur.emoji} Kaydedildi" else "Değişiklik kaydedildi"
        return y
    }

    private var silinen: Kayit? = null
    fun kayitSil(k: Kayit) {
        silinen = k
        isDegistir { i -> i.copy(kayitlar = i.kayitlar.filter { it.id != k.id }) }
        mesaj = "Silindi"
    }
    fun geriAl() { silinen?.let { s -> isDegistir { i -> i.copy(kayitlar = (i.kayitlar + s).sortedWith(compareBy({ it.gun }, { it.id }))) } }; silinen = null; mesaj = "Geri alındı" }
    val geriAlinabilir: Boolean get() = silinen != null && mesaj == "Silindi"

    fun gunKayitlari(g: Int) = isim.kayitlar.filter { it.gun == g }

    /* ---------------- işler ---------------- */

    fun isKaydet(i: Is): Is {
        val id = if (i.id == 0) yeniId() else i.id
        val y = i.copy(id = id)
        degistir { it.copy(isler = if (it.isler.any { x -> x.id == id }) it.isler.map { x -> if (x.id == id) y.copy(kayitlar = x.kayitlar, sonKullanilan = x.sonKullanilan) else x } else it.isler + y, seciliIs = id) }
        return y
    }
    fun isSec(id: Int) { degistir { it.copy(seciliIs = id) }; mesaj = "${isim.ad} seçildi" }
    fun isSil(id: Int) {
        if (v.isler.size <= 1) return
        degistir { val l = it.isler.filter { x -> x.id != id }; it.copy(isler = l, seciliIs = if (it.seciliIs == id) l.first().id else it.seciliIs) }
        mesaj = "İş silindi"
    }

    /* ---------------- ayarlar ---------------- */

    fun ayar(f: (Ayarlar) -> Ayarlar) { degistir { it.copy(ayar = f(it.ayar)) }; Para.simge = v.ayar.para }

    fun karsilamaBitti(i: Is) {
        isKaydet(i)
        ayar { it.copy(karsilamaGoruldu = true) }
        yigin.clear(); sekme = Sekme.BuAy
        mesaj = "Hazır! Şimdi mesailerini ekleyebilirsin"
    }

    /* ---------------- yedek ---------------- */

    fun yedekMetni(): String = JSON.encodeToString(Veri.serializer(), v)

    /** Yedek dosyasını paylaşır (telefon değişince geri yüklemek için) */
    fun yedekPaylas() {
        hemenKaydet()
        val t = Tarih.ymd(Tarih.bugun())
        val ad = "pdf/MesaiOl_yedek_${t[0]}-${t[1].toString().padStart(2, '0')}-${t[2].toString().padStart(2, '0')}.json"
        if (Cihaz.dosyaYaz(ad, yedekMetni().encodeToByteArray())) Cihaz.dosyaGonder(ad, "application/json") else mesaj = "Yedek dosyası yazılamadı"
    }

    /** Yedekten geri yükleme: başarılıysa true */
    fun yedektenYukle(metin: String): Boolean {
        val y = runCatching { JSON.decodeFromString(Veri.serializer(), metin.trim()) }.getOrNull() ?: return false
        if (y.isler.isEmpty()) return false
        degistir { y.copy(ayar = y.ayar.copy(karsilamaGoruldu = true)) }
        hemenKaydet(); yigin.clear(); sekme = Sekme.BuAy; gosterilenGun = Tarih.bugun()
        mesaj = "Yedek yüklendi: ${y.isler.sumOf { it.kayitlar.size }} kayıt"
        return true
    }

    fun yedekDosyasiSec() {
        Cihaz.dosyaSec { veri ->
            if (veri == null) return@dosyaSec
            if (!yedektenYukle(veri.decodeToString())) mesaj = "Bu dosya Mesai Ol yedeği değil"
        }
    }

    fun hepsiniSil() {
        degistir { Veri(ayar = it.ayar.copy(karsilamaGoruldu = false)) }
        hemenKaydet(); yigin.clear(); yigin += Ekran.Karsilama
    }

    /* ---------------- dışa aktarma ---------------- */

    fun pdfPaylas(d: Donem = donem) {
        val ad = "MesaiOl_${dosyaAdi(isim.ad)}_${Tarih.noktali(d.bas)}.pdf"
        if (Cihaz.pdfYaz(donemRaporu(isim, d), ad)) Cihaz.dosyaGonder("pdf/$ad", "application/pdf") else mesaj = "PDF hazırlanamadı"
    }

    fun excelPaylas(d: Donem = donem) {
        val ad = "pdf/MesaiOl_${dosyaAdi(isim.ad)}_${Tarih.noktali(d.bas)}.csv"
        if (Cihaz.dosyaYaz(ad, csvMetni(isim, d).encodeToByteArray())) Cihaz.dosyaGonder(ad, "text/csv") else mesaj = "Dosya yazılamadı"
    }
}

/** Dosya adında Türkçe harf ve boşluk olmasın */
fun dosyaAdi(s: String): String {
    val tr = mapOf('ç' to 'c', 'Ç' to 'C', 'ğ' to 'g', 'Ğ' to 'G', 'ı' to 'i', 'İ' to 'I', 'ö' to 'o', 'Ö' to 'O', 'ş' to 's', 'Ş' to 'S', 'ü' to 'u', 'Ü' to 'U')
    return s.map { tr[it] ?: it }.joinToString("").map { if (it.isLetterOrDigit() && it.code < 128) it else '_' }.joinToString("")
        .replace(Regex("_+"), "_").trim('_').take(30).ifEmpty { "Is" }
}

/** Kaydın kısa açıklaması (liste satırı) */
fun Is.kayitBaslik(k: Kayit): String = when (k.tur) {
    KayitTuru.MESAI -> "${sureYaz(k.dakika)} mesai · %${k.oran} zamlı"
    KayitTuru.EKSIK_SAAT -> "${sureYaz(k.dakika)} eksik çalışma"
    KayitTuru.EK, KayitTuru.KESINTI -> k.not.ifBlank { k.tur.ad }
    else -> "${k.tur.ad} · ${gunYaz(k.yarimGun)}"
}

/** Kaydın tutara etkisi (kuruş, işaretli); etkisizse null */
fun Is.kayitEtkisi(k: Kayit): Long? = when (k.tur) {
    KayitTuru.MESAI -> mesaiTutari(k)
    KayitTuru.EK -> k.tutar
    KayitTuru.KESINTI -> -k.tutar
    KayitTuru.EKSIK_SAAT -> -kotlin.math.round(k.dakika / 60.0 * saatUcreti()).toLong()
    KayitTuru.EKSIK_GUN -> if (ucretTipi == UcretTipi.GUNLUK) null else -kotlin.math.round(k.yarimGun / 2.0 * gunUcreti()).toLong()
    KayitTuru.RAPOR -> if (ucretTipi == UcretTipi.GUNLUK || !raporDus) null else -kotlin.math.round(k.yarimGun / 2.0 * gunUcreti()).toLong()
    KayitTuru.CALISMA -> kotlin.math.round(k.yarimGun / 2.0 * ucret).toLong()
    KayitTuru.IZIN -> if (ucretTipi == UcretTipi.GUNLUK) kotlin.math.round(k.yarimGun / 2.0 * ucret).toLong() else null
}

fun csvMetni(i: Is, d: Donem): String {
    val sb = StringBuilder("﻿")
    fun h(s: String) = "\"" + s.replace("\"", "\"\"") + "\""
    fun t(k: Long) = Para.duzenle(k).ifEmpty { "0" }
    sb.append("Tarih;Gün;Tür;Süre (saat);Zam %;Gün sayısı;Tutar (TL);Not\n")
    i.kayitlar.filter { it.gun in d }.forEach { k ->
        val saat = if (k.tur == KayitTuru.MESAI || k.tur == KayitTuru.EKSIK_SAAT) (k.dakika / 60.0).toString().replace('.', ',') else ""
        val gun = if (k.tur in listOf(KayitTuru.IZIN, KayitTuru.RAPOR, KayitTuru.EKSIK_GUN, KayitTuru.CALISMA)) (k.yarimGun / 2.0).toString().replace('.', ',') else ""
        sb.append(listOf(Tarih.noktali(k.gun), Tarih.GUNLER[Tarih.haftaGunu(k.gun) - 1], k.tur.ad, saat, if (k.tur == KayitTuru.MESAI) "${k.oran}" else "", gun,
            i.kayitEtkisi(k)?.let { t(it) } ?: "", k.not).joinToString(";") { h(it) }).append('\n')
    }
    val o = i.ozet(d)
    sb.append('\n').append(h("Dönem")).append(';').append(h(d.ad)).append('\n')
    sb.append(h("Toplam mesai (saat)")).append(';').append(h((o.mesaiDk / 60.0).toString().replace('.', ','))).append('\n')
    sb.append(h("Mesai ücreti")).append(';').append(h(t(o.mesai))).append('\n')
    sb.append(h("Tahmini ele geçen")).append(';').append(h(t(o.net))).append('\n')
    return sb.toString()
}
