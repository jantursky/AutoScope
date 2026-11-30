package com.jantursky.autoscope.phone

import com.jantursky.autoscope.R
import com.jantursky.autoscope.core.Group

/** A page of the phone screen. [key] survives recreation, so it is stored as text. */
sealed interface TabId {
    val key: String

    data class OfGroup(val group: Group) : TabId {
        override val key = "group:${group.name}"
    }

    object Car : TabId {
        override val key = "car"
    }

    object Changes : TabId {
        override val key = "changes"
    }

    object Reports : TabId {
        override val key = "reports"
    }

    object Help : TabId {
        override val key = "help"
    }
}

/** One tab: [badge] counts the fields that are a problem, 0 shows no badge. */
data class TabModel(val id: TabId, val title: UiText, val badge: Int)

/** The Car tab, one tab per group that has fields in group order, then the fixed pages. The car page needs no data to exist. */
fun tabModels(groups: List<GroupModel>): List<TabModel> =
    listOf(TabModel(TabId.Car, text(R.string.tab_car), 0)) + groups.map { TabModel(TabId.OfGroup(it.group), groupTitle(it.group), it.issues) } + listOf(
        TabModel(TabId.Changes, text(R.string.tab_changes), 0),
        TabModel(TabId.Reports, text(R.string.tab_reports), 0),
        TabModel(TabId.Help, text(R.string.tab_help), 0),
    )

/** Group names are English in the report (they are what reports are matched on); the phone shows them translated. */
fun groupTitle(group: Group): UiText = text(
    when (group) {
        Group.CONNECTION -> R.string.group_connection
        Group.HOST -> R.string.group_host
        Group.SCREEN -> R.string.group_screen
        Group.CONSTRAINTS -> R.string.group_constraints
        Group.HARDWARE -> R.string.group_hardware
        Group.PERMISSIONS -> R.string.group_permissions
        Group.TOUCH -> R.string.group_touch
        Group.PERFORMANCE -> R.string.group_performance
        Group.LIFECYCLE -> R.string.group_lifecycle
        Group.PHONE -> R.string.group_phone
    },
)

/** The tab stored under [key], or the first one when it is unknown or its group has gone away. */
fun resolveTab(tabs: List<TabModel>, key: String?): TabModel = tabs.firstOrNull { it.id.key == key } ?: tabs.first()

/** What a screen reader reads for a tab: the title and, above zero, the problem count. Selection is exposed separately. */
fun describeTab(tab: TabModel): UiText = if (tab.badge > 0) text(R.string.tab_problems, tab.title, tab.badge) else tab.title
