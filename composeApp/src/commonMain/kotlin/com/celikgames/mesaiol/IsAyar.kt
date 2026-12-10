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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Sayı / tutar kutusu */
@Composable
fun Kutu(deger: String, degis: (String) -> Unit, etiket: String, modifier: Modifier = Modifier, sayi: Boolean = true, sonEk: String? = null, ipucu: String? = null) {
    OutlinedTextField(
        deger, degis, modifier.fillMaxWidth(), label = { Text(etiket) }, singleLine = true,
        placeholder = ipucu?.let { { Text(it) } },
        suffix = sonEk?.let { { Text(it, fontWeight = FontWeight.Bold) } },
        keyboardOptions = KeyboardOptions(keyboardType = if (sayi) KeyboardType.Decimal else KeyboardType.Text),
        shape = RoundedCornerShape(16.dp),
    )
}

/** Zam oranı seçimi: hazır yüzdeler + istenen oran */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OranSecici(oran: Int, degis: (Int) -> Unit, hazir: List<Int> = listOf(25, 50, 100, 150, 200)) {
    var ozelAcik by remember { mutableStateOf(false) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        hazir.forEach { o -> SecimHap("%$o", oran == o) { degis(o) } }
        SecimHap(if (oran !in hazir) "%$oran ✎" else "Başka", oran !in hazir) { ozelAcik = true }
    }
    if (ozelAcik) {
        var m by remember { mutableStateOf(oran.toString()) }
        AlertDialog(
            onDismissRequest = { ozelAcik = false },
            title = { Text("Zam oranı (%)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Soluk("Örnek: %50 zamlı = saat ücretinin 1,5 katı · %100 = 2 katı · %0 = zamsız (normal ücret)")
                    Kutu(m, { m = it.filter { c -> c.isDigit() }.take(3) }, "Yüzde", sonEk = "%")
                }
            },
            confirmButton = { TextButton({ m.toIntOrNull()?.let { if (it in 0..500) degis(it) }; ozelAcik = false }) { Text("Tamam") } },
            dismissButton = { TextButton({ ozelAcik = false }) { Text("Vazgeç") } },
        )
    }
}

