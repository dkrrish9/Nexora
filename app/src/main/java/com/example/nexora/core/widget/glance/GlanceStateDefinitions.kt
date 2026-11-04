package com.example.nexora.core.widget.glance

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.glance.action.ActionParameters
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

val Context.widgetDataStore: DataStore<Preferences> by preferencesDataStore(name = "widget_preferences")

val WidgetTapActionKey = ActionParameters.Key<String>("WIDGET_TAP_ACTION")

data class ClassEntry(
    val subjectName: String = "",
    val facultyName: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val roomNumber: String = "",
    val isUpcoming: Boolean = false,
)

data class MealEntry(
    val type: String = "",
    val foodItems: String = "",
    val isActive: Boolean = false,
    val isVeg: Boolean = true,
)

data class AssignmentEntry(
    val subjectName: String = "",
    val title: String = "",
    val daysLeft: Int = 0,
    val dueDate: String = "",
    val priorityColor: Long = 0xFF4CAF50,
)

object WidgetStates {
    // Attendance
    val AttendancePercentKey = intPreferencesKey("attendance_percent")
    val AttendanceLowSubjectsKey = stringPreferencesKey("attendance_low_subjects")
    val AttendanceTargetKey = intPreferencesKey("attendance_target")
    val AttendanceModeKey = stringPreferencesKey("attendance_mode")
    val AttendanceSelectedSubjectKey = stringPreferencesKey("attendance_selected_subject")
    val AttendanceSubjectPercentKey = intPreferencesKey("attendance_subject_percent")
    val AttendanceSubjectPercentagesKey = stringPreferencesKey("attendance_subject_percentages")

    // Classes
    val ClassesDayKey = stringPreferencesKey("classes_day")
    val ClassesSemesterKey = intPreferencesKey("classes_semester")
    val ClassesEntriesKey = stringPreferencesKey("classes_entries")
    val ClassesEntriesTomorrowKey = stringPreferencesKey("classes_entries_tomorrow")

    // Mess
    val MessDayKey = stringPreferencesKey("mess_day")
    val MessVegOnlyKey = booleanPreferencesKey("mess_veg_only")
    val MessMealsKey = stringPreferencesKey("mess_meals")

    // Assignments
    val AssignmentNextKey = stringPreferencesKey("assignment_next")

    // Default values
    const val DEFAULT_ATTENDANCE_PERCENT = 0
    const val DEFAULT_ATTENDANCE_TARGET = 75
    const val DEFAULT_ATTENDANCE_MODE = "OVERALL"
    const val DEFAULT_CLASSES_DAY = "TODAY"
    const val DEFAULT_CLASSES_SEMESTER = 1
    const val DEFAULT_MESS_DAY = "MONDAY"
    const val DEFAULT_MESS_VEG_ONLY = false
}

object WidgetJsonAdapters {
    val moshi: Moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
    val stringListAdapter: JsonAdapter<List<String>> = moshi.adapter(stringListType)

    private val stringIntMapType = Types.newParameterizedType(Map::class.java, String::class.java, Int::class.javaObjectType)
    val stringIntMapAdapter: JsonAdapter<Map<String, Int>> = moshi.adapter(stringIntMapType)

    private val classEntryListType = Types.newParameterizedType(List::class.java, ClassEntry::class.java)
    val classEntryListAdapter: JsonAdapter<List<ClassEntry>> = moshi.adapter(classEntryListType)

    private val mealEntryListType = Types.newParameterizedType(List::class.java, MealEntry::class.java)
    val mealEntryListAdapter: JsonAdapter<List<MealEntry>> = moshi.adapter(mealEntryListType)

    val assignmentEntryAdapter: JsonAdapter<AssignmentEntry> = moshi.adapter(AssignmentEntry::class.java)
}