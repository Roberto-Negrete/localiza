package com.example.localiza

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, "geopoints.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE puntos(" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "lat REAL," +
                    "lng REAL," +
                    "direccion TEXT)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS puntos")
        onCreate(db)
    }

    fun insertPoint(lat: Double, lng: Double, direccion: String) {
        val db = writableDatabase
        val cv = ContentValues()

        cv.put("lat", lat)
        cv.put("lng", lng)
        cv.put("direccion", direccion)

        db.insert("puntos", null, cv)
    }

    fun getPoints(): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM puntos", null)
    }
}
