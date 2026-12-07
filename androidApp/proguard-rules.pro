# Öz Bereket Bal - yayın sürümü küçültme kuralları

# Sunucu ile alışverişte kullanılan veri modelleri (JSON) korunur;
# küçültücü isimlerini değiştirirse katalog ve ödeme yanıtları okunamaz.
-keepattributes *Annotation*, InnerClasses, Signature
-keep class com.ozbereketbal.paylasilan.model.** { *; }
-keep,includedescriptorclasses class com.ozbereketbal.paylasilan.model.**$$serializer { *; }
-keepclassmembers class com.ozbereketbal.paylasilan.model.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-dontnote kotlinx.serialization.**

# Arka plan işçisi WorkManager tarafından isimle oluşturulur
-keep class com.ozbereketbal.uygulama.altyapi.BalArkaPlanIscisi { *; }
