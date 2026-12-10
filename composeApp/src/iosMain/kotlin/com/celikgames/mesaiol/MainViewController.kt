package com.celikgames.mesaiol

import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.window.ComposeUIViewController
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSProcessInfo
import platform.UIKit.UIApplicationDidEnterBackgroundNotification

/** iOS uygulamasının giriş noktası (iosApp/Sources/MesaiOlApp.swift). kopru: Swift'teki iPhone kütüphaneleri köprüsü. */
fun MainViewController(kopru: IosKopru?) = ComposeUIViewController {
    IosAyar.kopru = kopru
    val kapsam = rememberCoroutineScope()
    val durum = remember {
        gosterimHazirla()
        UygulamaDurum(kapsam).also { d ->
            when (ortam("MESAI_EKRAN")) {
                "mesai" -> d.git(Ekran.KayitDuzen(null, Tarih.bugun(), KayitTuru.MESAI))
                "hesap" -> d.git(Ekran.Hesaplama)
                "kayitlar" -> d.sekme = Sekme.Kayitlar
                "rapor" -> d.sekme = Sekme.Rapor
                "ayar" -> d.git(Ekran.IsAyar(1))
                "karsilama" -> d.git(Ekran.Karsilama)
            }
            NSNotificationCenter.defaultCenter.addObserverForName(UIApplicationDidEnterBackgroundNotification, null, NSOperationQueue.mainQueue) { _ -> d.hemenKaydet() }
        }
    }
    App(durum)
}

/**
 * Gösterim modu — YALNIZ simülatör testinde (CI: SIMCTL_CHILD_* ortam değişkenleri). Normal açılışta bu değişkenler yoktur.
 *  MESAI_ORNEK=1|brut → örnek veri · MESAI_TEMA=koyu · MESAI_EKRAN=mesai|hesap|kayitlar|rapor|ayar|karsilama
 */
private fun ortam(ad: String): String? = NSProcessInfo.processInfo.environment[ad] as? String

private fun gosterimHazirla() {
    val o = ortam("MESAI_ORNEK") ?: return
    val v = Ornek.veri(ortam("MESAI_TEMA") ?: "", brut = o == "brut")
    Depo.yaz("veri", JSON.encodeToString(Veri.serializer(), v))
}
