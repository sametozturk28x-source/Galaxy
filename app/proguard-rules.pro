# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /Users/jules/Library/Android/sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.kts.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Add any custom Keep rules here:

# Hilt rules
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep public class * extends android.app.backup.BackupAgentHelper
-keep public class * extends android.preference.Preference
-keep public class * extends android.view.View
-keep class com.google.dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper
-keep class dagger.hilt.android.internal.lifecycle.HiltWrapper_HiltViewModelFactory
-keep class * extends androidx.lifecycle.ViewModel
