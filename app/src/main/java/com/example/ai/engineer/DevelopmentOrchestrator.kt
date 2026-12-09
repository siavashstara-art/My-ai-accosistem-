package com.example.ai.engineer

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

class DevelopmentOrchestrator(
    private val serverPolicyVerifier: ServerPolicyVerifier = DefaultServerPolicyVerifier(),
    private val codeAnalysisEngine: CodeAnalysisEngine = DefaultCodeAnalysisEngine(),
    private val codeGenerationEngine: CodeGenerationEngine = DefaultCodeGenerationEngine(),
    private val bugDetectionEngine: BugDetectionEngine = DefaultBugDetectionEngine(),
    private val autoDebugEngine: AutoDebugEngine = DefaultAutoDebugEngine(),
    private val automatedTestingEngine: AutomatedTestingEngine = DefaultAutomatedTestingEngine(),
    private val securityReviewEngine: SecurityReviewEngine = DefaultSecurityReviewEngine(),
    private val buildVerificationEngine: BuildVerificationEngine = DefaultBuildVerificationEngine(),
    private val selfUpgradeEngine: SelfUpgradeEngine = DefaultSelfUpgradeEngine(),
    private val versionControlEngine: VersionControlEngine = DefaultVersionControlEngine(),
    private val rollbackEngine: RollbackEngine = DefaultRollbackEngine()
) {
    // Isolated workspaces per AFRINA ecosystem appId (1..12)
    private val appWorkspaces = mutableMapOf<String, MutableMap<String, CodeArtifact>>()
    private val pendingApprovals = mutableMapOf<String, PendingChange>()
    private val emergencyAbortFlag = AtomicBoolean(false)

    private val _currentStage = MutableStateFlow(CycleStage.IDLE)
    val currentStage: StateFlow<CycleStage> = _currentStage.asStateFlow()

    data class PendingChange(
        val request: EngineeringRequest,
        val artifact: CodeArtifact,
        val report: EngineeringReport
    )

    fun seedInitialWorkspaceSnapshot(appId: String, initialArtifacts: Map<String, CodeArtifact>) {
        val workspace = appWorkspaces.getOrPut(appId) { mutableMapOf() }
        workspace.putAll(initialArtifacts)
        if (versionControlEngine.getHistory(appId).isEmpty()) {
            versionControlEngine.commitSnapshot(appId, "Initial baseline snapshot", workspace)
        }
    }

    fun getWorkspaceArtifacts(appId: String): Map<String, CodeArtifact> =
        appWorkspaces[appId]?.toMap().orEmpty()

    fun getVersionHistory(appId: String): List<VersionSnapshot> =
        versionControlEngine.getHistory(appId)

    fun getAuditLogs(): List<AuditLogEntry> =
        versionControlEngine.getAuditLogs()

    fun abortCurrentOperation(actorRole: AccessRole) {
        emergencyAbortFlag.set(true)
        _currentStage.value = CycleStage.ABORTED
        versionControlEngine.recordAudit(
            AuditLogEntry(
                actorRole = actorRole,
                stage = CycleStage.ABORTED,
                action = "EMERGENCY_ABORT",
                details = "Autonomous engineering operation halted immediately by operator.",
                success = true
            )
        )
    }

    suspend fun executeDevelopmentCycle(
        request: EngineeringRequest,
        autoApproveIfMaster: Boolean = false
    ): EngineeringReport {
        emergencyAbortFlag.set(false)
        val executedStages = mutableListOf<CycleStage>()

        fun transition(stage: CycleStage, action: String, details: String, success: Boolean = true) {
            _currentStage.value = stage
            executedStages.add(stage)
            versionControlEngine.recordAudit(
                AuditLogEntry(
                    actorRole = request.requesterRole,
                    stage = stage,
                    action = action,
                    details = details,
                    success = success
                )
            )
        }

        // 1. REQUEST + Server-side Policy Gate
        transition(CycleStage.REQUEST, "RECEIVE_REQUEST", "Target=${request.targetFilePath}, App=${request.appId}")
        val authResult = serverPolicyVerifier.authorizeRequest(request)
        if (authResult.isFailure) {
            val reason = authResult.exceptionOrNull()?.message ?: "Unauthorized"
            transition(CycleStage.REJECTED, "ACCESS_DENIED", reason, success = false)
            return EngineeringReport(
                appId = request.appId,
                finalStage = CycleStage.REJECTED,
                stagesExecuted = executedStages,
                generatedArtifact = null,
                bugsFoundBeforeFix = emptyList(),
                autoFixApplied = false,
                bugsRemainingAfterFix = emptyList(),
                securityReview = null,
                buildVerification = null,
                requiresAdminApproval = false,
                appliedVersionId = null,
                summary = reason
            )
        }

        if (emergencyAbortFlag.get()) return abortedReport(request, executedStages)

        // 2. ANALYZE
        val workspace = appWorkspaces.getOrPut(request.appId) { mutableMapOf() }
        if (versionControlEngine.getHistory(request.appId).isEmpty()) {
            versionControlEngine.commitSnapshot(request.appId, "Baseline before ${request.targetFilePath}", workspace)
        }
        val existing = workspace[request.targetFilePath]
        val existingAnalysis = existing?.let { codeAnalysisEngine.analyze(it.path, it.content) }
        transition(
            CycleStage.ANALYZE,
            "ANALYZE_WORKSPACE",
            "Analyzed ${workspace.size} existing file(s) in isolated workspace for ${request.appId}."
        )

        // 3. PLAN
        if (request.isCoreModification) {
            val upgradeCheck = selfUpgradeEngine.evaluateUpgradeProposal(request)
            if (upgradeCheck.isFailure) {
                val msg = upgradeCheck.exceptionOrNull()?.message ?: "Upgrade denied"
                transition(CycleStage.REJECTED, "UPGRADE_PLAN_DENIED", msg, success = false)
                return abortedReport(request, executedStages, finalStage = CycleStage.REJECTED, summary = msg)
            }
        }
        transition(CycleStage.PLAN, "CREATE_PLAN", "Planned module synthesis & sandbox verification for ${request.targetFilePath}")

        if (emergencyAbortFlag.get()) return abortedReport(request, executedStages)

        // 4. GENERATE CODE
        var sandboxArtifact = codeGenerationEngine.generateKotlinModule(request, existingAnalysis)
        transition(CycleStage.GENERATE_CODE, "GENERATE_CODE", "Generated ${sandboxArtifact.content.lines().size} lines in sandbox")

        // 5. SANDBOX & TEST
        var analysis = codeAnalysisEngine.analyze(sandboxArtifact.path, sandboxArtifact.content)
        var bugs = bugDetectionEngine.detectBugs(sandboxArtifact, analysis)
        transition(CycleStage.SANDBOX, "ISOLATE_IN_SANDBOX", "Mounted ${sandboxArtifact.path} in isolated sandbox")

        var sandboxTest = automatedTestingEngine.runSandboxTests(sandboxArtifact, analysis, bugs)
        transition(
            CycleStage.TEST,
            "RUN_SANDBOX_TESTS",
            "Passed=${sandboxTest.allPassed}, BugsDetected=${bugs.size}",
            success = sandboxTest.allPassed
        )

        val initialBugs = bugs
        var autoFixed = false

        // 6. DEBUG -> RETEST if bugs detected
        if (!sandboxTest.allPassed && bugs.isNotEmpty()) {
            val patch = autoDebugEngine.proposeFix(sandboxArtifact, bugs, analysis)
            transition(CycleStage.DEBUG, "AUTO_DEBUG_PATCH", patch.summary)
            if (patch.patchedContent != sandboxArtifact.content) {
                sandboxArtifact = sandboxArtifact.copy(content = patch.patchedContent)
                autoFixed = true
            }
            analysis = codeAnalysisEngine.analyze(sandboxArtifact.path, sandboxArtifact.content)
            bugs = bugDetectionEngine.detectBugs(sandboxArtifact, analysis)
            sandboxTest = automatedTestingEngine.runSandboxTests(sandboxArtifact, analysis, bugs)
            transition(
                CycleStage.RETEST,
                "RETEST_AFTER_FIX",
                "Passed=${sandboxTest.allPassed}, RemainingBugs=${bugs.size}",
                success = sandboxTest.allPassed
            )
        }

        if (emergencyAbortFlag.get()) return abortedReport(request, executedStages)

        // 7. REVIEW (Security & Build Verification)
        val securityReview = securityReviewEngine.review(sandboxArtifact, request)
        val buildVerification = buildVerificationEngine.verifySandboxBuild(sandboxTest, securityReview)
        transition(
            CycleStage.REVIEW,
            "SECURITY_AND_QUALITY_REVIEW",
            "SecurityApproved=${securityReview.approved}, Violations=${securityReview.violations.size}",
            success = securityReview.approved
        )

        if (!securityReview.approved) {
            transition(
                CycleStage.REJECTED,
                "SECURITY_REJECTED",
                securityReview.violations.joinToString("; "),
                success = false
            )
            return EngineeringReport(
                appId = request.appId,
                finalStage = CycleStage.REJECTED,
                stagesExecuted = executedStages,
                generatedArtifact = sandboxArtifact,
                bugsFoundBeforeFix = initialBugs,
                autoFixApplied = autoFixed,
                bugsRemainingAfterFix = bugs,
                securityReview = securityReview,
                buildVerification = buildVerification,
                requiresAdminApproval = false,
                appliedVersionId = null,
                summary = "Rejected by SecurityReviewEngine: ${securityReview.violations.joinToString("; ")}"
            )
        }

        if (!sandboxTest.allPassed) {
            transition(
                CycleStage.REJECTED,
                "TESTS_STILL_FAILING",
                "Sandbox tests failed after auto-debug attempt.",
                success = false
            )
            return EngineeringReport(
                appId = request.appId,
                finalStage = CycleStage.REJECTED,
                stagesExecuted = executedStages,
                generatedArtifact = sandboxArtifact,
                bugsFoundBeforeFix = initialBugs,
                autoFixApplied = autoFixed,
                bugsRemainingAfterFix = bugs,
                securityReview = securityReview,
                buildVerification = buildVerification,
                requiresAdminApproval = false,
                appliedVersionId = null,
                summary = "Rejected: Sandbox tests failed after auto-debug (${bugs.size} bugs remaining)."
            )
        }

        // 8. APPROVAL Gate (Mandatory Admin confirmation for core changes or when auto-approve disabled)
        transition(CycleStage.APPROVAL, "AWAITING_OR_CHECKING_APPROVAL", "CoreMod=${request.isCoreModification}")
        if (!autoApproveIfMaster || request.isCoreModification) {
            val draftReport = EngineeringReport(
                appId = request.appId,
                finalStage = CycleStage.APPROVAL,
                stagesExecuted = executedStages,
                generatedArtifact = sandboxArtifact,
                bugsFoundBeforeFix = initialBugs,
                autoFixApplied = autoFixed,
                bugsRemainingAfterFix = bugs,
                securityReview = securityReview,
                buildVerification = buildVerification,
                requiresAdminApproval = true,
                appliedVersionId = null,
                summary = "Sandbox & Security verified. Awaiting Admin approval to apply & version."
            )
            pendingApprovals[draftReport.requestId] = PendingChange(request, sandboxArtifact, draftReport)
            return draftReport
        }

        return applyAndVersion(request, sandboxArtifact, executedStages, initialBugs, autoFixed, bugs, securityReview, buildVerification)
    }

    fun approvePendingChange(
        requestId: String,
        approverRole: AccessRole,
        approverToken: String
    ): Result<EngineeringReport> {
        val auth = serverPolicyVerifier.authorizeAdminApproval(approverRole, approverToken)
        if (auth.isFailure) {
            return Result.failure(auth.exceptionOrNull()!!)
        }
        val pending = pendingApprovals.remove(requestId)
            ?: return Result.failure(IllegalArgumentException("No pending change found for requestId=$requestId"))

        val stages = pending.report.stagesExecuted.toMutableList()
        val finalReport = applyAndVersion(
            request = pending.request,
            artifact = pending.artifact,
            executedStages = stages,
            initialBugs = pending.report.bugsFoundBeforeFix,
            autoFixed = pending.report.autoFixApplied,
            remainingBugs = pending.report.bugsRemainingAfterFix,
            securityReview = pending.report.securityReview!!,
            buildVerification = pending.report.buildVerification!!
        )
        return Result.success(finalReport)
    }

    private fun applyAndVersion(
        request: EngineeringRequest,
        artifact: CodeArtifact,
        executedStages: MutableList<CycleStage>,
        initialBugs: List<DetectedBug>,
        autoFixed: Boolean,
        remainingBugs: List<DetectedBug>,
        securityReview: SecurityReviewResult,
        buildVerification: BuildVerificationResult
    ): EngineeringReport {
        val workspace = appWorkspaces.getOrPut(request.appId) { mutableMapOf() }
        val nextVersion = (workspace[artifact.path]?.version ?: 0) + 1
        val finalArtifact = artifact.copy(version = nextVersion)
        workspace[artifact.path] = finalArtifact

        _currentStage.value = CycleStage.APPLY
        executedStages.add(CycleStage.APPLY)
        versionControlEngine.recordAudit(
            AuditLogEntry(
                actorRole = request.requesterRole,
                stage = CycleStage.APPLY,
                action = "APPLY_TO_WORKSPACE",
                details = "Applied ${artifact.path} v$nextVersion",
                success = true
            )
        )

        val snapshot = versionControlEngine.commitSnapshot(
            appId = request.appId,
            description = "Applied ${artifact.path}: ${request.prompt.take(60)}",
            artifacts = workspace
        )
        _currentStage.value = CycleStage.VERSION
        executedStages.add(CycleStage.VERSION)
        versionControlEngine.recordAudit(
            AuditLogEntry(
                actorRole = request.requesterRole,
                stage = CycleStage.VERSION,
                action = "COMMIT_VERSION",
                details = "Snapshot ${snapshot.versionId} committed.",
                success = true
            )
        )

        return EngineeringReport(
            appId = request.appId,
            finalStage = CycleStage.VERSION,
            stagesExecuted = executedStages,
            generatedArtifact = finalArtifact,
            bugsFoundBeforeFix = initialBugs,
            autoFixApplied = autoFixed,
            bugsRemainingAfterFix = remainingBugs,
            securityReview = securityReview,
            buildVerification = buildVerification,
            requiresAdminApproval = false,
            appliedVersionId = snapshot.versionId,
            summary = "Applied ${artifact.path} (${snapshot.versionId}). AutoFix=$autoFixed, Security=Approved."
        )
    }

    fun rollbackLastChange(
        appId: String,
        actorRole: AccessRole,
        serverToken: String
    ): Result<VersionSnapshot> {
        val auth = serverPolicyVerifier.authorizeAdminApproval(actorRole, serverToken)
        if (auth.isFailure) {
            versionControlEngine.recordAudit(
                AuditLogEntry(
                    actorRole = actorRole,
                    stage = CycleStage.REJECTED,
                    action = "ROLLBACK_DENIED",
                    details = auth.exceptionOrNull()?.message ?: "Denied",
                    success = false
                )
            )
            return Result.failure(auth.exceptionOrNull()!!)
        }
        val workspace = appWorkspaces.getOrPut(appId) { mutableMapOf() }
        val result = rollbackEngine.rollbackToPreviousHealthyVersion(appId, versionControlEngine, workspace)
        result.onSuccess { snap ->
            _currentStage.value = CycleStage.ROLLED_BACK
            versionControlEngine.recordAudit(
                AuditLogEntry(
                    actorRole = actorRole,
                    stage = CycleStage.ROLLED_BACK,
                    action = "ROLLBACK_EXECUTED",
                    details = "Rolled back $appId workspace to ${snap.versionId}",
                    success = true
                )
            )
        }
        return result
    }

    private fun abortedReport(
        request: EngineeringRequest,
        stages: List<CycleStage>,
        finalStage: CycleStage = CycleStage.ABORTED,
        summary: String = "Operation aborted."
    ) = EngineeringReport(
        appId = request.appId,
        finalStage = finalStage,
        stagesExecuted = stages,
        generatedArtifact = null,
        bugsFoundBeforeFix = emptyList(),
        autoFixApplied = false,
        bugsRemainingAfterFix = emptyList(),
        securityReview = null,
        buildVerification = null,
        requiresAdminApproval = false,
        appliedVersionId = null,
        summary = summary
    )
}
