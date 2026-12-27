# NakBul - 6. Hafta Kapanış Raporu

**Öğrenci:** Burak Yağız Türkmen  
**Numara:** 231903041  
**Proje:** NakBul Android yük ve taşıyıcı eşleştirme uygulaması  
**Kaynak kod:** https://github.com/bytburaks/Nakbul  
**Son kaynak sürümü:** 10 (1.8)

## 1. Proje ve kişisel teknik kısıt

NakBul, yük sahibinin ilan oluşturduğu, sürücü veya lojistik firmasının ilanları inceleyip teklif verdiği ve kabul edilen taşımanın takip edildiği bir Android uygulamasıdır. **Kişisel teknik kısıtım konum tabanlı yük eşleştirme ve yakın yükleri öne çıkarma**dır. Sürücü ekranı cihaz konumundan yükün başlangıç noktasına uzaklığı ve yönü hesaplar; uygun yükler yakınlığa göre sıralanır. `DriverDashboardActivity.applyDistanceAndSort()` bu işlemin kod karşılığıdır. Ekran kanıtında 46,7 km uzaklıktaki Muş-Bingöl ilanı yakındaki yük olarak gösterilir. Bu uygulama tarafındaki sıralamadır; GeoFire ile sunucu tarafı coğrafi sorgu olarak sunulmamalıdır. Mesafe bazlı fiyat aralığı ve teklif süreci bildirimi ek geliştirmelerdir.

## 2. Final paketi kontrol listesi

| Teslim öğesi | Kanıt / konum |
| --- | --- |
| Git deposu ve commit geçmişi | https://github.com/bytburaks/Nakbul; seçilmiş önce/sonra commitler `reports/GitHub_Commit_Oncesi_Sonrasi.md` |
| Güncel README ve kişisel kısıt | `README.md` ve bu raporun 1. bölümü |
| Son mimari diyagram | `output/pdf/Nakbul_Veri_Kullanimi_ve_Mimari_Sunum.pdf` |
| AI günlüğü ve 3 AI hata örneği | `reports/kanitlar/Hafta6_Orijinal.pdf`, `reports/AI_Kod_Duzeltme_Kanitlari.md`, bu raporun 5. bölümü |
| Uygulama sürümü ve test | 10 (1.8) kaynak sürümü; yerel derleme ve Firestore emülatör sonuçları; Play kapalı test görüntüsü |
| İmzalı sürüm dosyaları | Play Console'daki 10 (1.8) kapalı test kaydı, yüklenen imzalı AAB'nin dağıtımını gösterir. Demo için imzalı APK dosyası final teslim klasörüne ayrıca konulmalıdır. |
| Play ve mağaza kanıtı | Kapalı test 10 (1.8) ekranı; `reports/kanitlar/Google_Play_Magaza_Sayfasi.png` |
| Önceki haftaların raporları | `reports/kanitlar/Hafta1-4_Birlesik_Orijinal.pdf`, `Hafta5_Orijinal.pdf`, `Hafta6_Orijinal.pdf` |

## 3. Altı haftalık gelişim ve en büyük üç karar

İlk haftalarda yük bulma problemini, hedef kullanıcıları ve temel akışı belirledim. Ardından rol bazlı ekranları ve Firebase tabanlı veri yapısını kurdum. Üçüncü ve dördüncü haftalarda ilan, teklif ve konum temelli sıralama akışları ile Play test sürümlerini geliştirdim. Beşinci haftada test, mağaza sayfası ve pazarlama belgelerini hazırladım. Altıncı haftada güvenlik kuralları, uçtan uca akışlar ve teklif kabulündeki izin hatası üzerinde çalışıp 10 (1.8) sürümünü kapalı teste sundum.

1. **Üç ayrı rol:** Yük sahibi, sürücü ve lojistik firmasının işlerini ayrı ekranlarda yönetmek için rol bazlı akış seçtim.
2. **Firebase Authentication ve Firestore:** Hesap, ilan, teklif ve taşıma verilerini ortak bir altyapıda saklamak; erişimi güvenlik kurallarıyla sınırlandırmak için seçtim.
3. **Yakınlığa göre sıralama:** Kişisel kısıtı sürücünün günlük yük bulma ekranına bağladım. Uzaklık ve yön bilgisi karar vermeyi kolaylaştırıyor; fiyat tahmini ise ayrı bir karar desteği sağlıyor.

## 4. Mimari ve güvenlik

**Akış:** Android Activity/ekranlar -> ViewModel ve uygulama mantığı -> Firebase Authentication / Firestore -> ilan, teklif, kullanıcı, bildirim ve konum belgeleri. Harita ve rota için harita servisleri kullanılır. Sürücünün yük sırası cihaz konumuna göre uygulamada hesaplanır. Kabul edilen taşımada sürücü konumu yazılır; ilgili yük sahibi takip ekranından okur.

Firestore kuralları varsayılan erişimi kısıtlar. İlan sahibi başka bir kullanıcının ilan sahipliğini değiştiremez; teklif sorguları ilgili taraflarla sınırlandırılır. Canlı konum ve geçmişi yalnız ilgili aktif taşımanın yetkili tarafları okuyabilir; tamamlanan taşımanın konum erişimi kapatılır. Yerel Firestore emülatöründe son kabul düzeltmesiyle **43/43 izin ve ret senaryosu geçti**. Kullanıcı Firebase Console'daki kuralları güncellediğini bildirdi. Stadia Maps anahtarı kaynak içindeki sabit değerden çıkarılıp yerel/ortam yapılandırmasına taşındı.

