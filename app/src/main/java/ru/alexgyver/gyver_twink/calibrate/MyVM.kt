package ru.alexgyver.gyver_twink.calibrate

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hivemq.client.mqtt.datatypes.MqttQos
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMap
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
//import kotlinx.serialization.cbor.Cbor
//import kotlinx.serialization.cbor.CborArray
//import kotlinx.serialization.cbor.CborLabel
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.encodeToByteArray
import ru.alexgyver.gyver_twink.calibrate.domain.Codec
import ru.alexgyver.gyver_twink.calibrate.domain.MqttManager
import ru.alexgyver.gyver_twink.calibrate.model.CalibrateState
import kotlin.random.Random

class SmartHomeViewModel(
    private val mqttManager: MqttManager,
    private val codec: Codec
) : ViewModel() {
    private val _temperature = MutableLiveData<String>("-- °C")
    val temperature: LiveData<String> = _temperature
    private val _connectionState = MutableLiveData<String>("Disconnected")
    val connectionState: LiveData<String> = _connectionState
    private val stripCalibrator = MutableStateFlow(LightEvent.EMPTY)

    private val _stripState = MutableStateFlow<CalibrateState>(CalibrateState.INIT)
    val stripState = _stripState
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            CalibrateState.INIT)



    fun calibrate() {
        viewModelScope.launch {
            codec.encode(LightCommand.ALL_ON)
                .map { mqttManager.publish("el", it.toByteArray()) }
                .collect()
        }
    }



    @OptIn(ExperimentalSerializationApi::class, ExperimentalCoroutinesApi::class)
    private suspend fun waitCalibrated() {
        // unsubscibe?
        return mqttManager.subscribe(MqttManager.CALIBRATE_TOPIC, MqttQos.EXACTLY_ONCE)
            .catch {
                // stop calibratung
            }
            .flatMapConcat { message -> codec.decode<LightEvent>(message) }
            .collect { event -> stripCalibrator.emit(event) }

    }

    fun ensureConnected() {
        viewModelScope.launch {
            mqttManager.ensureConnected().collect {
                _stripState.value = _stripState.value.copy(connected = it)
            }
        }
    }


    override fun onCleared() {
        super.onCleared()
        mqttManager.disconnect()
        println(">> disconnected")
    }
}

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class LightEvent(
//    @CborLabel(0)
    val on: Boolean,
//    @CborLabel(1)
    val num: Int
) {

    companion object {
        val EMPTY = LightEvent(
            false,
            -1
        )
    }


}

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class LightCommand(
//    @CborLabel(0)
    val on: Boolean,
//    @CborLabel(1)
    val num: Short
) {
    companion object {
        val OFF = LightEvent(false, 0)
        val CALIBRATE = LightEvent(true, -1)

        val ALL_ON = List(10) { ledNum ->
            LightCommand(true, ledNum.toShort())
        }
    }

    override fun toString(): String {
        return " $on $num "
    }
}
