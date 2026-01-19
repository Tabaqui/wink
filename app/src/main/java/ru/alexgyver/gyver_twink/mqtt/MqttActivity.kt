package ru.alexgyver.gyver_twink.mqtt

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.ComponentActivity
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import ru.alexgyver.gyver_twink.R

class MqttActivity : AppCompatActivity() {
    // Use the by viewModels() Kotlin property delegate from the activity-ktx library
    // to correctly scope the ViewModel to this Activity's lifecycle.
    private val viewModel: SmartHomeViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.mqtt_activity)
        val temperatureTextView: TextView = findViewById(R.id.temperatureTextView)
        val statusTextView: TextView = findViewById(R.id.statusTextView)
        val lightOnButton: Button = findViewById(R.id.lightOn)
        val lightOffButton: Button = findViewById(R.id.lightOff)
        // Observe the LiveData from the ViewModel.
//         The lambda will be executed whenever the temperature data changes.
        viewModel.temperature.observe(this) { temp ->
            temperatureTextView.text = temp
        }
        viewModel.connectionState.observe(this) { state ->
            statusTextView.text = "Status: $state"
        }
        // Set up button listeners to call ViewModel methods, forwarding user intent.
        lightOnButton.setOnClickListener {
            viewModel.setLightState(true)
        }
        lightOffButton.setOnClickListener {
            viewModel.setLightState(false)
        }
    }
}