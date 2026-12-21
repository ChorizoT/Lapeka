package fr.birdywood.lapeka.utils

import fr.birdywood.lapeka.R
import fr.birdywood.lapeka.data.AppStatus
import fr.birdywood.lapeka.data.AppStatus.*
import fr.birdywood.lapeka.data.TrackedApp

enum class FilterSelect (val idString: Int) {
    DEFAULT(R.string.filter_default),
    UPDATE_AVAILABLE(R.string.filter_update),
    INSTALLED_APP(R.string.filter_installed),
    NOT_INSTALLED(R.string.filter_not_installed)

}

fun List<TrackedApp>.filterApps(filter: FilterSelect): List<TrackedApp> {
    return when (filter) {
        FilterSelect.DEFAULT -> this
            .sortedBy { it.remote.name }
            .sortedByDescending {
                when (it.status) {
                    is Queued, is Downloading, is Installing -> 2
                    is NotInstalled -> 0
                    else -> 1
                }
            }
        //FilterSelect.A_TO_Z -> this.sortedByDescending{ it.remote.name }
        FilterSelect.INSTALLED_APP -> this.filter { it.status == AppStatus.UpToDate }
        FilterSelect.UPDATE_AVAILABLE -> this.filter { it.status == AppStatus.UpdateAvailable }
        FilterSelect.NOT_INSTALLED -> this.filter { it.status == AppStatus.NotInstalled }
    }

}