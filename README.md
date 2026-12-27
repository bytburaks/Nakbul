# NakBul

NakBul, yük sahiplerini sürücüler ve nakliye firmalarıyla buluşturan bir Android uygulamasıdır. Yük sahibi taşıma ilanı oluşturur; sürücü veya firma ilanları inceleyip fiyat teklifi verir. İlan sahibi teklifleri kabul veya reddedebilir.

## Özellikler

- Yük sahibi, sürücü ve nakliye firması için ayrı ekranlar
- Yük ilanı oluşturma ve yönetme
- İlan arama, teklif verme ve teklif durumunu izleme
- Kalkış ve varış mesafesine göre yaklaşık fiyat aralığı
- Teklif gelişmeleri için cihaz bildirimleri
- Kabul edilen taşımalarda sürücü konumunu takip etme

## Kişisel teknik kısıt: konuma göre yük sıralama

Sürücünün konumu ile ilanların başlangıç noktası arasındaki uzaklık hesaplanır. Uygun yükler yakından uzağa sıralanır; uzaklık ve yön bilgisi yük kartında gösterilir. Bu sıralama uygulama içinde yapılır. Rota için kullanılan karayolu mesafesinden farklıdır.

## Kullanılan teknolojiler

| Amaç | Teknoloji |
| --- | --- |
| Android uygulaması | Java, XML, Gradle Kotlin DSL |
| Giriş ve hesaplar | Firebase Authentication |
| İlan, teklif ve taşıma verileri | Cloud Firestore |
| Adres arama | Photon, Nominatim |
| Rota | OSRM |
| Harita | osmdroid, Stadia Maps |
| Bildirim | Android bildirimleri, Firestore dinleyicisi, WorkManager |
| Konum paylaşımı | Android konum servisi |

## Kurulum

1. Projeyi Android Studio'da açıp Gradle eşitlemesini tamamlayın.
2. Firebase yapılandırmasının `com.bytburak.nakbul` paket adıyla eşleştiğini kontrol edin.
3. Firebase Authentication ve Cloud Firestore'u etkinleştirin; Firestore güvenlik kurallarını uygulayın.
4. Stadia Maps anahtarını Git dışında tutulan `local.properties` dosyasında veya ortam değişkeninde `STADIA_API_KEY` adıyla tanımlayın.
5. Android 9 veya üzeri bir cihaz ya da emülatörde uygulamayı çalıştırın.

Windows'ta debug derlemesi:

```powershell
.\gradlew.bat assembleDebug
```

## Sürüm ve güvenlik

Güncel kaynak sürümü **1.8** (`versionCode 10`), uygulama kimliği `com.bytburak.nakbul` değerindedir.

Firestore kuralları ilan, teklif ve konum erişimini kullanıcı yetkilerine göre sınırlar. Aktif taşımanın konumunu yalnız ilgili ilan sahibi ve kabul edilen sürücü okuyabilir. Yerel Firestore emülatöründe **43 yetki senaryosu** başarıyla sınanmıştır.

Stadia Maps anahtarını ve uygulama imzalama bilgilerini Git'e eklemeyin. Anahtarın sağlayıcı tarafındaki kullanımını da sınırlandırın.

## Bilinen sınırlar

- İlan, teklif, adres ve rota işlemleri internet bağlantısına bağlıdır.
- Arka plan bildirimlerinin gösterilme zamanı Android'in çalışma koşullarına bağlıdır.
- Fiyat aralığı yaklaşık bir tahmindir.
