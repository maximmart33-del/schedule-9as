package com.rishka.raspisanie9a

import java.util.Calendar
import java.util.TimeZone

data class Bell(val num: Int, val start: String, val end: String, val breakAfter: Int)
data class LessonItem(val subject: String, val room: String)
data class DayLesson(
    val index: Int,
    val num: Int,
    val start: String,
    val end: String,
    val startMin: Int,
    val endMin: Int,
    val breakAfter: Int,
    val isLast: Boolean,
    val subject: String,
    val room: String
)

data class WidgetStatus(
    val activeLessonIndex: Int,
    val label: String,
    val headline: String,
    val line1: String,
    val line2: String,
    val headlineIsBig: Boolean
)

object ScheduleData {

    private val BELLS = listOf(
        Bell(1, "08:30", "09:10", 15),
        Bell(2, "09:25", "10:05", 15),
        Bell(3, "10:20", "11:00", 15),
        Bell(4, "11:15", "11:55", 10),
        Bell(5, "12:05", "12:45", 15),
        Bell(6, "13:00", "13:40", 10),
        Bell(7, "13:50", "14:30", 5),
        Bell(8, "14:35", "15:15", 0)
    )

    private val SCHEDULE: Map<Int, List<LessonItem>> = mapOf(
        1 to listOf(
            LessonItem("Разговоры о важном", "10"),
            LessonItem("Алгебра", "11"),
            LessonItem("География", "26"),
            LessonItem("Рус. язык", "5"),
            LessonItem("История", "25"),
            LessonItem("ФК", "с/з"),
            LessonItem("ФК", "с/з"),
            LessonItem("Физика", "40")
        ),
        2 to listOf(
            LessonItem("Геометрия", "11"),
            LessonItem("Литература", "5"),
            LessonItem("Литература", "5"),
            LessonItem("ОБЗР", "12"),
            LessonItem("Химия", "15"),
            LessonItem("Подг. к ГИА (м)", "11")
        ),
        3 to listOf(
            LessonItem("Биология", "15"),
            LessonItem("Физика", "40"),
            LessonItem("История", "25"),
            LessonItem("Алгебра", "11"),
            LessonItem("Рус. язык", "5"),
            LessonItem("ВиСТ", "11"),
            LessonItem("Общ-во", "25"),
            LessonItem("ФК", "с/з")
        ),
        4 to listOf(
            LessonItem("Профориентация", "10"),
            LessonItem("География", "26"),
            LessonItem("Литература", "5"),
            LessonItem("Труд", "маст"),
            LessonItem("Англ. язык", "10/16"),
            LessonItem("Англ. язык", "10/16"),
            LessonItem("Геометрия", "11"),
            LessonItem("Химия", "15")
        ),
        5 to listOf(
            LessonItem("Англ/Информ", "10/21"),
            LessonItem("Информ/Англ", "21/16"),
            LessonItem("Рус. язык", "5"),
            LessonItem("Алгебра", "11"),
            LessonItem("Физика", "40"),
            LessonItem("Биология", "15"),
            LessonItem("Сев. ведение", "25"),
            LessonItem("Подг. к ГИА (р)", "5")
        )
    )

    private val DAY_NAMES = mapOf(
        Calendar.SUNDAY to "Воскресенье",
        Calendar.MONDAY to "Понедельник",
        Calendar.TUESDAY to "Вторник",
        Calendar.WEDNESDAY to "Среда",
        Calendar.THURSDAY to "Четверг",
        Calendar.FRIDAY to "Пятница",
        Calendar.SATURDAY to "Суббота"
    )

    private val MONTHS = arrayOf(
        "янв", "фев", "мар", "апр", "мая", "июн",
        "июл", "авг", "сен", "окт", "ноя", "дек"
    )

    fun moscowCalendar(): Calendar = Calendar.getInstance(TimeZone.getTimeZone("Europe/Moscow"))

    fun getHeaderDate(cal: Calendar): String {
        val dayName = DAY_NAMES[cal.get(Calendar.DAY_OF_WEEK)] ?: "Понедельник"
        val dayNum = cal.get(Calendar.DAY_OF_MONTH)
        val month = MONTHS[cal.get(Calendar.MONTH)]
        return "$dayName, $dayNum $month"
    }

    fun getSchoolDayNumber(cal: Calendar): Int {
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            else -> 1
        }
    }

    fun isWeekend(cal: Calendar): Boolean {
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        return dow == Calendar.SATURDAY || dow == Calendar.SUNDAY
    }

    private fun toMin(hhmm: String): Int {
        val parts = hhmm.split(":")
        return parts[0].toInt() * 60 + parts[1].toInt()
    }

    fun getDayLessons(dayNum: Int): List<DayLesson> {
        val items = SCHEDULE[dayNum] ?: SCHEDULE[1]!!
        return items.mapIndexed { idx, item ->
            val bell = BELLS[idx]
            val isLast = idx == items.lastIndex
            DayLesson(
                index = idx,
                num = bell.num,
                start = bell.start,
                end = bell.end,
                startMin = toMin(bell.start),
                endMin = toMin(bell.end),
                breakAfter = if (isLast) 0 else bell.breakAfter,
                isLast = isLast,
                subject = item.subject,
                room = item.room
            )
        }
    }

    private fun formatWait(totalMin: Int): String {
        if (totalMin < 60) return "$totalMin мин"
        val h = totalMin / 60
        val m = totalMin % 60
        return if (m > 0) "$h ч $m мин" else "$h ч"
    }

    fun computeStatus(cal: Calendar, lessons: List<DayLesson>): WidgetStatus {
        val first = lessons.first()
        val last = lessons.last()

        if (isWeekend(cal)) {
            return WidgetStatus(
                activeLessonIndex = -1,
                label = "Выходной день",
                headline = "Свободен!",
                line1 = "Показан понедельник",
                line2 = "",
                headlineIsBig = true
            )
        }

        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

        if (nowMin < first.startMin) {
            val wait = first.startMin - nowMin
            return WidgetStatus(
                activeLessonIndex = -1,
                label = "До начала уроков",
                headline = formatWait(wait),
                line1 = "1-й: ${first.subject}",
                line2 = "Начало в ${first.start} (${first.room})",
                headlineIsBig = true
            )
        }

        for (i in lessons.indices) {
            val l = lessons[i]
            if (nowMin >= l.startMin && nowMin < l.endMin) {
                val left = (l.endMin - nowMin).coerceAtLeast(1)
                val breakInfo = if (l.isLast) "После него: домой!" else "Перемена: ${l.breakAfter} мин"
                return WidgetStatus(
                    activeLessonIndex = l.index,
                    label = "Идёт ${l.num}-й урок",
                    headline = l.subject,
                    line1 = "${l.start}–${l.end} · ост. $left мин",
                    line2 = breakInfo,
                    headlineIsBig = false
                )
            }
            if (!l.isLast) {
                val next = lessons[i + 1]
                if (nowMin >= l.endMin && nowMin < next.startMin) {
                    val left = (next.startMin - nowMin).coerceAtLeast(1)
                    return WidgetStatus(
                        activeLessonIndex = -1,
                        label = "Перемена (${l.breakAfter} мин)",
                        headline = "${l.end}–${next.start}",
                        line1 = "Осталось $left мин",
                        line2 = "Далее: ${next.subject}",
                        headlineIsBig = false
                    )
                }
            }
        }

        return WidgetStatus(
            activeLessonIndex = -1,
            label = "Уроки окончены",
            headline = "Свободен!",
            line1 = "До ${last.end} МСК",
            line2 = "",
            headlineIsBig = true
        )
    }
}
