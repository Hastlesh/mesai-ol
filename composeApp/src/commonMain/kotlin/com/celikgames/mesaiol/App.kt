package com.celikgames.mesaiol

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun App(d: UygulamaDurum) {
    MesaiTema(d.v.ayar.tema) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                Box(Modifier.weight(1f)) {
                    AnimatedContent(d.ekran to d.sekme, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "ekran") { (e, s) ->
                        when (e) {
                            is Ekran.Karsilama -> KarsilamaEkrani(d)
                            is Ekran.Ana -> when (s) {
                                Sekme.BuAy -> BuAyEkrani(d)
                                Sekme.Kayitlar -> KayitlarEkrani(d)
                                Sekme.Rapor -> RaporEkrani(d)
                                Sekme.Ayarlar -> AyarlarEkrani(d)
                            }
                            is Ekran.KayitDuzen -> KayitDuzenEkrani(d, e)
                            is Ekran.IsAyar -> IsAyarEkrani(d, e)
                            is Ekran.Hesaplama -> HesaplamaEkrani(d)
                            is Ekran.Isler -> IslerEkrani(d)
                            is Ekran.GunE -> GunEkrani(d, e.gun)
                        }
                    }
                    d.mesaj?.let { m ->
                        LaunchedEffect(m) { delay(3000); if (d.mesaj == m) d.mesaj = null }
                        Snackbar(
                            Modifier.align(Alignment.BottomCenter).padding(12.dp),
                            action = if (d.geriAlinabilir) ({ TextButton({ d.geriAl() }) { Text("Geri al", color = Color(0xFFB7BBFF), fontWeight = FontWeight.Bold) } }) else null,
                        ) { Text(m) }
                    }
                }
                if (d.ekran is Ekran.Ana) {
                    Box(Modifier.fillMaxWidth()) { ReklamSeridi() }
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                        Sekme.entries.forEach { s ->
                            NavigationBarItem(
                                selected = d.sekme == s, onClick = { d.sekme = s },
                                label = { Text(s.ad, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(indicatorColor = MaterialTheme.colorScheme.primaryContainer),
                                icon = {
                                    Icon(when (s) {
                                        Sekme.BuAy -> Icons.Rounded.CalendarMonth
                                        Sekme.Kayitlar -> Icons.AutoMirrored.Rounded.ListAlt
                                        Sekme.Rapor -> Icons.Rounded.BarChart
                                        Sekme.Ayarlar -> Icons.Rounded.Settings
                                    }, null)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
