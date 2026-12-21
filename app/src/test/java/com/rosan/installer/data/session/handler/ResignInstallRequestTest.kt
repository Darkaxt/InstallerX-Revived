// SPDX-License-Identifier: GPL-3.0-only
// InstallerX Resigned: the explicit Resign choice belongs to one install request only.
package com.rosan.installer.data.session.handler

import com.rosan.installer.data.session.repository.InstallerSessionRepositoryImpl
import com.rosan.installer.domain.session.repository.InstallerSessionRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.test.runTest

class ResignInstallRequestTest {
    @Test
    fun `resign is carried by its own request and not inherited by a later install`() = runTest {
        val repository = InstallerSessionRepositoryImpl("resign-request") {}
        val session: InstallerSessionRepository = repository

        session.install(triggerAuth = true, resign = true)
        assertEquals(
            InstallerSessionRepositoryImpl.Action.Install(triggerAuth = true, background = false, resign = true),
            repository.action.first(),
        )

        session.install(triggerAuth = true)
        assertEquals(
            InstallerSessionRepositoryImpl.Action.Install(triggerAuth = true, background = false, resign = false),
            repository.action.first(),
        )
    }

    @Test
    fun `a request superseded during authentication neither backgrounds nor installs`() = runTest {
        val session = InstallerSessionRepositoryImpl("resign-superseded") {}
        var installInvocations = 0
        val authenticated = CompletableDeferred<Unit>()

        val superseded = async(start = CoroutineStart.UNDISPATCHED) {
            executeSingleInstall(
                session = session,
                triggerAuth = true,
                background = true,
                authenticate = {
                    // A newer action cancels this job while authentication returns without suspending again.
                    currentCoroutineContext().job.cancel()
                    authenticated.complete(Unit)
                },
                performInstall = { installInvocations++ },
            )
        }
        authenticated.await()
        runCatching { superseded.await() }

        assertEquals(0, installInvocations)
        assertFalse(session.background.first())
    }
}
