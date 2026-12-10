package com.celikgames.mesaiol

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ---------------------------------------------------------------- nasıl hesaplandı */

@Composable
fun HesaplamaEkrani(d: UygulamaDurum) {
    val i = d.isim; val o = d.ozet
    Column(Modifier.fillMaxSize()) {
        UstCubuk("Nasıl hesaplandı?", { d.geri() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Soluk("${i.ad} · ${o.donem.ad} (${Tarih.noktali(o.donem.bas)} – ${Tarih.noktali(o.donem.bit)})")
            if (i.ucret <= 0) {
                Kart { Text("Ücretin yazılı değil", fontWeight = FontWeight.Bold); Soluk("Şimdilik yalnız saatler sayılıyor. Ücretini yazınca tutarları da hesaplarım."); Spacer(Modifier.height(8.dp)); IkinciDugme("Ücretimi yaz") { d.git(Ekran.IsAyar(i.id)) } }
            }
            Kart {
                Row { Soluk("Saat ücretin", Modifier.weight(1f)); Text(Para.yaz(kotlin.math.round(o.saatUcreti).toLong(), kurusGoster = true), fontWeight = FontWeight.Bold) }
                Soluk(when (i.ucretTipi) {
                    UcretTipi.AYLIK -> "${Para.yaz(i.ucret)} ÷ ${i.aylikSaat} saat"
                    UcretTipi.SAATLIK -> "Saat ücreti olarak yazdın"
                    UcretTipi.GUNLUK -> "${Para.yaz(i.ucret)} yevmiye ÷ ${saatSayi(i.gunlukDk)} saat"
                }, boyut = 13.sp)
            }
            Kart {
                hesapSatirlari(i, o).forEachIndexed { n, (a, b) ->
                    val son = n == hesapSatirlari(i, o).lastIndex
                    if (son) { HorizontalDivider(Modifier.padding(vertical = 6.dp)) }
                    Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(a, Modifier.weight(1f), fontSize = if (son) 16.sp else 14.sp, fontWeight = if (son) FontWeight.ExtraBold else FontWeight.Normal)
                        Spacer(Modifier.width(8.dp))
                        Text(b, fontWeight = FontWeight.Bold, fontSize = if (son) 17.sp else 14.sp, color = if (b.startsWith("-")) Renk.Gider else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            if (i.brut) Soluk(
                "Brütten nete: SGK %14, işsizlik %1, gelir vergisi (yıl içinde biriken matraha göre dilimli; asgari ücrete düşen vergi istisna) ve damga vergisi (binde 7,59; asgari ücret kısmı istisna). " +
                    (if (!Bordro.guncelMi(Tarih.ymd(o.donem.bit)[0])) "${Tarih.ymd(o.donem.bit)[0]} oranları açıklanmadığı için ${Bordro.yil(Tarih.ymd(o.donem.bit)[0]).yil} oranları kullanıldı. " else "") +
                    "Bordronda AGİ, sendika, BES gibi ek kalemler varsa küçük fark olabilir.", boyut = 12.5.sp,
            ) else if (i.ucretTipi != UcretTipi.GUNLUK) Soluk("Net maaş üzerinden hesaplandı. Mesai ücretinden de vergi kesildiği için bordrodaki net mesai biraz daha az olabilir; tam hesap için ayarlardan brüt maaşını yaz.", boyut = 12.5.sp)
            Soluk("Kurallar: fazla mesai saat ücretinin zamlı hâliyle ödenir (4857 sayılı İş Kanunu md. 41: en az %50). Eksik gün, maaş ÷ 30 kadar düşer. Yıllık fazla mesai 270 saati geçemez.", boyut = 12.5.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IkinciDugme("PDF paylaş", Modifier.weight(1f)) { d.pdfPaylas() }
                IkinciDugme("Ayarları değiştir", Modifier.weight(1f)) { d.git(Ekran.IsAyar(i.id)) }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

/* ---------------------------------------------------------------- kayıtlar */

@Composable
fun KayitlarEkrani(d: UygulamaDurum) {
    val i = d.isim
    val liste = i.kayitlar.filter { it.gun in d.donem }.sortedWith(compareByDescending<Kayit> { it.gun }.thenByDescending { it.id })
    Column(Modifier.fillMaxSize()) {
        DonemCubugu(d)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (liste.isEmpty()) BosDurum("📝", "Bu dönemde kayıt yok", "Bu ay sekmesinden mesai ekleyebilirsin.")
            liste.groupBy { it.gun }.forEach { (g, l) ->
                Text(Tarih.uzun(g) + (Tatil.bul(g)?.let { " · ${it.first}" } ?: ""), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (Tatil.bul(g) != null || Tarih.haftaGunu(g) == 7) Renk.Tatil else MaterialTheme.colorScheme.onSurfaceVariant)
                Kart(ic = 6.dp) { l.forEach { k -> KayitSatiri(d, k, tarihGoster = false) { d.git(Ekran.KayitDuzen(k, k.gun)) } } }
            }
            if (liste.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IkinciDugme("PDF", Modifier.weight(1f)) { d.pdfPaylas() }
                IkinciDugme("Excel", Modifier.weight(1f)) { d.excelPaylas() }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

/* ---------------------------------------------------------------- rapor */

@Composable
fun RaporEkrani(d: UygulamaDurum) {
    val i = d.isim
    // son 12 dönem
    val donemler = buildList { var p = i.donem(Tarih.bugun()); repeat(12) { add(0, p); p = i.oncekiDonem(p) } }
    val ozetler = donemler.map { i.ozet(it) }
    val enCok = (ozetler.maxOfOrNull { it.mesaiDk } ?: 0).coerceAtLeast(60)
    val yil = Tarih.ymd(Tarih.bugun())[0]
    val yilOzet = ozetler.filter { Tarih.ymd(it.donem.bit)[0] == yil }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Baslik("Rapor · ${i.ad}")
        Kart {
            Text("Son 12 ay mesai", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth().height(150.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                ozetler.forEach { o ->
                    Column(Modifier.weight(1f).fillMaxHeight().clickable { d.gosterilenGun = o.donem.bas; d.sekme = Sekme.BuAy }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                        if (o.mesaiDk > 0) Text("${o.mesaiDk / 60}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Renk.Mesai)
                        Box(Modifier.fillMaxWidth().fillMaxHeight((o.mesaiDk.toFloat() / enCok * 0.8f).coerceAtLeast(0.01f)).clip(RoundedCornerShape(6.dp)).background(if (o.donem == d.donem) Renk.Ana else Renk.Mesai.copy(alpha = 0.55f)))
                        Text(Tarih.AYLAR[Tarih.ymd(o.donem.bit)[1] - 1].take(3), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                }
            }
            Soluk("Sayılar saat. Bir aya dokun, o ayı aç.", boyut = 12.sp)
        }
        Kart {
            Text("$yil toplamı", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            SatirDeger("Fazla mesai", "${saatYaz(i.yillikMesaiDk(yil))} / 270")
            if (i.ucret > 0) {
                SatirDeger("Mesai ücreti", Para.yaz(yilOzet.sumOf { it.mesai }))
                SatirDeger("Ek ödemeler", Para.yaz(yilOzet.sumOf { it.ek }))
                SatirDeger("Tahmini ele geçen toplam", Para.yaz(yilOzet.sumOf { it.net }))
            }
            SatirDeger("Kullanılan izin", gunYaz(i.kullanilanIzin(yil)).replace("yarım gün", "0,5 gün"))
            SatirDeger("Raporlu", gunYaz(yilOzet.sumOf { it.raporGun }).replace("yarım gün", "0,5 gün"))
            if (i.ucretTipi != UcretTipi.GUNLUK) SatirDeger("Eksik gün", gunYaz(yilOzet.sumOf { it.eksikGun }).replace("yarım gün", "0,5 gün"))
        }
        val o = d.ozet
        Kart {
            Text("Gün türüne göre (${o.donem.ad})", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            if (o.mesaiSatirlar.isEmpty()) Soluk("Bu dönem mesai yok.")
            o.mesaiSatirlar.forEach { m -> SatirDeger("%${m.oran} zamlı", saatYaz(m.dakika) + if (i.ucret > 0) " · ${Para.yaz(m.tutar)}" else "") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IkinciDugme("PDF paylaş", Modifier.weight(1f)) { d.pdfPaylas() }
            IkinciDugme("Excel paylaş", Modifier.weight(1f)) { d.excelPaylas() }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SatirDeger(a: String, b: String) {
    Row(Modifier.padding(vertical = 4.dp)) { Soluk(a, Modifier.weight(1f)); Text(b, fontWeight = FontWeight.Bold) }
}

/* ---------------------------------------------------------------- ayarlar */

@Composable
fun AyarlarEkrani(d: UygulamaDurum) {
    var silSor by remember { mutableStateOf(false) }
    var hakkinda by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Baslik("Ayarlar")
        Kart(ic = 6.dp) {
            AyarSatiri("💼", "Ücret ve mesai oranları", "${d.isim.ucretTipi.ad} · hafta içi %${d.isim.oranlar.haftaici} · pazar %${d.isim.oranlar.pazar}") { d.git(Ekran.IsAyar(d.isim.id)) }
            AyarSatiri("👥", "İşler ve çalışanlar", "${d.v.isler.size} defter · ikinci iş ya da çalışanların") { d.git(Ekran.Isler) }
        }
        Kart {
            Text("Görünüm", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("" to "Telefona göre", "acik" to "Açık", "koyu" to "Koyu").forEach { (k, a) -> SecimHap(a, d.v.ayar.tema == k) { d.ayar { it.copy(tema = k) } } }
            }
        }
        Kart(ic = 6.dp) {
            AyarSatiri("💾", "Yedek al", "Telefonu değiştirirken kayıtların kaybolmasın: dosyayı kendine gönder (WhatsApp, e-posta, Drive)") { d.yedekPaylas() }
            AyarSatiri("📂", "Yedekten geri yükle", "Daha önce aldığın Mesai Ol yedek dosyasını seç") { d.yedekDosyasiSec() }
            AyarSatiri("📄", "Bu dönemi PDF olarak paylaş", d.donem.ad) { d.pdfPaylas() }
        }
        Kart(ic = 6.dp) {
            AyarSatiri("⭐", "Uygulamayı puanla", "Beğendiysen yıldız ver, beğenmediysen ne eksik yaz") { magazaSayfasiAc() }
            AyarSatiri("📣", "Arkadaşına öner", "Reklamsız girişli, ücretsiz mesai hesabı") { paylas("Mesai Ol: mesaini yaz, maaşını bil. Üyeliksiz, ücretsiz mesai ve maaş hesabı. https://hastlesh.github.io/mesai-ol/") }
            AyarSatiri("ℹ️", "Hakkında ve gizlilik", "Verilerin yalnız bu telefonda") { hakkinda = true }
        }
        TextButton({ silSor = true }, Modifier.align(Alignment.CenterHorizontally)) { Text("Tüm verileri sil", color = Renk.Gider) }
        Spacer(Modifier.height(12.dp))
    }
    if (silSor) AlertDialog({ silSor = false }, title = { Text("Her şey silinsin mi?") },
        text = { Text("Tüm işler, ayarlar ve kayıtlar bu telefondan silinir. Geri alınamaz. Önce yedek almanı öneririm.") },
        confirmButton = { TextButton({ silSor = false; d.hepsiniSil() }) { Text("Hepsini sil", color = Renk.Gider) } },
        dismissButton = { TextButton({ silSor = false }) { Text("Vazgeç") } })
    if (hakkinda) AlertDialog({ hakkinda = false }, title = { Text("Mesai Ol") },
        text = {
            Text(
                "Celik Games · sürüm 1.0\n\n" +
                    "• Üyelik ve internet gerekmez; tüm kayıtların yalnız bu telefonda saklanır, sunucumuz yoktur.\n" +
                    "• Uygulamadaki tek reklam alt şerittir; kayıt girerken ve hesap ekranlarında reklam yoktur, tam ekran ya da video reklam yoktur.\n" +
                    "• Hesaplar bilgilendirme amaçlıdır; kesin tutar işvereninin bordrosundadır.\n\n" +
                    "Gizlilik: hastlesh.github.io/mesai-ol",
                fontSize = 14.sp,
            )
        },
        confirmButton = { TextButton({ hakkinda = false }) { Text("Tamam") } })
}

@Composable
private fun AyarSatiri(emoji: String, baslik: String, alt: String, tik: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = tik).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        EmojiKutu(emoji, MaterialTheme.colorScheme.primaryContainer, 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(baslik, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Soluk(alt, boyut = 12.5.sp)
        }
    }
}
