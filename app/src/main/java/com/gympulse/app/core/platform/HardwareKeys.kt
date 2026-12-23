package com.gympulse.app.core.platform

/**
 * Lets a screen take over the volume keys for a while (the rest timer, when the user enabled it).
 * The activity forwards the presses here before the system adjusts the volume.
 */
object HardwareKeys {
    /** Receives true for volume up, false for volume down. Null when nobody listens: the keys keep their normal role. */
    @Volatile
    var volumeHandler: ((up: Boolean) -> Unit)? = null
}
