package org.chyavorec.app.ui.screens.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.chyavorec.app.notifications.ReminderScheduler
import org.chyavorec.app.ui.RefreshOnReconnect
import org.chyavorec.app.ui.components.ScreenState
import org.chyavorec.app.ui.components.toState
import org.chyavorec.core.AppClock
import org.chyavorec.core.AppError
import org.chyavorec.core.Outcome
import org.chyavorec.data.repository.EventsRepository
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.EventCalendar
import java.time.LocalDate
import java.time.YearMonth

data class EventsUiState(
    val state: ScreenState<List<Event>> = ScreenState(),
    val categories: List<String> = emptyList(),
    val category: String? = null,
    val calendarMode: Boolean = false,
    val month: YearMonth,
    val selectedDate: LocalDate? = null,
    val visible: List<Event> = emptyList(),
    val daysWithEvents: Set<LocalDate> = emptySet(),
    val reminderIds: Set<String> = emptySet(),
    val today: LocalDate,
)

class EventsViewModel(
    private val repo: EventsRepository,
    private val reminders: ReminderScheduler,
    private val clock: AppClock,
) : ViewModel(), RefreshOnReconnect {

    private val load = MutableStateFlow(ScreenState<List<Event>>())
    private val category = MutableStateFlow<String?>(null)
    private val calendarMode = MutableStateFlow(false)
    private val month = MutableStateFlow(YearMonth.from(clock.today()))
    private val selected = MutableStateFlow<LocalDate?>(null)

    private val controls = combine(category, calendarMode, month, selected) { r, c, m, s -> Controls(r, c, m, s) }
    private data class Controls(val category: String?, val calendar: Boolean, val month: YearMonth, val selected: LocalDate?)

    val ui: StateFlow<EventsUiState> = combine(load, controls, reminders.reminderIds) { s, c, rem ->
        val today = clock.today()
        val all = s.data.orEmpty()
        val filtered = all.filter { c.category == null || it.category == c.category }
        // Само актуалните (без миналите), с истинските им дати: многодневните — до края си,
        // тези без ден — до края на месеца си (подредени след датираните в него).
        val current = EventCalendar.current(filtered, today)
        val days = current.associateWith { EventCalendar.days(it) }
        val visible = if (c.calendar) {
            current.filter { e ->
                val d = days[e].orEmpty()
                if (c.selected != null) c.selected in d
                // Месецът: проявите с ден в него и тези без ден от него.
                else d.any { YearMonth.from(it) == c.month } || (d.isEmpty() && EventCalendar.yearMonth(e) == c.month)
            }
        } else current
        EventsUiState(
            state = s, categories = all.mapNotNull { it.category }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.map { it.key },
            category = c.category, calendarMode = c.calendar, month = c.month, selectedDate = c.selected,
            visible = visible, daysWithEvents = days.values.flatten().toSet(), reminderIds = rem.toSet(), today = today,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EventsUiState(month = YearMonth.from(clock.today()), today = clock.today()))

    init {
        viewModelScope.launch {
            repo.cachedCurrent()?.let { c -> load.value = c.toState().copy(loading = true) }
            refresh(false)
        }
    }

    fun refresh(force: Boolean = true) = viewModelScope.launch {
        load.update { it.startRefresh() }
        val r = repo.events(force)
        load.update { it.with(r) }
    }

    override val reconnectState: ScreenState<*> get() = load.value
    override fun refreshOnReconnect() { refresh(false) }

    fun setCategory(c: String?) { category.value = if (category.value == c) null else c }
    fun setCalendarMode(on: Boolean) { calendarMode.value = on; selected.value = null }
    fun shiftMonth(delta: Long) { month.update { it.plusMonths(delta) }; selected.value = null }
    fun select(date: LocalDate?) { selected.value = if (selected.value == date) null else date }
}

class EventDetailViewModel(
    private val id: String,
    private val repo: EventsRepository,
    private val reminders: ReminderScheduler,
) : ViewModel(), RefreshOnReconnect {
    val event = MutableStateFlow<Event?>(null)
    /** Списъкът със събития е зареден и събитието е потърсено в него (`event == null` — наистина го няма). */
    val loaded = MutableStateFlow(false)
    /** Списъкът не е наличен (няма кеш и мрежата не е отговорила) — екранът предлага „Опитай отново“. */
    val error = MutableStateFlow<AppError?>(null)
    val hasReminder: StateFlow<Boolean> = combine(reminders.reminderIds, event) { ids, _ -> id in ids }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    /** null — няма резултат; true/false — напомнянето е включено/изключено. */
    val reminderResult = MutableStateFlow<Boolean?>(null)

    private val stub = CalendarStub()
    /** Събитието е отворено в календара от този екран — отрязъкът е откъснат (веднъж, без повторение). */
    val torn: StateFlow<Boolean> = stub.torn

    /** „Добави в календара“ отвори приложението за календар. */
    fun calendarOpened() = stub.opened()

    /** Екранът е отново отпред: ако календарът е бил отворен — отрязъкът се откъсва. */
    fun resumed() = stub.resumed()

    init { load() }

    /** „Опитай отново“ и връщане на връзката — само ако списъкът не е бил наличен. */
    fun retry() {
        if (loaded.value || (error.value == null && event.value == null)) return
        load()
    }

    override val reconnectState: ScreenState<*>
        get() = ScreenState(data = event.value, loading = !loaded.value && error.value == null, error = error.value)

    override fun refreshOnReconnect() = retry()

    private fun load() {
        error.value = null
        viewModelScope.launch {
            repo.find(id)?.let { e ->
                event.value = e
                loaded.value = true
                return@launch
            }
            // От известие/връзка, а телефонът още не го знае — първо пресният списък със събития.
            when (val r = repo.events(true)) {
                is Outcome.Success -> {
                    val found = r.value.data.firstOrNull { it.id == id }
                    event.value = found
                    // „Няма го“ се знае само от пресен списък; без връзка — грешката, с „Опитай отново“.
                    val failed = r.value.refreshError
                    if (found == null && failed != null) error.value = failed else loaded.value = true
                }
                is Outcome.Failure -> error.value = r.error
            }
        }
    }

    fun canRemind(e: Event): Boolean = reminders.remindAt(e) != null

    /** Кога ще дойде напомнянето (мс от епохата) или null — събитието е минало. */
    fun remindAt(e: Event): Long? = reminders.remindAt(e)

    fun toggleReminder() = viewModelScope.launch {
        val e = event.value ?: return@launch
        if (hasReminder.value) {
            reminders.cancel(e.id)
            reminderResult.value = false
        } else {
            reminderResult.value = reminders.schedule(e)
        }
    }
}

/**
 * Отрязъкът на листа и календарът. Намерението „добави в календара“ не връща резултат —
 * не се знае дали човекът е запазил събитието или се е отказал. Затова отрязъкът се откъсва
 * при връщането от календара, а думите на листа са „Отворено в календара“, не „Добавено“.
 */
internal class CalendarStub {
    private var opened = false
    private val _torn = MutableStateFlow(false)
    val torn: StateFlow<Boolean> = _torn.asStateFlow()

    fun opened() {
        opened = true
    }

    /** Връщане към екрана: само след отворен календар (не при всяко ON_RESUME). */
    fun resumed() {
        if (!opened) return
        opened = false
        _torn.value = true
    }
}
