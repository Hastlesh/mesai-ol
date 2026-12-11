"""Mesai Ol — App Store Connect kaydını API ile doldurur (tarayıcı gerekmez). Tekrar çalıştırılabilir.
Çalıştır: python iosApp\\asc_doldur.py [--ekran] [--video yol.mp4] [--gonder]
App Privacy (gizlilik etiketleri) API'de yok → ASC web'de girilir (AdMob etiketleri).
Fiyat: ÜCRETSİZ, yalnız alt şerit AdMob reklamı (tam ekran/video reklam YOK).
"""
import argparse, glob, os, sys
sys.path.insert(0, r"C:\Users\GAMEPOWER\Desktop\Uygulamalar")
sys.stdout.reconfigure(encoding="utf-8")
import asc

APP = "6845739690"
KOK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
GIZLILIK = "https://hastlesh.github.io/mesai-ol/"
DESTEK = "https://hastlesh.github.io/mesai-ol/#destek"

ALT_BASLIK = "Fazla mesai, izin, net maaş"
ANAHTAR = "mesai,hesaplama,maaş,bordro,puantaj,yevmiye,izin,brüt,net,saat,ücret,vardiya,işçi,çalışma,takip"
TANITIM = ("Tam ekran reklam yok, üyelik yok, kilitli özellik yok. Fazla mesaini, iznini ve raporunu yaz; "
           "ay sonunda alacağın maaşı brütten nete kuruşu kuruşuna gör.")
ACIKLAMA = """Mesai Ol; fazla mesaini, iznini, raporunu ve eksik gününü kaydedip ay sonunda eline geçecek maaşı hesaplamanın en kolay yolu. Üyelik yok, internet gerekmez, bilgilerin yalnızca telefonunda kalır.

NEDEN MESAI OL?
• Her girişte açılan tam ekran reklam YOK. Yalnız ana sekmelerin altında küçük bir şerit var; kayıt ekranında hiç reklam yok.
• Üyelik, şifre, abonelik yok. Hiçbir özellik ücrete kilitli değil.
• Hesabın nasıl yapıldığını gizlemez: "Nasıl hesaplandı?" ekranında her kalemin formülünü görürsün.

FAZLA MESAİ
• Hafta içi, cumartesi, pazar ve resmî tatil için ayrı oran: %50, %100, %150, %25… istediğin oranı yaz.
• Süreyi saat:dakika olarak ya da başlangıç–bitiş saatiyle gir; gece yarısını geçen vardiya (20:00–08:00) doğru hesaplanır.
• Resmî tatiller ve dinî bayramlar takvimde hazır; arife ve 28 Ekim yarım gün sayılır.
• Yıllık fazla mesaini 270 saatlik yasal sınırla karşılaştırır, aşınca uyarır.

MAAŞ
• Aylık maaş, saat ücreti ya da yevmiye (günlükçü) seçenekleri; saat ücreti 225 saate göre hesaplanır, istersen değiştir.
• Brüt maaş girersen 2026 bordrosuyla nete çevirir: SGK, işsizlik, gelir vergisi dilimleri (kümülatif), damga vergisi ve asgari ücret istisnası dahil.
• Maaş dönemi ayın 1'inden başlamak zorunda değil: 15'ten 15'e gibi kendi dönemini seç.
• Ek ödeme, prim, yol, yemek ekle; avans ve kesintiyi düş.

İZİN VE DEVAMSIZLIK
• Yıllık izin, rapor, eksik gün, geç kalma (eksik saat) kaydı; her kayda not yaz.
• Kalan yıllık izin hakkını gör.

RAPOR VE YEDEK
• Dönem raporu: mesailer, izinler, ödemeler ve net tutar düzgün bir PDF olarak; paylaş ya da yazdır.
• Excel'e aktar (tablo dosyası).
• Birden çok iş ya da işveren için ayrı defter.
• Yedeği paylaş, yeni telefonda dosyadan geri yükle; veriler kaybolmaz.
• Açık / koyu tema.

Gösterilen tutarlar bilgilendirme amaçlı tahmindir; kesin tutar işvereninin bordrosundadır."""

