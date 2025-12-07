package ru.alexgyver.gyver_twink.ui


import android.content.Context
import android.util.Log
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraEffect.IMAGE_CAPTURE
import androidx.camera.core.CameraEffect.PREVIEW
import androidx.camera.core.CameraEffect.VIDEO_CAPTURE
import androidx.camera.core.ImageCapture
import androidx.camera.core.UseCaseGroup
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.camera.media3.effect.Media3Effect
import androidx.media3.common.util.UnstableApi
import androidx.core.util.Consumer
import androidx.media3.effect.RgbFilter


class TreeCamera {
    private var camera: Camera? = null

    @Composable
    fun CameraPreview(
        imageCapture: ImageCapture,
    ) {
        val lifecycleOwner = LocalLifecycleOwner.current

        AndroidView(
            factory = { context ->
                PreviewView(context).apply {
                    layoutParams =
                        LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                    scaleType = PreviewView.ScaleType.FILL_START

                    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                    cameraProviderFuture.addListener(
                        {
                            startCamera(
                                context = context,
                                previewView = this,
                                imageCapture = imageCapture,
                                lifecycleOwner = lifecycleOwner,
                            )
                        },
                        ContextCompat.getMainExecutor(context),
                    )
                }
            },
        )
    }

    @OptIn(UnstableApi::class)
    private fun startCamera(
        context: Context,
        previewView: PreviewView,
        lifecycleOwner: LifecycleOwner,
        imageCapture: ImageCapture,
    ) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener(
            {
                val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()
                val preview = previewBuild(resolutionSelectorBuild(), previewView.surfaceProvider)
                val consumer = Consumer<Throwable> { TODO("Not yet implemented") }

                val cameraSelector = cameraSelectorBuild()

                val uesCaseGroupBuilder = UseCaseGroup.Builder()
                    .addUseCase(preview)
                    .addUseCase(imageCapture)

                val media3Effect = Media3Effect(
                    context,
                    PREVIEW or VIDEO_CAPTURE or IMAGE_CAPTURE,
                    ContextCompat.getMainExecutor(context),
                    errorListener = consumer
                )
                media3Effect.setEffects(listOf(RgbFilter.createGrayscaleFilter()))
                uesCaseGroupBuilder.addEffect(media3Effect)

                try {
                    cameraProvider.unbindAll()
                    camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        uesCaseGroupBuilder.build(),
                    )
                } catch (exc: Exception) {
                    Log.e("Barcode", "Camera binding failed", exc)
                }
            },
            ContextCompat.getMainExecutor(context),
        )
    }

}