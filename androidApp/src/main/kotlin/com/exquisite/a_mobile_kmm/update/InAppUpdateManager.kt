package com.exquisite.a_mobile_kmm.update

import android.app.Activity
import android.app.AlertDialog
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.play.core.ktx.isFlexibleUpdateAllowed
import com.google.android.play.core.ktx.isImmediateUpdateAllowed
import com.google.android.play.core.ktx.updatePriority

class InAppUpdateManager(private val activity: ComponentActivity) {

    private val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(activity)
    private var updateLauncher: ActivityResultLauncher<IntentSenderRequest>? = null

    private val installStateListener = InstallStateUpdatedListener { state ->
        when (state.installStatus()) {
            InstallStatus.DOWNLOADED -> promptCompleteUpdate()
            InstallStatus.FAILED ->
                Log.w(TAG, "Install failed, code=${state.installErrorCode()}")
            else -> Unit
        }
    }

    fun register() {
        updateLauncher = activity.registerForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult()
        ) { result ->
            if (result.resultCode != Activity.RESULT_OK) {
                Log.w(TAG, "Update flow cancelled or failed: ${result.resultCode}")
            }
        }
        appUpdateManager.registerListener(installStateListener)
    }

    fun unregister() {
        appUpdateManager.unregisterListener(installStateListener)
    }

    fun checkForUpdate() {
        appUpdateManager.appUpdateInfo
            .addOnSuccessListener { info ->
                when {
                    info.installStatus() == InstallStatus.DOWNLOADED ->
                        promptCompleteUpdate()

                    info.updateAvailability() ==
                        UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS ->
                        startUpdate(info, AppUpdateType.IMMEDIATE)

                    info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE -> {
                        val priority = info.updatePriority
                        val type = when {
                            priority >= HIGH_PRIORITY_THRESHOLD && info.isImmediateUpdateAllowed ->
                                AppUpdateType.IMMEDIATE
                            info.isFlexibleUpdateAllowed -> AppUpdateType.FLEXIBLE
                            info.isImmediateUpdateAllowed -> AppUpdateType.IMMEDIATE
                            else -> return@addOnSuccessListener
                        }
                        startUpdate(info, type)
                    }
                }
            }
            .addOnFailureListener { e -> Log.e(TAG, "appUpdateInfo failed", e) }
    }

    private fun startUpdate(
        info: com.google.android.play.core.appupdate.AppUpdateInfo,
        type: Int,
    ) {
        val launcher = updateLauncher ?: run {
            Log.e(TAG, "Update launcher not registered — call register() in onCreate")
            return
        }
        appUpdateManager.startUpdateFlowForResult(
            info,
            launcher,
            AppUpdateOptions.newBuilder(type).build(),
        )
    }

    private fun promptCompleteUpdate() {
        if (activity.isFinishing || activity.isDestroyed) return
        AlertDialog.Builder(activity)
            .setTitle("Update ready")
            .setMessage("A new version has been downloaded. Restart to apply.")
            .setCancelable(false)
            .setPositiveButton("Restart") { _, _ -> appUpdateManager.completeUpdate() }
            .setNegativeButton("Later", null)
            .show()
    }

    companion object {
        private const val TAG = "InAppUpdateManager"
        // Play Developer Console priority is 0..5; treat 4+ as force-immediate.
        private const val HIGH_PRIORITY_THRESHOLD = 4
    }
}
