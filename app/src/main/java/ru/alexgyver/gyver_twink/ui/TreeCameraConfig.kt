package ru.alexgyver.gyver_twink.ui

import android.util.Size
import android.view.Surface
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.core.Preview.SurfaceProvider
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy

fun previewBuild(resolutionSelector: ResolutionSelector, surfaceProvider: SurfaceProvider): Preview = Preview.Builder()
    .apply {
        setResolutionSelector(resolutionSelector)
    }
    .build()
    .also {
        it.surfaceProvider = surfaceProvider
    }

fun analysisBuild(): ImageAnalysis = ImageAnalysis.Builder()
    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
    .setResolutionSelector(resolutionSelectorBuild(Size(1280, 720)))
    .build()

fun resolutionSelectorBuild(size: Size = Size(1080, 1920)): ResolutionSelector = ResolutionSelector.Builder()
    .setAspectRatioStrategy(AspectRatioStrategy.RATIO_16_9_FALLBACK_AUTO_STRATEGY)
    .setResolutionStrategy(
        ResolutionStrategy(
            size,
            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER,
        ),
    )
    .build()

fun cameraSelectorBuild(): CameraSelector = CameraSelector.Builder()
    .requireLensFacing(CameraSelector.LENS_FACING_BACK)
    .build()

fun imageCaptureBuild(resolutionSelector: ResolutionSelector): ImageCapture = ImageCapture.Builder()
    .setResolutionSelector(resolutionSelector)
    .setTargetRotation(Surface.ROTATION_0)
    .build()