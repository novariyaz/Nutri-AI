# NutriAI Security Rules

# Protect Gemini API entities from being stripped or broken by obfuscation
-keep class com.build.nutriai.data.remote.model.** { *; }

# Protect Room Database entities
-keep class com.build.nutriai.data.local.entity.** { *; }

# Keep your BuildConfig class (contains your API keys) but allow it to be obfuscated
# if needed, though usually, we just protect the usage sites.
-keepclassmembers class com.build.nutriai.BuildConfig {
    public static final java.lang.String API_KEY;
}

# General optimizations
-optimizationpasses 5
-allowaccessmodification
-dontpreverify
