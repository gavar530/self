# Jayra ProGuard / R8 Rules
-keep class net.sqlcipher.** { *; }
-keep class net.sqlcipher.database.* { *; }
-dontwarn net.sqlcipher.**
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

-dontwarn javax.annotation.**
