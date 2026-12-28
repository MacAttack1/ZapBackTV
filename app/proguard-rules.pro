# Media3 / OkHttp ship their own consumer rules.
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# Saved settings store enum names as text (Kind, SourceType, Genre) and read them back with valueOf().
-keepclassmembers enum com.lumen.tv.** { *; }

# Keep real class and method names, file names and line numbers, so crash reports sent from the app
# say exactly where a problem is (instead of "x.A.b(SourceFile:53)"). Unused code is still removed.
-dontobfuscate
-keepattributes SourceFile,LineNumberTable
