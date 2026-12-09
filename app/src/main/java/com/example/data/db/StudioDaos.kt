package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.MediaAsset
import com.example.data.model.ScriptScene
import com.example.data.model.StoryCharacter
import com.example.data.model.StudioProject
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun getAllProjects(): Flow<List<StudioProject>>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    suspend fun getProjectById(id: Long): StudioProject?

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    fun getProjectByIdFlow(id: Long): Flow<StudioProject?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: StudioProject): Long

    @Update
    suspend fun updateProject(project: StudioProject)

    @Delete
    suspend fun deleteProject(project: StudioProject)
}

@Dao
interface SceneDao {
    @Query("SELECT * FROM scenes WHERE projectId = :projectId ORDER BY sceneNumber ASC")
    fun getScenesForProject(projectId: Long): Flow<List<ScriptScene>>

    @Query("SELECT * FROM scenes WHERE id = :sceneId LIMIT 1")
    suspend fun getSceneById(sceneId: Long): ScriptScene?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScene(scene: ScriptScene): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScenes(scenes: List<ScriptScene>)

    @Update
    suspend fun updateScene(scene: ScriptScene)

    @Delete
    suspend fun deleteScene(scene: ScriptScene)

    @Query("DELETE FROM scenes WHERE projectId = :projectId")
    suspend fun deleteAllScenesForProject(projectId: Long)
}

@Dao
interface CharacterDao {
    @Query("SELECT * FROM characters WHERE projectId = :projectId ORDER BY id ASC")
    fun getCharactersForProject(projectId: Long): Flow<List<StoryCharacter>>

    @Query("SELECT * FROM characters WHERE id = :id LIMIT 1")
    suspend fun getCharacterById(id: Long): StoryCharacter?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacter(character: StoryCharacter): Long

    @Update
    suspend fun updateCharacter(character: StoryCharacter)

    @Delete
    suspend fun deleteCharacter(character: StoryCharacter)
}

@Dao
interface MediaAssetDao {
    @Query("SELECT * FROM media_assets WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun getAssetsForProject(projectId: Long): Flow<List<MediaAsset>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAsset(asset: MediaAsset): Long

    @Delete
    suspend fun deleteAsset(asset: MediaAsset)
}

@Dao
interface MediaJobDao {
    @Query("SELECT * FROM media_jobs WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun getJobsForProject(projectId: Long): Flow<List<com.example.data.model.MediaJob>>

    @Query("SELECT * FROM media_jobs WHERE id = :jobId LIMIT 1")
    suspend fun getJobById(jobId: Long): com.example.data.model.MediaJob?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: com.example.data.model.MediaJob): Long

    @Update
    suspend fun updateJob(job: com.example.data.model.MediaJob)

    @Delete
    suspend fun deleteJob(job: com.example.data.model.MediaJob)
}

@Dao
interface StoryboardShotDao {
    @Query("SELECT * FROM storyboard_shots WHERE projectId = :projectId ORDER BY orderIndex ASC, shotNumber ASC")
    fun getShotsForProject(projectId: Long): Flow<List<com.example.data.model.StoryboardShot>>

    @Query("SELECT * FROM storyboard_shots WHERE sceneId = :sceneId ORDER BY orderIndex ASC, shotNumber ASC")
    fun getShotsForScene(sceneId: Long): Flow<List<com.example.data.model.StoryboardShot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShot(shot: com.example.data.model.StoryboardShot): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShots(shots: List<com.example.data.model.StoryboardShot>)

    @Update
    suspend fun updateShot(shot: com.example.data.model.StoryboardShot)

    @Delete
    suspend fun deleteShot(shot: com.example.data.model.StoryboardShot)
}

