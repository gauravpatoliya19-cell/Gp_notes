# Proguard rules for GP_notes
-keepattributes *Annotation*
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
