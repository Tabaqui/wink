package ru.alexgyver.gyver_twink.ui


import android.content.Context
import android.util.Log
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.camera.core.Camera
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executors

class TreeCamera {
    private var camera: Camera? = null

    @Composable
    fun CameraPreview(
        imageCapture: ImageCapture,
        onBarcodeScanned: (ImageProxy?) -> Unit,
    ) {
        val lifecycleOwner = LocalLifecycleOwner.current

//        val imageCapture = remember { imageCaptureBuild(resolutionSelectorBuild()) }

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
                                onBarcodeScanned = onBarcodeScanned,
                            )
                        },
                        ContextCompat.getMainExecutor(context),
                    )
                }
            },
        )
    }

    private fun startCamera(
        context: Context,
        previewView: PreviewView,
        lifecycleOwner: LifecycleOwner,
        imageCapture: ImageCapture,
        onBarcodeScanned: (ImageProxy?) -> Unit,
    ) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener(
            {
                val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()
                val preview = previewBuild(resolutionSelectorBuild(), previewView.surfaceProvider)
                val executor = Executors.newSingleThreadExecutor()
                val imageAnalysis = analysisBuild()

                imageAnalysis.setAnalyzer(executor) { imageProxy ->
//                    imageProxy.processImageProxyBySaluteVision(context = context) { barcode ->
//                        val value = BarcodeDecoder.run(barcode)?.parseBarcode() ?: return@processImageProxyBySaluteVision
                        onBarcodeScanned(imageProxy)
//                    imageProxy.image!!.
//                    }
                }

                val cameraSelector = cameraSelectorBuild()

                try {
                    cameraProvider.unbindAll()
                    camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageCapture,
                        imageAnalysis,
                    )
                } catch (exc: Exception) {
                    Log.e("Barcode", "Camera binding failed", exc)
                }
            },
            ContextCompat.getMainExecutor(context),
        )
    }

//    private fun capturePhoto() {
//        val imageCapture = imageCapture ?: return

//        imageCapture.takePicture(
//            ContextCompat.getMainExecutor(requireContext()),
//            object : ImageCapture.OnImageCapturedCallback() {
//                override fun onCaptureSuccess(image: ImageProxy) {
//                    super.onCaptureSuccess(image)
//                    parentFragmentManager.beginTransaction()
//                        .replace(R.id.container, ImageViewFragment.newInstance(image))
//                        .addToBackStack(null)
//                        .commit()
//                }
//            }
//        )
//    }
}