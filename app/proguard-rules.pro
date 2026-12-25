# Keep kotlinx.serialization generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class com.avano.** {
    *** Companion;
}
-keepclasseswithmembers class com.avano.** {
    kotlinx.serialization.KSerializer serializer(...);
}
