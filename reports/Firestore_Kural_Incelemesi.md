# Nakbul Firestore kural incelemesi

Bu inceleme, kullanıcının paylaştığı tam Firestore kural metni ile `app/src/main/java/com/bytburak/nakbul` altındaki Android kodunu karşılaştırır. Aşağıdaki tablo ilk incelemede bulunan sorunları gösterir. Bunlar yerel `firestore.rules` dosyasında düzeltildi ve 36 emülatör testi geçti. **Kuralların Firebase Console'da yayınlandığı ve gerçek cihazda çalıştığı henüz doğrulanmadı.**

## Doğrulanan kapsam

Paylaşılan kural metni `loads`, `users`, `offers`, `notifications`, `active_transports` ve `location_history` yollarını kapsar. Diğer yollar için eşleşen `allow` bulunmadığından istekler varsayılan olarak reddedilir. Konum okuması ilan sahibi ve kabul edilmiş taşıyıcıya bağlanmıştır. `offers` liste sorgularının `bidderId` veya `ownerId` filtresiyle yapılması gerekir; kurallar sorgu sonuçlarını sonradan filtrelemez.

## İlk inceleme bulguları ve yerel düzeltmeler

| Öncelik | Bulgular | Etki / öneri |
| --- | --- | --- |
| Kritik | `loads` için `allow update`, yalnız mevcut belgenin `ownerId` değerini kontrol ediyor. Yeni belgede `ownerId` değişikliğini engellemiyor. | İlan sahibi `ownerId` veya `acceptedBidderId` gibi yetki belirleyen alanları keyfi değiştirebilir. Değiştirilebilen alanlar ve durum geçişleri açıkça sınırlandırılmalı. |
| Yüksek | `active_transports` ve `location_history` okuma izni taşıma tamamlanınca da ilan sahibi ve kabul edilmiş taşıyıcı için sürüyor. | İstenen canlı konum erişiminin bitiş koşulu kurala eklenmeli. Geçmiş konumun saklama ve erişim politikası ayrıca kararlaştırılmalı. |
| Yüksek | Teklif veren için `offers` güncellemesinde `bidderId`, `ownerId`, `loadId`, `amount` ve `status` kontrol ediliyor; diğer alanlar kısıtlanmıyor. | Teklif belgesindeki başka alanlar değiştirilebilir. Yalnız teklif tutarı, açıklama ve zaman gibi izinli alanlar için `diff().affectedKeys().hasOnly(...)` kullanılmalı. |
| Orta | `DriverLocationService` `pickup_passed` türünde bildirim oluşturuyor; bildirim kuralı yalnız `new_offer`, `offer_accepted`, `offer_rejected` türlerini kabul ediyor. | Bu bildirim Firestore'a yazılamaz. Kuralda taşıma/konum bağlamı doğrulanarak ayrı bir koşul eklenmeli veya özellik kaldırılmalı. |
| Orta | `ProfileDeletionViewModel`, kabul edilmiş sürücüyü başka birinin ilanından çıkarıyor ve ilan sahibine ait teklifleri siliyor. Mevcut kurallar bu işlemlere izin vermiyor. | Hesap silme akışı başarısız olabilir. Bu işlemler için yetkili sunucu akışı ya da veri modeline uygun, dar kapsamlı kural ve test gerekir. |
| Orta | `loads` okuması giriş yapan herkes için açık. | İlan belgesindeki ödeme ve diğer alanların tüm giriş yapan kullanıcılara açılması isteniyor mu kontrol edilmeli; özel alanlar gerekiyorsa ayrı belgeye taşınmalı. |

İlk beş satırdaki yetki ve işlev uyumsuzlukları yerel kuralda giderildi; hesap silme kodu da tamamlanan taşımanın yeniden açılmasını önleyecek şekilde güncellendi. Son satır ürünün veri görünürlüğü kararıdır: mevcut uygulamada ilanlar giriş yapan kullanıcılarca okunur. Ödeme koşullarının bu kapsamda görünmesi istenmiyorsa veri modeli ayrıca değişmelidir.

## Test kanıtı için önerilen senaryolar

1. Giriş yapmamış hesap `loads`, `offers` ve `active_transports` okuyamaz.
2. İlan sahibi kendi ilanını oluşturur; başka kullanıcının ilanını değiştiremez.
3. İlan sahibi kendi ilanının `ownerId` değerini başka kullanıcıya çeviremez.
4. Teklif veren kendi teklifini oluşturur; başka kullanıcının teklifini okuyamaz veya değiştiremez.
5. Teklif veren `ownerId`, `loadId` ve izin verilmeyen ek alanları değiştiremez.
6. İlan sahibi kendi ilanına gelen teklifin durumunu kabul/ret olarak güncelleyebilir; başka ilanın teklifini güncelleyemez.
7. Aktif taşıma konumunu ilan sahibi ve kabul edilen taşıyıcı okur; ilgisiz üçüncü hesap okuyamaz.
8. Taşıma tamamlandıktan sonra canlı konum okuması reddedilir.
9. `pickup_passed` bildirimi beklenen yetkiyle oluşturulur; ilgisiz hesap oluşturamaz.
10. Hesap silme akışı, ilişkili ilan/teklifleri temizlerken izin hatası vermez.

Bu senaryoların uygun alt kümesi Firebase Local Emulator Suite ve Rules Unit Testing ile `owner`, `driver`, `other` kimlikleri kullanılarak çalıştırıldı: **36/36 başarılı**. Tam test kodu `tests/firestore/tests.cjs`, çalıştırma komutu `tests/firestore/README.md` dosyasındadır. Firebase Console'daki yayınlanmış kural sürümü ve gerçek cihaz sonucu ayrıca görüntülenmeli.
