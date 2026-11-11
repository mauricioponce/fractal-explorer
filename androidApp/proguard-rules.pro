# Reglas ProGuard del módulo app. Vacío por ahora (release sin minify).
# Mantener los serializers generados por kotlinx.serialization si se habilita minify.
-keepclassmembers class **$$serializer { *; }
-keepclasseswithmembers class com.force.fractals.** {
    kotlinx.serialization.KSerializer serializer(...);
}
