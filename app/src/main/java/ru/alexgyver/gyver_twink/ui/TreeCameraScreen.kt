package ru.alexgyver.gyver_twink.ui

import android.graphics.Bitmap
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy

//package com.bank.qrscanner.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.io.File

//import com.bank.qrscanner.BarcodeValue
//import com.bank.qrscanner.internal.scanningBoxSize
//import com.bank.shared.resources.R
//import com.bank.shared.uikit.compose.base.DomTheme
//import com.bank.shared.uikit.compose.base.Shapes
//import com.bank.shared.uikit.compose.buttons.DomIconButton

@Composable
fun TreeCameraScreen(
//    ic: ImageCapture,
//    foreground: Color,
//    isFlash: Boolean,
    onBackClick: () -> Unit,
    onGalleryClick: () -> Unit,
//    onFlashClick: () -> Unit,
    onBarcodeScanned: (ImageProxy?) -> Unit,
) {
    val imageCapture = remember { imageCaptureBuild(resolutionSelectorBuild()) }

    val camera = remember { TreeCamera() }

    val localContext = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize().statusBarsPadding(),
    ) {
        Box(
            modifier = Modifier.statusBarsPadding(),
//                .drawWithContent {
//                    val scanningBoxRectF = scanningBoxSize(SizeF(this.size.width, this.size.height))
//                    drawContent()
//                    drawRect(
//                        color = foreground,
//                    )
//
//                    drawRoundRect(
//                        topLeft = Offset(
//                            x = scanningBoxRectF.left,
//                            y = scanningBoxRectF.top,
//                        ),
//                        size = Size(scanningBoxRectF.width(), scanningBoxRectF.width()),
//                        color = Color.Transparent,
//                        cornerRadius = CornerRadius(24.dp.toPx()),
//                        blendMode = BlendMode.SrcIn,
//                    )
//                },
        ) {
            camera.CameraPreview(
                imageCapture,
                onBarcodeScanned = { barcode ->
                    onBarcodeScanned(barcode)
//                    Log.e("Barcode", barcode?.value ?: "NULL")
                },
            )
        }

        Row(
            modifier = Modifier
                .height(96.dp)
                .fillMaxWidth()
                .statusBarsPadding(),
        ) {
//            DomIconButton(
//                onClick = onBackClick,
//                modifier = Modifier
//                    .align(alignment = Alignment.CenterVertically)
//                    .padding(horizontal = 16.dp),
//            ) {
//                Icon(
//                    painter = painterResource(id = R.drawable.ic_arrow),
//                    tint = DomTheme.colors.baseWhite,
//                    contentDescription = "Back",
//                )
            }

//            Text(
//                modifier = Modifier
//                    .align(alignment = Alignment.CenterVertically)
//                    .weight(1f).padding(start = 16.dp),
//                text = "TEXT",
//                        stringResource(id = R.string.scanner_title),
//                color = Color.White,
//                style = DomTheme.typography.h4Bold,
//            )
//
//            DomIconButton(
//                modifier = Modifier
//                    .align(alignment = Alignment.CenterVertically)
//                    .padding(end = 16.dp),
//                onClick = {
//                    camera.toggleFlash(!isFlash) { onFlashClick() }
//                },
//            ) {
//                val vectorRes = if (!isFlash) R.drawable.ic_light_on else R.drawable.ic_light_off
//                Icon(
//                    imageVector = ImageVector.vectorResource(id = vectorRes),
//                    tint = DomTheme.colors.baseWhite,
//                    contentDescription = "Flash",
//                )
//            }

        Button(
            modifier = Modifier.fillMaxWidth()
                .defaultMinSize(56.dp)
                .padding(start = 16.dp, end = 16.dp, bottom = 32.dp)
                .align(Alignment.BottomCenter)
                .statusBarsPadding(),
            onClick = {


                val outputFileOptions = ImageCapture.OutputFileOptions.Builder(
                    File(
                        localContext.externalCacheDir,
                        "image.jpg"
                    )
                )
                    .build()

                val callback = object: ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
//                        outputFileResults.savedUri?.shareAsImage(localContext)
                        println("!!")
                    }

                    override fun onError(exception: ImageCaptureException) {
                    }
                }
                imageCapture.takePicture(outputFileOptions, ContextCompat.getMainExecutor(localContext), callback)

            }
        ) {
            Text(
                text = "Shoot"
            )
        }
        }


//        OutlinedButton(
//            modifier = Modifier
//                .padding(bottom = 16.dp)
//                .navigationBarsPadding()
//                .fillMaxWidth()
//                .defaultMinSize(minHeight = 56.dp)
//                .padding(horizontal = 16.dp)
//                .align(Alignment.BottomCenter),
//            shape = Shapes.medium,
//            contentPadding = PaddingValues(8.dp),
//            border = BorderStroke(
//                width = 1.dp,
//                color = DomTheme.colors.baseWhite,
//            ),
//            onClick = onGalleryClick,
//        ) {
//            Text(
//                text = stringResource(id = R.string.select_in_gallery),
//                style = DomTheme.typography.p1Medium,
//                color = DomTheme.colors.baseWhite,
//            )
//        }
//    }
}

@Preview
@Composable
fun CameraScreen_Preview() {
    TreeCameraScreen(
        {},
        {},
        {}
    )
}