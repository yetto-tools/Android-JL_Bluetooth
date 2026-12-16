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
-optimizationpasses 5
#Disable obfuscation optimization
-dontoptimize
#Configure types excluded from obfuscation
-keepattributes Exceptions,InnerClasses,Signature,Deprecated,SourceFile,LineNumberTable,*Annotation*,EnclosingMethod
# Specifies the obfuscation algorithm; the following parameter is a filter
# This filter is the algorithm recommended by Google; normally do not change it
-optimizations !code/simplification/arithmetic,!field/*,!class/merging/*
#Rename the file name shown in exception stack traces
-renamesourcefileattribute SourceFile
#Keep line numbers in exception stack traces
-keepattributes SourceFile,LineNumberTable

#ButterKnife obfuscation rules
-keep class butterknife.* { *; }
-dontwarn butterknife.internal.*
-keep class **$$ViewBinder { *; }
-keepclasseswithmembernames class * {
    @butterknife.* <fields>;
}
-keepclasseswithmembernames class * {
    @butterknife.* <methods>;
}

#avLoading obfuscation rules
-keep class com.wang.avi.* { *; }
-keep class com.wang.avi.indicators.* { *; }

# Enum classes must not be obfuscated
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
# Do not obfuscate native methods
-keepclasseswithmembernames class *{
 native <methods>;
}
-keepattributes EnclosingMethod
# This keeps the following members of classes that implement Serializable from being removed or obfuscated
-keepclassmembers class * implements java.io.Serializable {
   *;
}

-keepclassmembers class * implements android.os.Parcelable {
   # Keep Parcelable unobfuscated
    public static final android.os.Parcelable$Creator *;
}

-dontwarn com.tencent.bugly.**
-keep public class com.tencent.bugly.**{*;}