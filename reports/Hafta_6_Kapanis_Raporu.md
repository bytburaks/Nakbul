# Nakbul — 6. Hafta Kapanış Raporu

**Öğrenci:** Burak Yağız Türkmen  
**Numara:** 231903041  
**Tarih:** [Teslim tarihi]  
**Proje:** Nakbul — yük sahibi, sürücü ve nakliye firmasını buluşturan Android uygulaması  
**Git deposu:** https://github.com/bytburaks/Nakbul

**Kişisel teknik kısıt (öğrencinin aktardığı eğitmen geri bildirimi):** Konum tabanlı yük eşleştirme; sürücüye yakın uygun yükleri öne çıkarma. Önceki raporlardaki “Daha Belli Değil” ifadesi bu geri bildirimle açıklığa kavuşmuştur. Sürücü ekranı görselleri uzaklık/yönü; `DriverDashboardActivity.applyDistanceAndSort()` ise cihazda yakınlığa göre sıralamayı gösterir. Kod GeoFire veya Firebase tarafında coğrafi sorgu kullanmaz. **Diğer iki geliştirme önerisi:** mesafe bazlı fiyat tahmini ve FCM ile teklif süreci bildirimi. Mevcut fiyat tahmini ve Android cihaz bildirimi özellikleri vardır; bildirim FCM tabanlı sunucu push değildir. Eğitmen mesajının özgün ekran görüntüsü/dosyası henüz kanıt ekinde yoktur.

## 1. Bu haftaki hedef ve tamamlanan işler

Hedefim, uygulamanın son sürümünü ve teslim kanıtlarını bir araya getirerek final sunumuna hazırlanmaktı. Kaynak kodda rol bazlı ekranlar, yük ilanı ve teklif akışları, Firebase ile veri yönetimi, harita/rota ve kabul edilmiş taşımalarda konum takibi bulunuyor. Proje klasöründe bir imzalı AAB ile veri kullanımı ve mimari sunum PDF'si mevcut. Play Console kapalı test Alpha kanalında 8 (1.6) sürümü kanıtlandı; yerel AAB eşleşmesi, gerçek cihaz test ayrıntısı ve kod donması ayrıca doğrulanmalı.

## 2. Final paketi kontrol listesi

