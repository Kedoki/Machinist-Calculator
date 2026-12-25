# Add project specific ProGuard rules here.
# Keep calculation classes — they are used via reflection-free direct calls
# but keeping them avoids issues with aggressive obfuscation.
-keep class com.machinist.calculator.calculations.** { *; }
-keep class com.machinist.calculator.data.** { *; }
