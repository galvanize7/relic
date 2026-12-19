# Atlas Grid R8 rules.
# Compose, Kotlin, coroutines and DataStore ship their own consumer rules; the app uses no
# reflection or serialization frameworks, so only crash-report readability is preserved here.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