/** İş ayar formu (karşılamada ve Ayarlar → İş bilgileri'nde). Dönüş: kaydedilecek iş */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IsFormu(ilk: Is, kaydetMetni: String, adGoster: Boolean = true, kaydet: (Is) -> Unit) {
    var ad by remember { mutableStateOf(ilk.ad) }
    var tip by remember { mutableStateOf(ilk.ucretTipi) }
    var ucret by remember { mutableStateOf(Para.duzenle(ilk.ucret)) }
    var brut by remember { mutableStateOf(ilk.brut) }
    var aylikSaat by remember { mutableStateOf(ilk.aylikSaat.toString()) }
    var gunlukSaat by remember { mutableStateOf(saatSayi(ilk.gunlukDk)) }
    var hi by remember { mutableStateOf(ilk.oranlar.haftaici) }
    var cmt by remember { mutableStateOf(ilk.oranlar.cumartesi) }
    var paz by remember { mutableStateOf(ilk.oranlar.pazar) }
    var tat by remember { mutableStateOf(ilk.oranlar.tatil) }
    var donemGunu by remember { mutableStateOf(ilk.donemGunu) }
    var raporDus by remember { mutableStateOf(ilk.raporDus) }
    var izin by remember { mutableStateOf(ilk.izinHakki.toString()) }
    var ayrinti by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (adGoster) Kutu(ad, { ad = it.take(30) }, "İşin ya da çalışanın adı", sayi = false, ipucu = "Örn. Fabrika, Ahmet usta")

        Text("Nasıl ücret alıyorsun?", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            UcretTipi.entries.forEach { t -> SecimHap(t.ad, tip == t) { tip = t } }
        }
        Kutu(ucret, { ucret = it }, tip.soru, sonEk = Para.simge, ipucu = "Boş bırakırsan yalnız saatleri sayar")
        if (tip != UcretTipi.GUNLUK) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecimHap("Net (eline geçen)", !brut) { brut = false }
                SecimHap("Brüt", brut) { brut = true }
            }
            Soluk(
                if (brut) "Brüt yazdın: SGK, işsizlik ve vergi 2026 bordro kurallarıyla düşülür, eline geçecek tutar gösterilir."
                else "Net yazdın: mesai ücreti net maaşın üzerinden hesaplanır (bordroyla birkaç lira fark olabilir).",
                boyut = 13.sp,
            )
        }
        when (tip) {
            UcretTipi.AYLIK -> Kutu(aylikSaat, { aylikSaat = it.filter { c -> c.isDigit() }.take(3) }, "Saat ücreti için bölen", sonEk = "saat", ipucu = "225")
            UcretTipi.SAATLIK -> Kutu(aylikSaat, { aylikSaat = it.filter { c -> c.isDigit() }.take(3) }, "Ayda normal kaç saat çalışıyorsun?", sonEk = "saat", ipucu = "225")
            UcretTipi.GUNLUK -> Kutu(gunlukSaat, { gunlukSaat = it }, "Bir günlük normal çalışma", sonEk = "saat", ipucu = "7,5")
        }
        if (tip == UcretTipi.AYLIK) Soluk("Yasal hesap: aylık maaş ÷ 225 = saat ücreti. İşyerin farklı hesaplıyorsa (ör. 195, 240) değiştir.", boyut = 13.sp)

        Spacer(Modifier.height(4.dp))
        Text("Mesai zamları", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Soluk("İşverenin nasıl ödüyorsa onu seç. Mesai eklerken gün türüne göre bu oran kendiliğinden gelir, istersen o gün için değiştirirsin.", boyut = 13.sp)
        OranSatiri("Hafta içi", hi) { hi = it }
        OranSatiri("Cumartesi", cmt) { cmt = it }
        OranSatiri("Pazar", paz) { paz = it }
        OranSatiri("Resmî tatil ve bayram", tat) { tat = it }

        TextButton({ ayrinti = !ayrinti }) { Text(if (ayrinti) "Diğer ayarları gizle ▲" else "Diğer ayarlar (maaş günü, rapor, izin) ▼") }
        if (ayrinti) {
            Text("Maaş dönemin ayın kaçında başlıyor?", fontWeight = FontWeight.Bold)
            Soluk("Çoğu yerde ayın 1'i. Maaşı ayın 15'inde alıp 15'ten 15'e hesaplanıyorsa 15 seç.", boyut = 13.sp)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 5, 10, 15, 20, 25).forEach { g -> SecimHap("$g", donemGunu == g) { donemGunu = g } }
                var acik by remember { mutableStateOf(false) }
                SecimHap(if (donemGunu !in listOf(1, 5, 10, 15, 20, 25)) "$donemGunu ✎" else "Başka", donemGunu !in listOf(1, 5, 10, 15, 20, 25)) { acik = true }
                if (acik) {
                    var m by remember { mutableStateOf(donemGunu.toString()) }
                    AlertDialog({ acik = false }, title = { Text("Ayın kaçı?") }, text = { Kutu(m, { m = it.filter { c -> c.isDigit() }.take(2) }, "Gün (1–31)") },
                        confirmButton = { TextButton({ m.toIntOrNull()?.let { if (it in 1..31) donemGunu = it }; acik = false }) { Text("Tamam") } })
                }
            }
            if (tip != UcretTipi.GUNLUK) Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Raporlu günler maaştan düşülsün", fontWeight = FontWeight.SemiBold)
                    Soluk("Genelde işveren düşer, SGK rapor parasını ayrıca öder.", boyut = 13.sp)
                }
                Switch(raporDus, { raporDus = it })
            }
            Kutu(izin, { izin = it.filter { c -> c.isDigit() }.take(2) }, "Yıllık izin hakkın", sonEk = "gün")
        }
        Spacer(Modifier.height(4.dp))
        BuyukDugme(kaydetMetni) {
            kaydet(ilk.copy(
                ad = ad.trim().ifEmpty { "İşim" }, ucretTipi = tip, ucret = Para.oku(ucret) ?: 0, brut = brut && tip != UcretTipi.GUNLUK,
                aylikSaat = aylikSaat.toIntOrNull()?.takeIf { it in 1..400 } ?: 225,
                gunlukDk = saatSayiOku(gunlukSaat) ?: 450,
                oranlar = Oranlar(hi, cmt, paz, tat), donemGunu = donemGunu, raporDus = raporDus,
                izinHakki = izin.toIntOrNull() ?: ilk.izinHakki,
            ))
        }
    }
}

@Composable
private fun OranSatiri(ad: String, oran: Int, degis: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("$ad: %$oran zamlı (×${((100 + oran) / 100.0).toString().replace('.', ',')})", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        OranSecici(oran, degis, listOf(0, 25, 50, 100, 150, 200))
    }
}

