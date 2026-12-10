# Mesai Ol — mesai, izin ve maaş hesabı (Celik Games)

**Paket:** com.celikgames.mesaiol · **Sürüm:** 1.0 · Kotlin Multiplatform + Compose (Android + iPhone, aynı kod)
**Temel:** Hesap Defteri iskeleti (Bileşenler, Tema, PDF çizimi, CI). Rakiplerden kod/tasarım KOPYALANMADI.

## Neden bu uygulama — rakip şikâyetleri (App Store TR, 2026-12-10, ~200 kötü yorum) ve bizim çözümümüz
| Şikâyet | Mesai Ol |
|---|---|
| Her mesai girişinde 30–45 sn kapanmayan reklam (Maaş ve Mesai, Mesaipro, Yevmiyelerim) | Yalnız ana sekmelerde alt şerit. Tam ekran/video/ödüllü reklam YOK, formda reklam yok |
| Takip izni reddedilince zorla reklam, sürekli takip isteği | ATT bir kez, 1 sn gecikmeli; cevap ne olursa olsun uygulama tam çalışır |
| Üyelik/şifre/sunucu hatası, giriş yapılamıyor, veriler hesapta kaldı (Yevmiyelerim, PuantajPlus, Puanto) | Üyelik yok, internet yok, veri telefonda |
| Veriler paralı aboneliğe kilitlendi, fiyat 3 katına çıktı | Her şey ücretsiz, kilitli özellik yok |
| Telefon değişince veriler kayboldu | Yedek dosyası paylaş + dosyadan geri yükle (karşılamada da) |
| %150, %25 gibi oran yok; hafta sonu oranı ayarlanamıyor | Hafta içi/Cmt/Paz/tatil ayrı, her biri %0–%500 istenen oran; kayıtta değiştirilebilir |
| Yanlış hesap (%50, hafta sonu tutarsız, eksik gün hatası) | Şeffaf "Nasıl hesaplandı?" ekranı; her kayıtta formül |
| Bayram günleri yanlış (27 Haziran'ı Kurban sayıyor) | Diyanet 2025–2027 doğrulanmış tablo (Hesap.kt Tatil), arife yarım gün |
| Brüt→net yok | 2026 bordrosu: SGK %14, işsizlik %1, kümülatif GV dilimleri, asgari ücret istisnası, damga |
| Saat ücretli (225 saat) seçeneği yok | Aylık / saat ücreti / yevmiye |
| Raporlu gün işaretlenemiyor, not yazılamıyor | İzin, rapor, eksik gün, geç kalma, ek ödeme, avans + her kayda not |
| Gece yarısını geçen vardiya, 8-20/20-8 | Başlangıç–bitiş saatiyle giriş, gece yarısını geçer |
| İşe başlama tarihi seçilemiyor | Takvim seçici (DatePicker) + ◀ ▶ |
| Ekstrede tutar yok / dışa aktarma | PDF raporu (tutarlı) + Excel (CSV) |
| İşveren/iş ekleyemiyor | Birden çok iş/çalışan defteri |

## Hesap kuralları (Hesap.kt)
- Saat ücreti: aylık ÷ aylikSaat (yasal 225) · saat ücretli = girilen · yevmiye ÷ günlük saat.
- Mesai = dk/60 × saat ücreti × (100+oran)/100. Eksik gün = maaş/30 × gün. Rapor (ayara göre) aynı. Eksik saat = saat × saat ücreti.
- Brüt: bordro yılı/ayı = dönem sonu; önceki dönemlerin matrahı kayıtlardan hesaplanıp kümülatif yapılır. 2027 parametreleri açıklanınca Bordro.yillar'a ekle; Tatil'e 2028 bayramları ekle.
- Ek ödemeler net olarak eklenir; avans/kesinti en sonda düşer.
- Maaş dönemi: donemGunu (ör. 15'ten 15'e).

## Derleme / test
- Android: `yap.ps1 -deneme` (Mesai Ol K) · yayın için imza\imza.jks gerekir (henüz YOK).
- Masaüstü ekran görüntüleri: gradle `:composeApp:ekranlar [-Psenaryo=03]` → ekran\*.png (PDF sayfaları da).
- iPhone: GitHub Actions ios.yml (macos-26) — depo henüz AÇILMADI. MESAI_ORNEK=1|brut, MESAI_EKRAN, MESAI_TEMA.

## Bekleyen (kullanıcı onayı gerekir)
GitHub deposu (Hastlesh/mesai-ol) + Pages gizlilik sayfası · AdMob uygulamaları ve şerit birimleri (şu an Google TEST kimlikleri: build.gradle.kts, project.yml, Kopru.swift) · Apple bundle ID + App Store Connect kaydı · imza anahtarı · Play Console.