NOT = """{video}1. PURPOSE & AUDIENCE
Mesai Ol ("Overtime") is a simple offline app for employees in Turkey to log overtime hours, leave, sick days and missing days, and to estimate their monthly salary (gross-to-net using Turkish 2026 payroll rules). Everything is in Turkish.

2. HOW TO USE
- No account, no login, no registration, no in-app purchases. The app is free.
- First screen: enter the salary type (monthly / hourly / daily) and amount (any number, e.g. 40000), tap "Basla". The link below it restores a backup file instead.
- "Bu Ay" tab: current pay period summary; the "+" button adds an overtime ("Mesai"), leave ("Izin"), sick day ("Rapor"), missing day, bonus or deduction record.
- "Kayitlar" tab: all records of the period. "Rapor" tab: yearly overview, PDF report and Excel (CSV) export via the system share sheet. "Ayarlar" tab: theme, jobs, backup.
- "Nasil hesaplandi?" shows every calculation step. Amounts are estimates; the app says the employer's payroll is authoritative.
- Backup (Ayarlar): "Yedek al" exports a JSON file through the share sheet; "Yedekten geri yukle" opens the system document picker (UIDocumentPickerViewController). No photo, camera, contacts or location access.

3. EXTERNAL SERVICES
- Google AdMob only: one banner at the bottom of the main tabs; no interstitial, rewarded or video ads; no ads on the entry form. The App Tracking Transparency prompt is shown once before ads start; if the user declines, non-personalized ads are shown and the whole app still works.
- Apple StoreKit rating prompt (SKStoreReviewController).
- No analytics SDK, no AI, no payments, no authentication, no server, no user-generated content shared with others.

4. REGIONAL DIFFERENCES
The app is in Turkish and distributed only in Turkey. It works the same everywhere.

5. REGULATED CONTENT
The app does not provide financial, legal or tax services and does not move money. It is a personal record-keeping and estimation tool."""

YAS = {"advertising": True, "alcoholTobaccoOrDrugUseOrReferences": "NONE", "contests": "NONE",
       "datingAndRelationships": False, "gambling": False, "gamblingSimulated": "NONE", "gunsOrOtherWeapons": "NONE",
       "healthOrWellnessTopics": False, "lootBox": False, "medicalOrTreatmentInformation": "NONE",
       "messagingAndChat": False, "parentalControls": False, "profanityOrCrudeHumor": "NONE", "ageAssurance": False,
       "sexualContentGraphicAndNudity": "NONE", "sexualContentOrNudity": "NONE", "sharedLocation": False,
       "socialMedia": False, "socialMediaAgeRestricted": False, "horrorOrFearThemes": "NONE",
       "matureOrSuggestiveThemes": "NONE", "unrestrictedWebAccess": False, "userGeneratedContent": False,
       "violenceCartoonOrFantasy": "NONE", "violenceRealisticProlongedGraphicOrSadistic": "NONE",
       "violenceRealistic": "NONE"}


