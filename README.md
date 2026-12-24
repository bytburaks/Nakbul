# Nakbul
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
