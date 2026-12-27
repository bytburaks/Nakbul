# Nakbul H3-H6 değerlendirme kanıt matrisi

**Öğrenci:** Burak Yağız Türkmen (231903041). **Öğrencinin aktardığı eğitmen geri bildirimine göre atanmış kişisel kısıt:** konum tabanlı yük eşleştirme; yakın uygun yükleri öne çıkarma. Mesafe bazlı fiyat tahmini ve FCM teklif bildirimi ayrı geliştirme önerileridir. Eğitmen mesajının özgün görüntüsü/dosyası henüz eklenmedi. Mevcut kod cihazda yakınlığa göre sıralama ve Android bildirimi üretir; GeoFire/sunucu coğrafi sorgusu veya FCM sunucu push bulunmaz.

Bu belge mevcut raporlardaki beyanları gösterilebilir kanıtlara bağlar. Eski raporların tarihi ve içeriği geriye dönük değiştirilmemiştir. Eksik kanıtlar tamamlanmış gibi gösterilmez.

| Eleştiri | Bulunan kanıt | Hâlâ eksik olan |
| --- | --- | --- |
| H3/H4/H5 kişisel kısıt belirsiz | [H3 özgün raporu](kanitlar/Hafta3_Orijinal.pdf) sayfa 1 gerçekten “Daha Belli Değil” der. Öğrencinin aktardığı sonraki eğitmen geri bildirimi atanmış kısıtı **konum tabanlı yük eşleştirme** diye netleştirir. [Konum/sıralama görseli 1](kanitlar/Konuma_Gore_Yuk_Ornek1.jpg) ve [görsel 2](kanitlar/Konuma_Gore_Yuk_Ornek2.jpg) sürücüye uzaklık ve yön bilgisini gösterir. `DriverDashboardActivity.applyDistanceAndSort()` ilanları sürücü konumuna göre yakından uzağa sıralar. | Eğitmen mesajının özgün ekran görüntüsü/dosyası; yakınlık sıralamasının farklı konumlarla sistematik test kaydı ve güncel commit bağlantısı. Mevcut uygulama GeoFire/sunucu coğrafi sorgu kullanmaz; daha kapsamlı eşleştirme bekleniyorsa bu açıkça belirtilmeli. H5'te fiyat tahmininin kısıt diye adlandırılması, bunun aslında ayrı geliştirme önerisi olduğu açıklanarak düzeltilmeli. |
| Bildirim uygulama testi | [Teklif reddi ekran görüntüsünde](kanitlar/Bildirim_Teklif_Red.png) Android bildirim kartında “Teklifiniz reddedildi” mesajı, aynı anda uygulama içi mesaj ve teklifler rozeti görülüyor. **Beklenen:** Teklif reddedilince sürücüye cihaz bildirimi gelmesi. **Gözlenen:** Bildirim cihaz ekranında göründü. Bu, bildirim özelliğinin çalışmasına dair somut cihaz kanıtıdır. | Ekran görüntüsü uygulama açıkken alınmış görünüyor; kapalı/arka planda teslim süresi ve FCM sunucu push altyapısını tek başına kanıtlamaz. |
| H3/H4 kod düzeltmesi önce/sonra | [GitHub commit farkı eki](GitHub_Commit_Oncesi_Sonrasi.md) dört örneği gerçek GitHub diffleriyle gösterir: [c660798](https://github.com/bytburaks/Nakbul/commit/c660798f7107f66726ca957febb4a95d39b527fd) paket adını `com.example.nakbul` → `com.bytburak.nakbul`, sayaç tasarımını `1000+` → `0` yapıp değeri `freightList.size()` ile günceller; [69ba1b6](https://github.com/bytburaks/Nakbul/commit/69ba1b69aa555e00f9052f30829a1080e5e3c650) Photon boşsa Nominatim yedeği ekler; [90e6a64](https://github.com/bytburaks/Nakbul/commit/90e6a64b11db301c398ea4ced95f0ceb5a30d497) yük detayına geri düğmesi davranışı ekler. | H3 günlüğü paket adı için AI yardımı istendiğini söyler; commitler AI konuşmasını tek başına kanıtlamaz. H3 PDF'de rapor tarihi yoktur, 6 Aralık commitiyle tarih çelişkisi iddia edilemez. Geri düğmesi commiti önceki çöküşün kök nedenini tek başına göstermez. |
| H6 AI günlüğü | [H6 özgün raporu](kanitlar/Hafta6_Orijinal.pdf) sayfa 2, altı aşamalı AI kullanım günlüğü içerir: görev, çıktı, öğrencinin müdahalesi ve gerekçe. Bu oturumdaki üç somut kod düzeltmesinin önce/sonrası ayrıca [AI kod düzeltme ekinde](AI_Kod_Duzeltme_Kanitlari.md) bulunur. H3/H4 ile ilişkili dört kod farkı GitHub commitlerinden çıkarıldı. | Altı haftanın toplam kullanım sayısı ve GitHub kod farklarının hangi AI konuşmasına dayandığı. Bu oturumdaki örnekler geçmiş haftalara atfedilmemeli. |
| H3 AI günlüğü | [H3 özgün raporu](kanitlar/Hafta3_Orijinal.pdf) sayfa 2-3, keystore, AAB sembol uyarısı, adres önerilerinin beyaz yazısı, paket kimliği sorunu ve teklifler ekranı için AI kullanımını anlatır. | İstem/yanıtların tamamı ve her müdahalenin bire bir kod diffi. GitHub commiti yalnız kod değişimini doğrular. |
| H5 test kanıtı | [H5 özgün raporu](kanitlar/Hafta5_Orijinal.pdf) 8 senaryo, beklenen/gerçek sonuç ve cihaz ekran görüntüleri içerir. Örnek: sayfa 1 giriş, sayfa 4 teklif kabulü ve hesap silme. | Test tarihi, cihaz modeli/Android sürümü, başarısız 6. senaryonun çözümü ve üç hata için commit bağlantıları. |
| H3 Play iç test kanıtı | [İç test ekran görüntüsü](kanitlar/Hafta3_Ic_Test.png) 1.0 sürümünün 3 Aralık'ta dahili test kullanıcılarına sunulduğunu gösterir. | Testçi hesabıyla Play Store'dan kurulum kanıtı ve H3'e özgü commit bağlantıları. |
| H6 Play kanıtı | [Play Console kapalı test ekranı](kanitlar/Play_Console_Kapali_Test_Alpha_8_1_6.png), Alpha kanalının etkin ve son sürümün **8 (1.6)** olduğunu; sürümün 24 Aralık 16:25'te belirli test kullanıcılarına sunulduğunu gösterir. [Google Play mağaza görüntüsü](kanitlar/Google_Play_Magaza_Sayfasi.png) NakBul sayfasında “Install” düğmesini, dört ekran görüntüsünü ve “10+ Downloads” bilgisini gösterir. Geliştirici adı Harun Orhan'dır; H3 raporu arkadaşının Play Console hesabının kullanıldığını belirtir. | Kanıtlanan yayın kanalı kapalı testtir; üretim yayını gösterilmez. Mağaza görüntüsü sürüm numarası göstermediğinden oradaki kurulumun 8 (1.6) olduğu tek başına doğrulanmaz. Yerel `app/build.gradle.kts` 7/1.5 değerindedir. |
| H6 yerel güvenlik testi | [Firestore test sonuçları](Firestore_Test_Sonuclari.md) 36/36 emülatör senaryosu ve başarılı debug Java derlemesini kaydeder. | Kuralların Firebase Console'da yayınlandığı ekran ve gerçek hesaplarla cihaz testi. |
| Öğrenci kimliği ve Git | Öğrenci kimliği doğrulandı: Burak Yağız Türkmen, 231903041. [GitHub web geçmişinde](https://github.com/bytburaks/Nakbul/commits/main) 24 Aralık 2026'ya kadar commitler görüldü. Yerel iç Git kopyası 25 Kasım'da kalmış; H3/H4 kod farkları için doğrudan commit bağlantıları bu matrise eklendi. | Son yerel değişikliklerin GitHub'a işlendiğinin doğrulanması; yerel deponun uzaktan güncel sürüme eşitlenmesi. |

## Raporlara eklenebilecek doğrulanmış önce/sonra örneği

**Sorun:** İlk depo sürümünde uygulama kimliği varsayılan `com.example.nakbul` idi; H3 raporu bunun Play Console kayıt aşamasında sorun oluşturduğunu söyler.

```text
Önce — Git revizyonu 37a4694, Nakbul/app/build.gradle.kts
namespace = "com.example.nakbul"
applicationId = "com.example.nakbul"

Sonra — GitHub commit c660798, app/build.gradle.kts
namespace = "com.bytburak.nakbul"
applicationId = "com.bytburak.nakbul"
```

**Benim katkım (H3 raporundaki beyan):** Play Console'daki paket adı sorununu belirttim, AI'dan değişiklik için yardım istedim ve yapılandırmayı kontrol ettim. [GitHub commit c660798](https://github.com/bytburaks/Nakbul/commit/c660798f7107f66726ca957febb4a95d39b527fd) kod değişimini gösterir; AI konuşmasını tek başına kanıtlamaz. H3 PDF tarihsiz olduğundan bu commit ile tarih çelişkisi çıkarılamaz.

## Açık karar

H3'teki “Daha Belli Değil” ifadesi o haftanın özgün raporunda kalır. H4-H6 için eğitmenin resmen atadığı kısıt ve tarihi doğrulandığında bu belgeye açıklama eklenmeli; geçmişe dönük uydurma atama tarihi yazılmamalı.
