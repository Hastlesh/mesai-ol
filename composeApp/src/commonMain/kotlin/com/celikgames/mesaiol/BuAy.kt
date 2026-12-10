package com.celikgames.mesaiol

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Üst satır: iş adı (dokununca işler) + dönem gezinme */
@Composable
fun DonemCubugu(d: UygulamaDurum) {
    Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { d.git(Ekran.Isler) }.padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(d.isim.ad, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, maxLines = 1)
            Icon(Icons.Rounded.ExpandMore, "İş seç", Modifier.size(20.dp))
        }
        IconButton({ d.oncekiDonem() }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "Önceki dönem") }
        Text(d.donem.ad, Modifier.clickable { d.buDoneme() }, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
        IconButton({ d.sonrakiDonem() }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "Sonraki dönem") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuAyEkrani(d: UygulamaDurum) {
    val i = d.isim
    val o = d.ozet
    val bugun = Tarih.bugun()
    // Yeni kayıt varsayılan günü: gösterilen dönem bugünü içeriyorsa bugün, yoksa dönemin ilk günü
    val gun = if (bugun in d.donem) bugun else d.donem.bas
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        DonemCubugu(d)
        Column(Modifier.padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Büyük özet kartı
            GecisKart(Renk.anaGecis, onClick = { d.git(Ekran.Hesaplama) }) {
                if (i.ucret > 0) {
                    Text(if (o.donem.bit < bugun) "Bu dönem eline geçen (tahmini)" else "Bu dönem eline geçecek (tahmini)", color = Color.White.copy(alpha = 0.88f), fontSize = 14.sp)
                    Text(Para.tam(o.net), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 34.sp)
                } else {
                    Text("Bu dönem toplam mesai", color = Color.White.copy(alpha = 0.88f), fontSize = 14.sp)
                    Text(saatYaz(o.mesaiDk), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 34.sp)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OzetKutu("Mesai", if (o.mesaiDk > 0) sureYaz(o.mesaiDk) else "—", if (i.ucret > 0 && o.mesai > 0) "+" + Para.tam(o.mesai) else null, Modifier.weight(1f))
                    if (i.ucretTipi == UcretTipi.GUNLUK) OzetKutu("Çalışılan", gunYaz(o.calismaGun).takeIf { o.calismaGun > 0 } ?: "—", null, Modifier.weight(1f))
                    else OzetKutu("Eksik / rapor", if (o.eksikGun + o.raporGun > 0) gunYaz(o.eksikGun + o.raporGun) else "—", if (o.dusum > 0) "-" + Para.tam(o.dusum) else null, Modifier.weight(1f))
                    OzetKutu("Ek / avans", if (o.ek > 0 || o.kesinti > 0) Para.tam(o.ek - o.kesinti) else "—", null, Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Text(if (i.ucret > 0) "Nasıl hesaplandı? Dokun →" else "Ücretini yazarsan tutarı da hesaplarım →", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }

            // Ana düğme
            BuyukDugme(if (gun == bugun) "+  Bugüne mesai ekle" else "+  Mesai ekle (${Tarih.kisa(gun)})", Renk.mesaiGecis) {
                d.git(Ekran.KayitDuzen(null, gun, if (i.ucretTipi == UcretTipi.GUNLUK) null else KayitTuru.MESAI))
            }
            // Son kullanılanlarla tek dokunuşta
            if (i.sonKullanilan.isNotEmpty() && gun == bugun) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Soluk("Tek dokunuşla bugüne ekle:", boyut = 13.sp)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        i.sonKullanilan.forEach { s ->
                            val dk = s / 1000; val oran = s % 1000
                            SecimHap("⚡ ${sureYaz(dk)} · %$oran", false) { d.kayitKaydet(Kayit(0, bugun, KayitTuru.MESAI, dakika = dk, oran = oran)) }
                        }
                    }
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val turler = if (i.ucretTipi == UcretTipi.GUNLUK) listOf(KayitTuru.CALISMA, KayitTuru.MESAI, KayitTuru.IZIN, KayitTuru.RAPOR, KayitTuru.EK, KayitTuru.KESINTI)
                else listOf(KayitTuru.IZIN, KayitTuru.RAPOR, KayitTuru.EKSIK_GUN, KayitTuru.EKSIK_SAAT, KayitTuru.EK, KayitTuru.KESINTI)
                turler.forEach { t -> SecimHap("${t.emoji} ${kisaAd(t)}", false) { d.git(Ekran.KayitDuzen(null, gun, t)) } }
            }

            // Takvim
            Kart(ic = 12.dp) {
                Takvim(d)
                Spacer(Modifier.height(6.dp))
                Soluk("Bir güne dokun: o günün kayıtlarını gör, ekle ya da düzelt.", boyut = 12.5.sp)
            }

            // Yıllık durum
            val yil = Tarih.ymd(bugun)[0]
            val yDk = i.yillikMesaiDk(yil)
            Kart {
                Text("$yil yılı", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row { Soluk("Toplam mesai", Modifier.weight(1f)); Text("${saatYaz(yDk)} / 270 saat", fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(4.dp))
                Cubuk(yDk.toFloat() / YASAL_MESAI_SINIRI_DK, if (yDk > YASAL_MESAI_SINIRI_DK) Renk.Gider else Renk.Mesai)
                if (yDk > YASAL_MESAI_SINIRI_DK) Soluk("Yasal yıllık fazla mesai sınırı (270 saat) aşıldı.", boyut = 12.5.sp, renk = Renk.Gider)
                Spacer(Modifier.height(10.dp))
                val kullanilan = i.kullanilanIzin(yil)
                Row { Soluk("Yıllık izin", Modifier.weight(1f)); Text("${gunYaz(kullanilan).replace("yarım gün", "0,5 gün")} kullanıldı · ${gunYaz(maxOf(0, i.izinHakki * 2 - kullanilan)).replace("yarım gün", "0,5 gün")} kaldı", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            }
            if (Tarih.ymd(d.donem.bit)[0] > Tatil.SON_YIL) Soluk("Not: ${Tatil.SON_YIL + 1} bayram günleri henüz eklenmedi; bayramda mesai girerken oranı elle seç.", boyut = 12.5.sp)
            Spacer(Modifier.height(16.dp))
        }
    }
}

fun kisaAd(t: KayitTuru) = when (t) {
    KayitTuru.MESAI -> "Mesai"; KayitTuru.CALISMA -> "Çalıştım"; KayitTuru.IZIN -> "İzin"; KayitTuru.RAPOR -> "Rapor"
    KayitTuru.EKSIK_GUN -> "Eksik gün"; KayitTuru.EKSIK_SAAT -> "Geç kalma"; KayitTuru.EK -> "Ek ödeme"; KayitTuru.KESINTI -> "Avans"
}

@Composable
private fun OzetKutu(baslik: String, deger: String, alt: String?, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.14f)).padding(10.dp)) {
        Text(baslik, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, maxLines = 1)
        Text(deger, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
        if (alt != null) Text(alt, color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp, maxLines = 1)
    }
}

/** Dönem takvimi: haftalar Pazartesi'den başlar */
@Composable
fun Takvim(d: UygulamaDurum) {
    val i = d.isim
    val don = d.donem
    val bugun = Tarih.bugun()
    val ilk = don.bas - (Tarih.haftaGunu(don.bas) - 1)
    val son = don.bit + (7 - Tarih.haftaGunu(don.bit))
    val kayit = i.kayitlar.filter { it.gun in ilk..son }.groupBy { it.gun }
    Row(Modifier.fillMaxWidth()) {
        Tarih.GUN_KISA.forEachIndexed { n, g ->
            Text(g, Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                color = if (n >= 5) Renk.Tatil else MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    Spacer(Modifier.height(4.dp))
    var g = ilk
    while (g <= son) {
        Row(Modifier.fillMaxWidth()) {
            for (n in 0 until 7) {
                val gun = g + n
                val ici = gun in don
                val k = kayit[gun].orEmpty()
                val tatil = Tatil.bul(gun)
                val mesaiDk = k.filter { it.tur == KayitTuru.MESAI }.sumOf { it.dakika }
                Box(Modifier.weight(1f).aspectRatio(0.82f).padding(2.dp)) {
                    Column(
                        Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    !ici -> Color.Transparent
                                    k.any { it.tur != KayitTuru.MESAI && it.tur != KayitTuru.EK && it.tur != KayitTuru.KESINTI } ->
                                        Renk.tur(k.first { it.tur != KayitTuru.MESAI && it.tur != KayitTuru.EK && it.tur != KayitTuru.KESINTI }.tur).copy(alpha = 0.16f)
                                    tatil != null -> Renk.Tatil.copy(alpha = 0.10f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                },
                            )
                            .let { if (gun == bugun) it.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp)) else it }
                            .let { if (ici) it.clickable { d.git(Ekran.GunE(gun)) } else it }
                            .padding(top = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            Tarih.ymd(gun)[2].toString(), fontSize = 13.sp, fontWeight = if (gun == bugun) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = when {
                                !ici -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                tatil != null || Tarih.haftaGunu(gun) == 7 -> Renk.Tatil
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                        )
                        if (ici && mesaiDk > 0) Text(if (mesaiDk % 60 == 0) "${mesaiDk / 60}s" else "${saatSayi(mesaiDk)}s", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Renk.Mesai, maxLines = 1)
                        if (ici) Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            k.map { it.tur }.distinct().filter { it != KayitTuru.MESAI }.take(3).forEach { t ->
                                Box(Modifier.size(5.dp).clip(CircleShape).background(Renk.tur(t)))
                            }
                        }
                    }
                }
            }
        }
        g += 7
    }
}

/** Gün ekranı: o günün kayıtları + ekleme */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GunEkrani(d: UygulamaDurum, gun: Int) {
    val i = d.isim
    val k = d.gunKayitlari(gun)
    Column(Modifier.fillMaxSize()) {
        UstCubuk(Tarih.uzun(gun), { d.geri() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val tatil = Tatil.bul(gun)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Etiket(gunTuruAdi(gun) + if (tatil?.second == true) " (yarım gün)" else "", if (tatil != null) Renk.Tatil else Renk.Ana)
                Soluk("Mesai zammı: %${i.varsayilanOran(gun)}", boyut = 13.sp)
            }
            if (k.isEmpty()) BosDurum("🗓️", "Bu güne kayıt yok", "Aşağıdan mesai, izin, rapor ya da ek ödeme ekleyebilirsin.")
            else Kart(ic = 8.dp) { k.forEach { x -> KayitSatiri(d, x, tarihGoster = false) { d.git(Ekran.KayitDuzen(x, x.gun)) } } }
            BuyukDugme(if (i.ucretTipi == UcretTipi.GUNLUK) "+  Bu güne kayıt ekle" else "+  Mesai ekle", Renk.mesaiGecis) {
                d.git(Ekran.KayitDuzen(null, gun, if (i.ucretTipi == UcretTipi.GUNLUK) null else KayitTuru.MESAI))
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                KayitTuru.entries.filter { it != KayitTuru.MESAI && (it != KayitTuru.CALISMA || i.ucretTipi == UcretTipi.GUNLUK) && (it != KayitTuru.EKSIK_GUN || i.ucretTipi != UcretTipi.GUNLUK) }
                    .forEach { t -> SecimHap("${t.emoji} ${kisaAd(t)}", false) { d.git(Ekran.KayitDuzen(null, gun, t)) } }
            }
        }
    }
}

/** Kayıt satırı (listelerde) */
@Composable
fun KayitSatiri(d: UygulamaDurum, k: Kayit, tarihGoster: Boolean = true, tik: () -> Unit) {
    val i = d.isim
    val etki = i.kayitEtkisi(k)
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = tik).padding(vertical = 8.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        EmojiKutu(k.tur.emoji, Renk.tur(k.tur).copy(alpha = 0.15f), 42.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(i.kayitBaslik(k), fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1)
            val alt = listOfNotNull(
                if (tarihGoster) Tarih.goreli(k.gun) else null,
                if (k.bas >= 0) "${saatMetni(k.bas)}–${saatMetni(k.bit)}" else null,
                k.not.takeIf { it.isNotBlank() && k.tur != KayitTuru.EK && k.tur != KayitTuru.KESINTI },
            ).joinToString(" · ")
            if (alt.isNotBlank()) Soluk(alt, boyut = 12.5.sp, satir = 1)
        }
        if (etki != null && i.ucret > 0 || (etki != null && (k.tur == KayitTuru.EK || k.tur == KayitTuru.KESINTI))) {
            Spacer(Modifier.width(8.dp))
            Text(Para.yaz(etki!!, isaret = true), color = if (etki < 0) Renk.Gider else Renk.Gelir, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        }
    }
}
