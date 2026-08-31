# Aloft — R8 rules for the release build.
# The game uses no reflection, so almost nothing needs keeping; the rules below exist so
# Crashlytics stack traces stay readable after deobfuscation with the uploaded mapping file.

-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

-keep public class * extends java.lang.Exception

# Firebase / Google Play services ship their own consumer rules; nothing extra is needed here.
