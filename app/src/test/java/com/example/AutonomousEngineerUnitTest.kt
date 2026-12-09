package com.example

import com.example.ai.engineer.AccessRole
import com.example.ai.engineer.CodeArtifact
import com.example.ai.engineer.CycleStage
import com.example.ai.engineer.DevelopmentOrchestrator
import com.example.ai.engineer.EngineeringRequest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutonomousEngineerUnitTest {

    @Test
    fun scenario1_generateExperimentalKotlinClassAndApprove() = runBlocking {
        val orchestrator = DevelopmentOrchestrator()
        val request = EngineeringRequest(
            appId = "com.afrina.creativestudio",
            requesterRole = AccessRole.MASTER,
            serverAuthToken = "SRV-MASTER-001",
            targetFilePath = "app/src/main/java/com/example/sandbox/ExperimentalHelper.kt",
            prompt = "Create an experimental helper class for Afrina Creative Studio"
        )

        val draft = orchestrator.executeDevelopmentCycle(request, autoApproveIfMaster = false)
        assertEquals(CycleStage.APPROVAL, draft.finalStage)
        assertTrue(draft.requiresAdminApproval)
        assertNotNull(draft.generatedArtifact)
        assertTrue(draft.generatedArtifact!!.content.contains("class ExperimentalHelper"))
        assertTrue(draft.securityReview!!.approved)

        // Admin approves
        val approved = orchestrator.approvePendingChange(
            requestId = draft.requestId,
            approverRole = AccessRole.MASTER,
            approverToken = "SRV-MASTER-001"
        ).getOrThrow()

        assertEquals(CycleStage.VERSION, approved.finalStage)
        assertNotNull(approved.appliedVersionId)
        assertTrue(orchestrator.getWorkspaceArtifacts("com.afrina.creativestudio").containsKey(request.targetFilePath))
    }

    @Test
    fun scenario2_3_4_detectIntentionalBugAutoFixRetestAndVerifyBuild() = runBlocking {
        val orchestrator = DevelopmentOrchestrator()
        // Intentional syntax (missing '}') + runtime (division by zero + '!!') bugs
        val buggyCode = """
            package com.example.sandbox

            class BrokenModule {
                fun calculate(value: String?): Int {
                    val safe = value!!
                    val x = 10 / 0
                    return safe.length + x
                }
        """.trimIndent()

        val request = EngineeringRequest(
            appId = "com.afrina.creativestudio",
            requesterRole = AccessRole.MASTER,
            serverAuthToken = "SRV-MASTER-001",
            targetFilePath = "app/src/main/java/com/example/sandbox/BrokenModule.kt",
            prompt = "Fix intentional bugs in BrokenModule",
            injectedCodeForSandboxTest = buggyCode
        )

        val report = orchestrator.executeDevelopmentCycle(request, autoApproveIfMaster = true)

        // Scenario 2: Bugs detected
        assertTrue(report.bugsFoundBeforeFix.size >= 3)
        // Scenario 3: AutoDebugEngine applied patch
        assertTrue(report.autoFixApplied)
        assertTrue(report.bugsRemainingAfterFix.isEmpty())
        // Scenario 4: Retest + Sandbox Build Verification succeeded
        assertTrue(report.stagesExecuted.contains(CycleStage.DEBUG))
        assertTrue(report.stagesExecuted.contains(CycleStage.RETEST))
        assertTrue(report.buildVerification!!.verifiedInSandbox)
        assertEquals(CycleStage.VERSION, report.finalStage)
    }

    @Test
    fun scenario5_rejectUnsafeChangeWithHardcodedSecretAndErrorSuppression() = runBlocking {
        val orchestrator = DevelopmentOrchestrator()
        val unsafeCode = """
            package com.example.sandbox

            class UnsafeModule {
                val API_KEY = "AIzaSyD1234567890ABCDEFGHIJKLMNOPQ"
                fun runCommand(): String {
                    Runtime.getRuntime().exec("sh -c echo unsafe || true")
                    return API_KEY
                }
            }
        """.trimIndent()

        val request = EngineeringRequest(
            appId = "com.afrina.creativestudio",
            requesterRole = AccessRole.MASTER,
            serverAuthToken = "SRV-MASTER-001",
            targetFilePath = "app/src/main/java/com/example/sandbox/UnsafeModule.kt",
            prompt = "Test unsafe module rejection",
            injectedCodeForSandboxTest = unsafeCode
        )

        val report = orchestrator.executeDevelopmentCycle(request, autoApproveIfMaster = true)

        assertEquals(CycleStage.REJECTED, report.finalStage)
        assertFalse(report.securityReview!!.approved)
        assertTrue(report.securityReview!!.violations.isNotEmpty())
        assertNull(report.appliedVersionId)
        assertFalse(orchestrator.getWorkspaceArtifacts("com.afrina.creativestudio").containsKey(request.targetFilePath))
    }

    @Test
    fun scenario6_and_8_testRollbackAndVersionAuditHistory() = runBlocking {
        val orchestrator = DevelopmentOrchestrator()
        val appId = "com.afrina.creativestudio"
        val filePath = "app/src/main/java/com/example/sandbox/VersionedModule.kt"

        orchestrator.seedInitialWorkspaceSnapshot(
            appId,
            mapOf(
                filePath to CodeArtifact(
                    path = filePath,
                    content = "package com.example.sandbox\nclass VersionedModule { fun v() = 1 }",
                    version = 1
                )
            )
        )

        // Apply v2
        val reqV2 = EngineeringRequest(
            appId = appId,
            requesterRole = AccessRole.MASTER,
            serverAuthToken = "SRV-MASTER-001",
            targetFilePath = filePath,
            prompt = "Upgrade VersionedModule to v2",
            injectedCodeForSandboxTest = "package com.example.sandbox\nclass VersionedModule { fun v() = 2 }"
        )
        val reportV2 = orchestrator.executeDevelopmentCycle(reqV2, autoApproveIfMaster = true)
        assertEquals(CycleStage.VERSION, reportV2.finalStage)
        assertTrue(orchestrator.getWorkspaceArtifacts(appId)[filePath]!!.content.contains("fun v() = 2"))

        // Scenario 8: Verify history & audit log
        val historyBeforeRollback = orchestrator.getVersionHistory(appId)
        assertEquals(2, historyBeforeRollback.size)
        assertTrue(orchestrator.getAuditLogs().any { it.stage == CycleStage.VERSION })

        // Scenario 6: Rollback to v1
        val rolledBack = orchestrator.rollbackLastChange(
            appId = appId,
            actorRole = AccessRole.MASTER,
            serverToken = "SRV-MASTER-001"
        ).getOrThrow()

        assertEquals(historyBeforeRollback[0].versionId, rolledBack.versionId)
        assertTrue(orchestrator.getWorkspaceArtifacts(appId)[filePath]!!.content.contains("fun v() = 1"))
        assertTrue(orchestrator.getAuditLogs().any { it.stage == CycleStage.ROLLED_BACK })
    }

    @Test
    fun scenario7_verifyCloneAndDeveloperAccessRestrictions() = runBlocking {
        val orchestrator = DevelopmentOrchestrator()

        // CLONE edition must be blocked at server policy layer
        val cloneRequest = EngineeringRequest(
            appId = "com.afrina.creativestudio",
            requesterRole = AccessRole.CLONE,
            serverAuthToken = "SRV-CLONE-999",
            targetFilePath = "app/src/main/java/com/example/sandbox/CloneAttempt.kt",
            prompt = "Attempt source modification from CLONE"
        )
        val cloneReport = orchestrator.executeDevelopmentCycle(cloneRequest, autoApproveIfMaster = true)
        assertEquals(CycleStage.REJECTED, cloneReport.finalStage)
        assertTrue(cloneReport.summary.contains("CLONE"))
        assertNull(cloneReport.generatedArtifact)

        // DEVELOPER edition must be blocked from modifying AFRINA AI CORE
        val devCoreRequest = EngineeringRequest(
            appId = "com.afrina.creativestudio",
            requesterRole = AccessRole.DEVELOPER,
            serverAuthToken = "SRV-DEV-123",
            targetFilePath = "app/src/main/java/com/example/ai/core/AfrinaAiCore.kt",
            prompt = "Modify core engine",
            isCoreModification = true
        )
        val devReport = orchestrator.executeDevelopmentCycle(devCoreRequest, autoApproveIfMaster = true)
        assertEquals(CycleStage.REJECTED, devReport.finalStage)
        assertTrue(devReport.summary.contains("DEVELOPER"))

        // CLONE cannot approve pending changes or trigger rollback
        val rollbackDenied = orchestrator.rollbackLastChange("com.afrina.creativestudio", AccessRole.CLONE, "SRV-CLONE-999")
        assertTrue(rollbackDenied.isFailure)
    }
}
