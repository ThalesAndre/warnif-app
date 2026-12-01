package br.edu.ifsp.salto.wif.data

import android.content.ContentValues
import android.content.Context
import br.edu.ifsp.salto.wif.domain.java.SuapCredentialsValidator
import br.edu.ifsp.salto.wif.domain.model.DisciplineGrade
import br.edu.ifsp.salto.wif.domain.model.DisciplineStatus
import br.edu.ifsp.salto.wif.domain.model.Notice
import br.edu.ifsp.salto.wif.domain.model.NoticeCategory
import br.edu.ifsp.salto.wif.domain.model.NoticeStatus
import br.edu.ifsp.salto.wif.domain.model.Turma
import br.edu.ifsp.salto.wif.domain.model.TurmaStatus
import br.edu.ifsp.salto.wif.domain.model.UserRole
import br.edu.ifsp.salto.wif.domain.model.UserStatus
import br.edu.ifsp.salto.wif.domain.model.WifUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Repositório central do WIF - WarnIF.
 * Expõe fluxos reativos de turmas, usuários, avisos e histórico acadêmico sobre SQLite.
 */
class WifRepository(context: Context) {

    private val dbHelper = WifDatabaseHelper(context.applicationContext)

    private val _turmas = MutableStateFlow<List<Turma>>(emptyList())
    val turmas: StateFlow<List<Turma>> = _turmas.asStateFlow()

    private val _users = MutableStateFlow<List<WifUser>>(emptyList())
    val users: StateFlow<List<WifUser>> = _users.asStateFlow()

    private val _notices = MutableStateFlow<List<Notice>>(emptyList())
    val notices: StateFlow<List<Notice>> = _notices.asStateFlow()

    private val _grades = MutableStateFlow<List<DisciplineGrade>>(emptyList())
    val grades: StateFlow<List<DisciplineGrade>> = _grades.asStateFlow()

    private var activeUserIdForReads: Long? = null

    init {
        refreshAll(null)
    }

    fun refreshAll(currentUserId: Long? = activeUserIdForReads) {
        activeUserIdForReads = currentUserId
        _turmas.value = loadTurmas()
        _users.value = loadUsers()
        _notices.value = loadNotices(currentUserId)
        _grades.value = loadGrades()
    }

    fun authenticate(prontuarioRaw: String, password: String): WifUser? {
        val normalized = SuapCredentialsValidator.normalizeProntuario(prontuarioRaw)
        val user = loadUsers().firstOrNull {
            it.prontuario.equals(normalized, ignoreCase = true) &&
                it.password == password &&
                it.status == UserStatus.ATIVO
        }
        if (user != null) {
            refreshAll(user.id)
        }
        return user
    }

