# Nakbul uygulama test kaydı — 27 Aralık 2026

**Test edilen kaynak:** `Nakbul-main` kök Android projesi; `app/build.gradle.kts` sürüm 7 (1.5). Play Console'da gösterilen 8 (1.6) sürümüyle aynı yapı olduğu doğrulanmadı.  
**Ortam:** Windows, Android Studio JBR, Gradle 9.6.0, Android 17 emülatörü (`sdk_gphone64_x86_64`).  
**Kapsam:** Yerel debug derlemesi, Android birim testi, Lint ve üç deneme hesabıyla emülatörde ilan, teklif ve taşıma akışları. Hesap şifreleri bu kayda alınmadı.

| Kontrol | Sonuç | Kanıt / sınır |
| --- | --- | --- |
| `testDebugUnitTest assembleDebug` | Geçti | Gradle `BUILD SUCCESSFUL`; debug APK üretildi. Birim test paketinde yalnız `ExampleUnitTest.addition_isCorrect` var, iş akışlarını test etmiyor. |
| `lintDebug` | Tamamlandı | 0 derlemeyi durduran hata, 373 uyarı. En çok `HardcodedText` (193), `SetTextI18n` (60), `Typos` (35); uyarılar tek tek gözden geçirilmeli. Rapor: `app/build/reports/lint-results-debug.html`. |
| Debug APK emülatöre kurulum ve açılış | Geçti | `adb install -r` başarılı; süreç açıldı ve karşılama ekranı göründü. [Ekran](kanitlar/Test_Emulator_Acilis_2026-12-27.png). |
| Karşılama → Giriş | Geçti | Giriş formu açıldı. Boş gönderimde e-posta/telefon alanı uyarı verdi. [Ekran](kanitlar/Test_Emulator_Bos_Giris_2026-12-27.png). |
| Giriş → Kayıt | Geçti | Kayıt formunda ad, soyad, telefon, e-posta, şifre, üç rol seçeneği ve koşul onayı göründü. Boş gönderimde “Adınızı girin.” uyarısı çıktı. [Ekran](kanitlar/Test_Emulator_Bos_Kayit_2026-12-27.png). |
| Uygulama çökmesi | Açılış akışında gözlenmedi | Test sırasında uygulama süreci ayaktaydı; incelenen kısa logcat kesitinde Nakbul için `FATAL EXCEPTION` görülmedi. Bu tüm ekranların çökmesiz olduğu anlamına gelmez. |
| Şoför hesabıyla giriş | Geçti | Giriş `DriverDashboardActivity` ekranına yönlendi. [Ekran](kanitlar/Test_Sofor_Ana_Sayfa_2026-12-27.png). |
| Şoför ana sayfasında yakınlık sırası | Kısmen doğrulandı | Konum izni verildikten sonra görünen yükler 328,8 km ve 619,9 km sırasındaydı. Konum izni yokken “Konum bekleniyor” görüldü. GPS konumu değiştirilerek tüm listenin yeniden sıralanması doğrulanmadı. |
| Şoför yük arama, teklifler, profil | Geçti | `LoadSearchActivity` uygun yükleri, `DriverOffersActivity` teklif durumlarını, `ProfileActivity` şoför hesap türünü gösterdi. |
| Yük sahibi hesabıyla giriş | Geçti | Giriş `OwnerDashboardActivity` ekranına yönlendi; 2 aktif ilan ve 16 gelen teklif sayısı göründü. |
| Yük sahibi ilanlar ve teklifler | Geçti | `OwnerLoadsActivity` ilanları, `OwnerOffersActivity` gelen teklifleri gösterdi. |
| Lojistik hesabıyla giriş | Geçti | Giriş `CompanyDashboardActivity` ekranına yönlendi; uygun yük kartı göründü. |
| Deneme ilanına teklif gönderme | Geçti | Şoför hesabından yük sahibinin “deneme” ilanına 11.000 TL test teklifi gönderildi. İlan detayında düğme “Teklifi Güncelle” oldu; yük sahibi panosundaki gelen teklif sayısı 16'dan 17'ye yükseldi ve teklif “Bekliyor” durumuyla listelendi. |
| Teklifi reddetme ve karşı rolde durum | Geçti | Yük sahibi yalnız bu test teklifini reddetti. Şoförün “Tekliflerim” ekranında aynı tutarlı teklif “Reddedildi” göründü. [Ekran](kanitlar/Test_Teklif_Reddedildi_2026-12-27.png). |
| Yeni ilan oluşturma ve rota | Geçti | Yük sahibi hesabıyla İstanbul–Ankara adresleri arama önerilerinden seçildi. Harita açıldı, 465,4 km karayolu mesafesi hesaplandı. Zorunlu alanlar doldurulunca “Codex test il” ilanı kaydedildi; aktif ilan sayısı 2'den 3'e çıktı. |
| Mesafeye göre fiyat tahmini | Üretim doğrulandı; doğruluk açık | Yeni ilanda 21.400–26.100 TL aralığı gösterildi. İlan detayında 465,4 km ve motorin girdisi göründü. Tahminin gerçek piyasa fiyatına uygunluğu bu testle ölçülmedi. |
| İlan düzenleme | Geçti | Yalnız yeni test ilanının başlığı “Codex test guncellendi” olarak değiştirildi; güncelleme listede göründü. |
| Teklif kabulü | Geçti | Şoför yeni test ilanına 23.000 TL teklif verdi. Yük sahibi kabul etti; teklifte “Kabul Edildi”, ilanda “Taşıyıcı Bulundu” durumu ve “Takip” bağlantısı göründü. |
| Konum paylaşımı | Geçti (tek cihazda) | Kabul edilen şoför konum izni verdikten sonra paylaşımı başlattı; Android ön plan servisi çalıştı, takip haritasında işaret göründü. Paylaşım durduruldu. [Şoför ekranı](kanitlar/Test_Konum_Paylasimi_2026-12-27.png). |
| Yük sahibinin konum görünümü | Geçti (son konum) | Yük sahibi aynı test ilanının takip ekranında şoförün son konum işaretini gördü. Eşzamanlı iki cihazla gerçek zamanlı güncelleme sınanmadı. [Yük sahibi ekranı](kanitlar/Test_Yuk_Sahibi_Son_Konum_2026-12-27.png). |
| Taşıma aşamaları | Geçti | Yük sahibi test ilanını sırayla “Yük Alındı”, “Yolda”, “Teslim Edildi”, “Tamamlandı” durumlarına taşıdı. [Son ekran](kanitlar/Test_Tasima_Tamamlandi_2026-12-27.png). |

