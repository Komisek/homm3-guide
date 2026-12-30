# HoMM3 Board Game Guide (unofficial) - R8 rules for release builds.
# Compose, AndroidX, Room, DataStore and kotlinx.serialization ship their own consumer rules.

# Readable crash reports (the app sends nothing anywhere; a user may paste a stack trace into an issue).
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# kotlinx.serialization: keep the generated serializers of our own content and session models.
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod
-keepclassmembers class cz.homm3guide.** {
    *** Companion;
}
-keepclasseswithmembers class cz.homm3guide.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers enum cz.homm3guide.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Room creates the generated database class by name.
-keep class * extends androidx.room.RoomDatabase { <init>(); }
