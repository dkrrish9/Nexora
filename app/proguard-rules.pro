# ProGuard & R8 Minification Rules for Nexora

# Keep Hilt / Dagger generated classes
-keep class * extends dagger.hilt.internal.UnsafeCasts
-keep class dagger.hilt.android.internal.lifecycle.HiltViewModelFactory
-keepclasseswithmembers class * {
    @javax.inject.Inject <init>(...);
}

# Keep Firebase models
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    !static !transient <fields>;
    !private <methods>;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

-keep class com.example.nexora.data.model.** { *; }
-keep class com.example.nexora.features.**.model.** { *; }
-keep class com.example.nexora.features.**.entities.** { *; }

# Keep Room DAOs and Entities
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Keep Cloudinary SDK
-keep class com.cloudinary.** { *; }
-dontwarn com.cloudinary.**

# Keep Kotlin Coroutines
-keepclassmembers class kotlinx.coroutines.** { *; }

# Keep Material 3 & Compose Icons
-keep class androidx.compose.material.icons.** { *; }
