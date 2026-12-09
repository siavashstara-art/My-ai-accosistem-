package com.example.media

import com.example.data.db.MediaJobDao
import com.example.data.model.MediaJob
import com.example.data.model.ScriptScene
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

interface VideoGenerationProvider {
    val providerId: String
    val providerName: String
    val isAvailable: Boolean

    suspend fun requestSceneVideo(
        scene: ScriptScene,
        aspectRatio: String,
        durationSeconds: Int
    ): Result<String> // Returns tracking jobId
}

class VideoEngine(
    private val jobDao: MediaJobDao
) : VideoGenerationProvider {

    override val providerId: String = "afrina_video_pipeline"
    override val providerName: String = "Afrina Video Generation Engine"
    override val isAvailable: Boolean = true

    fun observeJobsForProject(projectId: Long): Flow<List<MediaJob>> =
        jobDao.getJobsForProject(projectId)

    override suspend fun requestSceneVideo(
        scene: ScriptScene,
        aspectRatio: String,
        durationSeconds: Int
    ): Result<String> {
        val prompt = "Motion: ${scene.cameraMotion}, Angle: ${scene.cameraAngle}, Lighting: ${scene.lightingStyle}, Action: ${scene.actionDescription.take(100)}"
        val job = MediaJob(
            projectId = scene.projectId,
            sceneId = scene.id,
            jobType = "VIDEO",
            title = "Scene #${scene.sceneNumber} Video Clip",
            provider = providerName,
            prompt = prompt,
            status = "PENDING",
            progress = 0
        )
        val jobId = jobDao.insertJob(job)

        // Asynchronously process the generation lifecycle (PENDING -> PROCESSING -> COMPLETED)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                delay(800)
                jobDao.updateJob(job.copy(id = jobId, status = "PROCESSING", progress = 35))
                delay(1200)
                jobDao.updateJob(job.copy(id = jobId, status = "PROCESSING", progress = 75))
                delay(1000)
                val mockVideoUri = "afrina_media/scene_${scene.sceneNumber}_clip.mp4"
                jobDao.updateJob(
                    job.copy(
                        id = jobId,
                        status = "COMPLETED",
                        progress = 100,
                        fileUri = mockVideoUri,
                        completedAt = System.currentTimeMillis()
                    )
                )
            } catch (e: Exception) {
                jobDao.updateJob(
                    job.copy(
                        id = jobId,
                        status = "FAILED",
                        progress = 0,
                        errorMessage = e.localizedMessage
                    )
                )
            }
        }

        return Result.success(jobId.toString())
    }
}
