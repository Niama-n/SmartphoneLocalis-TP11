package com.example.localisationsmartphone;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private RequestQueue volleyNetworkQueue;
    private TextView infoDisplayArea;
    private LocationManager gpsDataCoordinator;
    

    private String remoteApiEndpoint = "http://10.0.2.2/localisation/createPosition.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        infoDisplayArea = findViewById(R.id.tvInfo);
        volleyNetworkQueue = Volley.newRequestQueue(this);
        gpsDataCoordinator = (LocationManager) getSystemService(Context.LOCATION_SERVICE);


        if (infoDisplayArea != null) {
            infoDisplayArea.setOnClickListener(v -> sendPositionToServer(48.8583, 2.2945));
        }

        initializeTracking();
    }

    private void initializeTracking() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
        } else {
            startGpsTracking();
        }
    }

    private void startGpsTracking() {
        try {
            LocationListener locationListener = new LocationListener() {
                @Override
                public void onLocationChanged(@NonNull Location location) {
                    double currentLat = location.getLatitude();
                    double currentLong = location.getLongitude();

                    String locationStatusLog = String.format(Locale.US, "Latitude: %.5f\nLongitude: %.5f", currentLat, currentLong);
                    if (infoDisplayArea != null) {
                        infoDisplayArea.setText(locationStatusLog);
                    }
                    

                    sendPositionToServer(currentLat, currentLong);
                }
            };
            

            gpsDataCoordinator.requestLocationUpdates(LocationManager.GPS_PROVIDER, 5000, 5, locationListener);
            gpsDataCoordinator.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 5000, 5, locationListener);
            
        } catch (SecurityException e) {
            Log.e("GPS_ERROR", "Location permission denied");
        }
    }

    private void sendPositionToServer(final double currentLat, final double currentLong) {
        StringRequest positionPostRequest = new StringRequest(Request.Method.POST, remoteApiEndpoint,
                response -> {
                    Log.d("SERVER_RESPONSE", "Success: " + response);
                    Toast.makeText(this, "Position synchronized successfully", Toast.LENGTH_SHORT).show();
                },
                error -> {
                    if (error.networkResponse != null) {
                        String errorMessage = new String(error.networkResponse.data, StandardCharsets.UTF_8);
                        Log.e("SERVER_ERROR", errorMessage);
                        Toast.makeText(this, "Synchronization error", Toast.LENGTH_SHORT).show();
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> payloadMap = new HashMap<>();
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);

                payloadMap.put("latitude", String.valueOf(currentLat));
                payloadMap.put("longitude", String.valueOf(currentLong));
                payloadMap.put("date_position", dateFormat.format(new Date()));
                
                String clientHardwareId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
                payloadMap.put("imei", clientHardwareId != null ? clientHardwareId : "UNKNOWN_DEVICE");
                
                return payloadMap;
            }
        };
        volleyNetworkQueue.add(positionPostRequest);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startGpsTracking();
        }
    }
}