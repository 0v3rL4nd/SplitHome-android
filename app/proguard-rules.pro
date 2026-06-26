# Regole ProGuard per SplitHome

# Mantieni le entità Room (necessario per la reflection di Room)
-keep class com.ambieni.splithome.app.data.local.entity.** { *; }
-keep class com.ambieni.splithome.app.data.local.entity.detail.** { *; }

# Mantieni i DAO di Room
-keep interface com.ambieni.splithome.app.data.local.dao.** { *; }

# Regole standard Android
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
