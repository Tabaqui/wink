package ru.alexgyver.gyver_twink.calibrate

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import ru.alexgyver.gyver_twink.calibrate.model.CalibrateState
import kotlin.random.Random


class MqttActivity : ComponentActivity() {

    private lateinit var sensorManager: SensorManager

    private val r = Random(100)
    private val viewModel: SmartHomeViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager

        println("${Build.FINGERPRINT}")

        listAllSensors()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                println(">> started")
                viewModel.ensureConnected()
            }
        }

        setContent {

            MaterialTheme {
                val state = viewModel.stripState.collectAsStateWithLifecycle(
                    lifecycle = lifecycle,
                    initialValue = CalibrateState.INIT
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 64.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Status: ",
                            color = Color.Black,
                            fontSize = 16.sp
                        )

                        Text(
                            text = state.value.connected,
                            color = Color.Black,
                            fontSize = 16.sp
                        )
                    }

                    Button({ viewModel.calibrate() } ) {
                        Text(
                            text = "Calibrate",
                            color = Color.White,
                            fontSize = 16.sp
                        )
                    }
                }
            }

        }

    }

    private fun listAllSensors() {
        val allSensors: List<Sensor> = sensorManager.getSensorList(Sensor.TYPE_ALL)
        val sensorListText = StringBuilder("Available Sensors (${allSensors.size}):\n\n")

        for (sensor in allSensors) {
            println(
                ">>• ${sensor.name}\n" +
                        "  Type: ${sensor.id} (ID: ${sensor.type})\n" +
                        "  Vendor: ${sensor.vendor}\n" +
                        "  Resolution: ${sensor.resolution}\n" +
                        "  Max Range: ${sensor.maximumRange}\n" +
                        "  Power: ${sensor.power} mA\n\n"
            )
        }

//        tvAvailableSensors.text = sensorListText.toString()
        println(">> Sensors Found ${allSensors.size} sensors")
    }

}