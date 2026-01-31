package ru.alexgyver.gyver_twink.calibrate

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.input.InputManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.telephony.TelephonyManager
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.Camera
import org.koin.androidx.viewmodel.ext.android.viewModel
import ru.alexgyver.gyver_twink.R
import java.util.Locale
import java.util.UUID


class MqttActivity : AppCompatActivity() {
    // Use the by viewModels() Kotlin property delegate from the activity-ktx library
    // to correctly scope the ViewModel to this Activity's lifecycle.

    private val viewModel: SmartHomeViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.mqtt_activity)
        val temperatureTextView: TextView = findViewById(R.id.temperatureTextView)
        val statusTextView: TextView = findViewById(R.id.statusTextView)
//        val lightOnButton: Button = findViewById(R.id.lightOn)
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
//        lightOnButton.setOnClickListener {
//            viewModel.setLightState(true)
//        }
        lightOffButton.setOnClickListener {
            viewModel.calibrate()
        }

//        println("h " + Build.HARDWARE)
//            fetchDeviceInfo()

//        val props = getDeviceProperties(this)           // or context
//        props.forEach { (key, value) ->
//            println("$key: $value")
//        }

    }

//    private fun fetchDeviceInfo() {
//        val uniquePseudoID =
//            "35" + Build.BOARD.length % 10 + Build.BRAND.length % 10 + Build.DEVICE.length % 10 + Build.DISPLAY.length % 10 + Build.HOST.length % 10 + Build.ID.length % 10 + Build.MANUFACTURER.length % 10 + Build.MODEL.length % 10 + Build.PRODUCT.length % 10 + Build.TAGS.length % 10 + Build.TYPE.length % 10 + Build.USER.length % 10
//
//        val serial = Build.getRadioVersion()
//        val uuid: String? =
//            UUID(uniquePseudoID.hashCode().toLong(), serial.hashCode().toLong()).toString()
//        val brand = Build.BRAND
//        val modelno = Build.MODEL
//        val m = Build.DEVICE
//        val mm = Build.P
//        val mmm = Build.SUPPORTED_ABIS[1]
//        val version = Build.VERSION.RELEASE
//
//        val windowMetrics = applicationContext.createDisplayContext(display)
//            .createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION, null)
//            .getSystemService(WindowManager::class.java)
//            .maximumWindowMetrics

//        InputManager.
//        println(">> fetchDeviceInfo: \n " +
//                    "\n uuid is : " + uuid +
//                    "\n brand is: " + brand +
//                    "\n model is: " + modelno +
//                    "\n version is: " + version +
//                    "\n m is: " + m +
//                    "\n mm is: " + mm +
//                    "\n mmm is: " + windowMetrics +
//
//            "\n board" + Build.BOARD +
//            "\n "
//        )
//    }


//    fun getDeviceProperties(context: Context): Map<String, String> {
//
//    }
}