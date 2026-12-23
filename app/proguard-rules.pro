# X Flox Release R8/ProGuard Rules
# Relies on official bundled consumer-rules.pro from Firebase, Media3 ExoPlayer,
# CameraX, ML Kit, OkHttp, Okio, Coroutines, Credential Manager, Biometric, and
# Play Core so R8 shrinks aggressively and finishes quickly with zero breakage.

# Preserve generics, annotations, and readable stack traces
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault,SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# =====================================================================
# X Flox App Models, DTOs & Enum State Types
# =====================================================================
-keep class com.arshfaris.xflox.model.** { *; }
-keep class com.arshfaris.xflox.data.SupabaseSession { *; }
-keep class com.arshfaris.xflox.data.SignUpChallenge { *; }
-keep class com.arshfaris.xflox.data.SignUpChallenge$** { *; }
-keep class com.arshfaris.xflox.data.AuthLoginOutcome { *; }
-keep class com.arshfaris.xflox.data.AuthLoginOutcome$** { *; }
-keep class com.arshfaris.xflox.data.PasswordResetChallenge { *; }
-keep class com.arshfaris.xflox.data.PasswordResetChallenge$** { *; }
-keep class com.arshfaris.xflox.data.MusicAttachment { *; }
-keep class com.arshfaris.xflox.camera.BeatPreset { *; }
-keep class com.arshfaris.xflox.camera.BeatSegment { *; }
-keep class com.arshfaris.xflox.camera.SplitRect { *; }
-keep class com.arshfaris.xflox.camera.TwinCloneStage { *; }
-keep class com.arshfaris.xflox.camera.TwinSplitLayout { *; }
-keep class com.arshfaris.xflox.camera.GreenScreenMode { *; }
-keep class com.arshfaris.xflox.sync.NetworkGenerationTier { *; }
-keep class com.arshfaris.xflox.sync.StreamingProfile { *; }
-keep class com.arshfaris.xflox.media.DevicePerformanceTier { *; }
-keep class com.arshfaris.xflox.media.DevicePerformanceProfile { *; }

# Keep @Keep annotated classes/members and standard enum accessors
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# =====================================================================
# Firebase Realtime Database DTO Mapping (SDKs bundle their own rules)
# =====================================================================
-keep @com.google.firebase.database.IgnoreExtraProperties class * { *; }
-keepclassmembers class * {
    @com.google.firebase.database.PropertyName <fields>;
    @com.google.firebase.database.PropertyName <methods>;
}
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.tasks.**

# =====================================================================
# Native Google Sign-In ID Token Option (Credential Manager ships rules)
# =====================================================================
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn com.google.android.libraries.identity.googleid.**

# =====================================================================
# WorkManager Background Reels Prefetch (100-Reels Offline Cache)
# =====================================================================
-keep class com.arshfaris.xflox.media.ReelsPrefetchWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class * extends androidx.work.CoroutineWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# =====================================================================
# Agora RTC JNI Callbacks (native C++ invokes Java callbacks by name)
# =====================================================================
-keep class io.agora.** { *; }
-dontwarn io.agora.**

# =====================================================================
# Optional Transitive Dependency Warnings (OkHttp / Ads / ML Kit / Play)
# =====================================================================
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn com.cloudinary.**
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.internal.mlkit_**
-dontwarn com.google.android.play.core.**
-dontwarn com.startapp.**
-dontwarn com.unity3d.**
-dontwarn com.google.android.gms.ads.**
-dontwarn io.github.jan.supabase.**
-dontwarn io.ktor.**
-dontwarn org.slf4j.**
