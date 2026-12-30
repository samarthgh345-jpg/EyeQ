# EyeQ ProGuard / R8 Rules
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keep class com.eyeq.app.core.database.** { *; }
-keep class com.eyeq.app.domain.model.** { *; }
