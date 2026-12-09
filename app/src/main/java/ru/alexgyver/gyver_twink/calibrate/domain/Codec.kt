package ru.alexgyver.gyver_twink.calibrate.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.serialization.ExperimentalSerializationApi
//import kotlinx.serialization.cbor.Cbor
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.json.Json
import ru.alexgyver.gyver_twink.calibrate.LightCommand


@OptIn(ExperimentalSerializationApi::class)
class Codec {

//    val cbor by lazy { Cbor {
//        useDefiniteLengthEncoding = true
//        preferCborLabelsOverNames = true
//        encodeValueTags = true
//    } }

    val json by lazy { Json {
        explicitNulls
    }}
    inline fun <reified T> encode(toEncode: T): Flow<String> {
        return flow { emit(json.encodeToString(toEncode)) }
    }

    inline fun <reified T> decode(toDecode: String): Flow<T> {
        return flow { emit(json.decodeFromString(toDecode)) }
    }

    fun encode(toEncode: List<LightCommand>): Flow<String> {
        return toEncode.asFlow()
            .map {
            println(">> $it")
                json.encodeToString(it)
            }
    }
}