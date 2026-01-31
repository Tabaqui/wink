package ru.alexgyver.gyver_twink.calibrate.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.cbor.Cbor
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.encodeToByteArray
import ru.alexgyver.gyver_twink.calibrate.LightCommand


@OptIn(ExperimentalSerializationApi::class)
class Codec {

    val cbor by lazy { Cbor {
        useDefiniteLengthEncoding = true
        preferCborLabelsOverNames = true
        encodeValueTags = true
    } }

    inline fun <reified T> encode(toEncode: T): Flow<ByteArray> {
        return flow { emit(cbor.encodeToByteArray(toEncode)) }
    }

    inline fun <reified T> decode(toDecode: ByteArray): Flow<T> {
        return flow { emit(cbor.decodeFromByteArray(toDecode)) }
    }

    inline fun  encode(toEncode: List<LightCommand>): Flow<ByteArray> {
        return toEncode.asFlow()
            .map {
            println(">> ${it.toString()}")
                cbor.encodeToByteArray(it)
            }
    }
}