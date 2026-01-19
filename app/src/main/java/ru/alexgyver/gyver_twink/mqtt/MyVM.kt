package ru.alexgyver.gyver_twink.mqtt

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmartHomeViewModel : ViewModel() {
    private val _temperature = MutableLiveData<String>("-- °C")
    val temperature: LiveData<String> = _temperature
    private val _connectionState = MutableLiveData<String>("Disconnected")
    val connectionState: LiveData<String> = _connectionState
    init {
        connectToBroker()
    }
    private fun connectToBroker() {
        _connectionState.postValue("Connecting...")
        MqttManager.connect(
            onSuccess = {
                _connectionState.postValue("Connected")
                subscribeToTemperature()
            },
            onError = {
                _connectionState.postValue("Connection Failed")
            }
        )
    }
    private fun subscribeToTemperature() {
        MqttManager.subscribe("el") { message ->
            // Use viewModelScope to ensure LiveData is updated on the main thread
            viewModelScope.launch(Dispatchers.Main) {
                _temperature.value = "$message °C"
            }
        }
    }

    fun setLightState(isOn: Boolean) {
        val state = if (isOn) "ON" else "OFF"
        val payload = "{\"status\":\"$state\"}"
        // Publish the light state as a retained message
        MqttManager.publish(
            topic = "el",
            payload = payload,
            retain = true
        )
    }
    override fun onCleared() {
        super.onCleared()
        MqttManager.disconnect()
    }
}