## İlk testte bulunan sorunlar ve sınırlar

- **Lojistik panosu (sonradan düzeltildi):** İlk APK'de “Araçlarım” ve “Şoförlerim” kartlarına dokunmak ekran açmadı. Panodaki “12 Aktif Araçlar” ve “8 Gelen Teklifler” değerleri sabit metindi.
- **Bildirim:** Android bildirim izni verildi; bu oturumda yeni teklif/kabul/ret için cihaz bildirimini kesin olarak gözlemleyemedim. İki hesap arasında geçmek için uygulamanın yerel verisi sıfırlandı ve aynı hesabın başka cihazları da bildirim belgesini teslim edilmiş işaretleyebilir. Bu test bildirimin çalışmadığını kanıtlamaz. Konum paylaşımının sürekli Android servis bildirimi görüldü; bu, teklif bildirimiyle aynı özellik değildir.
- **Test kaydının temizliği (listeden kaldırma sonradan düzeltildi):** İlk APK, “Tamamlandı” durumundaki “Codex test guncellendi” ilanı için “Sil” düğmesini gizliyordu. Sonraki düzeltmeyle ilan listeden kaldırıldı; fiziksel veri temizliği ayrı işlemdir.
- **Veri silme ve yeni hesap:** Hesap silme ve yeni kullanıcı kaydı gerçekleştirilmedi; var olan deneme hesaplarını kaldırmamak için yalnız boş form doğrulaması yapıldı.

