# Nakbul
<<<<<<< HEAD

Nakbul, yük sahipleri ile tır/kamyon sürücülerini ve nakliye firmalarını aynı Android uygulamasında buluşturur. Yük sahibi taşıma ilanı açar; sürücü veya firma uygun ilanları inceler ve fiyat teklifi verir. İlan sahibi teklifleri kabul veya reddedebilir. Uygulama, özellikle parsiyel yük bulmayı ve taşıma koşullarını teklif öncesinde görmeyi kolaylaştırmayı amaçlar.

## Kullanıcı rolleri ve özellikler

| Rol | Yapabildikleri |
| --- | --- |
| Yük sahibi | Yük ilanı oluşturma, kendi ilanlarını yönetme, gelen teklifleri inceleme ve kabul/ret işlemi |
| Sürücü | Yükleri arama, ilan ayrıntılarını görme, teklif verme, kendi tekliflerini izleme ve kabul edilmiş taşımada konum paylaşma |
| Nakliye firması | Açık yükleri inceleme ve teklif sürecine katılma |

İlanlarda kalkış/varış adresi, yük özellikleri, ödeme koşulları, rota mesafesi ve tahmini fiyat aralığı yer alabilir. Kabul edilen taşımanın konumu, uygulamadaki takip ekranında görüntülenebilir. Teklif olayları ve durum değişiklikleri için cihaz bildirimleri oluşturulur. Play Store üzerinden kurulan sürümlerde esnek uygulama güncellemesi akışı da vardır.

## Kişisel teknik kısıt: konum tabanlı yük eşleştirme

Eğitmenin öğrenciye ilettiği geliştirme önerisinde öncelikli, atanmış kısıt **sürücü/yük konumuna göre uygun yükleri eşleştirmek ve yakın yükleri öne çıkarmak** olarak belirtilmiştir. Mevcut uygulamada sürücü konum izni verirse ilanların başlangıç koordinatlarıyla sürücünün konumu arasındaki kuş uçuşu uzaklık hesaplanır; ilanlar yakından uzağa sıralanır. Başlangıç koordinatı olmayan ilanlar sona alınır. Bu sıralama mesafesi, ilan formundaki OSRM karayolu mesafesinden farklıdır. Uygulama şu anda GeoFire veya Firebase sunucu tarafı coğrafi sorgu kullanmaz; yakınlık sıralaması cihazda yapılır.

## Diğer özellikler ve geliştirme önerileri

- **Teklif verme:** Sürücü veya firma yük ilanına tutar ve açıklama içeren teklif gönderebilir. Yük sahibi gelen teklifleri kabul veya reddeder. Teklif ve durumları Cloud Firestore'daki `offers` kayıtlarıyla yönetilir.
- **Bildirim:** Yeni teklif ve teklifin kabul/ret durumu Firestore `notifications` kayıtlarına yazılır. Uygulama açıkken Firestore dinleyicisi, arka planda ise WorkManager'ın periyodik kontrolü bu kayıtları okuyup Android cihaz bildirimi gösterir. Android 13 ve sonrasında bildirim izni gerekir. Bu yöntem Firebase Cloud Messaging (FCM) tabanlı anlık sunucu push değildir; arka plan kontrolünün zamanı işletim sistemine bağlıdır. FCM, eğitmenin ayrıca önerdiği geliştirmedir.

**Ek özellik — mesafe bazlı fiyat tahmini:** İlan oluştururken kalkış ve varış adresleri koordinata çevrilir, OSRM üzerinden karayolu mesafesi alınır. Fiyat aralığı mesafe, yük özellikleri ve kullanılabiliyorsa EPDK motorin verisiyle hesaplanır. Motorin verisi alınamazsa son kayıtlı değer veya mesafe bazlı yedek hesap kullanılır. Bu değer bağlayıcı nakliye teklifi değil, yaklaşık bir tahmindir.

## Teknoloji ve mimari

- Android uygulaması: Java, XML arayüzler, Gradle Kotlin DSL.
- Hesap ve oturum: Firebase Authentication.
- Profil, ilan, teklif, bildirim ve aktif taşıma verileri: Cloud Firestore.
- Adres/rota: Photon ve Nominatim adres araması, OSRM karayolu rotası; harita gösterimi için osmdroid ve Stadia Maps karo servisi.
- Bildirim: Android bildirim kanalı, Firestore dinleyicisi ve WorkManager.
- Aktif taşıma konumu: Android konum izinleriyle çalışan görünür ön plan servisi.

