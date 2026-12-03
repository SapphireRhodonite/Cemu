package info.cemu.cemu.nativeinterface

import androidx.annotation.Keep

@Keep
class NativeException(message: String) : RuntimeException(message)
