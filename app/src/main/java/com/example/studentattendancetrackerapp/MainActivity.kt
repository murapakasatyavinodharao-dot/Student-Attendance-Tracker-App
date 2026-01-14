package com.example.studentattendancetrackerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.composable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "classList"
                    ) {
                        // Class list screen
                        composable("classList") {
                            ClassListScreen(
                                onClassClick = { classId ->
                                    navController.navigate("studentList/$classId")
                                },
                                onStudentListClick = { classId ->
                                    navController.navigate("studentList/$classId")
                                },
                                onMarkAttendanceClick = { classId ->
                                    navController.navigate("attendanceMarking/$classId")
                                },
                                onViewSummaryClick = { classId ->
                                    navController.navigate("attendanceSummary/$classId")
                                }
                            )
                        }

                        // Student list screen
                        composable("studentList/{classId}") { backStackEntry ->
                            val classId =
                                backStackEntry.arguments?.getString("classId")?.toIntOrNull() ?: 0
                            StudentListScreen(classId = classId)
                        }

                        // Attendance marking screen
                        composable("attendanceMarking/{classId}") { backStackEntry ->
                            val classId =
                                backStackEntry.arguments?.getString("classId")?.toIntOrNull() ?: 0
                            AttendanceMarkingScreen(classId = classId)
                        }

                        // Attendance summary screen
                        composable("attendanceSummary/{classId}") { backStackEntry ->
                            val classId =
                                backStackEntry.arguments?.getString("classId")?.toIntOrNull()
                            AttendanceSummaryScreen(classId = classId)
                        }
                    }
                }
            }
        }
    }
}
