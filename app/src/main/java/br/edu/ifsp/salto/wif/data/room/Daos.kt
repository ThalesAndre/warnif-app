package br.edu.ifsp.salto.wif.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TurmaDao {
    @Query("SELECT * FROM turmas ORDER BY ano_ingresso ASC, name ASC")
    fun getTurmasFlow(): Flow<List<TurmaEntity>>

    @Query("SELECT * FROM turmas ORDER BY ano_ingresso ASC, name ASC")
    suspend fun getTurmasSync(): List<TurmaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTurma(turma: TurmaEntity): Long

    @Update
    suspend fun updateTurma(turma: TurmaEntity)

    @Query("UPDATE users SET turma_name = :newTurmaName WHERE turma_id = :turmaId")
    suspend fun updateUsersTurmaName(turmaId: Long, newTurmaName: String)
}

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY name ASC")
    fun getUsersFlow(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users ORDER BY name ASC")
    suspend fun getUsersSync(): List<UserEntity>

    @Query("SELECT * FROM users WHERE LOWER(prontuario) = LOWER(:prontuario) LIMIT 1")
    suspend fun getUserByProntuario(prontuario: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)
}

@Dao
interface NoticeDao {
    @Query("SELECT * FROM notices ORDER BY published_at_millis DESC, id DESC")
    fun getNoticesFlow(): Flow<List<NoticeEntity>>

    @Query("SELECT * FROM notices ORDER BY published_at_millis DESC, id DESC")
    suspend fun getNoticesSync(): List<NoticeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: NoticeEntity): Long

    @Update
    suspend fun updateNotice(notice: NoticeEntity)

    @Query("DELETE FROM notices WHERE id = :id")
    suspend fun deleteNoticeById(id: Long)

    @Query("DELETE FROM notice_reads WHERE notice_id = :noticeId")
    suspend fun deleteNoticeReadsByNoticeId(noticeId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNoticeRead(read: NoticeReadEntity)

    @Query("SELECT * FROM notice_reads")
    fun getNoticeReadsFlow(): Flow<List<NoticeReadEntity>>

    @Query("SELECT * FROM notice_reads")
    suspend fun getNoticeReadsSync(): List<NoticeReadEntity>
}

@Dao
interface GradeDao {
    @Query("SELECT * FROM grades ORDER BY semester_label DESC, discipline_name ASC")
    fun getGradesFlow(): Flow<List<DisciplineGradeEntity>>

    @Query("SELECT * FROM grades ORDER BY semester_label DESC, discipline_name ASC")
    suspend fun getGradesSync(): List<DisciplineGradeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrades(grades: List<DisciplineGradeEntity>)
}
