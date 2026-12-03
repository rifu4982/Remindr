# Keep Kotlinx Serialization models for DataStore deadline storage & GitHub updater
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.remindr.app.data.**$$serializer { *; }
-keepclassmembers class com.remindr.app.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.remindr.app.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.remindr.app.updater.**$$serializer { *; }
-keepclassmembers class com.remindr.app.updater.** {
    *** Companion;
}
-keepclasseswithmembers class com.remindr.app.updater.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep BroadcastReceivers
-keep class com.remindr.app.notifications.** extends android.content.BroadcastReceiver { *; }
