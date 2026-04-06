package com.example.jemaatgbilebakwangi

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "jemaat.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {

        // TABEL JEMAAT
        val createJemaat = """
            CREATE TABLE jemaat (
                id_jemaat TEXT PRIMARY KEY,
                nama TEXT
            )
        """.trimIndent()

        // TABEL KEHADIRAN
        val createKehadiran = """
            CREATE TABLE kehadiran (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                id_jemaat TEXT,
                tanggal TEXT,
                jam TEXT
            )
        """.trimIndent()

        db.execSQL(createJemaat)
        db.execSQL(createKehadiran)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS kehadiran")
        db.execSQL("DROP TABLE IF EXISTS jemaat")
        onCreate(db)
    }

    // =========================
    // INSERT DATA JEMAAT
    // =========================
    fun insertJemaat(idJemaat: String, nama: String) {
        val db = writableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM jemaat WHERE id_jemaat=?",
            arrayOf(idJemaat)
        )

        if (cursor.count == 0) {
            val values = ContentValues().apply {
                put("id_jemaat", idJemaat)
                put("nama", nama)
            }
            db.insert("jemaat", null, values)
        }

        cursor.close()
        db.close()
    }

    // =========================
    // INSERT KEHADIRAN (ANTI DOUBLE)
    // =========================
    fun insertKehadiran(idJemaat: String, tanggal: String, jam: String): Boolean {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM kehadiran WHERE id_jemaat=? AND tanggal=?",
            arrayOf(idJemaat, tanggal)
        )

        if (cursor.count > 0) {
            cursor.close()
            return false // sudah absen hari ini
        }

        cursor.close()

        val dbWrite = writableDatabase
        val values = ContentValues().apply {
            put("id_jemaat", idJemaat)
            put("tanggal", tanggal)
            put("jam", jam)
        }

        dbWrite.insert("kehadiran", null, values)
        dbWrite.close()

        return true
    }

    // =========================
    // AMBIL NAMA DARI ID
    // =========================
    fun getNamaJemaat(idJemaat: String): String? {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT nama FROM jemaat WHERE id_jemaat=?",
            arrayOf(idJemaat)
        )

        return if (cursor.moveToFirst()) {
            val nama = cursor.getString(0)
            cursor.close()
            nama
        } else {
            cursor.close()
            null
        }
    }

    // =========================
    // AMBIL SEMUA DATA KEHADIRAN
    // =========================
    fun getAllKehadiran(): List<String> {
        val list = mutableListOf<String>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT id_jemaat, tanggal, jam FROM kehadiran ORDER BY tanggal DESC, jam DESC",
            null
        )

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getString(0)
                val tanggal = cursor.getString(1)
                val jam = cursor.getString(2)

                list.add("$id - $tanggal $jam")
            } while (cursor.moveToNext())
        }

        cursor.close()
        return list
    }
    fun getKehadiranByTanggal(tanggal: String): List<Triple<String, String, String>> {
        val list = mutableListOf<Triple<String, String, String>>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT id_jemaat, tanggal, jam FROM kehadiran WHERE tanggal = ?",
            arrayOf(tanggal)
        )

        while (cursor.moveToNext()) {
            val id = cursor.getString(0)
            val tgl = cursor.getString(1)
            val jam = cursor.getString(2)

            list.add(Triple(id, tgl, jam))
        }

        cursor.close()
        db.close()

        return list
    }
}