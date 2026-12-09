package com.example.ai.engineer

import java.util.UUID

enum class AccessRole(val labelEn: String, val labelFa: String) {
    MASTER("MASTER (Full Core & Studio Control)", "نسخه مادر (دسترسی کامل)"),
    CLONE("CLONE (Product Customization Only)", "نسخه همزاد (محدود)"),
    DEVELOPER("DEVELOPER (Scoped Plugin Access)", "توسعه‌دهنده (مجوزمحور)")
}

enum class CycleStage {
    IDLE,
    REQUEST,
    ANALYZE,
    PLAN,
    GENERATE_CODE,
    SANDBOX,
    TEST,
    DEBUG,
    RETEST,
    REVIEW,
    APPROVAL,
    APPLY,
    VERSION,
    REJECTED,
    ROLLED_BACK,
    ABORTED
}

enum class BugCategory {
    SYNTAX,
    COMPILE,
    RUNTIME,
    LOGICAL,
    SECURITY
}

data class CodeArtifact(
    val path: String,
    val content: String,
    val language: String = "kotlin",
    val version: Int = 1,
    val isCoreFile: Boolean = false
)

data class CodeAnalysisReport(
    val filePath: String,
    val packageName: String,
    val declaredTypes: List<String>,
    val functions: List<String>,
    val lineCount: Int,
    val braceBalance: Int,
    val parenBalance: Int
)

data class DetectedBug(
    val id: String = UUID.randomUUID().toString().take(8),
    val category: BugCategory,
    val lineNumber: Int,
    val description: String,
    val rootCause: String,
    val severity: String // "CRITICAL", "HIGH", "MEDIUM"
)

data class PatchProposal(
    val targetPath: String,
    val originalContent: String,
    val patchedContent: String,
    val fixedBugIds: List<String>,
    val summary: String
)

data class SandboxTestCase(
    val name: String,
    val passed: Boolean,
    val message: String
)

data class SandboxResult(
    val artifactPath: String,
    val isolated: Boolean = true,
    val analysis: CodeAnalysisReport,
    val detectedBugs: List<DetectedBug>,
    val testCases: List<SandboxTestCase>,
    val allPassed: Boolean
)

data class SecurityReviewResult(
    val approved: Boolean,
    val violations: List<String>,
    val checkedRules: List<String>
)

data class BuildVerificationResult(
    val verifiedInSandbox: Boolean,
    val remoteCiBuildRequiredForApk: Boolean,
    val summary: String
)

data class VersionSnapshot(
    val versionId: String,
    val appId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val description: String,
    val artifacts: Map<String, CodeArtifact>
)

data class AuditLogEntry(
    val id: String = UUID.randomUUID().toString().take(8),
    val timestamp: Long = System.currentTimeMillis(),
    val actorRole: AccessRole,
    val stage: CycleStage,
    val action: String,
    val details: String,
    val success: Boolean
)

data class EngineeringRequest(
    val appId: String = "com.afrina.creativestudio",
    val requesterRole: AccessRole,
    val serverAuthToken: String,
    val targetFilePath: String,
    val prompt: String,
    val isCoreModification: Boolean = false,
    val injectedCodeForSandboxTest: String? = null
)

data class EngineeringReport(
    val requestId: String = UUID.randomUUID().toString().take(8),
    val appId: String,
    val finalStage: CycleStage,
    val stagesExecuted: List<CycleStage>,
    val generatedArtifact: CodeArtifact?,
    val bugsFoundBeforeFix: List<DetectedBug>,
    val autoFixApplied: Boolean,
    val bugsRemainingAfterFix: List<DetectedBug>,
    val securityReview: SecurityReviewResult?,
    val buildVerification: BuildVerificationResult?,
    val requiresAdminApproval: Boolean,
    val appliedVersionId: String?,
    val summary: String
)
