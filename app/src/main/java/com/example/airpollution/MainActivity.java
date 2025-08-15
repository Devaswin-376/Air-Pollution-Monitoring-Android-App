package com.example.airpollution;

import android.os.Bundle;
import android.os.Handler;
import android.widget.TextView;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {
    // API Configuration
    private static final String CHANNEL_ID = "2851525";  // Replace with your ThingSpeak Channel ID
    private static final String READ_API_KEY = "SHACKBE7JNIZNA76";  // Replace with your Read API Key
    private static final String API_URL = "https://api.thingspeak.com/channels/" + CHANNEL_ID + "/feeds.json?api_key=" + READ_API_KEY + "&results=1";

    // UI Components
    private TextView textViewData;
    private Handler handler = new Handler(); // Handler for periodic updates
    private static final int REFRESH_INTERVAL = 15000; // 10 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textViewData = findViewById(R.id.textViewData);

        // Start periodic data updates
        startDataRefresh();
    }

    private void fetchThingSpeakData() {
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, API_URL, null,
                response -> {
                    try {
                        JSONArray feeds = response.getJSONArray("feeds");
                        Log.d("API_RESPONSE", response.toString());
                        if (feeds.length() > 0) {
                            JSONObject latestEntry = feeds.getJSONObject(feeds.length() - 1); // Get latest entry
                            String airPollutionRaw = latestEntry.optString("field1", "").trim();
                            String timestamp = latestEntry.optString("created_at", "N/A"); // Get timestamp
                            // ✅ Extract only the first valid number from the multi-value response
                            String[] values = airPollutionRaw.split("\\r?\\n"); // Split by newline
                            String firstValue = values[0]; // Get the first value

                            if (!firstValue.isEmpty() && firstValue.matches("\\d+")) { // Ensure it's a valid number
                                int airPollution = Integer.parseInt(firstValue.trim());
                                textViewData.setText("PPM: " + airPollution+"\n Updated :"+timestamp);
                            } else {
                                textViewData.setText("Invalid data received");
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        textViewData.setText("Error parsing data.");
                    }
                },
                error -> {
                    Log.e("API_ERROR", error.toString());
                    textViewData.setText("Error fetching data.");
                });

        queue.add(jsonObjectRequest);
    }

    private void startDataRefresh() {
        // Runnable to refresh data every 10 seconds
        // Runnable to refresh data every 10 seconds
        Runnable refreshTask = new Runnable() {
            @Override
            public void run() {
                fetchThingSpeakData(); // Fetch new data
                handler.postDelayed(this, REFRESH_INTERVAL); // Schedule next update
            }
        };

        handler.post(refreshTask); // Start the periodic updates
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null); // Stop updates when activity is destroyed
    }
}
