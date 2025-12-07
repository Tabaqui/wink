package ru.alexgyver.gyver_twink.ui

import android.content.Context
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageProxy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

@Composable
fun TreeCameraScreen(
) {
    val imageCapture = remember { imageCaptureBuild(resolutionSelectorBuild()) }
    val camera = remember { TreeCamera() }
    val localContext = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Box(
            modifier = Modifier.statusBarsPadding(),
        ) {
            camera.CameraPreview(
                imageCapture,
            )
        }

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(56.dp)
                .padding(start = 16.dp, end = 16.dp, bottom = 32.dp)
                .align(Alignment.BottomCenter)
                .statusBarsPadding(),
            onClick = { takePicture(localContext, imageCapture) }
        ) {
            Text(
                text = "Shoot"
            )
        }

    }
}

fun  takePicture(localContext: Context, imageCapture: ImageCapture) {

    val callback = object : ImageCapture.OnImageCapturedCallback() {
        override fun onCaptureSuccess(image: ImageProxy) {
            image.toBitmap()
            println("!!")
            super.onCaptureSuccess(image)
        }
    }

    imageCapture.takePicture(ContextCompat.getMainExecutor(localContext), callback)
}

@Preview
@Composable
fun CameraScreen_Preview() {
    TreeCameraScreen(

    )
}