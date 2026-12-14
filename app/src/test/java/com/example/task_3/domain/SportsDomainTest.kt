package com.example.task_3.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class SportsDomainTest {
    @Test
    fun threeVisitsOutOfFourGiveSeventyFivePercent() {
        val group = group("Swimming", studentCount = 4, presentCount = 3)

        val stats = calculateAttendance(group)

        assertEquals(
            AttendanceStats(
                athleteCount = 4,
                groupCount = 1,
                attendedVisits = 3,
                possibleVisits = 4,
                percent = 75,
            ),
            stats,
        )
    }

    @Test
    fun sectionRejectsBlankName() {
        val blankName = "   "

        assertThrows(IllegalArgumentException::class.java) {
            SportsSection(id = "boxing", name = blankName, location = "Gym", groups = emptyList())
        }
    }

    @Test
    fun groupWithoutTrainingsHasNoPercentageAndZeroProgress() {
        val group = group("Swimming", studentCount = 4)

        val stats = calculateAttendance(group)

        assertNull(stats.percent)
        assertEquals(0f, stats.progress, 0f)
    }

    @Test
    fun totalAttendanceIsWeightedByPossibleVisits() {
        val smallGroup = group("Junior", studentCount = 1, presentCount = 1)
        val largeGroup = group("Senior", studentCount = 9, presentCount = 0)

        val stats = calculateAttendance(listOf(smallGroup, largeGroup))

        assertEquals(1, stats.attendedVisits)
        assertEquals(10, stats.possibleVisits)
        assertEquals(10, stats.percent)
    }

    private fun group(name: String, studentCount: Int, presentCount: Int? = null): SportsGroup {
        val students = List(studentCount) { index ->
            SportsStudent("$name-$index", "Student $index", LocalDate.EPOCH, leftOn = null)
        }
        val trainings = if (presentCount == null) {
            emptyList()
        } else {
            val entries = students.mapIndexed { index, student ->
                AttendanceEntry(student.id, student.name, present = index < presentCount)
            }
            listOf(TrainingSession("$name-training", LocalDate.EPOCH, entries))
        }
        return SportsGroup(
            id = name,
            name = name,
            coachId = 1L,
            coachName = "Coach",
            students = students,
            trainings = trainings,
        )
    }
}
