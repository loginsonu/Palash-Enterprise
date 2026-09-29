package com.example.firebase

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object DashboardEventBus {

    private val _newOrderEvent =
        MutableSharedFlow<String>(
            extraBufferCapacity = 1
        )

    val newOrderEvent =
        _newOrderEvent.asSharedFlow()

    fun notifyNewOrder(orderNo: String) {
        _newOrderEvent.tryEmit(orderNo)
    }
}