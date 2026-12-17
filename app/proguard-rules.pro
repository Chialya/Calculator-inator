# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# EvalEx declares Lombok as a provided (compile-time-only) dependency.
# Its @lombok.Generated metadata is optional at runtime and must not block R8.
-dontwarn lombok.Generated

# EvalEx liest Funktions-/Operator-Metadaten zur Laufzeit per Reflection aus
# (u. a. wiederholbare @FunctionParameter-Annotationen). R8 darf diese Klassen und
# Annotationen nicht umbenennen, sonst AssertionError "missing value() method".
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault,Signature,InnerClasses,EnclosingMethod
-keep class com.ezylang.evalex.** { *; }
-keep @interface com.ezylang.evalex.** { *; }

# Gson-Modelle (Kurs-Cache, API-Antwort): Feldnamen erhalten.
-keepclassmembers class com.inator.calculator.model.** { <fields>; }
