package ru.alexgyver.gyver_twink.mqtt

import android.util.Log
import com.hivemq.client.mqtt.MqttClient
import com.hivemq.client.mqtt.datatypes.MqttQos
import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient
import com.hivemq.client.mqtt.mqtt5.message.publish.Mqtt5Publish
import java.util.UUID
import java.util.function.Consumer

object MqttManager {
    private const val TAG = "MqttManager"
    private const val SERVER_URI = "192.168.1.1"
    private val CLIENT_ID = UUID.randomUUID().toString()

    // Define the LWT message, which will be sent if the client disconnects ungracefully.
    private val lwtMessage = Mqtt5Publish.builder()
        .topic("clients/$CLIENT_ID/status")
        .qos(MqttQos.AT_LEAST_ONCE)
        .payload("{\"status\":\"offline\"}".toByteArray())
        .retain(true) // Retain the offline status
        .build()

    private var client: Mqtt5AsyncClient? = MqttClient.builder()
        .useMqttVersion5()
        .identifier(CLIENT_ID)
        .serverHost(SERVER_URI)
        .serverPort(1883) // Use 8883 for TLS
        // .sslWithDefaultConfig() // Uncomment for basic TLS
        .willPublish(lwtMessage)
        .buildAsync()

    fun connect(onSuccess: () -> Unit, onError: (Throwable?) -> Unit) {
        client?.connectWith()
            ?.cleanStart(false) // Use a persistent session
            ?.sessionExpiryInterval(3600) // Keep session for 1 hour after disconnect
            ?.send()
            ?.whenComplete { _, throwable ->
                if (throwable == null) {
                    Log.i(TAG, "Connected to MQTT Broker!")
                    // Publish online status after successful connection
                    publish("clients/$CLIENT_ID/status", "{\"status\":\"online\"}", retain = true)
                    onSuccess()
                } else {
                    Log.e(TAG, "Failed to connect to MQTT Broker", throwable)
                    onError(throwable)
                }
            }
    }
    fun subscribe(
        topic: String,
        qos: MqttQos = MqttQos.AT_LEAST_ONCE,
        onMessage: (String) -> Unit
    ) {
        val callback = Consumer<Mqtt5Publish> { publish ->
            val message = Charsets.UTF_8.decode(publish.payload.get()).toString()
            Log.d(TAG, "Message received on topic '${publish.topic}': $message")
            onMessage(message)
        }

        client?.subscribeWith()
            ?.topicFilter(topic)
            ?.qos(qos)
            ?.callback(callback)
            ?.send()
            ?.whenComplete { _, throwable ->
                if (throwable != null) {
                    Log.e(TAG, "Failed to subscribe to topic '$topic'", throwable)
                } else {
                    Log.i(TAG, "Subscribed to topic '$topic'")
                }
            }
    }
    fun publish(
        topic: String,
        payload: String,
        qos: MqttQos = MqttQos.AT_LEAST_ONCE,
        retain: Boolean = false
    ) {
        client?.publishWith()
            ?.topic(topic)
            ?.qos(qos)
            ?.retain(retain)
            ?.payload(payload.toByteArray())
            ?.send()
            ?.whenComplete { _, throwable ->
                if (throwable != null) {
                    Log.e(TAG, "Failed to publish message to topic '$topic'", throwable)
                } else {
                    Log.i(TAG, "Published message to topic '$topic'")
                }
            }
    }
    fun disconnect() {
        // Before disconnecting, publish 'offline' status gracefully.
        // This ensures the LWT is only used for unexpected network failures.
        publish("clients/$CLIENT_ID/status", "{\"status\":\"offline\"}", retain = true)
        client?.disconnect()
    }
}