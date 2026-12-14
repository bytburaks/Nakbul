# Firebase, AndroidX ve serileştirme kullanan kitaplıkların ihtiyaç duyduğu
# çalışma zamanı meta verilerini koru. Sınıfların tamamını gereksiz yere
# saklamadığımız için R8 kalan kodu küçültmeye devam eder.
-keepattributes Signature,*Annotation*,InnerClasses,EnclosingMethod

# Parcelable nesnelerinin Android tarafından bulunan CREATOR alanlarını koru.
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# Yayın sürümünde kullanıcıya faydası olmayan ayrıntılı günlük çağrılarını kaldır.
# Hata ve uyarı günlükleri hata ayıklama için korunur.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
