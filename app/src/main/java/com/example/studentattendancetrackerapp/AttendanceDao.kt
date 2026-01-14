package com.example.studentattendancetrackerapp

import androidx.room.*

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM AttendanceTable WHERE date = :date")
    suspend fun getAttendanceByDate(date: String): List<AttendanceEntity>

    @Query("SELECT * FROM AttendanceTable WHERE studentId = :studentId")
    suspend fun getAttendanceByStudent(studentId: Int): List<AttendanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: AttendanceEntity)

    @Update
    suspend fun updateAttendance(attendance: AttendanceEntity)

    @Delete
    suspend fun deleteAttendance(attendance: AttendanceEntity)

    @Query("""
    SELECT studentId,
           SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) AS presentCount,
           SUM(CASE WHEN status = 'Absent' THEN 1 ELSE 0 END) AS absentCount,
           SUM(CASE WHEN status = 'Late' THEN 1 ELSE 0 END) AS lateCount,
           COUNT(*) AS totalCount
    FROM AttendanceTable
    WHERE (:classId IS NULL OR studentId IN (
        SELECT id FROM StudentTable WHERE classId = :classId
    ))
    GROUP BY studentId
""")
    suspend fun getAttendanceSummary(classId: Int?): List<AttendanceSummary>

    @Query("SELECT * FROM AttendanceTable WHERE date = :date AND classId = :classId")
    suspend fun getAttendanceByDateAndClass(date: String, classId: Int): List<AttendanceEntity>

    @Query("""
SELECT studentId, 
       SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) as presentCount,
       SUM(CASE WHEN status = 'Absent' THEN 1 ELSE 0 END) as absentCount,
       SUM(CASE WHEN status = 'Late' THEN 1 ELSE 0 END) as lateCount,
       COUNT(*) as totalCount
FROM AttendanceTable
WHERE classId = :classId
  AND date BETWEEN :startDate AND :endDate
GROUP BY studentId
""")
    suspend fun getSummaryByDateRange(
        classId: Int,
        startDate: String,
        endDate: String
    ): List<AttendanceSummary>

}
