
package com.example.schooltime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.*

private val Purple = Color(0xFFBB86FC)
private val Dark = Color(0xFF0B0915)
private val CardColor = Color(0xFF211633)
private val Muted = Color(0xFFBDA9D5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SchoolTimeApp()
        }
    }
}

data class Lesson(
    val subject: String,
    val start: String,
    val end: String
)

private val times = listOf(
    "08:00" to "08:40",
    "08:45" to "09:25",
    "09:35" to "10:15",
    "10:25" to "11:05",
    "11:10" to "11:50",
    "11:55" to "12:35",
    "13:10" to "13:50"
)

private val schedule = mapOf(
    DayOfWeek.MONDAY to listOf(
        "Разговор о важном", "Алгебра", "Музыка",
        "Химия", "Английский (1 группа)",
        "Биология", "Литература"
    ),
    DayOfWeek.TUESDAY to listOf(
        "Геометрия", "Геометрия", "Труд (технология)",
        "Английский (1 группа)", "История",
        "Русский язык", "Фин гр"
    ),
    DayOfWeek.WEDNESDAY to listOf(
        "Информатика", "История", "Английский (1 группа)",
        "География", "Русский язык",
        "Физическая культура"
    ),
    DayOfWeek.THURSDAY to listOf(
        "Физическая культура", "Физика", "История",
        "Алгебра", "Алгебра", "География",
        "История казачества"
    ),
    DayOfWeek.FRIDAY to listOf(
        "ВиС", "Русский язык", "Литература",
        "Химия", "Биология", "ОБЗР", "Физика"
    )
)

private val dayNames = mapOf(
    DayOfWeek.MONDAY to "ПОНЕДЕЛЬНИК",
    DayOfWeek.TUESDAY to "ВТОРНИК",
    DayOfWeek.WEDNESDAY to "СРЕДА",
    DayOfWeek.THURSDAY to "ЧЕТВЕРГ",
    DayOfWeek.FRIDAY to "ПЯТНИЦА",
    DayOfWeek.SATURDAY to "СУББОТА",
    DayOfWeek.SUNDAY to "ВОСКРЕСЕНЬЕ"
)

private fun parseTime(value: String) =
    LocalTime.parse(value)

@Composable
fun SchoolTimeApp() {
    var now by remember {
        mutableStateOf(LocalDateTime.now())
    }

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000)
        }
    }

    val lessons = schedule[now.dayOfWeek]
        .orEmpty()
        .mapIndexed { index, subject ->
            Lesson(
                subject,
                times[index].first,
                times[index].second
            )
        }

    val current = lessons.indexOfFirst {
        !now.toLocalTime().isBefore(parseTime(it.start)) &&
        now.toLocalTime().isBefore(parseTime(it.end))
    }

    val next = lessons.indexOfFirst {
        now.toLocalTime().isBefore(parseTime(it.start))
    }

    val isSchoolDay = lessons.isNotEmpty()
    val isBreak = current == -1 && next > 0
    val isBeforeSchool = current == -1 && next == 0
    val isFinished = isSchoolDay && current == -1 && next == -1

    val title = when {
        !isSchoolDay -> "Сегодня выходной"
        current >= 0 -> lessons[current].subject
        isBreak -> "Перемена ☕"
        isBeforeSchool -> "До начала занятий"
        else -> "Уроки закончились 🎉"
    }

    val target = when {
        current >= 0 -> parseTime(lessons[current].end)
        next >= 0 -> parseTime(lessons[next].start)
        else -> null
    }

    val secondsLeft = target?.let {
        Duration.between(now.toLocalTime(), it).seconds
            .coerceAtLeast(0)
    } ?: 0L

    val timer = "%02d:%02d".format(
        secondsLeft / 60,
        secondsLeft % 60
    )

    val nextSubject = when {
        current >= 0 && current + 1 < lessons.size ->
            lessons[current + 1].subject
        next >= 0 -> lessons[next].subject
        else -> "Нет"
    }

    val remaining = when {
        current >= 0 -> lessons.size - current
        next >= 0 -> lessons.size - next
        else -> 0
    }

    val progress = if (current >= 0) {
        val start = parseTime(lessons[current].start)
        val end = parseTime(lessons[current].end)
        val total = Duration.between(start, end).seconds
        val elapsed = total - secondsLeft
        (elapsed.toFloat() / total).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Dark)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "ШКОЛА TIME",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "ТВОЙ УЧЕБНЫЙ ДЕНЬ",
                    color = Muted,
                    fontSize = 11.sp
                )
            }
            Text("💜", fontSize = 30.sp)
        }

        Text(
            "${dayNames[now.dayOfWeek]} • 8К",
            color = Purple,
            fontSize = 13.sp
        )

        Card(
            colors = CardDefaults.cardColors(
                containerColor = CardColor
            ),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text(
                    when {
                        current >= 0 -> "СЕЙЧАС ИДЁТ УРОК"
                        isBreak -> "СЕЙЧАС ПЕРЕМЕНА"
                        isBeforeSchool -> "ПЕРЕД УРОКАМИ"
                        else -> "УЧЕБНЫЙ ДЕНЬ"
                    },
                    color = Purple,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    title,
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    timer,
                    color = Purple,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    when {
                        current >= 0 -> "До конца урока"
                        isBreak -> "До следующего урока"
                        isBeforeSchool -> "До первого звонка"
                        else -> "Хорошего дня!"
                    },
                    color = Muted,
                    fontSize = 13.sp
                )

                if (current >= 0) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp),
                        color = Purple,
                        trackColor = Color(0xFF49335F)
                    )
                }
            }
        }

        InfoCard("СЛЕДУЮЩИЙ УРОК", nextSubject)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                InfoCard("ОСТАЛОСЬ УРОКОВ", "$remaining")
            }
            Box(modifier = Modifier.weight(1f)) {
                InfoCard(
                    "КОНЕЦ ЗАНЯТИЙ",
                    if (isSchoolDay) "13:50" else "—"
                )
            }
        }

        Text(
            "РАСПИСАНИЕ НА СЕГОДНЯ",
            color = Purple,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        lessons.forEachIndexed { index, lesson ->
            val isCurrent = index == current

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrent)
                        Color(0xFF392451) else CardColor
                ),
                shape = RoundedCornerShape(15.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(13.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "${index + 1}. ${lesson.subject}",
                            color = Color.White,
                            fontWeight = if (isCurrent)
                                FontWeight.Bold else FontWeight.Normal
                        )
                        Text(
                            "${lesson.start} – ${lesson.end}",
                            color = Muted,
                            fontSize = 11.sp
                        )
                    }

                    if (isCurrent) {
                        Text("●", color = Purple)
                    }
                }
            }
        }

        Spacer(Modifier.height(15.dp))

        Text(
            "ШКОЛА TIME • 8К 💜",
            color = Muted,
            fontSize = 11.sp
        )
    }
}

@Composable
fun InfoCard(title: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = CardColor
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(title, color = Muted, fontSize = 10.sp)
            Text(
                value,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
