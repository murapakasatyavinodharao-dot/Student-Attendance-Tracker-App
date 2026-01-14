package com.example.studentattendancetrackerapp

class AttendanceRepository(private val attendanceDao: AttendanceDao) {

    suspend fun getAttendanceByDate(date: String): List<AttendanceEntity> =
        attendanceDao.getAttendanceByDate(date)

    suspend fun insertAttendance(attendance: AttendanceEntity) =
        attendanceDao.insertAttendance(attendance)

    suspend fun updateAttendance(attendance: AttendanceEntity) =
        attendanceDao.updateAttendance(attendance)

    suspend fun getAttendanceSummary(classId: Int?): List<AttendanceSummary> =
        attendanceDao.getAttendanceSummary(classId)

    suspend fun getAttendanceByDateAndClass(date: String, classId: Int) =
        attendanceDao.getAttendanceByDateAndClass(date, classId)

    // Function for summary by date range
    suspend fun getAttendanceSummaryByDateRange(
        classId: Int,
        startDate: String,
        endDate: String
    ): List<AttendanceSummary> =
        attendanceDao.getSummaryByDateRange(classId, startDate, endDate)
}
