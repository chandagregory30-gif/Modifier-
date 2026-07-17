package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// ==========================================
// ENTITIES
// ==========================================

@Entity(tableName = "lessons")
data class Lesson(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subject: String, // "Music", "Biology", "Civics", "History"
    val grade: String,   // "Grade 10", "Grade 11", "Grade 12"
    val chapter: String, // e.g. "Chapter 4.1"
    val description: String,
    val content: String, // Reading content
    val audioFileName: String, // synthetic tone song or narration title
    val duration: String,     // e.g. "2:15"
    val isFeatured: Boolean = false,
    val isBookmarked: Boolean = false,
    val isCompleted: Boolean = false
)

@Entity(tableName = "quiz_questions")
data class QuizQuestion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String,
    val grade: String,
    val question: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOption: Int, // 1 for A, 2 for B, 3 for C, 4 for D
    val explanation: String
)

@Entity(tableName = "quiz_scores")
data class QuizScore(
    @PrimaryKey val subjectAndGrade: String, // "Music_Grade_10", etc.
    val subject: String,
    val grade: String,
    val highScore: Int,
    val totalQuestions: Int,
    val lastAttemptTimestamp: Long
)

@Entity(tableName = "user_pdfs")
data class UserPdf(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val uriString: String,
    val localFilePath: String,
    val dateAdded: Long,
    val fileSize: String,
    val keyPoints: String? = null,
    val quizQuestionsJson: String? = null
)

@Entity(tableName = "music_tracks")
data class MusicTrack(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val artist: String = "Syllabus Track",
    val duration: String = "2:30",
    val sourcePath: String, // file URI or synth identifier
    val isSynced: Boolean = false, // True if preloaded/synced, False if imported
    val isFavorite: Boolean = false
)

// ==========================================
// DAOS
// ==========================================

@Dao
interface LessonDao {
    @Query("SELECT * FROM lessons")
    fun getAllLessons(): Flow<List<Lesson>>

    @Query("SELECT * FROM lessons WHERE id = :id")
    fun getLessonById(id: Int): Flow<Lesson?>

    @Query("SELECT * FROM lessons WHERE isFeatured = 1 LIMIT 1")
    fun getFeaturedLesson(): Flow<Lesson?>

    @Query("SELECT * FROM lessons WHERE isBookmarked = 1")
    fun getBookmarkedLessons(): Flow<List<Lesson>>

    @Query("SELECT * FROM lessons WHERE subject = :subject")
    fun getLessonsBySubject(subject: String): Flow<List<Lesson>>

    @Update
    suspend fun updateLesson(lesson: Lesson)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<Lesson>)
}

@Dao
interface QuizDao {
    @Query("SELECT * FROM quiz_questions WHERE subject = :subject AND grade = :grade")
    fun getQuestions(subject: String, grade: String): Flow<List<QuizQuestion>>

    @Query("SELECT * FROM quiz_questions")
    suspend fun getAllQuestionsRaw(): List<QuizQuestion>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuizQuestion>)

    @Query("SELECT * FROM quiz_scores")
    fun getAllScores(): Flow<List<QuizScore>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveScore(score: QuizScore)
}

@Dao
interface UserPdfDao {
    @Query("SELECT * FROM user_pdfs ORDER BY dateAdded DESC")
    fun getAllPdfs(): Flow<List<UserPdf>>

    @Query("SELECT * FROM user_pdfs WHERE id = :id")
    fun getPdfById(id: Int): Flow<UserPdf?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPdf(pdf: UserPdf): Long

    @Update
    suspend fun updatePdf(pdf: UserPdf)

    @Query("DELETE FROM user_pdfs WHERE id = :id")
    suspend fun deletePdfById(id: Int)
}

@Dao
interface MusicTrackDao {
    @Query("SELECT * FROM music_tracks ORDER BY id ASC")
    fun getAllSongs(): Flow<List<MusicTrack>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongs(songs: List<MusicTrack>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(song: MusicTrack): Long

    @Query("DELETE FROM music_tracks WHERE id = :id")
    suspend fun deleteSongById(id: Int)

    @Query("DELETE FROM music_tracks WHERE isSynced = 1")
    suspend fun deleteSyncedSongs()
}

// ==========================================
// DATABASE
// ==========================================

@Database(entities = [Lesson::class, QuizQuestion::class, QuizScore::class, UserPdf::class, MusicTrack::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lessonDao(): LessonDao
    abstract fun quizDao(): QuizDao
    abstract fun userPdfDao(): UserPdfDao
    abstract fun musicTrackDao(): MusicTrackDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "modifier_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
