package br.edu.ifsp.salto.wif.data.room

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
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

@Entity(tableName = "turmas")
data class TurmaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val course: String,
    val semestre: String,
    val turno: String,
    @ColumnInfo(name = "ano_ingresso")
    val anoIngresso: Int,
    val status: String,
    @ColumnInfo(name = "student_count")
    val studentCount: Int = 0
)

fun TurmaEntity.toDomainModel(): Turma = Turma(
    id = id,
    name = name,
    course = course,
    semestre = semestre,
    turno = turno,
    anoIngresso = anoIngresso,
    status = TurmaStatus.fromNameOrDefault(status),
    studentCount = studentCount
)

fun Turma.toEntity(): TurmaEntity = TurmaEntity(
    id = id,
    name = name,
    course = course,
    semestre = semestre,
    turno = turno,
    anoIngresso = anoIngresso,
    status = status.name,
    studentCount = studentCount
)

@Entity(
    tableName = "users",
    indices = [Index(value = ["prontuario"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val prontuario: String,
    val email: String,
    val password: String,
    val role: String,
    val course: String,
    @ColumnInfo(name = "turma_id")
    val turmaId: Long? = null,
    @ColumnInfo(name = "turma_name")
    val turmaName: String? = null,
    @ColumnInfo(name = "ingresso_ano")
    val ingressoAno: Int? = null,
    val turno: String? = null,
    val status: String
)

fun UserEntity.toDomainModel(): WifUser = WifUser(
    id = id,
    name = name,
    prontuario = prontuario,
    email = email,
    password = password,
    role = UserRole.fromNameOrDefault(role),
    course = course,
    turmaId = turmaId,
    turmaName = turmaName,
    ingressoAno = ingressoAno,
    turno = turno,
    status = UserStatus.fromNameOrDefault(status)
)

fun WifUser.toEntity(): UserEntity = UserEntity(
    id = id,
    name = name,
    prontuario = prontuario,
    email = email,
    password = password,
    role = role.name,
    course = course,
    turmaId = turmaId,
    turmaName = turmaName,
    ingressoAno = ingressoAno,
    turno = turno,
    status = status.name
)

@Entity(tableName = "notices")
data class NoticeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val message: String,
    val category: String,
    @ColumnInfo(name = "author_id")
    val authorId: Long,
    @ColumnInfo(name = "author_name")
    val authorName: String,
    @ColumnInfo(name = "author_role_label")
    val authorRoleLabel: String,
    @ColumnInfo(name = "target_turma_id")
    val targetTurmaId: Long? = null,
    @ColumnInfo(name = "target_label")
    val targetLabel: String,
    @ColumnInfo(name = "subject_name")
    val subjectName: String? = null,
    @ColumnInfo(name = "event_date_label")
    val eventDateLabel: String? = null,
    @ColumnInfo(name = "event_time_label")
    val eventTimeLabel: String? = null,
    @ColumnInfo(name = "attachment_name")
    val attachmentName: String? = null,
    @ColumnInfo(name = "attachment_uri")
    val attachmentUri: String? = null,
    @ColumnInfo(name = "attachment_size_bytes")
    val attachmentSizeBytes: Long? = null,
    @ColumnInfo(name = "notify_recipients")
    val notifyRecipients: Boolean = true,
    val status: String,
    @ColumnInfo(name = "published_at_millis")
    val publishedAtMillis: Long,
    @ColumnInfo(name = "base_read_count")
    val baseReadCount: Int = 0,
    @ColumnInfo(name = "total_recipients")
    val totalRecipients: Int = 35
)

fun NoticeEntity.toDomainModel(readCountCalculated: Int, isReadByCurrentUser: Boolean): Notice = Notice(
    id = id,
    title = title,
    message = message,
    category = NoticeCategory.fromNameOrDefault(category),
    authorId = authorId,
    authorName = authorName,
    authorRoleLabel = authorRoleLabel,
    targetTurmaId = targetTurmaId,
    targetLabel = targetLabel,
    subjectName = subjectName,
    eventDateLabel = eventDateLabel,
    eventTimeLabel = eventTimeLabel,
    attachmentName = attachmentName,
    attachmentUri = attachmentUri,
    attachmentSizeBytes = attachmentSizeBytes,
    notifyRecipients = notifyRecipients,
    status = NoticeStatus.fromNameOrDefault(status),
    publishedAtMillis = publishedAtMillis,
    readCount = readCountCalculated,
    totalRecipients = totalRecipients,
    isReadByCurrentUser = isReadByCurrentUser
)

fun Notice.toEntity(): NoticeEntity = NoticeEntity(
    id = id,
    title = title,
    message = message,
    category = category.name,
    authorId = authorId,
    authorName = authorName,
    authorRoleLabel = authorRoleLabel,
    targetTurmaId = targetTurmaId,
    targetLabel = targetLabel,
    subjectName = subjectName,
    eventDateLabel = eventDateLabel,
    eventTimeLabel = eventTimeLabel,
    attachmentName = attachmentName,
    attachmentUri = attachmentUri,
    attachmentSizeBytes = attachmentSizeBytes,
    notifyRecipients = notifyRecipients,
    status = status.name,
    publishedAtMillis = publishedAtMillis,
    baseReadCount = readCount,
    totalRecipients = totalRecipients
)

@Entity(
    tableName = "notice_reads",
    primaryKeys = ["notice_id", "user_id"]
)
data class NoticeReadEntity(
    @ColumnInfo(name = "notice_id")
    val noticeId: Long,
    @ColumnInfo(name = "user_id")
    val userId: Long,
    @ColumnInfo(name = "read_at_millis")
    val readAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "grades")
data class DisciplineGradeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "student_prontuario")
    val studentProntuario: String,
    @ColumnInfo(name = "semester_label")
    val semesterLabel: String,
    @ColumnInfo(name = "discipline_name")
    val disciplineName: String,
    @ColumnInfo(name = "teacher_name")
    val teacherName: String,
    val grade: Double,
    @ColumnInfo(name = "attendance_percent")
    val attendancePercent: Int,
    val status: String
)

fun DisciplineGradeEntity.toDomainModel(): DisciplineGrade = DisciplineGrade(
    id = id,
    studentProntuario = studentProntuario,
    semesterLabel = semesterLabel,
    disciplineName = disciplineName,
    teacherName = teacherName,
    grade = grade,
    attendancePercent = attendancePercent,
    status = DisciplineStatus.fromNameOrDefault(status)
)

fun DisciplineGrade.toEntity(): DisciplineGradeEntity = DisciplineGradeEntity(
    id = id,
    studentProntuario = studentProntuario,
    semesterLabel = semesterLabel,
    disciplineName = disciplineName,
    teacherName = teacherName,
    grade = grade,
    attendancePercent = attendancePercent,
    status = status.name
)