## Henüz doğrulanmayan akışlar

- Eşzamanlı iki cihazda teklif bildirimi ve canlı konum güncellemesi; GPS konumu değişince yakınlık listesinin yeniden sıralanması; fiyat tahmininin bağımsız referansla doğruluğu; Play kapalı test sürümünün çalışma sonucu ayrıca doğrulanmalı.
- Firestore kurallarının Firebase Console'a yayımlandığı doğrulanmadı. Önceki yerel emülatör çalışmasında 36/36 kural senaryosu geçmişti; bu oturumda bağımlılıklar kurulu olmadığından yeniden çalıştırılamadı.
- Google Play kapalı test sürümü 8 (1.6), bu kayıtta test edilen yerel debug sürümü 7 (1.5) değildir. Mağaza sürümünün çalışma sonucu bu testten çıkarılamaz.

## Sonuç

İlk testte yerel debug sürümünde derleme, üç rolün girişi, yeni ilan ve rota/fiyat üretimi, teklif gönderme/kabul/ret, konum paylaşımı ve taşıma aşamaları çalıştı. Lojistik panosundaki yönetim kartları ve sayaçlar için aşağıdaki düzeltme uygulandı. Teklif bildirimleri, eşzamanlı canlı konum ve Play sürümü için ayrıca test gerekiyor.

## Düzeltme kontrolü

- Sonraki yerel kaynak sürümü 9 (1.7) üzerinde lojistik kartları araç ve şoför listelerine bağlandı. Lojistik deneme hesabında geçici bir araç ve şoför ekleme/silme işlemleri çalıştı. Araç sayacı 0 → 1 → 0 değişti. Teklif sayacı artık sabit metin yerine hesabın gönderdiği tekliflerden hesaplanıyor.
- Tamamlanan ilanda “Sil” düğmesi gösterildi. “Codex test guncellendi” ilanı silinince ilan listesinin tamamında görünmedi. Bu işlem uygulamadaki yumuşak silmedir: belge veritabanında `deleted=true` ile kalır; ilişkili teklif ve konum geçmişi fiziksel olarak kaldırılmaz.
- `testDebugUnitTest assembleDebug --offline` ve son küçük düzenlemeden sonra `assembleDebug --offline` başarılı. Play'deki 9 (1.7) paketi kapalı testte gösterildi; paket içeriği bu yerel APK ile karşılaştırılmadı.

## Teklif kabul izni düzeltmesi

- Önceden reddedilmiş teklif bulunan bir ilanda eski kabul işleminin bu teklifi tekrar güncellemeye çalıştığı saptandı. Firestore kuralı yalnız “Bekliyor” tekliflerin durumunu değiştirmeye izin verdiğinden toplu işlem bütünüyle `PERMISSION_DENIED` döndürüyordu.
- Kabul işlemi yalnız aynı ilana ait bekleyen teklifleri güncelleyecek ve yalnız durumu değişen tekliflere bildirim oluşturacak biçimde düzeltildi.
- Yerel Firestore emülatöründe eski toplu işlem reddedildi, düzeltilmiş işlem geçti; toplam **43/43** kural senaryosu başarılı. `testDebugUnitTest assembleDebug bundleRelease --offline` başarılı.
- Yeni kaynak sürümü **10 (1.8)**. Üretilen release AAB **imzasız** olduğundan Play Console'a yüklenmeden önce mevcut yükleme anahtarıyla imzalanmalıdır. Play'deki 9 (1.7) sürümü bu düzeltmeyi içermez. Gerçek Firebase ortamında yeni sürümle kabul akışı ayrıca doğrulanmalıdır.
