package br.edu.ifsp.salto.wif.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        TurmaEntity::class,
        UserEntity::class,
        NoticeEntity::class,
        NoticeReadEntity::class,
        DisciplineGradeEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class WifRoomDatabase : RoomDatabase() {

    abstract fun turmaDao(): TurmaDao
    abstract fun userDao(): UserDao
    abstract fun noticeDao(): NoticeDao
    abstract fun gradeDao(): GradeDao

    companion object {
        @Volatile
        private var INSTANCE: WifRoomDatabase? = null

        fun getDatabase(context: Context): WifRoomDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WifRoomDatabase::class.java,
                    "wif_warnif_room.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        seedDatabase(database)
                    }
                }
            }
        }

        private suspend fun seedDatabase(db: WifRoomDatabase) {
            val ads2024Id = db.turmaDao().insertTurma(
                TurmaEntity(
                    name = "ADS 2024",
                    course = "Análise e Desenvolvimento de Sistemas",
                    semestre = "6º semestre",
                    turno = "Noturno",
                    anoIngresso = 2024,
                    status = "ATIVA",
                    studentCount = 35
                )
            )
            val ads2025Id = db.turmaDao().insertTurma(
                TurmaEntity(
                    name = "ADS 2025",
                    course = "Análise e Desenvolvimento de Sistemas",
                    semestre = "4º semestre",
                    turno = "Noturno",
                    anoIngresso = 2025,
                    status = "ATIVA",
                    studentCount = 33
                )
            )
            db.turmaDao().insertTurma(
                TurmaEntity(
                    name = "ADS 2026",
                    course = "Análise e Desenvolvimento de Sistemas",
                    semestre = "2º semestre",
                    turno = "Noturno",
                    anoIngresso = 2026,
                    status = "ATIVA",
                    studentCount = 30
                )
            )

            db.userDao().insertUser(
                UserEntity(
                    name = "Mariana Oliveira",
                    prontuario = "SL3012456",
                    email = "sl3012456@aluno.ifsp.edu.br",
                    password = "ifsp2026",
                    role = "ALUNO",
                    course = "Análise e Desenvolvimento de Sistemas",
                    turmaId = ads2024Id,
                    turmaName = "ADS 2024",
                    ingressoAno = 2024,
                    turno = "Noturno",
                    status = "ATIVO"
                )
            )

            val ricardoId = db.userDao().insertUser(
                UserEntity(
                    name = "Ricardo Almeida",
                    prontuario = "SL1023871",
                    email = "ricardo.almeida@ifsp.edu.br",
                    password = "ifsp2026",
                    role = "PROFESSOR",
                    course = "Análise e Desenvolvimento de Sistemas",
                    status = "ATIVO"
                )
            )

            val anaId = db.userDao().insertUser(
                UserEntity(
                    name = "Ana Beatriz Costa",
                    prontuario = "SL1021456",
                    email = "ana.costa@ifsp.edu.br",
                    password = "ifsp2026",
                    role = "COORDENADOR",
                    course = "Análise e Desenvolvimento de Sistemas",
                    status = "ATIVO"
                )
            )

            val caeId = db.userDao().insertUser(
                UserEntity(
                    name = "Equipe CAE Salto",
                    prontuario = "SL1000100",
                    email = "cae.salto@ifsp.edu.br",
                    password = "ifsp2026",
                    role = "CAE",
                    course = "Campus Salto",
                    status = "ATIVO"
                )
            )

            val now = System.currentTimeMillis()
            val minute = 60_000L
            val hour = 60 * minute

            db.noticeDao().insertNotice(
                NoticeEntity(
                    title = "Aula de Banco de Dados transferida",
                    message = "Olá, turma!\n\nA aula de hoje será realizada no Laboratório 3, no bloco B, devido à manutenção da sala habitual.\n\nO horário permanece o mesmo. Tragam seus materiais e acessem o SUAP para consultar o conteúdo da aula.",
                    category = "ALTERACAO_AULA",
                    authorId = ricardoId,
                    authorName = "Ricardo Almeida",
                    authorRoleLabel = "Professor",
                    targetTurmaId = ads2024Id,
                    targetLabel = "ADS 2024 • 2º semestre",
                    subjectName = "Banco de Dados II • ADS 2024",
                    eventDateLabel = "Hoje, 19 de novembro",
                    eventTimeLabel = "19h às 20h40",
                    notifyRecipients = true,
                    status = "PUBLICADO",
                    publishedAtMillis = now - 10 * minute,
                    baseReadCount = 28,
                    totalRecipients = 35
                )
            )

            db.noticeDao().insertNotice(
                NoticeEntity(
                    title = "Compensação de falta — 25/11",
                    message = "Confira a atividade de reposição referente à aula de Engenharia de Software e o prazo de entrega no SUAP.\n\nA atividade ficará disponível até 25/11, às 23h59, conforme a Organização Didática do IFSP.",
                    category = "REPOSICAO",
                    authorId = ricardoId,
                    authorName = "Ricardo Almeida",
                    authorRoleLabel = "Professor",
                    targetTurmaId = ads2024Id,
                    targetLabel = "ADS 2024 • 2º semestre",
                    subjectName = "Engenharia de Software • ADS 2024",
                    eventDateLabel = "Prazo até 25 de novembro",
                    eventTimeLabel = "Até 23h59",
                    notifyRecipients = true,
                    status = "PUBLICADO",
                    publishedAtMillis = now - 1 * hour,
                    baseReadCount = 22,
                    totalRecipients = 35
                )
            )

            db.noticeDao().insertNotice(
                NoticeEntity(
                    title = "Renovação de auxílio estudantil",
                    message = "Inscrições abertas até 30 de novembro para renovação do Programa de Auxílio Permanência.\n\nConsulte o edital completo no portal do campus e envie a documentação pelo SUAP dentro do prazo.",
                    category = "CAMPUS",
                    authorId = caeId,
                    authorName = "Equipe CAE Salto",
                    authorRoleLabel = "Equipe CAE",
                    targetTurmaId = null,
                    targetLabel = "Campus Salto • Todos os cursos",
                    eventDateLabel = "Inscrições até 30 de novembro",
                    eventTimeLabel = "Atendimento CAE: 09h às 20h",
                    notifyRecipients = true,
                    status = "PUBLICADO",
                    publishedAtMillis = now - 2 * hour,
                    baseReadCount = 412,
                    totalRecipients = 1248
                )
            )

            db.noticeDao().insertNotice(
                NoticeEntity(
                    title = "Semana Acadêmica de Tecnologia — Programação",
                    message = "A coordenação de ADS convida todas as turmas para os minicursos e palestras da Semana de Tecnologia no auditório do Campus Salto.",
                    category = "ACADEMICO",
                    authorId = anaId,
                    authorName = "Ana Beatriz Costa",
                    authorRoleLabel = "Coordenadora",
                    targetTurmaId = ads2025Id,
                    targetLabel = "ADS 2025 • 4º semestre",
                    eventDateLabel = "26 a 28 de novembro",
                    eventTimeLabel = "19h às 22h",
                    notifyRecipients = true,
                    status = "PUBLICADO",
                    publishedAtMillis = now - 26 * hour,
                    baseReadCount = 27,
                    totalRecipients = 33
                )
            )

            db.gradeDao().insertGrades(
                listOf(
                    DisciplineGradeEntity(
                        studentProntuario = "SL3012456",
                        semesterLabel = "2026 • 2º semestre",
                        disciplineName = "Banco de Dados II",
                        teacherName = "Ricardo Almeida",
                        grade = 8.5,
                        attendancePercent = 94,
                        status = "APROVADO"
                    ),
                    DisciplineGradeEntity(
                        studentProntuario = "SL3012456",
                        semesterLabel = "2026 • 2º semestre",
                        disciplineName = "Engenharia de Software",
                        teacherName = "Ana Beatriz Costa",
                        grade = 9.0,
                        attendancePercent = 96,
                        status = "APROVADO"
                    ),
                    DisciplineGradeEntity(
                        studentProntuario = "SL3012456",
                        semesterLabel = "2026 • 2º semestre",
                        disciplineName = "Redes de Computadores",
                        teacherName = "Leonel Cardoso Leal",
                        grade = 7.8,
                        attendancePercent = 88,
                        status = "APROVADO"
                    ),
                    DisciplineGradeEntity(
                        studentProntuario = "SL3012456",
                        semesterLabel = "2026 • 1º semestre",
                        disciplineName = "Desenvolvimento Mobile",
                        teacherName = "Prof. Valle",
                        grade = 8.8,
                        attendancePercent = 92,
                        status = "APROVADO"
                    ),
                    DisciplineGradeEntity(
                        studentProntuario = "SL3012456",
                        semesterLabel = "2026 • 1º semestre",
                        disciplineName = "Estrutura de Dados II",
                        teacherName = "Ricardo Almeida",
                        grade = 8.1,
                        attendancePercent = 90,
                        status = "APROVADO"
                    ),
                    DisciplineGradeEntity(
                        studentProntuario = "SL3012456",
                        semesterLabel = "2025 • 2º semestre",
                        disciplineName = "Programação Orientada a Objetos",
                        teacherName = "Francisco Diego Garrido",
                        grade = 8.6,
                        attendancePercent = 95,
                        status = "APROVADO"
                    )
                )
            )
        }
    }
}
