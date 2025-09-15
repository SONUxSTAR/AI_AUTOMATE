# Copyright 2024 Jules
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS-IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.

# Add project specific ProGuard rules here.
# By default, the flags in this file are applied to all build types.

# ProGuard rules for Room
-keepclassmembers class * extends androidx.room.RoomDatabase {
  public static final androidx.room.RoomDatabase$Callback Companion;
}
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.TypeConverter
-keep class * implements androidx.room.Dao
-keep class **.database.migration.*

# ProGuard rules for Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory { *; }
-keepnames class kotlinx.coroutines.flow.** { *; }
-keep class kotlin.coroutines.jvm.internal.SuspendLambda
-keepclassmembers class kotlin.coroutines.jvm.internal.SuspendLambda {
    <fields>;
    <init>();
}

# Keep model classes used in Room entities, LiveData, etc.
-keep class com.securesnap.data.models.** { *; }

# JavaMail
-keep class javamail.** { *; }
-keep class javax.activation.** { *; }
-dontwarn com.sun.mail.util.LogOutputStream
-dontwarn java.awt.datatransfer.DataFlavor

# Google Services (for optional Firebase module)
-keep class com.google.android.gms.common.** { *; }
-keep class com.google.firebase.** { *; }
