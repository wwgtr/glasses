# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Aggressive Renaming and Package Flattening
-repackageclasses 'com.aistudio.secure'
-allowaccessmodification

# Obfuscate all class names, method signatures and package structures
-keepattributes !SourceFile,!LineNumberTable,!Signature,!LocalVariableTable,!LocalVariableTypeTable

# Rename all source files to a fake common value to mislead decompilers
-renamesourcefileattribute 'SecureObfuscatedSource'

# Aggressive optimizations
-optimizationpasses 5
-overloadaggressively

# Keep Room database and Android essentials since they are resolved at runtime
-keep class androidx.room.RoomDatabase { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class * extends android.app.Activity { *; }
-keep class * extends android.app.Application { *; }
-keep class * extends android.app.Service { *; }
-keep class * extends android.content.BroadcastReceiver { *; }
-keep class * extends android.content.ContentProvider { *; }
-keep class * extends android.app.backup.BackupAgentHelper { *; }
-keep class * extends android.preference.Preference { *; }
