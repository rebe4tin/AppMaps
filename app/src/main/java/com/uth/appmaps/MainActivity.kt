package com.uth.appmaps

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var tvLatitude: TextView
    private lateinit var tvLongitude: TextView
    private lateinit var btnGetLocation: FloatingActionButton
    private lateinit var spinnerMapType: AutoCompleteTextView

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            setupMapControls()
        } else {
            Toast.makeText(this, getString(R.string.permission_denied), Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvLatitude = findViewById(R.id.tv_latitude)
        tvLongitude = findViewById(R.id.tv_longitude)
        btnGetLocation = findViewById(R.id.btn_get_location)
        spinnerMapType = findViewById(R.id.spinner_map_type)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        btnGetLocation.setOnClickListener {
            getCurrentLocation(true)
        }

        setupMapTypeSpinner()
        checkPermissions()
    }

    private fun setupMapTypeSpinner() {
        val mapTypes = arrayOf("Normal", "Satélite", "Terreno", "Híbrido")
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mapTypes)
        spinnerMapType.setAdapter(adapter)

        spinnerMapType.setOnItemClickListener { _, _, position, _ ->
            if (::mMap.isInitialized) {
                mMap.mapType = when (position) {
                    0 -> GoogleMap.MAP_TYPE_NORMAL
                    1 -> GoogleMap.MAP_TYPE_SATELLITE
                    2 -> GoogleMap.MAP_TYPE_TERRAIN
                    3 -> GoogleMap.MAP_TYPE_HYBRID
                    else -> GoogleMap.MAP_TYPE_NORMAL
                }
            }
        }

        // Valor inicial
        spinnerMapType.setText(mapTypes[0], false)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        setupMapControls()
        
        // Funcionalidad adicional: Permitir que el usuario agregue marcadores tocando el mapa
        mMap.setOnMapClickListener { latLng ->
            mMap.addMarker(MarkerOptions()
                .position(latLng)
                .title(getString(R.string.marker_added))
                .snippet("Lat: ${latLng.latitude}, Lng: ${latLng.longitude}"))
                ?.showInfoWindow() // Mostrar InfoWindow inmediatamente
        }
    }

    private fun checkPermissions() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun setupMapControls() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            if (::mMap.isInitialized) {
                mMap.isMyLocationEnabled = true
                mMap.uiSettings.isZoomControlsEnabled = true
                mMap.uiSettings.isMyLocationButtonEnabled = false // Usamos nuestro propio FAB
                
                // Ajustar el padding del mapa para que los controles de Google no queden ocultos
                // tras nuestra tarjeta de coordenadas (aprox 100dp en el fondo)
                val paddingBottom = (116 * resources.displayMetrics.density).toInt()
                mMap.setPadding(0, 0, 0, paddingBottom)

                // Centrar inicialmente si ya tenemos permiso
                getCurrentLocation(false)
            }
        }
    }

    private fun getCurrentLocation(addMarker: Boolean) {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            checkPermissions()
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            location?.let {
                val currentLatLng = LatLng(it.latitude, it.longitude)
                
                if (addMarker) {
                    mMap.clear() // Limpiar para el marcador principal
                    mMap.addMarker(MarkerOptions()
                        .position(currentLatLng)
                        .title(getString(R.string.marker_title))
                        .snippet("Ubicación actual"))
                }
                
                // Centrado automático con distintos niveles de zoom (funcionalidad adicional)
                val zoomLevel = if (addMarker) 18f else 15f
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, zoomLevel))
                
                tvLatitude.text = getString(R.string.latitude_value, it.latitude.toString())
                tvLongitude.text = getString(R.string.longitude_value, it.longitude.toString())
            } ?: run {
                Toast.makeText(this, getString(R.string.gps_error), Toast.LENGTH_SHORT).show()
            }
        }
    }
}
