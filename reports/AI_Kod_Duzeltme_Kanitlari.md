# AI destekli kod düzeltmeleri — doğrulanabilir ek

**Öğrenci:** Burak Yağız Türkmen (231903041)  
**Kapsam:** Bu oturumdaki yerel güvenlik çalışması. Bu örnekler H3/H4 tarihlerinde yapılmış gibi sunulmaz. Önce/sonra parçaları bu oturumda denenen AI çıktıları ve son koddan alınmıştır; öğrencinin elle yazdığı kod olarak gösterilmez.

## 1. Gradle yapılandırması derlenmedi

**İlk AI çıktısı:** `app/build.gradle.kts` içinde `java.util.Properties()` doğrudan kullanıldı. Gradle `Unresolved reference 'util'` ve ardından `load/getProperty` hataları verdi.

```kotlin
// Önce
val localProperties = java.util.Properties().apply {
    val localFile = rootProject.file("local.properties")
    if (localFile.isFile) localFile.inputStream().use(::load)
}
```

```kotlin
// Sonra: app/build.gradle.kts
import java.util.Properties

val localProperties = Properties().apply {
    val localFile = rootProject.file("local.properties")
    if (localFile.isFile) localFile.inputStream().use { stream -> load(stream) }
}
```

**Doğrulama:** `:app:compileDebugJavaWithJavac --offline --no-daemon` başarılı. Hatanın nedeni Gradle Kotlin DSL bağlamında ilk ifadenin çözümlenememesiydi.

## 2. Hesap silme tamamlanan taşımayı yeniden açabiliyordu

**İlk AI kuralı/kodu:** Kabul edilen sürücünün hesabı silinirken atama kaldırma izni `status == "Aktif"` şartına bağlıydı; Android kodu tamamlanmış taşıma için bile `status` alanını `Aktif` yapıyordu. Bu, kapatılmış konum erişiminin yeniden açılması riskini doğuruyordu.

```text
Önce — ProfileDeletionViewModel
acceptedOfferId = delete, acceptedBidderId = delete, status = "Aktif"

Önce — firestore.rules
request.resource.data.status == "Aktif"
```

```java
// Sonra: ProfileDeletionViewModel.java
if (!"Tamamlandı".equals(status)
        && !"İptal Edildi".equals(status)
        && !"Silindi".equals(status)) {
    updates.put("status", "Aktif");
}
```

**Son kural:** Tamamlanmış/iptal edilmiş taşımanın durumu aynı kalır; yalnız atama kaldırılır. **Doğrulama:** Emülatörde `driver cannot reopen finished load` reddedildi, `driver can clear finished assignment without reopening` geçti.

## 3. Kabul edilmiş teklif hesap silme sırasında silinemiyordu

**İlk AI kuralı:** Sürücü kendi teklifini yalnız `Bekliyor` veya `Reddedildi` durumunda silebiliyordu. Hesap silme akışı önce sürücü atamasını kaldırıp sonra kabul edilmiş teklifi silmeye çalıştığı için izin hatasına yol açacaktı.

```text
Önce — firestore.rules
resource.data.status in ["Bekliyor", "Reddedildi"]
```

```text
Sonra — firestore.rules
Bekliyor/Reddedildi; veya Kabul Edildi durumunda,
ilgili ilandaki acceptedBidderId kaldırılmışsa silmeye izin.
```

**Doğrulama:** Emülatörde `driver can delete cleared accepted offer` geçti. Kural, atama sürerken kabul edilmiş teklifin silinmesine izin vermez.

## Sonuç ve sınır

Son çalıştırmada `tests/firestore/tests.cjs` içindeki **36/36** emülatör senaryosu ve Android debug Java derlemesi geçti. Bu ek, H3/H4 raporlarındaki eksik eski kod sürümlerini geriye dönük oluşturmaz. Firebase Console yayını ve gerçek cihaz uçtan uca testi ayrıca gereklidir.
