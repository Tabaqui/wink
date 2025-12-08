package ru.alexgyver.gyver_twink.ui

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageProxy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.waterfallPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.graphics.component1
import androidx.core.graphics.component2
import androidx.core.graphics.component3
import androidx.core.graphics.component4
import androidx.core.graphics.createBitmap
import androidx.core.graphics.get
import androidx.core.graphics.luminance
import androidx.core.graphics.set
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import kotlin.math.abs


@Composable
fun TreeCameraScreen(
//    g: Bitmap,

//    value : TextFieldValue,
    bitmapSave: (Bitmap) -> Unit,
    onValueChange: (String) -> Unit
) {
    val imageCapture = remember { imageCaptureBuild(resolutionSelectorBuild()) }
    val camera = remember { TreeCamera() }
    val localContext = LocalContext.current

    var text by remember { mutableStateOf("H") }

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
//            .align(LineHeightStyle.Alignment))
        TextField(
//            modifier = Modifier.fillMaxWidth()
//                .align(Alignment.TopCenter,

                   value = text,
            onValueChange = { text = it }
        )

        Button(
            modifier = Modifier.align(Alignment.Center),
            onClick = {onValueChange(text)} ) {
            Text(
                text = "do"
            )
        }

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(56.dp)
                .padding(start = 16.dp, end = 16.dp, bottom = 32.dp)
                .align(Alignment.BottomCenter)
                .statusBarsPadding(),
            onClick = { takePicture(localContext, imageCapture, bitmapSave, text.toFloat()) }
//            onClick = { takePicture(localContext, imageCapture, bitmapSave, g) }
        ) {
            Text(
                text = "Shoot"
            )
        }

    }
}

var dimBitmap: Bitmap? = null
fun Bitmap.subtract(bitmap: Bitmap): Bitmap {
    val outBitmap = createBitmap(width, height)
    for (x in 0..<width) {
        for (y in 0..<height) {
            val (_, cR, cG, cB) = this[x, y]
            val (_, dR, dG, dB) = bitmap[x, y]
            val accentColor = Color.argb(255, abs(dR - cR), abs(dG - cG), abs(dB - cB))
            outBitmap[x, y] = accentColor
        }
    }
    return outBitmap
}

fun takePicture(
    localContext: Context,
    imageCapture: ImageCapture,
    bitmapSave: (Bitmap) -> Unit,
    sat: Float
//    g: Bitmap
) {

    val callback = object : ImageCapture.OnImageCapturedCallback() {
        override fun onCaptureSuccess(image: ImageProxy) {
            println("!! 1")
//            image.planes.filter {  }
            if (dimBitmap == null) {
                dimBitmap = image.toBitmap()
                println("!! 2")
            } else {
                val currentBitmap = image.toBitmap()
                val outBitmap = currentBitmap.subtract(dimBitmap!!)
//                val outBitmap = g
                val maxColor = sample(outBitmap)

                bitmapSave.invoke(outBitmap)

                outBitmap.recycle()

                // сохраняем результат
                // вероятно забываем о нем т.к. дальнейшая обработка требует новых ресурсов либо складываем полученные карты в отдельную map/flow, которую надо будет очистить

                dimBitmap!!.recycle()
                dimBitmap = null
                currentBitmap.recycle()
                println("!! 3")

            }


            super.onCaptureSuccess(image)
        }
    }
//
//    val callback2 = object : ImageCapture.OnImageCapturedCallback() {
//        override fun onCaptureSuccess(image: ImageProxy) {
//            println("!! ")
//            val b = image.toBitmap()
//
//            val options = BitmapFactory.Options()
//            options.inMutable = true
//
//            val bb = b.copy(Bitmap.Config.ARGB_8888, true)
//            b.recycle()
//            val maxC = sample(bb)
////        val cs = b.colorSpace!!
//
//            lighten(bb, maxC.luminance)
//
//            bitmapSave(bb!!)
//            bb.recycle()
//            println("!! maxC ${maxC.luminance}")
//
//            super.onCaptureSuccess(image)
//        }
//    }


    val callback3 = object : ImageCapture.OnImageCapturedCallback() {
        override fun onCaptureSuccess(image: ImageProxy) {
            println("!! ")

//            val con = Bitmap.Config.ARGB_8888
//            options.inSampleSize = 4
//            Confi
//            val b = image!!.toBitmap()!!.copy(con,true)
//            val opt = BitmapFactory.Options()
//            opt.inSampleSize = 4

            val scaled = Bitmap.createScaledBitmap(image.toBitmap(), image.width/4, image.height/4, false)

            val maxC = maxC(scaled)
            for (x in 0..<scaled.width) {
                for (y in 0..<scaled.height) {
                    if (scaled[x, y].luminance > maxC.luminance * sat) {
                        scaled[x, y] = Color.argb(0, 255, 255, 255)
                    } else {
                        scaled[x, y] = Color.argb(0, 0 , 0 , 0)
                    }
                }
            }
            bitmapSave(scaled)
            scaled.recycle()
            println("!! 0")
        }
    }

    imageCapture.takePicture(ContextCompat.getMainExecutor(localContext), callback3)
}

enum class NoiseFilter(val size: Int) {
    SMALL(4),
    LARGE(16),
    TEST(10),
    LARGEST(24),
    HUGE(40)
}

private fun createContentValues(title: String, subfolder: String): ContentValues =
    ContentValues().apply {
        put(MediaStore.Images.Media.TITLE, "$title.png")
        put(MediaStore.Images.Media.DISPLAY_NAME, "$title.png")
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        put(MediaStore.Images.Media.DATE_ADDED, System.currentTimeMillis())
        put(MediaStore.Images.Media.DATE_TAKEN, System.currentTimeMillis())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                "${Environment.DIRECTORY_PICTURES}/$subfolder"
            )
        }
    }

suspend fun saveShareBitmap(
    applicationContext: Context,
    bitmap: Bitmap,
    subfolder: String,
    filename: String
): List<Any> =
    withContext(Dispatchers.IO) {
        val contentValues = createContentValues(filename, subfolder)

        var uri: Uri? = null

        try {
            uri = applicationContext.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues
            ) ?: throw IOException("Failed to create new MediaStore record")

            val stream = applicationContext.contentResolver.openOutputStream(uri)
                ?: throw IOException("Failed to open output stream")

            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.flush()
            stream.close()
        } catch (e: IOException) {
            if (uri != null) {
                applicationContext.contentResolver.delete(uri, null, null)
            }
        }

        return@withContext listOf(uri ?: Uri.parse(""), filename)
    }


@Preview
@Composable
fun CameraScreen_Preview() {
//    TreeCameraScreen(
//        {}
//    )
}

//val callback2 = object : ImageCapture.OnImageCapturedCallback() {
//    override fun onCaptureSuccess(image: ImageProxy) {
//        println("!! ")
//        val b = image.toBitmap()
//
//        val options = BitmapFactory.Options()
//        options.inMutable = true
//
//        val bb = b.copy(Bitmap.Config.ARGB_8888, true)
//        b.recycle()
//        val maxC = sample(bb)
////        val cs = b.colorSpace!!
//
//        lighten(bb, maxC.luminance)
//
//        bb.recycle()
//        println("!! maxC ${maxC.luminance}")
//    }
//}