/** dakika → "7,5" */
fun saatSayi(dk: Int): String = if (dk % 60 == 0) "${dk / 60}" else (dk / 60.0).toString().replace('.', ',')
fun saatSayiOku(m: String): Int? = m.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 && it <= 24 }?.let { kotlin.math.round(it * 60).toInt() }

/* ---------------------------------------------------------------- karşılama */

@Composable
fun KarsilamaEkrani(d: UygulamaDurum) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GecisKart(Renk.anaGecis) {
            Text("⏱️", fontSize = 40.sp)
            Text("Mesai Ol", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp)
            Text("Mesaini yaz, maaşını bil.", color = Color.White.copy(alpha = 0.92f), fontSize = 16.sp)
            Spacer(Modifier.height(10.dp))
            listOf(
                "Üyelik yok, şifre yok, internet gerekmez",
                "Mesai girerken reklam YOK, video reklam hiç yok",
                "Her şey ücretsiz, hiçbir şey kilitli değil",
                "%25, %50, %100, %150… istediğin oran",
                "Bayramlar ve resmî tatiller hazır",
            ).forEach { Text("✓  $it", color = Color.White, fontSize = 14.sp, modifier = Modifier.padding(vertical = 2.dp)) }
        }
        Kart {
            Baslik("Önce ücretini öğrenelim", boyut = 18.sp)
            Soluk("Sonradan Ayarlar'dan değiştirebilirsin.", boyut = 13.sp)
            Spacer(Modifier.height(10.dp))
            IsFormu(d.isim, "Başla") { d.karsilamaBitti(it) }
        }
        TextButton({ d.yedekDosyasiSec() }, Modifier.align(Alignment.CenterHorizontally)) { Text("Eski telefonumdan yedeğim var, geri yükle") }
    }
}

/* ---------------------------------------------------------------- iş ayarı */

@Composable
fun IsAyarEkrani(d: UygulamaDurum, e: Ekran.IsAyar) {
    val is_ = e.isId?.let { id -> d.v.isler.firstOrNull { it.id == id } } ?: Is(0, ad = "")
    Column(Modifier.fillMaxSize()) {
        UstCubuk(if (e.isId == null) "Yeni iş / çalışan" else "Ücret ve mesai ayarları", { d.geri() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp)) {
            Kart { IsFormu(is_, "Kaydet") { d.isKaydet(it); d.geri(); d.mesaj = "Ayarlar kaydedildi" } }
            Spacer(Modifier.height(24.dp))
        }
    }
}

/* ---------------------------------------------------------------- işler */

@Composable
fun IslerEkrani(d: UygulamaDurum) {
    var sil by remember { mutableStateOf<Is?>(null) }
    Column(Modifier.fillMaxSize()) {
        UstCubuk("İşler ve çalışanlar", { d.geri() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Soluk("İkinci bir işin varsa ya da işveren olarak çalışanlarının mesaisini tutuyorsan her biri için ayrı defter aç. Her birinin ücreti ve kayıtları ayrıdır.")
            d.v.isler.forEach { i ->
                Kart(onClick = { d.isSec(i.id); d.anaya() }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HarfYuvarlak(i.ad, Renk.Ana)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(i.ad, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Soluk("${i.ucretTipi.ad} · ${if (i.ucret > 0) Para.yaz(i.ucret) else "ücret yazılmadı"} · ${i.kayitlar.size} kayıt", boyut = 13.sp)
                        }
                        if (i.id == d.isim.id) Etiket("Seçili", Renk.Ana)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton({ d.git(Ekran.IsAyar(i.id)) }) { Text("Ayarlar") }
                        if (d.v.isler.size > 1) TextButton({ sil = i }) { Text("Sil", color = Renk.Gider) }
                    }
                }
            }
            IkinciDugme("+ Yeni iş / çalışan ekle") { d.git(Ekran.IsAyar(null)) }
        }
    }
    sil?.let { i ->
        AlertDialog({ sil = null }, title = { Text("${i.ad} silinsin mi?") },
            text = { Text("Bu işe ait ${i.kayitlar.size} kayıt da silinir. Geri alınamaz (önce yedek alabilirsin).") },
            confirmButton = { TextButton({ d.isSil(i.id); sil = null }) { Text("Sil", color = Renk.Gider) } },
            dismissButton = { TextButton({ sil = null }) { Text("Vazgeç") } })
    }
}
