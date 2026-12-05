# abstrakt engine - R8 rules (release: minify + shrinkResources on since 1.0.7).
# Most libraries below ship their own consumer rules; the explicit keeps here are
# belt-and-braces for classes reached via reflection, JNI or the Android framework.

# ── Crash reports: keep line numbers, hide original file names ───────────────
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,Exceptions
-keep public class * extends java.lang.Exception

# ── JNI / native entry points ────────────────────────────────────────────────
# The app has no first-party native code; native libs come from dependencies
# (Play Services / Ads). Never rename or strip any `native` method so JNI
# lookups by name keep working.
-keepclasseswithmembernames,includedescriptorclasses class * {
    native <methods>;
}

# ── App classes reached by reflection / framework ────────────────────────────
# ViewModels created by the default factory via reflective constructor lookup.
-keep class * extends androidx.lifecycle.ViewModel { <init>(...); }
-keep class * extends androidx.lifecycle.AndroidViewModel { <init>(android.app.Application); }
# Application / Activity are referenced from the manifest (AAPT keeps them too).
-keep class com.onojk.abstrakt.AbstraktApp { <init>(); }
-keep class com.onojk.abstrakt.MainActivity { <init>(); }
# Skins are loaded via Resources.getIdentifier("skin$n") - see res/raw/keep.xml.

# ── App audio / export pipeline ──────────────────────────────────────────────
# MediaCodec/MediaMuxer/AudioRecord callbacks and the GL renderer are invoked by
# the framework on their own threads; keep the classes and members intact so
# Crashlytics traces stay readable and nothing is merged/inlined away.
-keep class com.onojk.abstrakt.audio.** { *; }
-keep class com.onojk.abstrakt.Mp4Exporter { *; }
-keep class com.onojk.abstrakt.Mp4Exporter$* { *; }
-keep class com.onojk.abstrakt.MicCapture { *; }
-keep class com.onojk.abstrakt.ExportConfig { *; }
-keep class com.onojk.abstrakt.ExportConfig$* { *; }
-keep class com.onojk.abstrakt.ExportViewModel { *; }
-keep class com.onojk.abstrakt.gl.AbstraktRenderer { *; }
-keep class com.onojk.abstrakt.gl.AbstraktGLSurfaceView { *; }

# ── Firebase / Crashlytics / Analytics ───────────────────────────────────────
-keep class com.google.firebase.crashlytics.** { *; }
-dontwarn com.google.firebase.crashlytics.**
-keep class com.google.firebase.components.ComponentRegistrar { *; }
-keep class * implements com.google.firebase.components.ComponentRegistrar { <init>(); }
-keep class com.google.firebase.provider.FirebaseInitProvider { *; }

# ── AdMob ────────────────────────────────────────────────────────────────────
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.gms.internal.ads.** { *; }
-dontwarn com.google.android.gms.ads.**

# ── UMP (consent / Privacy options) ──────────────────────────────────────────
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.ump.**

# ── Play Billing ─────────────────────────────────────────────────────────────
-keep class com.android.billingclient.** { *; }
-keep class com.android.vending.billing.** { *; }
-dontwarn com.android.billingclient.**

# ── Third-party ──────────────────────────────────────────────────────────────
# JLargeArrays (via JTransforms FFT) references JVM-only sun.misc.Cleaner; absent on Android.
-dontwarn sun.misc.**

# -- Room / WorkManager ------------------------------------------------------
# Room instantiates generated *_Impl classes by reflection. WorkManager (via
# play-services/AdMob) uses Room for WorkDatabase; without these the minified
# release crashes on launch in InitializationProvider (verified on emulator).
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep class androidx.work.impl.WorkDatabase_Impl { *; }
