# Keep application models and ViewBinding-generated bindings stable under R8.
-keep class org.dekimu.scholar.** { *; }
-keepclassmembers class org.dekimu.scholar.** { *; }

# Room runtime + annotation processing generated classes.
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class *Dao { *; }
-keep class androidx.room.** { *; }
-dontwarn androidx.room.**

# Navigation + appcompat + material
-dontwarn androidx.navigation.**
-dontwarn com.google.android.material.**

# Glide
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule { <init>(...); }
-keepclassmembers class * extends com.bumptech.glide.module.AppGlideModule { <init>(...); }
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** { **[] $VALUES; public *; }
-keep class com.bumptech.glide.** { *; }
-dontwarn com.bumptech.glide.**
