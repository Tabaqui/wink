package ru.alexgyver.gyver_twink.main

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.storage.StorageManager
import android.provider.MediaStore
import android.util.MutableShort
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.TextFieldValue
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import ru.alexgyver.gyver_twink.ui.TreeCameraScreen
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.OutputStream

class TestActivity : ComponentActivity() {

    @OptIn(FlowPreview::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge() // not working properly on me phone

        super.onCreate(savedInstanceState)

        handleCameraPermission()

        ActivityCompat.requestPermissions(this,
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES),
            PackageManager.PERMISSION_GRANTED)

//        val m = getSystemService(STORAGE_SERVICE) as StorageManager
//
//        val v = m.storageVolumes[0]
//
//        val f = File(v!!.directory!!.path + "/Download/" + "gradient.jpeg")
//        val options = BitmapFactory.Options()
//        options.inMutable = true
//        val b = BitmapFactory.decodeFile(f.path, options)
//
//        println("!! ${b.height}")

        val state = MutableSharedFlow<String>(replay = 1)



        setContent {
            val  bitmapSave : (Bitmap) -> Unit = { bitmap: Bitmap -> saveMediaToStorage(bitmap)}
            val permissionGranted = isCameraPermissionGranted.collectAsState().value

            MaterialTheme {

//                val valueD = remember { mutableStateOf("0.0") }


                var currentText by rememberSaveable { mutableStateOf("") }

                val d = state.debounce(500).collectAsState("")

//                var t =  remember { TextFieldValue("0.0") }

                val onValueChange = { valueDtext: String ->
//                    t.text = valueDtext
                    state.tryEmit(valueDtext)
                    Unit
                }

                if (permissionGranted == true) {
                    TreeCameraScreen(
//                        value = t,
                        bitmapSave = bitmapSave,
                        onValueChange = onValueChange,
//                        g = b
                    )
                } else if (permissionGranted == false) {
                    // If permission is not granted, display a button to request camera permission
                    Button(
                        onClick = {
                            // Invoke the method from BaseActivity to handle permission request
                            handleCameraPermission()
                        },
                    ) {
                        Text(text = "Start Capture")
                    }
                }
            }
        }
    }


    private val _isCameraPermissionGranted: MutableStateFlow<Boolean?> = MutableStateFlow(null)
    val isCameraPermissionGranted: StateFlow<Boolean?> = _isCameraPermissionGranted

    // Declare a launcher for the camera permission request, handling the permission result
    private val cameraPermissionRequestLauncher: ActivityResultLauncher<String> =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                // Permission granted, update the state
                _isCameraPermissionGranted.value = true
            } else {
                // Permission denied: inform the user to enable it through settings
                Toast.makeText(
                    this,
                    "Go to settings and enable camera permission to use this feature",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    // Checks camera permission and either starts the camera directly or requests permission
    fun handleCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                // Permission is already granted, update the state
                _isCameraPermissionGranted.value = true
            }

            else -> {
                // Permission is not granted: request it
                cameraPermissionRequestLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun saveMediaToStorage(bitmap: Bitmap) {
        val filename = "${System.currentTimeMillis()}.jpg"
        var fos: OutputStream? = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentResolver?.also { resolver ->
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/jpg")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
                }
                val imageUri: Uri? =
                    resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                fos = imageUri?.let { resolver.openOutputStream(it) }
            }
        } else {
            val imagesDir =
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            val image = File(imagesDir, filename)
            fos = FileOutputStream(image)
        }
        fos?.use {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)
//            toast("Saved to Photos")
            println("!! Done")
        }
    }
}

