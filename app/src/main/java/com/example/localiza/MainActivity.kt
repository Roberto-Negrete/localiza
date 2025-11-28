package com.example.localiza

import android.annotation.SuppressLint
import android.content.Intent
import android.location.Geocoder
import android.location.Location
import android.os.Bundle
import android.os.Looper
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import java.util.Locale

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var fusedLocation: FusedLocationProviderClient
    private var lastLocation: Location? = null

    private lateinit var db: DBHelper



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = DBHelper(this)

        fusedLocation = LocationServices.getFusedLocationProviderClient(this)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)


        val btn = findViewById<Button>(R.id.btnVerLista)

        btn.setOnClickListener {
            val intent = Intent(this, ListaActivity::class.java)
            startActivity(intent)
        }

    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        requestLocation()
    }

    private fun obtenerDireccion(lat: Double, lng: Double): String {
        return try {
            val geocoder = Geocoder(this, Locale.getDefault())
            val direcciones = geocoder.getFromLocation(lat, lng, 1)

            if (direcciones != null && direcciones.isNotEmpty()) {
                direcciones[0].getAddressLine(0)
            } else {
                "Dirección no encontrada"
            }

        } catch (e: Exception) {
            "Error al obtener dirección"
        }
    }


    @SuppressLint("MissingPermission")
    private fun requestLocation() {
        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 2000
        ).build()

        fusedLocation.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
    }

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val location = result.lastLocation ?: return

            val latLng = LatLng(location.latitude, location.longitude)

            if (lastLocation == null) {
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 18f))
                lastLocation = location
                return
            }


            val distancia = lastLocation!!.distanceTo(location)

            if (distancia >= 100) {
                mMap.addMarker(
                    MarkerOptions()
                        .position(latLng)
                        .title("Marcado cada 100m")
                )

                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 18f))

                val direccion = obtenerDireccion(location.latitude, location.longitude)

                db.insertPoint(
                    location.latitude,
                    location.longitude,
                    direccion
                )


                lastLocation = location
            }
        }
    }

}
