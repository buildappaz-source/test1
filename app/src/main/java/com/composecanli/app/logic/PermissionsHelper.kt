package com.composecanli.app.logic

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

object AppPermissions {
    fun requiredRuntimePermissions(): Array<String> = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
            add(Manifest.permission.RECORD_AUDIO)
    }.toTypedArray()

    fun singleManifestPermission(key: String): String? = when (key) {
        "CAMERA" -> Manifest.permission.CAMERA
        "RECORD_AUDIO" -> Manifest.permission.RECORD_AUDIO
        "ACCESS_FINE_LOCATION" -> Manifest.permission.ACCESS_FINE_LOCATION
        "POST_NOTIFICATIONS" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.POST_NOTIFICATIONS
        } else null
        else -> null
    }
}

@Composable
fun rememberPermissionRequester(
    onResult: (Map<String, Boolean>) -> Unit
): (Array<String>) -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = onResult
    )

    return remember(context, launcher) {
        { permissions ->
            val missing = permissions.filter {
                ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
            }
            if (missing.isEmpty()) {
                onResult(permissions.associateWith { true })
            } else {
                launcher.launch(missing.toTypedArray())
            }
        }
    }
}
