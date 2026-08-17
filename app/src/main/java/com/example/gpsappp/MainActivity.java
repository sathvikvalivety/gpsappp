package com.example.gpsappp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

public class MainActivity extends AppCompatActivity {

    TextView t1;
    Button b1;

    LocationManager LM;
    LocationListener LL;

    private static final int LOCATION_PERMISSION_REQUEST = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        t1 = findViewById(R.id.t1);
        b1 = findViewById(R.id.b1);

        LM = (LocationManager) getSystemService(LOCATION_SERVICE);

        LL = new LocationListener() {

            @Override
            public void onLocationChanged(@NonNull Location location) {

                t1.setText(
                        "Provider: " + location.getProvider()
                                + "\nLatitude: " + location.getLatitude()
                                + "\nLongitude: " + location.getLongitude()
                                + "\nAccuracy: " + location.getAccuracy() + "m"
                );
            }

            @Override
            public void onProviderEnabled(@NonNull String provider) {

                Toast.makeText(
                        MainActivity.this,
                        provider + " Enabled",
                        Toast.LENGTH_SHORT
                ).show();
            }

            @Override
            public void onProviderDisabled(@NonNull String provider) {

                Toast.makeText(
                        MainActivity.this,
                        provider + " Disabled",
                        Toast.LENGTH_SHORT
                ).show();
            }
        };

        b1.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                // Check location permission
                if (ActivityCompat.checkSelfPermission(
                        MainActivity.this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
                        && ActivityCompat.checkSelfPermission(
                        MainActivity.this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED) {

                    ActivityCompat.requestPermissions(
                            MainActivity.this,
                            new String[]{
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                            },
                            LOCATION_PERMISSION_REQUEST
                    );

                    return;
                }

                // Check whether location providers are enabled
                boolean gpsEnabled = LM.isProviderEnabled(LocationManager.GPS_PROVIDER);
                boolean networkEnabled = LM.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

                if (!gpsEnabled && !networkEnabled) {

                    Toast.makeText(
                            MainActivity.this,
                            "Please Enable GPS / Location Services",
                            Toast.LENGTH_LONG
                    ).show();

                    Intent intent = new Intent(
                            Settings.ACTION_LOCATION_SOURCE_SETTINGS
                    );

                    startActivity(intent);

                    return;
                }

                // Stop any existing updates before registering again
                LM.removeUpdates(LL);

                // Start location updates with 1000ms interval and 0m distance threshold for high responsiveness
                if (gpsEnabled) {
                    LM.requestLocationUpdates(
                            LocationManager.GPS_PROVIDER,
                            1000,
                            0,
                            LL,
                            Looper.getMainLooper()
                    );
                }

                if (networkEnabled) {
                    LM.requestLocationUpdates(
                            LocationManager.NETWORK_PROVIDER,
                            1000,
                            0,
                            LL,
                            Looper.getMainLooper()
                    );
                }

                // Try to get the last known location from both providers
                Location lastKnownGps = null;
                Location lastKnownNetwork = null;

                if (gpsEnabled) {
                    lastKnownGps = LM.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                }
                if (networkEnabled) {
                    lastKnownNetwork = LM.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                }

                // Pick the best/most recent last known location
                Location bestLocation = null;
                if (lastKnownGps != null && lastKnownNetwork != null) {
                    if (lastKnownGps.getTime() > lastKnownNetwork.getTime()) {
                        bestLocation = lastKnownGps;
                    } else {
                        bestLocation = lastKnownNetwork;
                    }
                } else if (lastKnownGps != null) {
                    bestLocation = lastKnownGps;
                } else {
                    bestLocation = lastKnownNetwork;
                }

                if (bestLocation != null) {

                    t1.setText(
                            "Provider: " + bestLocation.getProvider() + " (Last Known)"
                                    + "\nLatitude: " + bestLocation.getLatitude()
                                    + "\nLongitude: " + bestLocation.getLongitude()
                                    + "\nAccuracy: " + bestLocation.getAccuracy() + "m"
                    );
                } else {

                    t1.setText(
                            "Location Service Started\n"
                                    + "Waiting for location..."
                    );
                }

                Toast.makeText(
                        MainActivity.this,
                        "Location updates started",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == LOCATION_PERMISSION_REQUEST) {

            if (grantResults.length > 0
                    && grantResults[0]
                    == PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(
                        MainActivity.this,
                        "Permission granted. Click Start the GPS again.",
                        Toast.LENGTH_LONG
                ).show();

            } else {

                Toast.makeText(
                        MainActivity.this,
                        "Location permission denied",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (LM != null && LL != null) {

            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED) {

                LM.removeUpdates(LL);
            }
        }
    }
}