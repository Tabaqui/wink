package ru.alexgyver.gyver_twink.calibrate.di

import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import ru.alexgyver.gyver_twink.calibrate.domain.MqttManager
import ru.alexgyver.gyver_twink.calibrate.SmartHomeViewModel
import ru.alexgyver.gyver_twink.calibrate.domain.Codec
import ru.alexgyver.gyver_twink.calibrate.domain.MsgClient

val calibrateModule = module {

    singleOf(::MsgClient)

    singleOf(::MqttManager)
    singleOf(::Codec)

    viewModelOf(::SmartHomeViewModel)
}