# Nakbul Firestore yerel test sonuçları

**Ortam:** Firebase CLI 16.0.1, Firestore Emulator 1.23.0, `@firebase/rules-unit-testing` 6.0.0, Java 25.  
**Kapsam:** Proje kökündeki `firestore.rules`; `owner`, `driver`, `other` ve oturumsuz kimlikleri kullanan 36 izin/ret senaryosu.  
**Sonuç:** 36/36 geçti; emülatör komutu çıkış kodu 0. Reddedilmesi beklenen istekler `PERMISSION_DENIED` üretti.

Test edilen başlıca davranışlar:

- Oturumsuz ilan okuması ve başka kullanıcının ilan sahipliğini değiştirmesi reddedildi.
- Teklif sahibi/ilan sahibi sorguları çalıştı; filtresiz teklif sorgusu ve ilgisiz kişinin teklif okuması reddedildi.
- Sürücünün teklif oluşturması/güncellemesi ve ilan sahibinin teklifi batch ile kabul etmesi çalıştı.
- İlgisiz kişinin canlı konum ve geçmiş okuması reddedildi; yetkili taraflar aktif taşımada okuyabildi.
- Tamamlanan taşımanın konum ve geçmiş okuması reddedildi; taşıma tekrar aktif duruma alınamadı.
- Sürücünün konum yazması ve `pickup_passed` bildirimi oluşturması çalıştı.
- Hesap silme sırasında sürücü ataması kaldırılabildi; tamamlanan taşımanın durumu korunarak kaldırıldı.

**Android kontrolü:** `:app:compileDebugJavaWithJavac --offline --no-daemon` başarılı.

**Sınır:** Bunlar yerel emülatör testleridir. Firebase Console'da yayın, gerçek kullanıcı hesaplarıyla cihaz testi, Play Console sürümü ve Stadia Maps anahtarının sağlayıcı tarafındaki kısıtları doğrulanmadı. Üretim yayını öncesinde bu kanıtlar gereklidir.
