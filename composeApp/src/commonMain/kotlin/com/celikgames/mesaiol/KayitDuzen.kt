package com.celikgames.mesaiol

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Ekrana özel durum: başka ekrana gidip dönünce yazılan kaybolmasın */
@Suppress("UNCHECKED_CAST")
@Composable
private fun <T> Ekran.KayitDuzen.hatirla(ad: String, ilk: () -> T): MutableState<T> =
    bellek.getOrPut(ad) { mutableStateOf(ilk()) } as MutableState<T>

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun KayitDuzenEkrani(d: UygulamaDurum, e: Ekran.KayitDuzen) {
    val i = d.isim
    val k0 = e.kayit
    var tur by e.hatirla("tur") { k0?.tur ?: e.tur }
    var gun by e.hatirla("gun") { k0?.gun ?: e.gun }
    var oran by e.hatirla("oran") { k0?.oran ?: i.varsayilanOran(e.gun) }
    var oranElle by e.hatirla("oranElle") { k0 != null }
    var saatleGir by e.hatirla("saatleGir") { if (k0 != null) k0.bas >= 0 else d.v.ayar.saatleGir }
    var sure by e.hatirla("sure") { k0?.takeIf { it.dakika > 0 }?.let { saatSayi(it.dakika) } ?: "" }
    var bas by e.hatirla("bas") { k0?.bas?.takeIf { it >= 0 }?.let { saatMetni(it) } ?: "" }
    var bit by e.hatirla("bit") { k0?.bit?.takeIf { it >= 0 }?.let { saatMetni(it) } ?: "" }
    var yarim by e.hatirla("yarim") { k0?.yarimGun ?: 2 }
    var gunSayisi by e.hatirla("gunSayisi") { "1" }
    var atla by e.hatirla("atla") { true }
    var tutar by e.hatirla("tutar") { k0?.tutar?.let { Para.duzenle(it) } ?: "" }
    var not by e.hatirla("not") { k0?.not ?: "" }
    var silSor by remember { mutableStateOf(false) }
    var takvimAcik by remember { mutableStateOf(false) }

    // Gün değişince (elle değiştirilmediyse) o günün zammı gelsin
    fun gunDegis(g: Int) { gun = g; if (!oranElle) oran = i.varsayilanOran(g) }

    val dakika: Int? = when {
        tur != KayitTuru.MESAI && tur != KayitTuru.EKSIK_SAAT -> null
        saatleGir -> { val a = saatOku(bas); val b = saatOku(bit); if (a != null && b != null) ((b - a) % 1440 + 1440) % 1440 else null }
        else -> saatSayiOku(sure)
    }

    Column(Modifier.fillMaxSize()) {
        UstCubuk(if (k0 == null) (tur?.let { "${it.emoji} ${it.ad}" } ?: "Ne eklemek istiyorsun?") else "Kaydı düzenle", { d.geri() }) {
            if (k0 != null) IconButton({ silSor = true }) { Icon(Icons.Rounded.DeleteOutline, "Sil", tint = Renk.Gider) }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Tür seçimi (boş geldiyse ya da düzenlemede)
            if (tur == null || k0 != null) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KayitTuru.entries.filter { (it != KayitTuru.CALISMA || i.ucretTipi == UcretTipi.GUNLUK) && (it != KayitTuru.EKSIK_GUN || i.ucretTipi != UcretTipi.GUNLUK) }
                        .forEach { t -> SecimHap("${t.emoji} ${kisaAd(t)}", tur == t, Renk.tur(t)) { tur = t } }
                }
            }
            val t = tur ?: return@Column

            // Tarih
            Kart(ic = 10.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton({ gunDegis(gun - 1) }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "Önceki gün") }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        TextButton({ takvimAcik = true }) { Text(Tarih.uzun(gun), fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                        Soluk(gunTuruAdi(gun) + (Tatil.bul(gun)?.let { if (it.second) " · yarım gün tatil" else " · resmî tatil" } ?: "") + (if (gun == Tarih.bugun()) " · bugün" else ""), boyut = 12.5.sp)
                    }
                    IconButton({ gunDegis(gun + 1) }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "Sonraki gün") }
                }
            }

            when (t) {
                KayitTuru.MESAI, KayitTuru.EKSIK_SAAT -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecimHap("Süre yaz", !saatleGir) { saatleGir = false }
                        SecimHap("Başlangıç – bitiş", saatleGir) { saatleGir = true }
                    }
                    if (saatleGir) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Kutu(bas, { bas = it.take(5) }, "Başladı", Modifier.weight(1f), ipucu = "17:00")
                            Kutu(bit, { bit = it.take(5) }, "Bitti", Modifier.weight(1f), ipucu = "20:30")
                        }
                        Soluk(dakika?.let { "= ${sureYaz(it)}" + (if (saatOku(bit)!! < saatOku(bas)!!) " (gece yarısını geçiyor)" else "") } ?: "Saatleri 17:00 gibi yaz", boyut = 13.sp)
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(60, 90, 120, 180, 240, 300, 360, 480).forEach { dk -> SecimHap(sureYaz(dk), saatSayiOku(sure) == dk) { sure = saatSayi(dk) } }
                        }
                        Kutu(sure, { sure = it.take(5) }, "Kaç saat?", sonEk = "saat", ipucu = "2,5")
                    }
                    if (t == KayitTuru.MESAI) {
                        Text("Zam oranı", fontWeight = FontWeight.Bold)
                        OranSecici(oran, { oran = it; oranElle = true })
                        Soluk("${gunTuruAdi(gun)} için ayarındaki oran: %${i.varsayilanOran(gun)}. Saat ücreti × ${((100 + oran) / 100.0).toString().replace('.', ',')}", boyut = 13.sp)
                    }
                    if (dakika != null && dakika > 0 && i.ucret > 0) {
                        val ornek = Kayit(0, gun, t, dakika = dakika, oran = oran)
                        Kart(renk = Renk.tur(t).copy(alpha = 0.12f)) {
                            Text(if (t == KayitTuru.MESAI) "Bu mesai: ${Para.yaz(i.mesaiTutari(ornek))}" else "Maaştan düşer: ${Para.yaz(i.kayitEtkisi(ornek)!!)}", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                            Soluk("${saatYaz(dakika)} × ${Para.yaz(kotlin.math.round(i.saatUcreti()).toLong(), kurusGoster = true)} saat ücreti" + if (t == KayitTuru.MESAI) " × ${((100 + oran) / 100.0).toString().replace('.', ',')}" else "", boyut = 13.sp)
                        }
                    }
                }
                KayitTuru.IZIN, KayitTuru.RAPOR, KayitTuru.EKSIK_GUN, KayitTuru.CALISMA -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecimHap("Tam gün", yarim == 2) { yarim = 2 }
                        SecimHap("Yarım gün", yarim == 1) { yarim = 1 }
                    }
                    if (k0 == null) {
                        Kutu(gunSayisi, { gunSayisi = it.filter { c -> c.isDigit() }.take(2) }, "Kaç gün üst üste?", sonEk = "gün")
                        if ((gunSayisi.toIntOrNull() ?: 1) > 1) Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(atla, { atla = it })
                            Text("Pazarları ve resmî tatilleri atla", fontSize = 14.sp)
                        }
                    }
                    Soluk(when (t) {
                        KayitTuru.IZIN -> "Yıllık izin ücretlidir, maaştan düşmez. Kalan iznini Bu ay ekranında görürsün."
                        KayitTuru.RAPOR -> if (i.raporDus && i.ucretTipi != UcretTipi.GUNLUK) "Raporlu günler maaştan düşülür (Ayarlar'dan kapatabilirsin). SGK geçici iş göremezlik ödeneğini ayrıca öder." else "Raporlu gün işaretlenir, maaştan düşülmez."
                        KayitTuru.EKSIK_GUN -> "Ücretsiz izin ya da gelinmeyen gün: günlük ücret (maaş ÷ 30) kadar düşer."
                        else -> "Çalıştığın her gün için yevmiye eklenir."
                    }, boyut = 13.sp)
                }
                KayitTuru.EK, KayitTuru.KESINTI -> {
                    Kutu(tutar, { tutar = it }, "Tutar", sonEk = Para.simge)
                    val hazir = if (t == KayitTuru.EK) listOf("Prim", "İkramiye", "Yol parası", "Yemek parası", "Bayram harçlığı", "Bahşiş") else listOf("Avans", "Ceza", "Borç taksiti", "Diğer kesinti")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        hazir.forEach { h -> SecimHap(h, not == h) { not = h } }
                    }
                    Soluk(if (t == KayitTuru.EK) "Ele geçen (net) tutarı yaz; toplamına eklenir." else "Aldığın avans ya da kesinti toplamdan düşer.", boyut = 13.sp)
                }
            }
            Kutu(not, { not = it.take(80) }, if (t == KayitTuru.EK || t == KayitTuru.KESINTI) "Açıklama" else "Not (isteğe bağlı)", sayi = false, ipucu = "Örn. sayım, gece vardiyası")
            Spacer(Modifier.height(8.dp))
        }
        val t = tur
        if (t != null) {
            val gecerli = when (t) {
                KayitTuru.MESAI, KayitTuru.EKSIK_SAAT -> dakika != null && dakika > 0
                KayitTuru.EK, KayitTuru.KESINTI -> (Para.oku(tutar) ?: 0) > 0
                else -> true
            }
            Column(Modifier.padding(16.dp)) {
                BuyukDugme(if (k0 == null) "Kaydet" else "Değişikliği kaydet", if (t == KayitTuru.MESAI) Renk.mesaiGecis else Renk.anaGecis, etkin = gecerli) {
                    val temel = Kayit(
                        k0?.id ?: 0, gun, t,
                        dakika = dakika ?: 0, oran = oran, yarimGun = yarim,
                        tutar = Para.oku(tutar) ?: 0,
                        bas = if (saatleGir && dakika != null) saatOku(bas) ?: -1 else -1,
                        bit = if (saatleGir && dakika != null) saatOku(bit) ?: -1 else -1,
                        not = not.trim(),
                    )
                    val n = gunSayisi.toIntOrNull()?.coerceIn(1, 60) ?: 1
                    if (k0 == null && n > 1 && t in listOf(KayitTuru.IZIN, KayitTuru.RAPOR, KayitTuru.EKSIK_GUN, KayitTuru.CALISMA)) {
                        var g = gun; var eklenen = 0
                        while (eklenen < n) {
                            if (!(atla && (Tarih.haftaGunu(g) == 7 || Tatil.bul(g)?.second == false))) { d.kayitKaydet(temel.copy(gun = g)); eklenen++ }
                            g++
                        }
                        d.mesaj = "$n gün eklendi"
                    } else d.kayitKaydet(temel)
                    if (t == KayitTuru.MESAI || t == KayitTuru.EKSIK_SAAT) d.ayar { it.copy(saatleGir = saatleGir) }
                    d.geri()
                    titret(true)
                }
            }
        }
    }

    if (takvimAcik) {
        val s = rememberDatePickerState(initialSelectedDateMillis = gun * 86_400_000L)
        DatePickerDialog(
            onDismissRequest = { takvimAcik = false },
            confirmButton = { TextButton({ s.selectedDateMillis?.let { gunDegis((it / 86_400_000L).toInt()) }; takvimAcik = false }) { Text("Tamam") } },
            dismissButton = { TextButton({ takvimAcik = false }) { Text("Vazgeç") } },
        ) { DatePicker(s) }
    }
    if (silSor && k0 != null) {
        AlertDialog({ silSor = false }, title = { Text("Kayıt silinsin mi?") }, text = { Text(i.kayitBaslik(k0) + " · " + Tarih.kisa(k0.gun)) },
            confirmButton = { TextButton({ silSor = false; d.kayitSil(k0); d.geri() }) { Text("Sil", color = Renk.Gider) } },
            dismissButton = { TextButton({ silSor = false }) { Text("Vazgeç") } })
    }
}