## 5. AI günlüğü ve AI hataları

Özgün H6 raporunun ikinci sayfasındaki AI günlüğünde altı aşama bulunur: özellik geliştirme, açılış hatası, gizlilik politikası, hesap silme sayfası, mağaza sayfası ve final belgeleri. Her kayıtta AI'ya verilen iş, alınan çıktı, benim müdahalem ve gerekçem yer alır. AI en çok kod akışını anlamada, hata ayıklamada ve mağaza/gizlilik metinlerini hazırlamada yardımcı oldu. Önceki haftaların kayıtlarıyla birleştirilmiş **toplam günlük satır sayısı bu raporda sayısal olarak ileri sürülmemektedir**; H6 özgün kaydında doğrulanabilen sayı altıdır.

| AI çıktısındaki sorun | Önce | Düzeltme ve sonuç |
| --- | --- | --- |
| Gradle Kotlin DSL'de özellik okuma derlenmedi | `java.util.Properties().apply { ... use(::load) }` | `import java.util.Properties` ve `use { stream -> load(stream) }`; debug Java derlemesi geçti. |
| Hesap silme bitmiş taşımayı yeniden açabiliyordu | Kabul edilen sürücü kaldırılırken koşulsuz `status = "Aktif"` | `Tamamlandı`, `İptal Edildi`, `Silindi` durumları korunuyor; emülatörde yeniden açma reddedildi. |
| Kabul edilmiş teklif hesap silmede izin hatası veriyordu | Silme yalnız `Bekliyor` ve `Reddedildi` için serbestti | Atama kaldırılmışsa kabul edilmiş teklifin silinmesine dar izin verildi; emülatör senaryosu geçti. |

Önce/sonra ayrıntıları `reports/AI_Kod_Duzeltme_Kanitlari.md` dosyasındadır. GitHub'daki [c660798](https://github.com/bytburaks/Nakbul/commit/c660798f7107f66726ca957febb4a95d39b527fd) paket kimliği ve sabit ilan sayısı düzeltmesini, [69ba1b6](https://github.com/bytburaks/Nakbul/commit/69ba1b69aa555e00f9052f30829a1080e5e3c650) adres aramada ikinci servise geçişi, [90e6a64](https://github.com/bytburaks/Nakbul/commit/90e6a64b11db301c398ea4ced95f0ceb5a30d497) detay ekranı geri düğmesini gösterir. Bu commitler kod değişikliğinin kanıtıdır; AI kullanımı özgün günlükle açıklanır.

## 6. Uygulama testleri, düzeltme ve Play sürümü

Üç deneme rolüyle giriş, yük ilanı oluşturma/düzenleme, teklif gönderme/reddetme/kabul etme, mesafe ve fiyat aralığı üretme, konum paylaşımı ve taşıma aşamaları sınandı. Yerel kayıtta İstanbul-Ankara ilanı için 465,4 km rota ve 21.400-26.100 TL tahmin üretildi; 23.000 TL teklif kabul edildi. Şoför konumu paylaştı, yük sahibi son konum işaretini gördü ve taşıma tamamlandı. Bildirim ekran görüntüsü teklifin reddedildiği anda cihaz bildiriminin geldiğini gösterir.

**Son hata düzeltmesi:** Daha önce reddedilmiş teklif bulunan ilanda kabul işlemi, reddedilmiş teklifi yeniden güncellemeye çalışınca Firestore `PERMISSION_DENIED` döndürüyordu. `OwnerOffersActivity` kabul toplu işlemi yalnız `Bekliyor` durumundaki teklifleri güncelleyecek şekilde değiştirildi. Eski işlemin reddi ve yeni işlemin kabulü Firestore emülatöründe sınandı; toplam **43/43** senaryo geçti. `testDebugUnitTest assembleDebug bundleRelease --offline` başarılı oldu. Kaynak sürümü **10 (1.8)** olarak artırıldı.

Play Console görüntüsünde **Kapalı test - Alpha**, son sürüm **10 (1.8)** ve belirli test kullanıcılarına sunulma durumu görülür. Kullanıcının son doğrulamasına göre bu sürümde teklif kabulü yeniden denendi ve **`permission denied` hatası görülmedi**. Play ekranı sürümün dağıtım kanıtıdır; kabul sonucunun kaynağı kullanıcının gerçek uygulama denemesidir. Google Play mağaza görüntüsü NakBul sayfasını, kurulum düğmesini ve uygulama görsellerini gösterir.

## 7. Yeniden yapsaydım

Haftalık rapor, AI günlüğü ve ekran kanıtlarını geliştirme sırasında aynı düzenle saklardım. Her önemli kod değişikliğine kısa ve açıklayıcı commit bağlantısı eklerdim. Güvenlik kurallarını özellik geliştirmeyle birlikte emülatörde sınardım. İmzalı sürümü ve rol bazlı uçtan uca senaryoları daha erken, düzenli aralıklarla denerdim.

## 8. Final savunması durumu

Final oturumu henüz yapılmadı. Change Request ve canlı savunma sonucu oturum gerçekleştikten sonra ayrı sonuç notuna yazılacaktır. Bu rapor, mevcut sürüm ve doğrulanmış proje kanıtlarının kapanış kaydıdır.
