// SPDX-License-Identifier: GPL-3.0-only
// InstallerX Resigned: Resign dispatch is bound to its own install request.
package com.rosan.installer.ui.feature.installer

import androidx.lifecycle.viewModelScope
import com.rosan.installer.data.session.repository.InstallerSessionRepositoryImpl
import com.rosan.installer.domain.engine.usecase.GetAppIconColorUseCase
import com.rosan.installer.domain.engine.usecase.GetAppIconUseCase
import com.rosan.installer.domain.engine.usecase.GetAppLabelUseCase
import com.rosan.installer.domain.privileged.usecase.GetAvailableUsersUseCase
import com.rosan.installer.domain.settings.model.preferences.AppPreferences
import java.lang.reflect.Proxy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class InstallerViewModelResignTest {
    @Test
    fun `Resign queues a re-signing install and a later Install does not inherit it`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val session = InstallerSessionRepositoryImpl("vm-resign") {}
        val vm = createViewModel(session)
        try {
            vm.dispatch(InstallerViewAction.Resign)
            assertEquals(
                InstallerSessionRepositoryImpl.Action.Install(triggerAuth = true, background = false, resign = true),
                session.action.first(),
            )

            vm.dispatch(InstallerViewAction.Install(triggerAuth = true))
            assertEquals(
                InstallerSessionRepositoryImpl.Action.Install(triggerAuth = true, background = false, resign = false),
                session.action.first(),
            )
        } finally {
            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    private fun createViewModel(session: InstallerSessionRepositoryImpl) = InstallerViewModel(
        session = session,
        appSettingsRepo = stub { name, _ ->
            when (name) {
                "getPreferencesFlow" -> emptyFlow<AppPreferences>()
                "getBoolean" -> flowOf(false)
                else -> error("Unexpected settings call: $name")
            }
        },
        getAvailableUsers = GetAvailableUsersUseCase(stub()),
        getAppIcon = GetAppIconUseCase(stub()),
        getAppIconColor = GetAppIconColorUseCase(stub()),
        getAppLabel = GetAppLabelUseCase(stub()),
        deviceCapabilityProvider = stub { name, _ ->
            check(name == "isSystemApp")
            true
        },
        apkResigningRepository = stub { name, _ ->
            check(name == "explicitEligiblePackages")
            emptySet<String>()
        },
    )

    private inline fun <reified T> stub(
        crossinline answer: (String, Array<out Any?>?) -> Any? = { name, _ -> error("Unexpected dependency call: $name") },
    ): T = Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, method, args ->
        answer(method.name, args)
    } as T
}
