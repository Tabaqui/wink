package ru.alexgyver.gyver_twink.calibrate.domain

import android.util.Log

import com.hivemq.client.mqtt.datatypes.MqttQos
import com.hivemq.client.mqtt.mqtt5.message.publish.Mqtt5Publish
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import java.util.function.Consumer

private const val SESSION_INTERVAL = 3600L // Keep session for 1 hour after disconnect

class MqttManager(
    val msgClient: MsgClient
) {

    fun connect(): Flow<Unit> {
        val result = MutableStateFlow<Unit?>(null)
        msgClient.client
            .connectWith()
            .cleanStart(false) // Use a persistent session
            .sessionExpiryInterval(SESSION_INTERVAL)
            .send()
            .whenComplete { _, throwable ->
                if (throwable == null) {
                    Log.i(TAG, "Connected to MQTT Broker!")
                    // Publish online status after successful connection
//                    onSuccess()
                    result.value = Unit
                } else {
                    Log.e(TAG, "Failed to connect to MQTT Broker", throwable)
//                    onError(throwable)
                    throw throwable
                }
            }
        return result.filterNotNull()
    }

    fun subscribe(
        topic: String,
        qos: MqttQos = MqttQos.EXACTLY_ONCE,
    ): Flow<ByteArray> {
        val subscribeFlow = MutableStateFlow<ByteArray?>(null)

        val callback = Consumer<Mqtt5Publish> { publish ->
            val bytes = publish.payloadAsBytes
            Log.d(TAG, "Message received on topic '${publish.topic}': $bytes")
            subscribeFlow.value = bytes
        }

        msgClient.client
            .subscribeWith()
            .topicFilter(topic)
            .qos(qos)
            .callback(callback)
            .send()
            .whenComplete { _, throwable ->
                if (throwable == null) {
                    Log.i(TAG, "Subscribed to topic '$topic'")
                    subscribeFlow.value = byteArrayOf()
                } else {
                    Log.e(TAG, "Failed to subscribe to topic '$topic'", throwable)
                    throw throwable
                }
            }

        return subscribeFlow.filterNotNull()
    }


        fun publish(
            topic: String,
            payload: ByteArray,
            qos: MqttQos = MqttQos.EXACTLY_ONCE,
            retain: Boolean = false
        ): Flow<Unit> {
            val publishFlow = MutableStateFlow<Unit?>(null)

            msgClient.client
                .publishWith()
                .topic(topic)
                .qos(qos)
                .retain(retain)
                .payload(payload)
                .send()
                .whenComplete { _, throwable ->
                    if (throwable == null) {
                        Log.i(TAG, "Published message to topic '$payload'")
                        publishFlow.value = Unit
                    } else {
                        Log.e(TAG, "Failed to publish message to topic '$topic'", throwable)
                        throw throwable
                    }
                }

            return publishFlow.filterNotNull()
        }


        fun disconnect() {
            // Before disconnecting, publish 'offline' status gracefully.
            // This ensures the LWT is only used for unexpected network failures.
            msgClient.client.disconnect()
        }

    companion object {
        const val CALIBRATE_TOPIC = "el"
        private const val TAG = "MqttManager"
    }
}

sealed interface Result {

    class Ok<T>(val r: T) : Result
    class Err(val e: Throwable) : Result
    class None : Result
}