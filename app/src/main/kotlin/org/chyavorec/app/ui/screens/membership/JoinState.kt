package org.chyavorec.app.ui.screens.membership

import android.os.SystemClock
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.data.site.MembershipApplicationService
import org.chyavorec.data.site.MembershipSubmitResult
import org.chyavorec.domain.model.MembershipApplication
import org.chyavorec.domain.model.MembershipField
import org.chyavorec.domain.model.MembershipInterest
import org.chyavorec.domain.model.MembershipKind
import org.chyavorec.domain.model.MembershipRules
import java.util.UUID

/** Докъде е заявлението. */
sealed interface JoinStatus {
    data object Editing : JoinStatus
    data object Sending : JoinStatus
    /** Изпратено: [firstName] и [email] — за благодарността. */
    data class Sent(val firstName: String, val email: String) : JoinStatus
    /** Без отговор — черновата остава, „Опитай отново“. [silent] — телефонът е бил с интернет, не е отговорил сайтът. */
    data class Offline(val silent: Boolean) : JoinStatus
    /** Сървърът поиска ново натискане (400 без поле, напр. „прекалено бързо“). */
    data object TryAgain : JoinStatus
    /** Твърде много заявления от тази мрежа (429). */
    data object RateLimited : JoinStatus
    /** Автоматичното изпращане не става — от своя имейл или в сайта. */
    data object Unavailable : JoinStatus
}

/**
 * Попълненото във формата и състоянието на изпращането. Живее в паметта на процеса
 * ([JoinDraft]) — излизането от екрана (или неуспешен опит без връзка) не губи нищо, а на
 * диска не се пише нищо (лични данни). След успешно изпращане се забравя.
 */
@Stable
class JoinFormState(
    /** Кога е отворена формата (SystemClock.elapsedRealtime) — сървърът иска „време за попълване“. */
    val startedAt: Long = 0L,
) {
    var name by mutableStateOf("")
    var place by mutableStateOf("")
    var phone by mutableStateOf("")
    var email by mutableStateOf("")
    var kind by mutableStateOf(MembershipKind.ADULT)
    var parent by mutableStateOf("")
    var org by mutableStateOf("")
    var interests by mutableStateOf<Set<MembershipInterest>>(emptySet())
    var note by mutableStateOf("")
    var agree by mutableStateOf(false)

    /** Грешните полета (след опит за изпращане). */
    var errors by mutableStateOf<List<MembershipField>>(emptyList())
    var status by mutableStateOf<JoinStatus>(JoinStatus.Editing)

    /** Полето, към което да отиде фокусът ([focusTick] се сменя при всяка заявка). */
    var focusField by mutableStateOf<MembershipField?>(null)
    var focusTick by mutableIntStateOf(0)

    /** Ключът на заявлението: един и същ при повторен опит (сървърът не праща второ писмо). */
    var id: String = UUID.randomUUID().toString()

    fun application() = MembershipApplication(name, place, phone, email, kind, parent, org, interests, note, agree)

    /** След промяна: оправените полета губят грешката си (нови грешки се показват едва при „Изпрати“). */
    fun recheck() {
        if (errors.isEmpty()) return
        val now = MembershipRules.errors(application())
        errors = errors.filter { it in now }
        if (status == JoinStatus.TryAgain) status = JoinStatus.Editing
    }

    fun toggle(interest: MembershipInterest) {
        interests = if (interest in interests) interests - interest else interests + interest
    }

    /** Проверка преди изпращане: при грешка — фокус на първото грешно поле. */
    fun validate(): Boolean {
        errors = MembershipRules.errors(application())
        if (errors.isEmpty()) return true
        focus(errors.first())
        return false
    }

    fun focus(field: MembershipField) {
        focusField = field
        focusTick++
    }

    val sending: Boolean get() = status == JoinStatus.Sending
}

/** Черновата на заявлението — докато процесът живее (виж [JoinFormState]). */
object JoinDraft {
    private var current: JoinFormState? = null

    fun get(): JoinFormState = current ?: JoinFormState(SystemClock.elapsedRealtime()).also { current = it }

    fun clear() { current = null }
}

class JoinViewModel(private val service: MembershipApplicationService, private val isOnline: () -> Boolean) : ViewModel() {
    val state: JoinFormState = JoinDraft.get()

    val pageUrl: String get() = service.pageUrl

    fun submit() {
        val s = state
        if (s.sending || s.status is JoinStatus.Sent) return
        if (!s.validate()) {
            s.status = JoinStatus.Editing
            return
        }
        s.status = JoinStatus.Sending
        val application = s.application()
        val fillMs = SystemClock.elapsedRealtime() - s.startedAt
        viewModelScope.launch {
            try {
                s.status = when (val r = service.submit(application, fillMs, s.id)) {
                    MembershipSubmitResult.Sent -> {
                        JoinDraft.clear()
                        JoinStatus.Sent(MembershipRules.firstName(application.name), MembershipRules.oneLine(application.email, MembershipRules.EMAIL_MAX))
                    }
                    is MembershipSubmitResult.Invalid -> {
                        // Поле, което сървърът не прие (правилата са същите — рядко): грешката и фокусът — на него.
                        r.field?.let { f -> s.errors = listOf(f); s.focus(f) }
                        if (r.field == null) JoinStatus.TryAgain else JoinStatus.Editing
                    }
                    is MembershipSubmitResult.RateLimited -> JoinStatus.RateLimited
                    is MembershipSubmitResult.Unavailable -> JoinStatus.Unavailable
                    MembershipSubmitResult.Offline -> JoinStatus.Offline(silent = isOnline())
                }
            } finally {
                // „Назад“, преди да дойде отговорът: черновата остава за целия процес и не бива да остане заключена в
                // „Изпраща се…“. Ключът е същият — ако заявлението все пак е стигнало, повторното не праща второ писмо.
                if (s.sending) s.status = JoinStatus.TryAgain
            }
        }
    }
}

/** Текстът на грешката за полето. */
internal fun MembershipField.errorRes(): Int = when (this) {
    MembershipField.NAME -> R.string.join_err_name
    MembershipField.PLACE -> R.string.join_err_place
    MembershipField.PHONE -> R.string.join_err_phone
    MembershipField.EMAIL -> R.string.join_err_email
    MembershipField.KIND -> R.string.join_err_kind
    MembershipField.PARENT -> R.string.join_err_parent
    MembershipField.ORG -> R.string.join_err_org
    MembershipField.AGREE -> R.string.join_err_agree
}

internal fun MembershipKind.labelRes(): Int = when (this) {
    MembershipKind.ADULT -> R.string.join_kind_adult
    MembershipKind.MINOR -> R.string.join_kind_minor
    MembershipKind.ORG -> R.string.join_kind_org
}

internal fun MembershipInterest.labelRes(): Int = when (this) {
    MembershipInterest.LIBRARY -> R.string.join_int_library
    MembershipInterest.FOLKLORE -> R.string.join_int_folklore
    MembershipInterest.DANCES -> R.string.join_int_dances
    MembershipInterest.KIDS -> R.string.join_int_kids
    MembershipInterest.CLUBS -> R.string.join_int_clubs
    MembershipInterest.VOLUNTEERING -> R.string.join_int_volunteering
}
