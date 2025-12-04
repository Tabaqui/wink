package ru.alexgyver.gyver_twink.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import ru.alexgyver.gyver_twink.ui.TreeCameraScreen
import ru.alexgyver.gyver_twink.ui.imageCaptureBuild
import ru.alexgyver.gyver_twink.ui.resolutionSelectorBuild

class TestActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge() // not working properly on me phone

        val ic = imageCaptureBuild(resolutionSelectorBuild())

        super.onCreate(savedInstanceState)


        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    TreeCameraScreen(
//                        ic = ic,
                        onBackClick = {},
                        onGalleryClick = {}
                    ) { }
                }
            }
        }


    }
}
