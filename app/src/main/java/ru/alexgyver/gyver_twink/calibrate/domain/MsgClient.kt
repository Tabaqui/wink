package ru.alexgyver.gyver_twink.calibrate.domain

import com.hivemq.client.mqtt.MqttClient
import com.hivemq.client.mqtt.datatypes.MqttQos
import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient
import com.hivemq.client.mqtt.mqtt5.Mqtt5BlockingClient
import com.hivemq.client.mqtt.mqtt5.Mqtt5Client
import com.hivemq.client.mqtt.mqtt5.Mqtt5RxClient
import com.hivemq.client.mqtt.mqtt5.message.publish.Mqtt5Publish
import ru.alexgyver.gyver_twink.calibrate.domain.MqttManager.Companion.CALIBRATE_TOPIC
import java.util.UUID

private val CLIENT_ID = UUID.randomUUID().toString()
private const val SERVER_URI = "192.168.1.1"
private const val PORT = 1883

// рассмотреть вариант с flow

class MsgClient {

    val client: Mqtt5AsyncClient by lazy { client(lwt()) }

    val client2: Mqtt5AsyncClient by lazy { client0() }

    fun get(): Mqtt5AsyncClient {
        return client(lwt())
    }

    private fun client(lwtMessage: Mqtt5Publish): Mqtt5AsyncClient {
        return MqttClient.builder()
            .useMqttVersion5()
            .identifier(CLIENT_ID)
            .serverHost(SERVER_URI)
            .serverPort(PORT)
            // .sslWithDefaultConfig() // Uncomment for basic TLS
            .willPublish(lwtMessage)
            .buildAsync()
    }

    private fun lwt(): Mqtt5Publish {
        // Define the LWT message, which will be sent if the client disconnects ungracefully.
        return Mqtt5Publish.builder()
            .topic(CALIBRATE_TOPIC)
            .qos(MqttQos.EXACTLY_ONCE)
            .payload(byteArrayOf(Byte.MIN_VALUE))
            .retain(true) // Retain the offline status
            .build()
    }

    public fun client0(): Mqtt5AsyncClient {
        return MqttClient.builder()
            .useMqttVersion5()
            .identifier(CLIENT_ID)
            .serverHost(SERVER_URI)
            .serverPort(PORT)
            // .sslWithDefaultConfig() // Uncomment for basic TLS
//            .willPublish(lwtMessage)
            .buildAsync()
    }
}