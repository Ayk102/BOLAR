# BOLAR ProGuard / R8 Rules (Android Release AAB)

# Keep Capacitor plugins and @PluginMethod methods from being stripped by R8
-keep @com.getcapacitor.annotation.CapacitorPlugin class * { *; }
-keepclassmembers class * extends com.getcapacitor.Plugin {
    @com.getcapacitor.PluginMethod <methods>;
}
-keep class com.ayk102.bolar.BolarBillingPlugin { *; }

# Keep Google Play Billing Library classes cleanly
-keep class com.android.billingclient.api.** { *; }

# Preserve readable stack traces for Play Console crash reports
-keepattributes SourceFile,LineNumberTable