    fun markNoticeAsRead(noticeId: Long, userId: Long) {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("notice_id", noticeId)
            put("user_id", userId)
            put("read_at_millis", System.currentTimeMillis())
        }
        db.insertWithOnConflict("notice_reads", null, cv, android.database.sqlite.SQLiteDatabase.CONFLICT_IGNORE)
        refreshAll(userId)
    }

    fun saveNotice(notice: Notice): Long {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("title", notice.title.trim())
            put("message", notice.message.trim())
            put("category", notice.category.name)
            put("author_id", notice.authorId)
            put("author_name", notice.authorName)
            put("author_role_label", notice.authorRoleLabel)
            if (notice.targetTurmaId != null) put("target_turma_id", notice.targetTurmaId) else putNull("target_turma_id")
            put("target_label", notice.targetLabel)
            if (!notice.subjectName.isNullOrBlank()) put("subject_name", notice.subjectName.trim()) else putNull("subject_name")
            if (!notice.eventDateLabel.isNullOrBlank()) put("event_date_label", notice.eventDateLabel.trim()) else putNull("event_date_label")
            if (!notice.eventTimeLabel.isNullOrBlank()) put("event_time_label", notice.eventTimeLabel.trim()) else putNull("event_time_label")
            if (!notice.attachmentName.isNullOrBlank()) put("attachment_name", notice.attachmentName) else putNull("attachment_name")
            if (!notice.attachmentUri.isNullOrBlank()) put("attachment_uri", notice.attachmentUri) else putNull("attachment_uri")
            if (notice.attachmentSizeBytes != null) put("attachment_size_bytes", notice.attachmentSizeBytes) else putNull("attachment_size_bytes")
            put("notify_recipients", if (notice.notifyRecipients) 1 else 0)
            put("status", notice.status.name)
            put("published_at_millis", notice.publishedAtMillis)
            put("base_read_count", notice.readCount)
            put("total_recipients", notice.totalRecipients)
        }

        val id = if (notice.id > 0L) {
            db.update("notices", cv, "id = ?", arrayOf(notice.id.toString()))
            notice.id
        } else {
            db.insert("notices", null, cv)
        }
        refreshAll()
        return id
    }

    fun deleteNotice(noticeId: Long) {
        val db = dbHelper.writableDatabase
        db.delete("notice_reads", "notice_id = ?", arrayOf(noticeId.toString()))
        db.delete("notices", "id = ?", arrayOf(noticeId.toString()))
        refreshAll()
    }

    fun saveTurma(turma: Turma): Long {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("name", turma.name.trim())
            put("course", turma.course.trim())
            put("semestre", turma.semestre)
            put("turno", turma.turno)
            put("ano_ingresso", turma.anoIngresso)
            put("status", turma.status.name)
            put("student_count", turma.studentCount)
        }
        val id = if (turma.id > 0L) {
            db.update("turmas", cv, "id = ?", arrayOf(turma.id.toString()))
            // Atualiza também referências textuais nos usuários vinculados
            val userUpdate = ContentValues().apply {
                put("turma_name", turma.name.trim())
            }
            db.update("users", userUpdate, "turma_id = ?", arrayOf(turma.id.toString()))
            turma.id
        } else {
            db.insert("turmas", null, cv)
        }
        refreshAll()
        return id
    }

    fun saveUser(user: WifUser): Result<Long> {
        val db = dbHelper.writableDatabase
        val normalizedProntuario = SuapCredentialsValidator.normalizeProntuario(user.prontuario)
        val duplicate = loadUsers().any {
            it.prontuario.equals(normalizedProntuario, ignoreCase = true) && it.id != user.id
        }
        if (duplicate) {
            return Result.failure(IllegalArgumentException("Já existe um usuário com o prontuário $normalizedProntuario."))
        }

        val cv = ContentValues().apply {
            put("name", user.name.trim())
            put("prontuario", normalizedProntuario)
            put("email", user.email.trim())
            put("password", user.password)
            put("role", user.role.name)
            put("course", user.course.trim())
            if (user.turmaId != null) put("turma_id", user.turmaId) else putNull("turma_id")
            if (user.turmaName != null) put("turma_name", user.turmaName) else putNull("turma_name")
            if (user.ingressoAno != null) put("ingresso_ano", user.ingressoAno) else putNull("ingresso_ano")
            if (user.turno != null) put("turno", user.turno) else putNull("turno")
            put("status", user.status.name)
        }

        val id = if (user.id > 0L) {
            db.update("users", cv, "id = ?", arrayOf(user.id.toString()))
            user.id
        } else {
            db.insert("users", null, cv)
        }
        refreshAll()
        return Result.success(id)
    }

    private fun loadTurmas(): List<Turma> {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<Turma>()
        db.rawQuery(
            "SELECT id, name, course, semestre, turno, ano_ingresso, status, student_count FROM turmas ORDER BY ano_ingresso ASC, name ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list += Turma(
                    id = cursor.getLong(0),
                    name = cursor.getString(1),
                    course = cursor.getString(2),
                    semestre = cursor.getString(3),
                    turno = cursor.getString(4),
                    anoIngresso = cursor.getInt(5),
                    status = TurmaStatus.fromNameOrDefault(cursor.getString(6)),
                    studentCount = cursor.getInt(7)
                )
            }
        }
        return list
    }

    private fun loadUsers(): List<WifUser> {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<WifUser>()
        db.rawQuery(
            "SELECT id, name, prontuario, email, password, role, course, turma_id, turma_name, ingresso_ano, turno, status FROM users ORDER BY name ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list += WifUser(
                    id = cursor.getLong(0),
                    name = cursor.getString(1),
                    prontuario = cursor.getString(2),
                    email = cursor.getString(3),
                    password = cursor.getString(4),
                    role = UserRole.fromNameOrDefault(cursor.getString(5)),
                    course = cursor.getString(6),
                    turmaId = if (cursor.isNull(7)) null else cursor.getLong(7),
                    turmaName = if (cursor.isNull(8)) null else cursor.getString(8),
                    ingressoAno = if (cursor.isNull(9)) null else cursor.getInt(9),
                    turno = if (cursor.isNull(10)) null else cursor.getString(10),
                    status = UserStatus.fromNameOrDefault(cursor.getString(11))
                )
            }
        }
        return list
    }

    private fun loadNotices(currentUserId: Long?): List<Notice> {
        val db = dbHelper.readableDatabase
        val readNoticeIds = mutableSetOf<Long>()
        val extraReadCounts = mutableMapOf<Long, Int>()

        db.rawQuery("SELECT notice_id, user_id FROM notice_reads", null).use { rc ->
            while (rc.moveToNext()) {
                val nId = rc.getLong(0)
                val uId = rc.getLong(1)
                extraReadCounts[nId] = (extraReadCounts[nId] ?: 0) + 1
                if (currentUserId != null && uId == currentUserId) {
                    readNoticeIds += nId
                }
            }
        }

        val list = mutableListOf<Notice>()
        db.rawQuery(
            """
            SELECT id, title, message, category, author_id, author_name, author_role_label,
                   target_turma_id, target_label, subject_name, event_date_label, event_time_label,
                   attachment_name, attachment_uri, attachment_size_bytes, notify_recipients,
                   status, published_at_millis, base_read_count, total_recipients
            FROM notices
            ORDER BY published_at_millis DESC, id DESC
            """.trimIndent(),
            null
        ).use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                val baseReads = c.getInt(18)
                val totalRec = c.getInt(19)
                val dynamicReads = (baseReads + (extraReadCounts[id] ?: 0)).coerceAtMost(totalRec)
                list += Notice(
                    id = id,
                    title = c.getString(1),
                    message = c.getString(2),
                    category = NoticeCategory.fromNameOrDefault(c.getString(3)),
                    authorId = c.getLong(4),
                    authorName = c.getString(5),
                    authorRoleLabel = c.getString(6),
                    targetTurmaId = if (c.isNull(7)) null else c.getLong(7),
                    targetLabel = c.getString(8),
                    subjectName = if (c.isNull(9)) null else c.getString(9),
                    eventDateLabel = if (c.isNull(10)) null else c.getString(10),
                    eventTimeLabel = if (c.isNull(11)) null else c.getString(11),
                    attachmentName = if (c.isNull(12)) null else c.getString(12),
                    attachmentUri = if (c.isNull(13)) null else c.getString(13),
                    attachmentSizeBytes = if (c.isNull(14)) null else c.getLong(14),
                    notifyRecipients = c.getInt(15) == 1,
                    status = NoticeStatus.fromNameOrDefault(c.getString(16)),
                    publishedAtMillis = c.getLong(17),
                    readCount = dynamicReads,
                    totalRecipients = totalRec,
                    isReadByCurrentUser = id in readNoticeIds
                )
            }
        }
        return list
    }

    private fun loadGrades(): List<DisciplineGrade> {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<DisciplineGrade>()
        db.rawQuery(
            "SELECT id, student_prontuario, semester_label, discipline_name, teacher_name, grade, attendance_percent, status FROM grades ORDER BY semester_label DESC, discipline_name ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list += DisciplineGrade(
                    id = c.getLong(0),
                    studentProntuario = c.getString(1),
                    semesterLabel = c.getString(2),
                    disciplineName = c.getString(3),
                    teacherName = c.getString(4),
                    grade = c.getDouble(5),
                    attendancePercent = c.getInt(6),
                    status = DisciplineStatus.fromNameOrDefault(c.getString(7))
                )
            }
        }
        return list
    }
}