- [x] Git deposu bağlantısı: https://github.com/bytburaks/Nakbul. GitHub web geçmişinde Aralık 2026 commitleri doğrulandı; yerel iç Git kopyası 25 Kasım'da kalmış. H3/H4 kod farklarından seçilen dört örnek `reports/GitHub_Commit_Oncesi_Sonrasi.md` dosyasında.
- [x] Güncel proje README'si: kurulum, özellikler ve atanmış konum tabanlı kısıt açıklandı (`README.md`). İç Git deposundaki eski kopyayla eşitlenmesi ve commit edilmesi ayrıca gerekiyor.
- [x] Mimari diyagram/sunum: `output/pdf/Nakbul_Veri_Kullanimi_ve_Mimari_Sunum.pdf`.
- [x] H6 özgün raporunun 2. sayfasında altı aşamalı AI kullanım günlüğü var: ilan özellikleri, açılış hatası, gizlilik politikası, hesap silme sayfası, mağaza sayfası ve final belgeleri. Bu oturumdaki üç kod düzeltmesinin önce/sonrası da `reports/AI_Kod_Duzeltme_Kanitlari.md` dosyasında. Altı haftanın toplam kullanım sayısı ve H3/H4 tarihli kod farkları ayrıca doğrulanmalı.
- [ ] İmzalı APK: release APK bulunamadı. Yalnız debug/test APK çıktıları görüldü.
- [x] İmzalı AAB dosyası: `app/release/app-release.aab`. Bunun Play Console'daki son sürümle aynı olduğu doğrulanmalı.
- [x] Play kanıtları bulundu: `reports/kanitlar/Hafta3_Ic_Test.png` (1.0 dahili test), `reports/kanitlar/Play_Console_Kapali_Test_Alpha_8_1_6.png` (etkin kapalı test Alpha, son sürüm 8/1.6, 24 Aralık 16:25'te belirli test kullanıcılarına sunulmuş) ve `reports/kanitlar/Google_Play_Magaza_Sayfasi.png` (Install, dört görsel, 10+ indirme). Mağaza görselinde sürüm/kanal görünmüyor.
- [x] Google Play mağaza sayfası ekran görüntüsü kanıt klasöründe. Pazarlama paketinin diğer teslim öğeleri ayrıca doğrulanmalı.
- [x] H1-H4 birleşik rapor, H5 test belgesi ve H6 özgün raporu `reports/kanitlar` klasörüne eklendi. Her haftanın kontrol listesi ve kimlik/commit kanıtı ayrıca gözden geçirilmeli.

## 3. Altı haftanın bir sayfalık özeti ve en büyük üç karar

Nakbul'un çıkış noktası, tır ve kamyon sürücülerinin özellikle parsiyel yük bulması ile ödeme koşullarını önceden görmesi sorunuydu. Proje, yük sahibinin ilan açtığı; sürücü veya firmanın uygun yükü inceleyip teklif verdiği; yük sahibinin teklifi değerlendirdiği bir uygulamaya dönüştü. Son aşamada kabul edilmiş taşıma için konum takibi, bildirimler, rota ve fiyat tahmini gibi işlevler eklendi. Bu özet kod ve mimari sunuma dayanır; haftalık ilerleme tarihleri raporlarla doğrulanmalıdır.

1. **Üç kullanıcı rolü seçimi:** Yük sahibi, sürücü ve nakliye firması için ayrı ekranlar, her tarafın kendi iş akışını görmesini sağlamak için tercih edildi.
2. **Firebase Authentication ve Firestore kullanımı:** Hesap, ilan, teklif, bildirim ve taşıma kayıtlarını ortak bir veri altyapısında yönetmek için seçildi.
3. **Atanmış kişisel kısıtı temel akışa bağlama:** Konum tabanlı yük eşleştirme sürücünün yük bulma ekranına bağlandı. Sürücüye yakın ilanlar cihazda hesaplanan uzaklığa göre önce gösteriliyor. Teklif verme ve fiyat tahmini ek özelliklerdir; FCM bildirimi henüz uygulanmadı.

## 4. AI kullanımı özeti

**H6 özgün raporundaki AI günlüğü:** 6 aşama (`reports/kanitlar/Hafta6_Orijinal.pdf`, s. 2). Her aşamada AI'ya verilen görev, AI çıktısı, benim müdahalem ve gerekçe bulunuyor. **Altı haftalık toplam kullanım:** Önceki raporlardaki kayıtlar ayrıca birleştirilip sayılmalı.  
**AI'nın en çok yardımcı olduğu yer:** Kod ve veri akışlarını açıklama, hata ayıklama ve mağaza/gizlilik metinlerini hazırlama.

| AI'nın yanlış veya zayıf olduğu durum | Neden sorun oldu? | Yapılan düzeltme / kanıt |
|---|---|---|
| 1. Gradle Kotlin DSL'de `java.util.Properties()` ifadesi çözümlenmedi. | Yapılandırma derlenmedi. | `Properties` import edildi ve `load(stream)` düzeltildi; debug Java derlemesi geçti. |
| 2. Hesap silme taslağı tamamlanan taşımayı `Aktif` duruma çevirebiliyordu. | Biten taşıma yeniden açılabilirdi. | Terminal durum korunacak biçimde kod ve kural değişti; emülatörde yeniden açma reddedildi. |
| 3. İlk kural kabul edilmiş teklifin hesap silme akışında silinmesine izin vermiyordu. | Hesap silme izin hatasına düşebilirdi. | Atama kaldırıldıktan sonra dar kapsamlı silme izni eklendi; emülatör testi geçti. |

H6 özgün günlüğü mevcuttur. Yukarıdaki üç kod düzeltmesinin öncesi/sonrası `reports/AI_Kod_Duzeltme_Kanitlari.md` dosyasında gösterildi. Bu düzeltmeler bu oturuma aittir; H3/H4 haftalarında yapılmış gibi sunulmaz. H3/H4 ile ilişkili dört kod farkı GitHub commitlerinden ayrıca çıkarıldı (`reports/GitHub_Commit_Oncesi_Sonrasi.md`). Commitler kod değişimini kanıtlar, AI katkısını tek başına kanıtlamaz.

## 5. Son sürüm ve savunma kanıtı

**Google Play kanıtı:** `reports/kanitlar/Play_Console_Kapali_Test_Alpha_8_1_6.png`, etkin **Kapalı test - Alpha** kanalında son sürümün **8 (1.6)** olduğunu ve 24 Aralık 16:25'te belirli test kullanıcılarına sunulduğunu gösteriyor. `reports/kanitlar/Google_Play_Magaza_Sayfasi.png`, NakBul'un mağaza sayfasında Install düğmesi ve 10+ indirme bilgisini gösteriyor. Geliştirici adı Harun Orhan; H3 raporunda arkadaşının Play Console hesabının kullanıldığı belirtilmişti. Mağaza görüntüsü sürüm/kanal belirtmiyor; bu kurulumun 8 (1.6) olduğu varsayılmamalı. Üretim kanalı yayınına dair kanıt yok. Yerel `app/build.gradle.kts` hâlâ 7/1.5 yazıyor.

**Canlı demo:** [Gerçek cihazda yapılan testin tarihi, cihaz ve sonucu].  
**Change Request:** Final oturumu henüz yapılmadı. Oturumda verilen istek, yapılan değişiklik ve test sonucu daha sonra sonuç notuna eklenecek. Kılavuza göre bu not oturumdan sonraki 24 saat içinde teslim edilir.

## 6. Yeniden yapsaydım neyi farklı yapardım?

Haftalık raporları, AI günlüğünü ve test kanıtlarını geliştirme sırasında tek klasörde düzenli tutardım. README'yi son güne bırakmadan her önemli özellikten sonra güncellerdim. İmzalı APK ve AAB'yi erken üretip gerçek cihazda tekrar tekrar denerdim. Mağaza sayfası ile Play Console ekran görüntülerini her sürüm yüklemesinde arşivlerdim.

## 7. Eksik kalan noktalar ve teslim öncesi işlem

H6 özgün AI günlüğü altı aşama içerir; bu oturumdaki üç kod hatasının önce/sonrası da ayrı dosyada bulunur. H3/H4 ile ilişkili GitHub commit kod farkları ve bağlantıları eklendi. Bu commitlerin AI ile ilişkisi, altı haftalık toplam kullanım sayısı, release APK ve son yerel değişikliklerin Git commitleri hâlâ doğrulanmalı. H3-H6 rapor/görsel kanıtları `reports/kanitlar` klasörüne toplandı; bildirim için gerçek cihaz ekran görüntüsü vardır. H5 test belgesinde cihaz/tarih bilgisi eksik. Final savunması henüz yapılmadığından sonucu şu anda eklenemez. Ayrıntılı kanıt eşlemesi `reports/Puan_Kaybi_Kanit_Matrisi.md` dosyasındadır.

## 8. Güvenlik incelemesi ve doğrulama durumu

**Firestore yetkileri:** Paylaşılan tam kural metni düzeltilip proje kökünde `firestore.rules` dosyasına alındı. Üç kimlikle çalışan Firestore emülatöründe 36 izin/ret senaryosu geçti (`tests/firestore/tests.cjs`). Bu sonuç yerel kuralları doğrular; Firebase Console'da yayınlandığını ve gerçek cihaz akışını doğrulamaz.

**Canlı konum:** Yerel kurallar konum okumasını aktif taşımada ilan sahibi ve kabul edilen taşıyıcıyla sınırlandırıyor. `Tamamlandı`, `İptal Edildi` ve `Silindi` durumlarında konum ve geçmiş okuması reddediliyor; emülatör testleri bu davranışı doğruladı. Eski konum verisinin ne kadar saklanacağı ayrı bir politika kararıdır.

**Harita anahtarı:** Stadia Maps anahtarı `app/build.gradle.kts` içindeki sabit değerden çıkarıldı; Gradle özelliği, ortam değişkeni veya Git dışında tutulan `local.properties` üzerinden okunuyor. Gradle derlemesi başarılı. Anahtar APK içine yine gömüldüğünden sağlayıcı hesabında mevcut anahtarın yenilenmesi ve kullanım kısıtlarının uygulanması hâlâ gerekiyor.

**Düzeltilen kural uyumsuzlukları:** `ownerId` değişimi ve tamamlanan taşımanın yeniden açılması engellendi; teklif güncelleme alanları sınırlandı; `pickup_passed` bildirimi ve hesap silmedeki kabul edilmiş taşıyıcı atamasının kaldırılması için dar izin eklendi. Teklif kabulü, bildirim, konum ve sorgular emülatörde sınandı. Hesap silme işleminin uçtan uca gerçek cihaz testi hâlâ yapılmalı.

**Kanıt durumu:** Yerel emülatör testleri 36/36 geçti ve debug Java derlemesi başarılı. Firebase Console'da kuralın yayınlandığı ekran, gerçek hesaplarla cihaz testi ve Stadia anahtar kısıt ekranı henüz elde edilmedi. Bunlar tamamlanmadan üretim güvenliği doğrulanmış olarak raporlanmamalı.

**Kaynaklar:** Proje kaynak kodu ve dosyaları; `Final Projesi Öğrenci Kılavuzu.pdf` (6. hafta ve haftalık rapor şablonu); önceki Nakbul mimari sunumu.
