package sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.converter.Converters
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.dao.QuizDao
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuestionAnswerEntity
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultEntity

@Database(
    entities = [
        QuizResultEntity::class,
        QuestionAnswerEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class QuizDatabase : RoomDatabase() {
    abstract fun quizDao(): QuizDao
}
