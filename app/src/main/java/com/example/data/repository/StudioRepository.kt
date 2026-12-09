package com.example.data.repository

import com.example.data.db.CharacterDao
import com.example.data.db.MediaAssetDao
import com.example.data.db.ProjectDao
import com.example.data.db.SceneDao
import com.example.data.model.MediaAsset
import com.example.data.model.ScriptScene
import com.example.data.model.StoryCharacter
import com.example.data.model.StudioProject
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

import com.example.data.db.MediaJobDao
import com.example.data.db.StoryboardShotDao
import com.example.data.model.MediaJob
import com.example.data.model.StoryboardShot

class StudioRepository(
    private val projectDao: ProjectDao,
    private val sceneDao: SceneDao,
    private val characterDao: CharacterDao,
    private val mediaAssetDao: MediaAssetDao,
    private val mediaJobDao: MediaJobDao,
    private val storyboardShotDao: StoryboardShotDao
) {
    val allProjects: Flow<List<StudioProject>> = projectDao.getAllProjects()

    fun getProjectByIdFlow(id: Long): Flow<StudioProject?> = projectDao.getProjectByIdFlow(id)

    suspend fun getProjectById(id: Long): StudioProject? = projectDao.getProjectById(id)

    fun getScenesForProject(projectId: Long): Flow<List<ScriptScene>> =
        sceneDao.getScenesForProject(projectId)

    fun getCharactersForProject(projectId: Long): Flow<List<StoryCharacter>> =
        characterDao.getCharactersForProject(projectId)

    fun getAssetsForProject(projectId: Long): Flow<List<MediaAsset>> =
        mediaAssetDao.getAssetsForProject(projectId)

    fun getJobsForProject(projectId: Long): Flow<List<MediaJob>> =
        mediaJobDao.getJobsForProject(projectId)

    fun getShotsForProject(projectId: Long): Flow<List<StoryboardShot>> =
        storyboardShotDao.getShotsForProject(projectId)

    suspend fun insertShot(shot: StoryboardShot): Long = storyboardShotDao.insertShot(shot)
    suspend fun updateShot(shot: StoryboardShot) = storyboardShotDao.updateShot(shot)
    suspend fun deleteShot(shot: StoryboardShot) = storyboardShotDao.deleteShot(shot)

    suspend fun insertJob(job: MediaJob): Long = mediaJobDao.insertJob(job)
    suspend fun updateJob(job: MediaJob) = mediaJobDao.updateJob(job)
    suspend fun deleteJob(job: MediaJob) = mediaJobDao.deleteJob(job)

    suspend fun createProject(project: StudioProject): Long {
        return projectDao.insertProject(project)
    }

    suspend fun updateProject(project: StudioProject) {
        projectDao.updateProject(project.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteProject(project: StudioProject) {
        projectDao.deleteProject(project)
    }

    suspend fun insertScene(scene: ScriptScene): Long {
        return sceneDao.insertScene(scene)
    }

    suspend fun updateScene(scene: ScriptScene) {
        sceneDao.updateScene(scene)
    }

    suspend fun deleteScene(scene: ScriptScene) {
        sceneDao.deleteScene(scene)
    }

    suspend fun insertCharacter(character: StoryCharacter): Long {
        return characterDao.insertCharacter(character)
    }

    suspend fun updateCharacter(character: StoryCharacter) {
        characterDao.updateCharacter(character)
    }

    suspend fun deleteCharacter(character: StoryCharacter) {
        characterDao.deleteCharacter(character)
    }

    suspend fun insertMediaAsset(asset: MediaAsset): Long {
        return mediaAssetDao.insertAsset(asset)
    }

    suspend fun deleteMediaAsset(asset: MediaAsset) {
        mediaAssetDao.deleteAsset(asset)
    }

    // Export Formats
    fun exportScreenplayText(project: StudioProject, scenes: List<ScriptScene>): String {
        val builder = StringBuilder()
        builder.append("====================================================\n")
        builder.append("AFRINA CREATIVE STUDIO - PRODUCTION SCRIPT\n")
        builder.append("TITLE: ${project.title} (${project.titleFa})\n")
        builder.append("GENRE: ${project.genre} | FORMAT: ${project.format}\n")
        builder.append("TONE: ${project.tone}\n")
        builder.append("====================================================\n\n")

        builder.append("LOGLINE:\n${project.logline}\n\n")
        builder.append("SYNOPSIS:\n${project.synopsis}\n\n")
        builder.append("====================================================\n")
        builder.append("SCENES AND SCREENPLAY\n")
        builder.append("====================================================\n\n")

        scenes.forEach { scene ->
            builder.append("SCENE ${scene.sceneNumber}: ${scene.heading}\n")
            builder.append("----------------------------------------------------\n")
            builder.append("[DIRECTOR: ${scene.cameraAngle} | Motion: ${scene.cameraMotion}]\n")
            builder.append("[LIGHTING: ${scene.lightingStyle} | Mood: ${scene.mood}]\n\n")
            builder.append("ACTION:\n${scene.actionDescription}\n\n")
            builder.append("DIALOGUE:\n${scene.dialogueText}\n\n")
            builder.append("PROMPT FOR AI ENGINE:\n${scene.visualPrompt}\n\n")
            builder.append("AUDIO & SFX NOTES:\n${scene.audioSfxNotes}\n\n")
            builder.append("****************************************************\n\n")
        }

        builder.append("Generated by AFRINA AI ECOSYSTEM • Studio Engine V1.0\n")
        return builder.toString()
    }

    fun exportProjectJson(
        project: StudioProject,
        scenes: List<ScriptScene>,
        characters: List<StoryCharacter>
    ): String {
        val root = JSONObject()
        root.put("studio", "AFRINA CREATIVE STUDIO")
        root.put("version", "1.0")

        val projObj = JSONObject()
        projObj.put("id", project.id)
        projObj.put("title", project.title)
        projObj.put("titleFa", project.titleFa)
        projObj.put("genre", project.genre)
        projObj.put("format", project.format)
        projObj.put("logline", project.logline)
        projObj.put("synopsis", project.synopsis)
        projObj.put("tone", project.tone)
        root.put("project", projObj)

        val charArr = JSONArray()
        characters.forEach { char ->
            val c = JSONObject()
            c.put("name", char.name)
            c.put("nameFa", char.nameFa)
            c.put("role", char.role)
            c.put("gender", char.gender)
            c.put("wardrobe", char.wardrobeStyle)
            c.put("continuityPrompt", char.continuityPrompt)
            charArr.put(c)
        }
        root.put("characters", charArr)

        val sceneArr = JSONArray()
        scenes.forEach { sc ->
            val s = JSONObject()
            s.put("sceneNumber", sc.sceneNumber)
            s.put("heading", sc.heading)
            s.put("action", sc.actionDescription)
            s.put("dialogue", sc.dialogueText)
            s.put("cameraAngle", sc.cameraAngle)
            s.put("cameraMotion", sc.cameraMotion)
            s.put("visualPrompt", sc.visualPrompt)
            sceneArr.put(s)
        }
        root.put("scenes", sceneArr)

        return root.toString(2)
    }
}
