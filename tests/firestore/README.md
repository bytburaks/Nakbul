# Firestore kural testleri

Bu testler `firestore.rules` dosyasını **yerel** Firestore emülatöründe üç kimlikle (`owner`, `driver`, `other`) sınar. `demo-nakbul` proje kimliği gerçek Firebase projesine bağlanmaz.

Gereksinimler: Node.js, npm ve Java. Proje kökünden:

```powershell
npm install --prefix tests/firestore
tests\firestore\node_modules\.bin\firebase.cmd emulators:exec --only firestore --project demo-nakbul --config firebase.test.json "node tests\firestore\tests.cjs"
```

Testler izinli ve reddedilmesi gereken okuma/yazma işlemlerini, teklif sorgularını, önceden reddedilmiş teklif varken kabul işlemini, konum erişimini, taşıma bitişini ve hesap silmede atamanın kaldırılmasını kapsar. `PERMISSION_DENIED` kayıtları reddedilmesi beklenen testlerde normaldir; başarı için sonda `RESULT 43 passed` ve komutun çıkış kodu `0` görülmelidir.

Bu testler kuralların Firebase Console'da yayınlandığını veya gerçek cihaz akışını kanıtlamaz. Yayın öncesi gerçek verinin şeması ve hesap silme akışı ayrıca kontrol edilmelidir.
