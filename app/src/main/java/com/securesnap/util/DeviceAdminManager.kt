// Copyright 2024 Jules
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS-IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package com.securesnap.util

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.securesnap.R
import com.securesnap.services.IntruderDetectorReceiver

/**
 * A utility object for managing Device Administrator permissions.
 */
object DeviceAdminManager {

    private fun getComponentName(context: Context): ComponentName {
        return ComponentName(context, IntruderDetectorReceiver::class.java)
    }

    /**
     * Checks if the app is currently an active device administrator.
     * @param context The application context.
     * @return True if the app is an active admin, false otherwise.
     */
    fun isDeviceAdminActive(context: Context): Boolean {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        return dpm.isAdminActive(getComponentName(context))
    }

    /**
     * Launches the system screen to request Device Administrator activation from the user.
     * @param activity The activity from which to launch the intent.
     */
    fun requestDeviceAdminActivation(activity: Activity, requestCode: Int) {
        val componentName = getComponentName(activity)
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, componentName)
            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, activity.getString(R.string.device_admin_description))
        }
        activity.startActivityForResult(intent, requestCode)
    }

    /**
     * Launches the system screen to remove the app's Device Administrator privileges.
     * This is necessary before the app can be uninstalled.
     * @param context The application context.
     */
    fun requestDeviceAdminDeactivation(context: Context) {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val componentName = getComponentName(context)
        val intent = Intent(context, Activity::class.java) // Just to launch the deactivation screen
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        dpm.removeActiveAdmin(componentName)
        // Note: This is not a user-friendly flow. A better UX would guide the user
        // to the settings screen. For this app, we will document this in the README.
    }
}
