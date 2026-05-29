# Keep our serialization data models intact
-keep class com.yagizhan.agricoop.data.api.models.** { *; }

# Keep serialization attributes and annotations
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Retrofit & OkHttp rules (usually embedded but good practice to declare)
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keepattributes Signature, InnerClasses, EnclosingMethod
