package com.example.mapapplication

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mapapplication.databinding.ActivityMapBinding
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MapActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMapBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // OSMDroid configuration
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        
        binding = ActivityMapBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupMap()
        loadPositions()

        binding.fabBack.setOnClickListener { finish() }
    }

    private fun setupMap() {
        binding.mapView.apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(12.0)
            // Default center if no data
            controller.setCenter(GeoPoint(33.5731, -7.5898)) // Casablanca as example
        }
    }

    private fun loadPositions() {
        binding.tvStatus.text = "Récupération des données..."
        
        RetrofitInstance.api.getPositions().enqueue(object : Callback<PositionResponse> {
            override fun onResponse(call: Call<PositionResponse>, response: Response<PositionResponse>) {
                if (response.isSuccessful) {
                    val positions = response.body()?.positions ?: emptyList()
                    displayMarkers(positions)
                    binding.tvStatus.text = "${positions.size} points trouvés"
                } else {
                    binding.tvStatus.text = "Erreur serveur"
                }
            }

            override fun onFailure(call: Call<PositionResponse>, t: Throwable) {
                binding.tvStatus.text = "Erreur de connexion"
                Toast.makeText(this@MapActivity, "Impossible de charger les données", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun displayMarkers(positions: List<Position>) {
        binding.mapView.overlays.clear()
        
        positions.forEach { pos ->
            val marker = Marker(binding.mapView)
            marker.position = GeoPoint(pos.latitude, pos.longitude)
            marker.title = "ID: ${pos.id}\nDate: ${pos.date}"
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            binding.mapView.overlays.add(marker)
        }
        
        if (positions.isNotEmpty()) {
            val lastPos = positions.first()
            binding.mapView.controller.animateTo(GeoPoint(lastPos.latitude, lastPos.longitude))
        }
        
        binding.mapView.invalidate()
    }

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }
}
