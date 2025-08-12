package com.example.mylocation

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat

class LocationTrack(private val mContext: Context) : LocationListener {

    private var checkGPS = false
    private var checkNetwork = false
    private var canGetLocation = false

    private var location: Location? = null
    var latitude = 0.0
        private set
    var longitude = 0.0
        private set

    companion object {
        private const val MIN_DISTANCE_CHANGE_FOR_UPDATES = 10f // meters
        private const val MIN_TIME_BW_UPDATES = 1000L * 60 // 1 minute
    }

    private var locationManager: LocationManager? = null

    init {
        getLocation()
    }

    fun getLocation(): Location? {
        try {
            locationManager = mContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager

            checkGPS = locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true
            checkNetwork = locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true

            if (!checkGPS && !checkNetwork) {
                Toast.makeText(mContext, "No Service Provider is available", Toast.LENGTH_SHORT).show()
                canGetLocation = false
                return null
            }

            canGetLocation = true

            if (ActivityCompat.checkSelfPermission(
                    mContext,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(
                    mContext,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // Permissions not granted - caller should request
                return null
            }

            if (checkNetwork) {
                locationManager?.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    MIN_TIME_BW_UPDATES,
                    MIN_DISTANCE_CHANGE_FOR_UPDATES,
                    this
                )
                location = locationManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                location?.let {
                    latitude = it.latitude
                    longitude = it.longitude
                }
            }

            if (checkGPS && location == null) {
                locationManager?.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    MIN_TIME_BW_UPDATES,
                    MIN_DISTANCE_CHANGE_FOR_UPDATES,
                    this
                )
                location = locationManager?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                location?.let {
                    latitude = it.latitude
                    longitude = it.longitude
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return location
    }

    fun canGetLocation(): Boolean = canGetLocation

    fun showSettingsAlert() {
        AlertDialog.Builder(mContext)
            .setTitle("GPS is not Enabled!")
            .setMessage("Do you want to turn on GPS?")
            .setPositiveButton("Yes") { _, _ ->
                val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) // Needed if mContext is ApplicationContext
                mContext.startActivity(intent)
            }
            .setNegativeButton("No") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    fun stopListener() {
        if (locationManager != null) {
            if (ActivityCompat.checkSelfPermission(
                    mContext,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(
                    mContext,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                locationManager?.removeUpdates(this)
            }
        }
    }

    override fun onLocationChanged(loc: Location) {
        location = loc
        latitude = loc.latitude
        longitude = loc.longitude
    }

    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
        // Deprecated, no-op
    }

    override fun onProviderEnabled(provider: String) {}

    override fun onProviderDisabled(provider: String) {}
}
