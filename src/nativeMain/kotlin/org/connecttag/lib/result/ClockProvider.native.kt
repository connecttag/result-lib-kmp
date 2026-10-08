package org.connecttag.lib.result

@Suppress("DEPRECATION_ERROR")
internal actual fun systemNowMillis(): Long = kotlin.system.getTimeMillis()
