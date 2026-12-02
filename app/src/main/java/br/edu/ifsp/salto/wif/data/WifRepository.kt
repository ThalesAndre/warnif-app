package br.edu.ifsp.salto.wif.data

import android.content.Context
import br.edu.ifsp.salto.wif.data.room.NoticeReadEntity
import br.edu.ifsp.salto.wif.data.room.WifRoomDatabase
import br.edu.ifsp.salto.wif.data.room.toDomainModel
import br.edu.ifsp.salto.wif.data.room.toEntity
import br.edu.ifsp.salto.wif.domain.java.SuapCredentialsValidator
import br.edu.ifsp.salto.wif.domain.model.DisciplineGrade
import br.edu.ifsp.salto.wif.domain.model.Notice
import br.edu.ifsp.salto.wif.domain.model.Turma
import br.edu.ifsp.salto.wif.domain.model.UserStatus
import br.edu.ifsp.salto.wif.domain.model.WifUser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * Repositório central do WIF - WarnIF.
 * Expõe fluxos reativos de turmas, usuários, avisos e histórico acadêmico persistidos via Room.
 */
class WifRepository(context: Context) {

    private val database = WifRoomDatabase.getDatabase(context.applicationContext)
    private val scope = CoroutineScope(Dispatchers.IO)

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
        scope.launch {
            database.turmaDao().getTurmasFlow().collect { entities ->
                _turmas.value = entities.map { it.toDomainModel() }
            }
        }

        scope.launch {
            database.userDao().getUsersFlow().collect { entities ->
                _users.value = entities.map { it.toDomainModel() }
            }
        }

        scope.launch {
            database.noticeDao().getNoticesFlow().collect {
                refreshNoticesSync(activeUserIdForReads)
            }
        }

        scope.launch {
            database.noticeDao().getNoticeReadsFlow().collect {
                refreshNoticesSync(activeUserIdForReads)
            }
        }

        scope.launch {
            database.gradeDao().getGradesFlow().collect { entities ->
                _grades.value = entities.map { it.toDomainModel() }
            }
        }

        refreshAll(null)
    }

    fun refreshAll(currentUserId: Long? = activeUserIdForReads) {
        activeUserIdForReads = currentUserId
        scope.launch {
            _turmas.value = database.turmaDao().getTurmasSync().map { it.toDomainModel() }
            _users.value = database.userDao().getUsersSync().map { it.toDomainModel() }
            refreshNoticesSync(currentUserId)
            _grades.value = database.gradeDao().getGradesSync().map { it.toDomainModel() }
        }
    }

    private suspend fun refreshNoticesSync(currentUserId: Long?) {
        val noticeEntities = database.noticeDao().getNoticesSync()
        val readEntities = database.noticeDao().getNoticeReadsSync()

        val extraReadCounts = mutableMapOf<Long, Int>()
        val userReadNoticeIds = mutableSetOf<Long>()

        readEntities.forEach { r ->
            extraReadCounts[r.noticeId] = (extraReadCounts[r.noticeId] ?: 0) + 1
            if (currentUserId != null && r.userId == currentUserId) {
                userReadNoticeIds += r.noticeId
            }
        }

        _notices.value = noticeEntities.map { entity ->
            val totalRecipients = entity.totalRecipients
            val calculatedReads = (entity.baseReadCount + (extraReadCounts[entity.id] ?: 0)).coerceAtMost(totalRecipients)
            val isRead = entity.id in userReadNoticeIds
            entity.toDomainModel(calculatedReads, isRead)
        }
    }

    fun authenticate(prontuarioRaw: String, password: String): WifUser? = runBlocking(Dispatchers.IO) {
        val normalized = SuapCredentialsValidator.normalizeProntuario(prontuarioRaw)
        val userEntity = database.userDao().getUserByProntuario(normalized)
        val user = userEntity?.toDomainModel()
        if (user != null && user.password == password && user.status == UserStatus.ATIVO) {
            refreshAll(user.id)
            user
        } else {
            null
        }
    }

    fun markNoticeAsRead(noticeId: Long, userId: Long) {
        scope.launch {
            database.noticeDao().insertNoticeRead(
                NoticeReadEntity(
                    noticeId = noticeId,
                    userId = userId,
                    readAtMillis = System.currentTimeMillis(),
                )
            )
            refreshNoticesSync(userId)
        }
    }

    fun saveNotice(notice: Notice): Long = runBlocking(Dispatchers.IO) {
        val entity = notice.toEntity()
        val id = if (entity.id > 0L) {
            database.noticeDao().updateNotice(entity)
            entity.id
        } else {
            database.noticeDao().insertNotice(entity)
        }
        refreshNoticesSync(activeUserIdForReads)
        id
    }

    fun deleteNotice(noticeId: Long) {
        scope.launch {
            database.noticeDao().deleteNoticeReadsByNoticeId(noticeId)
            database.noticeDao().deleteNoticeById(noticeId)
            refreshNoticesSync(activeUserIdForReads)
        }
    }

    fun saveTurma(turma: Turma): Long = runBlocking(Dispatchers.IO) {
        val entity = turma.toEntity()
        val id = if (entity.id > 0L) {
            database.turmaDao().updateTurma(entity)
            database.turmaDao().updateUsersTurmaName(entity.id, entity.name)
            entity.id
        } else {
            database.turmaDao().insertTurma(entity)
        }
        _turmas.value = database.turmaDao().getTurmasSync().map { it.toDomainModel() }
        _users.value = database.userDao().getUsersSync().map { it.toDomainModel() }
        id
    }

    fun saveUser(user: WifUser): Result<Long> = runBlocking(Dispatchers.IO) {
        val normalizedProntuario = SuapCredentialsValidator.normalizeProntuario(user.prontuario)
        val existing = database.userDao().getUserByProntuario(normalizedProntuario)
        if (existing != null && existing.id != user.id) {
            return@runBlocking Result.failure(
                IllegalArgumentException("Já existe um usuário com o prontuário $normalizedProntuario.")
            )
        }

        val entity = user.toEntity()
        val id = if (entity.id > 0L) {
            database.userDao().updateUser(entity)
            entity.id
        } else {
            database.userDao().insertUser(entity)
        }
        _users.value = database.userDao().getUsersSync().map { it.toDomainModel() }
        Result.success(id)
    }
}
