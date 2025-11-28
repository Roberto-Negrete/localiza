package com.example.localiza

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ListaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista)

        val btn = findViewById<Button>(R.id.btnRegresar)
        btn.setOnClickListener { finish() }

        val db = DBHelper(this)
        val cursor = db.getPoints()

        val datos = mutableListOf<String>()
        while (cursor.moveToNext()) {
            val lat = cursor.getDouble(cursor.getColumnIndexOrThrow("lat"))
            val lng = cursor.getDouble(cursor.getColumnIndexOrThrow("lng"))
            val direccion = cursor.getString(cursor.getColumnIndexOrThrow("direccion"))

            datos.add("Lat: $lat\nLng: $lng\nDirección: $direccion")
        }

        val recycler = findViewById<RecyclerView>(R.id.recycler)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = PuntoAdapter(datos)
    }
}
