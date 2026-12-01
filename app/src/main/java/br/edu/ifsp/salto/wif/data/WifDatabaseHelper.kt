package br.edu.ifsp.salto.wif.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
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

/**
 * Banco SQLite local do aplicativo WIF - WarnIF.
 * Mantém usuários, turmas, avisos, leituras e histórico acadêmico sincronizado do SUAP.
 */
class WifDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE turmas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                course TEXT NOT NULL,
                semestre TEXT NOT NULL,
                turno TEXT NOT NULL,
                ano_ingresso INTEGER NOT NULL,
                status TEXT NOT NULL,
                student_count INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                prontuario TEXT NOT NULL UNIQUE,
                email TEXT NOT NULL,
                password TEXT NOT NULL,
                role TEXT NOT NULL,
                course TEXT NOT NULL,
                turma_id INTEGER,
                turma_name TEXT,
                ingresso_ano INTEGER,
                turno TEXT,
                status TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE notices (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                message TEXT NOT NULL,
                category TEXT NOT NULL,
                author_id INTEGER NOT NULL,
                author_name TEXT NOT NULL,
                author_role_label TEXT NOT NULL,
                target_turma_id INTEGER,
                target_label TEXT NOT NULL,
                subject_name TEXT,
                event_date_label TEXT,
                event_time_label TEXT,
                attachment_name TEXT,
                attachment_uri TEXT,
                attachment_size_bytes INTEGER,
                notify_recipients INTEGER NOT NULL DEFAULT 1,
                status TEXT NOT NULL,
                published_at_millis INTEGER NOT NULL,
                base_read_count INTEGER NOT NULL DEFAULT 0,
                total_recipients INTEGER NOT NULL DEFAULT 35
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE notice_reads (
                notice_id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                read_at_millis INTEGER NOT NULL,
                PRIMARY KEY (notice_id, user_id)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE grades (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                student_prontuario TEXT NOT NULL,
                semester_label TEXT NOT NULL,
                discipline_name TEXT NOT NULL,
                teacher_name TEXT NOT NULL,
                grade REAL NOT NULL,
                attendance_percent INTEGER NOT NULL,
                status TEXT NOT NULL
            )
            """.trimIndent()
        )

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS notice_reads")
        db.execSQL("DROP TABLE IF EXISTS notices")
        db.execSQL("DROP TABLE IF EXISTS grades")
        db.execSQL("DROP TABLE IF EXISTS users")
        db.execSQL("DROP TABLE IF EXISTS turmas")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        val ads2024Id = insertTurmaInternal(
            db,
            Turma(
                name = "ADS 2024",
                course = "Análise e Desenvolvimento de Sistemas",
                semestre = "6º semestre",
                turno = "Noturno",
                anoIngresso = 2024,
                status = TurmaStatus.ATIVA,
                studentCount = 35
            )
        )
        val ads2025Id = insertTurmaInternal(
            db,
            Turma(
                name = "ADS 2025",
                course = "Análise e Desenvolvimento de Sistemas",
                semestre = "4º semestre",
                turno = "Noturno",
                anoIngresso = 2025,
                status = TurmaStatus.ATIVA,
                studentCount = 33
            )
        )
        insertTurmaInternal(
            db,
            Turma(
                name = "ADS 2026",
                course = "Análise e Desenvolvimento de Sistemas",
                semestre = "2º semestre",
                turno = "Noturno",
                anoIngresso = 2026,
                status = TurmaStatus.ATIVA,
                studentCount = 30
            )
        )

        insertUserInternal(
            db,
            WifUser(
                name = "Mariana Oliveira",
                prontuario = "SL3012456",
                email = "sl3012456@aluno.ifsp.edu.br",
                password = "ifsp2026",
                role = UserRole.ALUNO,
                course = "Análise e Desenvolvimento de Sistemas",
                turmaId = ads2024Id,
                turmaName = "ADS 2024",
                ingressoAno = 2024,
                turno = "Noturno",
                status = UserStatus.ATIVO
            )
        )

        val ricardoId = insertUserInternal(
            db,
            WifUser(
                name = "Ricardo Almeida",
                prontuario = "SL1023871",
                email = "ricardo.almeida@ifsp.edu.br",
                password = "ifsp2026",
                role = UserRole.PROFESSOR,
                course = "Análise e Desenvolvimento de Sistemas",
                status = UserStatus.ATIVO
            )
        )

        val anaId = insertUserInternal(
            db,
            WifUser(
                name = "Ana Beatriz Costa",
                prontuario = "SL1021456",
                email = "ana.costa@ifsp.edu.br",
                password = "ifsp2026",
                role = UserRole.COORDENADOR,
                course = "Análise e Desenvolvimento de Sistemas",
                status = UserStatus.ATIVO
            )
        )

        val caeId = insertUserInternal(
            db,
            WifUser(
                name = "Equipe CAE Salto",
                prontuario = "SL1000100",
                email = "cae.salto@ifsp.edu.br",
                password = "ifsp2026",
                role = UserRole.CAE,
                course = "Campus Salto",
                status = UserStatus.ATIVO
            )
        )

        val now = System.currentTimeMillis()
        val minute = 60_000L
        val hour = 60 * minute

        insertNoticeInternal(
            db,
            Notice(
                title = "Aula de Banco de Dados transferida",
                message = "Olá, turma!\n\nA aula de hoje será realizada no Laboratório 3, no bloco B, devido à manutenção da sala habitual.\n\nO horário permanece o mesmo. Tragam seus materiais e acessem o SUAP para consultar o conteúdo da aula.",
                category = NoticeCategory.ALTERACAO_AULA,
                authorId = ricardoId,
                authorName = "Ricardo Almeida",
                authorRoleLabel = "Professor",
                targetTurmaId = ads2024Id,
                targetLabel = "ADS 2024 • 2º semestre",
                subjectName = "Banco de Dados II • ADS 2024",
                eventDateLabel = "Hoje, 19 de novembro",
                eventTimeLabel = "19h às 20h40",
                notifyRecipients = true,
                status = NoticeStatus.PUBLICADO,
                publishedAtMillis = now - 10 * minute,
                readCount = 28,
                totalRecipients = 35
            )
        )

        insertNoticeInternal(
            db,
            Notice(
                title = "Compensação de falta — 25/11",
                message = "Confira a atividade de reposição referente à aula de Engenharia de Software e o prazo de entrega no SUAP.\n\nA atividade ficará disponível até 25/11, às 23h59, conforme a Organização Didática do IFSP.",
                category = NoticeCategory.REPOSICAO,
                authorId = ricardoId,
                authorName = "Ricardo Almeida",
                authorRoleLabel = "Professor",
                targetTurmaId = ads2024Id,
                targetLabel = "ADS 2024 • 2º semestre",
                subjectName = "Engenharia de Software • ADS 2024",
                eventDateLabel = "Prazo até 25 de novembro",
                eventTimeLabel = "Até 23h59",
                notifyRecipients = true,
                status = NoticeStatus.PUBLICADO,
                publishedAtMillis = now - 1 * hour,
                readCount = 22,
                totalRecipients = 35
            )
        )

        insertNoticeInternal(
            db,
            Notice(
                title = "Renovação de auxílio estudantil",
                message = "Inscrições abertas até 30 de novembro para renovação do Programa de Auxílio Permanência.\n\nConsulte o edital completo no portal do campus e envie a documentação pelo SUAP dentro do prazo.",
                category = NoticeCategory.CAMPUS,
                authorId = caeId,
                authorName = "Equipe CAE Salto",
                authorRoleLabel = "Equipe CAE",
                targetTurmaId = null,
                targetLabel = "Campus Salto • Todos os cursos",
                eventDateLabel = "Inscrições até 30 de novembro",
                eventTimeLabel = "Atendimento CAE: 09h às 20h",
                notifyRecipients = true,
                status = NoticeStatus.PUBLICADO,
                publishedAtMillis = now - 2 * hour,
                readCount = 412,
                totalRecipients = 1248
            )
        )

        insertNoticeInternal(
            db,
            Notice(
                title = "Semana Acadêmica de Tecnologia — Programação",
                message = "A coordenação de ADS convida todas as turmas para os minicursos e palestras da Semana de Tecnologia no auditório do Campus Salto.",
                category = NoticeCategory.ACADEMICO,
                authorId = anaId,
                authorName = "Ana Beatriz Costa",
                authorRoleLabel = "Coordenadora",
                targetTurmaId = ads2025Id,
                targetLabel = "ADS 2025 • 4º semestre",
                eventDateLabel = "26 a 28 de novembro",
                eventTimeLabel = "19h às 22h",
                notifyRecipients = true,
                status = NoticeStatus.PUBLICADO,
                publishedAtMillis = now - 26 * hour,
                readCount = 27,
                totalRecipients = 33
            )
        )

        val grades = listOf(
            DisciplineGrade(
                studentProntuario = "SL3012456",
                semesterLabel = "2026 • 2º semestre",
                disciplineName = "Banco de Dados II",
                teacherName = "Ricardo Almeida",
                grade = 8.5,
                attendancePercent = 94,
                status = DisciplineStatus.APROVADO
            ),
            DisciplineGrade(
                studentProntuario = "SL3012456",
                semesterLabel = "2026 • 2º semestre",
                disciplineName = "Engenharia de Software",
                teacherName = "Ana Beatriz Costa",
                grade = 9.0,
                attendancePercent = 96,
                status = DisciplineStatus.APROVADO
            ),
            DisciplineGrade(
                studentProntuario = "SL3012456",
                semesterLabel = "2026 • 2º semestre",
                disciplineName = "Redes de Computadores",
                teacherName = "Leonel Cardoso Leal",
                grade = 7.8,
                attendancePercent = 88,
                status = DisciplineStatus.APROVADO
            ),
            DisciplineGrade(
                studentProntuario = "SL3012456",
                semesterLabel = "2026 • 1º semestre",
                disciplineName = "Desenvolvimento Mobile",
                teacherName = "Prof. Valle",
                grade = 8.8,
                attendancePercent = 92,
                status = DisciplineStatus.APROVADO
            ),
            DisciplineGrade(
                studentProntuario = "SL3012456",
                semesterLabel = "2026 • 1º semestre",
                disciplineName = "Estrutura de Dados II",
                teacherName = "Ricardo Almeida",
                grade = 8.1,
                attendancePercent = 90,
                status = DisciplineStatus.APROVADO
            ),
            DisciplineGrade(
                studentProntuario = "SL3012456",
                semesterLabel = "2025 • 2º semestre",
                disciplineName = "Programação Orientada a Objetos",
                teacherName = "Francisco Diego Garrido",
                grade = 8.6,
                attendancePercent = 95,
                status = DisciplineStatus.APROVADO
            )
        )
        grades.forEach { g ->
            val cv = ContentValues().apply {
                put("student_prontuario", g.studentProntuario)
                put("semester_label", g.semesterLabel)
                put("discipline_name", g.disciplineName)
                put("teacher_name", g.teacherName)
                put("grade", g.grade)
                put("attendance_percent", g.attendancePercent)
                put("status", g.status.name)
            }
            db.insert("grades", null, cv)
        }
    }

    private fun insertTurmaInternal(db: SQLiteDatabase, turma: Turma): Long {
        val cv = ContentValues().apply {
            put("name", turma.name)
            put("course", turma.course)
            put("semestre", turma.semestre)
            put("turno", turma.turno)
            put("ano_ingresso", turma.anoIngresso)
            put("status", turma.status.name)
            put("student_count", turma.studentCount)
        }
        return db.insert("turmas", null, cv)
    }

    private fun insertUserInternal(db: SQLiteDatabase, user: WifUser): Long {
        val cv = ContentValues().apply {
            put("name", user.name)
            put("prontuario", user.prontuario)
            put("email", user.email)
            put("password", user.password)
            put("role", user.role.name)
            put("course", user.course)
            if (user.turmaId != null) put("turma_id", user.turmaId) else putNull("turma_id")
            if (user.turmaName != null) put("turma_name", user.turmaName) else putNull("turma_name")
            if (user.ingressoAno != null) put("ingresso_ano", user.ingressoAno) else putNull("ingresso_ano")
            if (user.turno != null) put("turno", user.turno) else putNull("turno")
            put("status", user.status.name)
        }
        return db.insert("users", null, cv)
    }

    private fun insertNoticeInternal(db: SQLiteDatabase, notice: Notice): Long {
        val cv = ContentValues().apply {
            put("title", notice.title)
            put("message", notice.message)
            put("category", notice.category.name)
            put("author_id", notice.authorId)
            put("author_name", notice.authorName)
            put("author_role_label", notice.authorRoleLabel)
            if (notice.targetTurmaId != null) put("target_turma_id", notice.targetTurmaId) else putNull("target_turma_id")
            put("target_label", notice.targetLabel)
            if (notice.subjectName != null) put("subject_name", notice.subjectName) else putNull("subject_name")
            if (notice.eventDateLabel != null) put("event_date_label", notice.eventDateLabel) else putNull("event_date_label")
            if (notice.eventTimeLabel != null) put("event_time_label", notice.eventTimeLabel) else putNull("event_time_label")
            if (notice.attachmentName != null) put("attachment_name", notice.attachmentName) else putNull("attachment_name")
            if (notice.attachmentUri != null) put("attachment_uri", notice.attachmentUri) else putNull("attachment_uri")
            if (notice.attachmentSizeBytes != null) put("attachment_size_bytes", notice.attachmentSizeBytes) else putNull("attachment_size_bytes")
            put("notify_recipients", if (notice.notifyRecipients) 1 else 0)
            put("status", notice.status.name)
            put("published_at_millis", notice.publishedAtMillis)
            put("base_read_count", notice.readCount)
            put("total_recipients", notice.totalRecipients)
        }
        return db.insert("notices", null, cv)
    }

    companion object {
        private const val DATABASE_NAME = "wif_warnif.db"
        private const val DATABASE_VERSION = 1
    }
}