Uygulama kimliği `com.bytburak.nakbul`; mevcut yapılandırma `versionName 1.8`, `versionCode 10`, `minSdk 28` ve `targetSdk 37` değerlerini kullanır. Mimari ve veri akışlarının ayrıntılı anlatımı [sunum PDF'sinde](output/pdf/Nakbul_Veri_Kullanimi_ve_Mimari_Sunum.pdf) bulunur.

## Kurulum ve çalıştırma

1. Android Studio'da **bu klasörü** (`Nakbul-main`) proje olarak açın. Android SDK, JDK ve Gradle bağımlılıklarının kurulmasını/senkronize edilmesini bekleyin. Proje `compileSdk 37` kullanır.
2. Firebase projenizde Android uygulamasının paket adını `com.bytburak.nakbul` olarak tanımlayın; Authentication ve Cloud Firestore'u etkinleştirin. Bu projeye ait `app/google-services.json` dosyasının doğru Firebase projesiyle eşleştiğini kontrol edin. Başka bir Firebase projesi kullanıyorsanız kendi yapılandırma dosyanızla değiştirin ve gerekli Firestore kurallarını uygulayın.
3. Harita ve rota için kullanılan harici servislerin ağ erişimini doğrulayın. Uygulama internet bağlantısı ve bazı ekranlarda konum/bildirim izni ister.
4. Android Studio'da bir Android 9 (API 28) veya üzeri cihaz/emülatör seçip **Run** ile başlatın. Komut satırından debug derlemesi için Windows'ta `gradlew.bat assembleDebug`, macOS/Linux'ta `./gradlew assembleDebug` kullanabilirsiniz.
5. Uygulamada kayıt olun veya giriş yapın; rolünüze göre ilan ve teklif akışını deneyin. Konum takibi için kabul edilmiş bir taşıma ve sürücü konum izni gerekir.

Stadia Maps kullanımı için `STADIA_API_KEY` değerini Git dışında tutulan `local.properties` dosyasına, bir Gradle özelliğine veya ortam değişkenine ekleyin. Örnek yerel satır: `STADIA_API_KEY=KENDI_ANAHTARINIZ`. Kaynak koddan kaldırmak anahtarın APK içinde görünmesini tamamen önlemez; anahtarı sağlayıcı tarafında sınırlandırın ve açığa çıkmış eski anahtarı yenileyin.

## Firestore güvenliği ve test

Yerel güvenlik kuralları `firestore.rules` dosyasındadır. Bu dosya Firebase Console'a otomatik olarak yayınlanmaz. `tests/firestore/README.md` içindeki komutla Firestore emülatöründe yetki testlerini çalıştırın; son yerel çalıştırmada 36 senaryo geçti. Kuralları gerçek Firebase projesine yayınlamadan önce mevcut verilerin şemasını ve gerçek cihaz akışını kontrol edin. Yayınlandıktan sonra Firebase Console'daki kural sürümünü ve iki farklı kullanıcıyla erişim sonuçlarını ayrıca doğrulayın.

İmzalı mağaza sürümü üretirken keystore dosyasını ve parolalarını depoya eklemeyin. Her yeni Play Console yüklemesinde `versionCode` artırılmalıdır. Projedeki `app/release/app-release.aab` dosyası mevcut bir derleme çıktısıdır; hangi Play Console sürümüne karşılık geldiği ayrıca kontrol edilmelidir.

## Sınırlamalar

- İlan, teklif ve harita/rota işlemleri ağ bağlantısına ve ilgili servislerin erişilebilirliğine bağlıdır.
- Arka plan bildirim kontrolü periyodiktir; teslim zamanı kesin değildir. FCM tabanlı anlık push altyapısı bu kodda bulunmaz.
- Fiyat aralığı bilgi amaçlıdır; tarafların gerçek teklifinin yerine geçmez.

## Proje belgeleri

- [6. hafta kapanış raporu](reports/Hafta_6_Kapanis_Raporu.md)
- [Veri kullanımı ve mimari sunumu](output/pdf/Nakbul_Veri_Kullanimi_ve_Mimari_Sunum.pdf)
=======
Nakbul, yük sahipleri ile tır ve kamyon sürücülerini ve nakliye firmalarını buluşturan bir Android uygulamasıdır. Yük sahipleri taşıma ilanı oluşturur; sürücüler ve firmalar uygun yükleri inceleyip fiyat teklifi verir. İlan sahibi gelen teklifleri kabul veya reddedebilir. Uygulama, özellikle parsiyel yük bulmayı ve taşıma koşullarını önceden görmeyi kolaylaştırmayı amaçlar.
Özellikler
- Yük sahibi, sürücü ve nakliye firması için ayrı kullanıcı ekranları
- Yük ilanı oluşturma ve ilanları yönetme
- Yük arama, ilan ayrıntılarını inceleme ve teklif verme
- Teklifleri kabul etme, reddetme ve durumlarını izleme
- Kalkış ve varış noktalarına göre karayolu mesafesi hesaplama
- Mesafe ve yük bilgilerine göre tahmini fiyat aralığı gösterme
- Kabul edilen taşımalarda konum takibi
- Teklif gelişmeleri için cihaz bildirimleri
Kişisel teknik kısıtlar
1. Teklif verme: Sürücü veya nakliye firması bir yük ilanına fiyat teklifi gönderebilir. Yük sahibi teklifi kabul veya reddeder. Teklifler ve durumları Cloud Firestore’da tutulur.

2. Bildirim: Yeni teklif ve teklifin kabul veya ret durumu Firestore’a kaydedilir. Uygulama açıkken bu kayıtlar dinlenerek cihaz bildirimi gösterilir. Arka planda WorkManager ile periyodik kontrol yapılır. Bu yapı Firebase Cloud Messaging (FCM) tabanlı anlık push bildirimi değildir; arka plan bildirimlerinin ulaşma zamanı işletim sistemine bağlıdır.

3. Mesafe bazlı fiyat tahmini: Kalkış ve varış adreslerinden karayolu mesafesi hesaplanır. Uygulama; mesafe, yük özellikleri ve erişilebiliyorsa motorin fiyatı verilerini kullanarak yaklaşık bir fiyat aralığı oluşturur. Bu aralık bağlayıcı bir nakliye teklifi değildir.
Kullanılan teknolojiler
- Android: Java ve XML
- Kimlik doğrulama: Firebase Authentication
- Veritabanı: Cloud Firestore
- Adres ve rota: Photon, Nominatim ve OSRM
- Harita: osmdroid ve Stadia Maps
- Bildirim: Android bildirimleri, Firestore dinleyicisi ve WorkManager
- Konum takibi: Android konum servisleri ve görünür ön plan servisi
Kurulum
1. Projeyi Android Studio’da açın.
2. Android SDK bağımlılıklarının yüklenmesini ve Gradle eşitlemesinin tamamlanmasını bekleyin. Proje compileSdk 37 kullanır.
3. Firebase’de com.bytburak.nakbul paket adına sahip bir Android uygulaması oluşturun. Authentication ve Cloud Firestore’u etkinleştirin.
4. app/google-services.json dosyasının kullanacağınız Firebase projesiyle eşleştiğini kontrol edin.
5. Android 9 (API 28) veya üzeri bir cihaz ya da emülatör seçip uygulamayı çalıştırın.
6. Kayıt veya giriş yaptıktan sonra rolünüze uygun ilan ve teklif akışlarını kullanın. Taşıma takibi için kabul edilmiş bir teklif ve sürücü konum izni gerekir.
Windows’ta komut satırından debug derlemesi almak için gradlew.bat assembleDebug komutunu kullanabilirsiniz.
Sürüm ve sınırlamalar
Uygulamanın paket adı com.bytburak.nakbul; mevcut yapılandırmadaki sürümü 1.5 (versionCode 7) ve minimum Android sürümü Android 9’dur.

İlan, teklif, adres ve rota işlemleri internet bağlantısına bağlıdır. Fiyat tahmini yaklaşık değerdir. Bildirimlerin arka planda gösterilmesi periyodik kontrole ve Android’in çalışma koşullarına bağlıdır.
>>>>>>> c6ea9acc2d712605388dd66ce6abbb52fae855d7
