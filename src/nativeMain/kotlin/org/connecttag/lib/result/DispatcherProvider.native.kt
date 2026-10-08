package org.connecttag.lib.result

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

actual object DefaultDispatcherProvider : DispatcherProvider {
    actual override val main: CoroutineDispatcher get() = Dispatchers.Default
    actual override val io: CoroutineDispatcher get() = Dispatchers.Default
    actual override val default: CoroutineDispatcher get() = Dispatchers.Default
    actual override val unconfined: CoroutineDispatcher get() = Dispatchers.Unconfined
}
