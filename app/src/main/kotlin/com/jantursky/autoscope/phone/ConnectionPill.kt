package com.jantursky.autoscope.phone

import com.jantursky.autoscope.R
import com.jantursky.autoscope.core.Group
import com.jantursky.autoscope.core.Snapshot
import com.jantursky.autoscope.core.Status

enum class PillKind { CONNECTED, DISCONNECTED }

data class ConnectionPill(val text: UiText, val kind: PillKind, val link: LinkKind = LinkKind.NONE)

internal const val CONNECTION_TYPE_LABEL = "Connection type"

/** Header pill derived from the "Connection type" field, for example "Projection" or "Not connected". */
fun connectionPill(snapshot: Snapshot): ConnectionPill {
    val field = snapshot.fields(Group.CONNECTION).firstOrNull { it.label == CONNECTION_TYPE_LABEL }
    val notConnected = ConnectionPill(text(R.string.pill_not_connected), PillKind.DISCONNECTED)
    val value = field?.value.takeIf { field?.status == Status.OK } ?: return notConnected
    return when {
        value.startsWith("Not connected") -> notConnected
        value.startsWith("Projection") -> ConnectionPill(text(R.string.pill_projection), PillKind.CONNECTED, LinkKind.PROJECTION)
        value.startsWith("Native") -> ConnectionPill(text(R.string.pill_native), PillKind.CONNECTED, LinkKind.NATIVE)
        else -> ConnectionPill(value.raw(), PillKind.DISCONNECTED)
    }
}
