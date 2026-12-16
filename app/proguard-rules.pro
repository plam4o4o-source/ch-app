# kotlinx.serialization: без собствени правила. Библиотеката носи официалните си
# (META-INF/com.android.tools/r8/*.pro: Companion/serializer() на @Serializable класовете),
# а кодът ни ползва само явни Foo.serializer() — R8 ги проследява сам. Старите широки
# правила (-keep на всички $$serializer, Companion на всеки клас в org.chyavorec.**,
# *Annotation*/Signature навсякъде) пречеха на R8 да съкращава и оптимизира.

# Проверките на Kotlin за null параметри: без извикванията и без имената на параметрите
# като низове в DEX-а. Те хващат само null, подаден от Java код; останалите проверки
# (!!, платформени типове) остават.
-assumenosideeffects class kotlin.jvm.internal.Intrinsics {
    public static void checkNotNullParameter(java.lang.Object, java.lang.String);
}

# Jsoup — незадължителни зависимости.
-dontwarn org.jspecify.annotations.**
-dontwarn com.google.re2j.**

# OkHttp — платформени класове, които липсват на Android.
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# Премахване на отладъчните логове в release (без лични данни в logcat).
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Credential Manager: доставчикът през Google Play услугите се зарежда по име.
-if class androidx.credentials.CredentialManager
-keep class androidx.credentials.playservices.** {
  *;
}

# Скенерът на Google (ML Kit): компонентите се създават по име през рефлексия — без
# конструкторите им при всеки старт излиза NoSuchMethodException и сканирането може да не тръгне.
-keep class com.google.mlkit.** implements com.google.firebase.components.ComponentRegistrar { <init>(); }
-keep class com.google.mlkit.**.*Registrar { <init>(); }

# Lottie: AppCompat е изключен от зависимостите (само LottieAnimationView го ползва — изгледът,
# не Compose). Изгледът не е достижим от кода ни и R8 го маха; без това R8 спира с „Missing class“.
-dontwarn androidx.appcompat.**
