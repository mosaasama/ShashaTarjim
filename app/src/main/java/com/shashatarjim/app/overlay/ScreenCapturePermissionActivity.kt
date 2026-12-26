package com.shashatarjim.app.overlay

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.shashatarjim.app.data.ScreenNodeStore

/**
 * Transparent helper activity that requests MediaProjection screen-capture consent
 * when OCR screenshot mode is needed on Android < 11 or games/protected surfaces.
 */
class ScreenCapturePermissionActivity : ComponentActivity() {

    private val projectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            ScreenNodeStore.pendingProjectionResultCode = result.resultCode
            ScreenNodeStore.pendingProjectionData = result.data
            // Notify running FloatingTranslatorService to trigger scan
            val scanIntent = Intent(this, FloatingTranslatorService::class.java).apply {
                action = FloatingTranslatorService.ACTION_PROJECTION_READY
            }
            startService(scanIntent)
        }
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        projectionLauncher.launch(manager.createScreenCaptureIntent())
    }
}
