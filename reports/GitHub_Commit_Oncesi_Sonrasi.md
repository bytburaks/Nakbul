# Nakbul: GitHub commitlerinden önce/sonra kod kanıtı

**Öğrenci:** Burak Yağız Türkmen (231903041)  
**Kaynak:** [Nakbul GitHub commit geçmişi](https://github.com/bytburaks/Nakbul/commits/main), 27 Aralık 2026 tarihinde tarayıcıda incelendi. Aşağıdaki satırlar commit ekranlarındaki gerçek silinen (`-`) ve eklenen (`+`) koddan seçilmiştir. Kısa parçalar, commitin tüm değişikliğini temsil etmez.

## 1. Varsayılan uygulama kimliğinin düzeltilmesi

**Commit:** [c660798 — Düzeltmeler, 6 Aralık 2026](https://github.com/bytburaks/Nakbul/commit/c660798f7107f66726ca957febb4a95d39b527fd)  
**Dosya:** `app/build.gradle.kts`

```diff
-namespace = "com.example.nakbul"
+namespace = "com.bytburak.nakbul"

-applicationId = "com.example.nakbul"
+applicationId = "com.bytburak.nakbul"
```

**Sonuç:** Varsayılan paket kimliği uygulamanın kendi kimliğiyle değiştirildi. H3 raporunun AI günlüğü Play Console'da `com.example.nakbul` adının kabul edilmediğini, öğrencinin AI'dan yardım istediğini anlatır. GitHub commiti kod değişikliğini gösterir; AI konuşmasının kendisini veya Play Console'a kabul sonucunu tek başına kanıtlamaz. H3 PDF üzerinde rapor tarihi yazmadığından 6 Aralık commit tarihiyle bir tarih çelişkisi sonucuna varılamaz.

## 2. “1000+” sabit aktif ilan sayısının kaldırılması

**Commit:** [c660798 — Düzeltmeler, 6 Aralık 2026](https://github.com/bytburaks/Nakbul/commit/c660798f7107f66726ca957febb4a95d39b527fd)  
**Dosyalar:** `app/src/main/res/layout/activity_driver_dashboard.xml`, `app/src/main/java/com/bytburak/nakbul/DriverDashboardActivity.java`

```diff
-android:text="1000+"
+android:text="0"
```

```java
// Aynı committe DriverDashboardActivity.java içine eklenen güncelleme:
tvActiveLoads.setText(String.valueOf(freightList.size()));
```

**Sonuç:** Kart artık tasarımda sabit “1000+” yazısıyla başlamıyor; yük listesi güncellendiğinde sayı gerçek liste boyutundan alınıyor. H4 raporundaki eski/yeni ekran görüntüleri bu kod farkıyla birlikte gösterilebilir.

## 3. Photon sonuç vermezse Nominatim adres araması

**Commit:** [69ba1b6 — Yeni Eklemeler, 8 Aralık 2026](https://github.com/bytburaks/Nakbul/commit/69ba1b69aa555e00f9052f30829a1080e5e3c650)  
**Dosya:** `app/src/main/java/com/bytburak/nakbul/CreateLoadActivity.java`

**Önce:** `getAddressSuggestions(query)` içinde Photon sonucuna dayanan tek adres arama akışı vardı. Committen önce `getNominatimAddressSuggestions` çağrısı yoktu.

**Sonra (committe eklenen satırlar):**

```java
List<AddressSuggestion> results = getPhotonAddressSuggestions(query);
if (results.isEmpty() && !Thread.currentThread().isInterrupted()) {
    results = getNominatimAddressSuggestions(query);
}
```

**Sonuç:** Photon boş sonuç verirse ikinci servis deneniyor. Commit, yedek akışın kodunu kanıtlar; belirli bir cihazda her adresin doğru çözüldüğünü tek başına kanıtlamaz. H4 adres arama görüntüsüyle birlikte sunulabilir.

## 4. Yük ayrıntısına geri düğmesi

**Commit:** [90e6a64 — Şoför Ekranında Gezinme ve Bildirim Görünümü İyileştirildi, 21 Aralık 2026](https://github.com/bytburaks/Nakbul/commit/90e6a64b11db301c398ea4ced95f0ceb5a30d497)  
**Dosya:** `app/src/main/java/com/bytburak/nakbul/LoadDetailActivity.java`

```java
// Committe eklenen satır:
findViewById(R.id.btnDetailBack).setOnClickListener(view -> finish());
```

**Sonuç:** Yük ayrıntısı ekranına açık geri düğmesi ve tıklama davranışı eklendi. Bu commit, H4'te anlatılan geri dönüş deneyimiyle ilişkilidir; önceki çöküşün kök nedeni veya tüm cihazlarda çözüldüğü bu tek satırla kanıtlanmaz.

## AI kanıtının sınırı

Bu commitler **önce/sonra kodu ve tarihini** doğrular. Commit geçmişi, kodu AI'nın önerdiğini veya öğrencinin hangi AI çıktısını neden reddettiğini tek başına göstermez. Bu ilişki için özgün AI günlüğü veya konuşma kaydı gerekir. H6 özgün raporunun 2. sayfasında AI günlüğü vardır; buradaki dört örneğin her birine doğrudan atıf içermez.

Yerel `Nakbul/.git` kopyası 25 Kasım 2026'da kalmıştır. Buradaki 6–24 Aralık commitleri doğrudan GitHub web sayfasında doğrulanmıştır; yerel Git geçmişi güncel kabul edilmemelidir.