def adim(ad, f):
    try:
        f(); print("TAMAM ", ad)
    except Exception as e:
        print("HATA  ", ad, str(e)[:600])


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--ekran", action="store_true", help="magaza/ios_ham/*.png ekran görüntülerini yükle")
    p.add_argument("--video", help="inceleme için gerçek iPhone ekran kaydı (.mp4)")
    p.add_argument("--gonder", action="store_true", help="Apple incelemesine gönder")
    o = p.parse_args()
    assert len(ALT_BASLIK) <= 30 and len(ANAHTAR) <= 100 and len(TANITIM) <= 170 and len(ACIKLAMA) <= 4000, \
        (len(ALT_BASLIK), len(ANAHTAR), len(TANITIM), len(ACIKLAMA))
    a = asc.Asc()

    info = a.get(f"/v1/apps/{APP}/appInfos")["data"][0]["id"]
    iloc = a.get(f"/v1/appInfos/{info}/appInfoLocalizations")["data"][0]["id"]
    ver = next(v for v in a.get(f"/v1/apps/{APP}/appStoreVersions")["data"]
               if v["attributes"]["appStoreState"] in ("PREPARE_FOR_SUBMISSION", "DEVELOPER_REJECTED", "REJECTED", "METADATA_REJECTED"))
    vid = ver["id"]
    vloc = a.get(f"/v1/appStoreVersions/{vid}/appStoreVersionLocalizations")["data"][0]["id"]

    if o.gonder:
        acik = a.get(f"/v1/reviewSubmissions?filter[app]={APP}&filter[state]=READY_FOR_REVIEW")["data"]
        rs = acik[0]["id"] if acik else a.post("reviewSubmissions", {"platform": "IOS"}, {"app": {"data": {"type": "apps", "id": APP}}})["data"]["id"]
        if not a.get(f"/v1/reviewSubmissions/{rs}/items")["data"]:
            a.post("reviewSubmissionItems", None, {"reviewSubmission": {"data": {"type": "reviewSubmissions", "id": rs}},
                                                   "appStoreVersion": {"data": {"type": "appStoreVersions", "id": vid}}})
        print("gönderim:", a.patch("reviewSubmissions", rs, {"submitted": True})["data"]["attributes"])
        print("durum:", a.get(f"/v1/appStoreVersions/{vid}")["data"]["attributes"]["appStoreState"])
        return

    adim("ad bilgisi (alt başlık, gizlilik URL)", lambda: a.patch("appInfoLocalizations", iloc,
         {"subtitle": ALT_BASLIK, "privacyPolicyUrl": GIZLILIK}))
    adim("kategori Finans / İş", lambda: a.patch("appInfos", info, iliski={
        "primaryCategory": {"data": {"type": "appCategories", "id": "FINANCE"}},
        "secondaryCategory": {"data": {"type": "appCategories", "id": "BUSINESS"}}}))
    adim("yaş derecelendirmesi (4+, reklam var)", lambda: a.patch("ageRatingDeclarations", info, YAS))
    adim("içerik hakları (üçüncü taraf içerik yok)", lambda: a.patch("apps", APP,
         {"contentRightsDeclaration": "DOES_NOT_USE_THIRD_PARTY_CONTENT"}))

    def fiyat():
        try:
            if a.istek("GET", f"/v1/appPriceSchedules/{APP}/manualPrices", sessiz=True).get("data"): return
        except RuntimeError:
            pass
        pp = a.get(f"/v1/apps/{APP}/appPricePoints?filter[territory]=TUR&limit=1")["data"][0]
        assert float(pp["attributes"]["customerPrice"]) == 0, pp
        g = "${f}"
        a.istek("POST", "/v1/appPriceSchedules", {"data": {"type": "appPriceSchedules", "relationships": {
            "app": {"data": {"type": "apps", "id": APP}},
            "baseTerritory": {"data": {"type": "territories", "id": "TUR"}},
            "manualPrices": {"data": [{"type": "appPrices", "id": g}]}}},
            "included": [{"type": "appPrices", "id": g, "attributes": {"startDate": None},
                          "relationships": {"appPricePoint": {"data": {"type": "appPricePoints", "id": pp["id"]}}}}]})
    adim("fiyat: ücretsiz", fiyat)

    def bolge():
        try:
            a.istek("GET", f"/v1/apps/{APP}/appAvailabilityV2", sessiz=True); return
        except RuntimeError:
            pass
        ulkeler = [t["id"] for t in a.get("/v1/territories?limit=200")["data"]]
        a.istek("POST", "/v2/appAvailabilities", {"data": {"type": "appAvailabilities",
            "attributes": {"availableInNewTerritories": False}, "relationships": {
                "app": {"data": {"type": "apps", "id": APP}},
                "territoryAvailabilities": {"data": [{"type": "territoryAvailabilities", "id": "${%s}" % u} for u in ulkeler]}}},
            "included": [{"type": "territoryAvailabilities", "id": "${%s}" % u, "attributes": {"available": u == "TUR"},
                          "relationships": {"territory": {"data": {"type": "territories", "id": u}}}} for u in ulkeler]})
    adim("satış bölgesi: yalnız Türkiye", bolge)

    adim("sürüm metinleri", lambda: a.patch("appStoreVersionLocalizations", vloc, {
        "description": ACIKLAMA, "keywords": ANAHTAR, "promotionalText": TANITIM, "supportUrl": DESTEK,
        "marketingUrl": "https://hastlesh.github.io/"}))  # AdMob app-ads.txt doğrulaması bu alan adına bakar

    def surum():
        yapilar = a.get(f"/v1/builds?filter[app]={APP}&filter[processingState]=VALID&sort=-uploadedDate&limit=1")["data"]
        a.patch("appStoreVersions", vid, {"copyright": "2026 Celik Games", "releaseType": "AFTER_APPROVAL"},
                {"build": {"data": {"type": "builds", "id": yapilar[0]["id"]}}} if yapilar else None)
        print("       yapı:", yapilar[0]["attributes"]["version"] if yapilar else "henüz yok (TestFlight işleniyor) — sonra tekrar çalıştır")
    adim("telif + yapı seçimi", surum)

    def inceleme():
        nit = {"contactFirstName": "Hasan", "contactLastName": "Çelik", "contactPhone": "+905534311699",
               "contactEmail": "celikgames.studio@gmail.com", "demoAccountRequired": False,
               "notes": NOT.format(video=(
                   f"SCREEN RECORDING: attached below ({os.path.basename(o.video)}) - recorded on a physical iPhone with "
                   "the TestFlight build, starting from launching the app from the Home Screen.\n\n") if o.video else "")}
        d = a.get(f"/v1/appStoreVersions/{vid}/appStoreReviewDetail").get("data")
        if d:
            a.patch("appStoreReviewDetails", d["id"], nit); rid = d["id"]
        else:
            rid = a.post("appStoreReviewDetails", nit, {"appStoreVersion": {"data": {"type": "appStoreVersions", "id": vid}}})["data"]["id"]
        if o.video:
            for ek in a.get(f"/v1/appStoreReviewDetails/{rid}/appStoreReviewAttachments")["data"]:
                a.istek("DELETE", f"/v1/appStoreReviewAttachments/{ek['id']}")
            a.dosya_yukle("appStoreReviewAttachments", "appStoreReviewDetail", "appStoreReviewDetails", rid, o.video)
    adim("inceleme iletişimi + notu" + (" + video" if o.video else ""), inceleme)

    if o.ekran:
        def ekran():
            setler = a.get(f"/v1/appStoreVersionLocalizations/{vloc}/appScreenshotSets")["data"]
            s = next((x for x in setler if x["attributes"]["screenshotDisplayType"] == "APP_IPHONE_67"), None)
            if s:
                for e in a.get(f"/v1/appScreenshotSets/{s['id']}/appScreenshots")["data"]:
                    a.istek("DELETE", f"/v1/appScreenshots/{e['id']}")
            else:
                s = a.post("appScreenshotSets", {"screenshotDisplayType": "APP_IPHONE_67"},
                           {"appStoreVersionLocalization": {"data": {"type": "appStoreVersionLocalizations", "id": vloc}}})["data"]
            for f in sorted(glob.glob(os.path.join(KOK, "magaza", "ios_ham", "*.png"))):
                a.dosya_yukle("appScreenshots", "appScreenshotSet", "appScreenshotSets", s["id"], f)
                print("       yüklendi", os.path.basename(f))
        adim("ekran görüntüleri (6,9\")", ekran)


if __name__ == "__main__":
    main()
