package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Student::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun studentDao(): StudentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "student_directory_db"
                )
                    .addCallback(AppDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class AppDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateDatabase(database.studentDao())
                    }
                }
            }

            suspend fun populateDatabase(studentDao: StudentDao) {
                val initialStudents = listOf(
                    Student(
                        nim = "23083000005",
                        name = "Yohanes Ananto Putro",
                        prodi = "Sistem Informasi",
                        angkatan = 2023,
                        semester = 6,
                        status = "Aktif",
                        gpa = 3.88,
                        email = "yohanes.ananto@student.ac.id",
                        phone = "0812-3456-7890",
                        isPinned = true,
                        avatarColorIndex = 0
                    ),
                    Student(
                        nim = "23083000012",
                        name = "Maya Indah Lestari",
                        prodi = "Sistem Informasi",
                        angkatan = 2023,
                        semester = 6,
                        status = "Aktif",
                        gpa = 3.75,
                        email = "maya.indah@student.ac.id",
                        phone = "0813-9876-5432",
                        avatarColorIndex = 1
                    ),
                    Student(
                        nim = "22081000045",
                        name = "Ahmad Rizky Pratama",
                        prodi = "Teknik Informatika",
                        angkatan = 2022,
                        semester = 8,
                        status = "Aktif",
                        gpa = 3.92,
                        email = "ahmad.rizky@student.ac.id",
                        phone = "0811-2233-4455",
                        avatarColorIndex = 2
                    ),
                    Student(
                        nim = "21082000088",
                        name = "Budi Santoso",
                        prodi = "Manajemen",
                        angkatan = 2021,
                        semester = 8,
                        status = "Aktif",
                        gpa = 3.65,
                        email = "budi.santoso@student.ac.id",
                        phone = "0815-6677-8899",
                        avatarColorIndex = 3
                    ),
                    Student(
                        nim = "23084000019",
                        name = "Clarissa Wijaya",
                        prodi = "Akuntansi",
                        angkatan = 2023,
                        semester = 6,
                        status = "Aktif",
                        gpa = 3.90,
                        email = "clarissa.w@student.ac.id",
                        phone = "0817-1122-3344",
                        avatarColorIndex = 4
                    ),
                    Student(
                        nim = "24081000002",
                        name = "Daffa Alghifari",
                        prodi = "Teknik Informatika",
                        angkatan = 2024,
                        semester = 2,
                        status = "Aktif",
                        gpa = 3.80,
                        email = "daffa.a@student.ac.id",
                        phone = "0818-5566-7788",
                        avatarColorIndex = 5
                    ),
                    Student(
                        nim = "22083000034",
                        name = "Evelyn Tanuwijaya",
                        prodi = "Sistem Informasi",
                        angkatan = 2022,
                        semester = 8,
                        status = "Aktif",
                        gpa = 3.82,
                        email = "evelyn.t@student.ac.id",
                        phone = "0819-9900-1122",
                        avatarColorIndex = 6
                    ),
                    Student(
                        nim = "21085000015",
                        name = "Fajar Nugraha",
                        prodi = "Teknik Elektro",
                        angkatan = 2021,
                        semester = 8,
                        status = "Lulus",
                        gpa = 3.70,
                        email = "fajar.n@student.ac.id",
                        phone = "0812-4455-6677",
                        avatarColorIndex = 7
                    ),
                    Student(
                        nim = "23086000027",
                        name = "Grace Stephanie",
                        prodi = "Desain Komunikasi Visual",
                        angkatan = 2023,
                        semester = 6,
                        status = "Aktif",
                        gpa = 3.89,
                        email = "grace.s@student.ac.id",
                        phone = "0813-8899-0011",
                        avatarColorIndex = 8
                    ),
                    Student(
                        nim = "22082000051",
                        name = "Hendra Kurniawan",
                        prodi = "Manajemen",
                        angkatan = 2022,
                        semester = 8,
                        status = "Cuti",
                        gpa = 3.50,
                        email = "hendra.k@student.ac.id",
                        phone = "0814-2233-4455",
                        avatarColorIndex = 9
                    ),
                    Student(
                        nim = "24083000008",
                        name = "Indah Permata",
                        prodi = "Sistem Informasi",
                        angkatan = 2024,
                        semester = 2,
                        status = "Aktif",
                        gpa = 3.95,
                        email = "indah.p@student.ac.id",
                        phone = "0816-7788-9900",
                        avatarColorIndex = 0
                    ),
                    Student(
                        nim = "21081000099",
                        name = "Kevin Sanjaya",
                        prodi = "Teknik Informatika",
                        angkatan = 2021,
                        semester = 8,
                        status = "Lulus",
                        gpa = 3.98,
                        email = "kevin.s@student.ac.id",
                        phone = "0817-3344-5566",
                        avatarColorIndex = 1
                    ),
                    Student(
                        nim = "24084000014",
                        name = "Larasati Putri",
                        prodi = "Akuntansi",
                        angkatan = 2024,
                        semester = 2,
                        status = "Aktif",
                        gpa = 3.78,
                        email = "larasati.p@student.ac.id",
                        phone = "0818-9900-1122",
                        avatarColorIndex = 2
                    ),
                    Student(
                        nim = "22085000022",
                        name = "Muhammad Farhan",
                        prodi = "Teknik Elektro",
                        angkatan = 2022,
                        semester = 8,
                        status = "Aktif",
                        gpa = 3.68,
                        email = "m.farhan@student.ac.id",
                        phone = "0819-4455-6677",
                        avatarColorIndex = 3
                    ),
                    Student(
                        nim = "23086000041",
                        name = "Nabila Zahrani",
                        prodi = "Desain Komunikasi Visual",
                        angkatan = 2023,
                        semester = 6,
                        status = "Aktif",
                        gpa = 3.84,
                        email = "nabila.z@student.ac.id",
                        phone = "0812-1122-3344",
                        avatarColorIndex = 4
                    )
                )
                studentDao.insertStudents(initialStudents)
            }
        }
    }
}
