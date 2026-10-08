package org.connecttag.lib.result

import kotlinx.coroutines.CoroutineDispatcher

/**
 * Provides coroutine dispatchers through an injectable contract.
 */
interface DispatcherProvider {
    val main: CoroutineDispatcher
    val io: CoroutineDispatcher
    val default: CoroutineDispatcher
    val unconfined: CoroutineDispatcher
}

/**
 * Default dispatcher provider resolved by each platform.
 */
expect object DefaultDispatcherProvider : DispatcherProvider {
    override val main: CoroutineDispatcher
    override val io: CoroutineDispatcher
    override val default: CoroutineDispatcher
    override val unconfined: CoroutineDispatcher
}
