# Pekua Blood Donor — R8 / ProGuard Configuration

# Preserve line numbers and anonymized source file info for Play Console crash deobfuscation
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve annotations, generics, and Kotlin Metadata (required for Moshi & Room)
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
-keep class kotlin.Metadata { *; }

# Moshi JSON DTOs & generated adapters
-keepclassmembers class com.example.data.model.** { *; }
-keep class com.example.data.model.**JsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-keep class com.squareup.moshi.** { *; }
-keepclassmembers class * implements com.squareup.moshi.JsonAdapter { *; }
-dontwarn com.squareup.moshi.**
-dontwarn javax.annotation.**

# Moshi Kotlin reflection adapter safety
-keepclassmembers class kotlin.jvm.internal.DefaultConstructorMarker
-keepclassmembers class * extends kotlin.Enum {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Room Database entities, DAOs & generated implementations
-keep class * extends androidx.room.RoomDatabase
-keep class com.example.data.local.** { *; }
-keep @androidx.room.Entity class *
-keepclassmembers @androidx.room.Entity class * { *; }
-dontwarn androidx.room.paging.**

# OkHttp / Okio
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
