package com.gym.gymfitness;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class ExerciseList extends AppCompatActivity {

    private static final String TAG = "ExerciseList";
    private ArrayList<Exercise> exerciseList = new ArrayList<>();
    private RecyclerView recyclerView;
    private ExerciseAdapter exerciseAdapter;
    private ProgressBar progressBar;

    private String category;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercise_list);
        progressBar = findViewById(R.id.progressBar);


        category = getIntent().getStringExtra("category");

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        exerciseAdapter = new ExerciseAdapter(this, exerciseList);
        recyclerView.setAdapter(exerciseAdapter);

        // Start the AsyncTask to fetch data from the API
        new FetchExerciseTask().execute();
    }


    private class FetchExerciseTask extends AsyncTask<Void, Void, String> {

        private static final String API_KEY = "eb49521562msh313dc79b9ff4c2bp1f7e91jsn0550d3e3f1f1";
        private static final String API_HOST = "exercisedb.p.rapidapi.com";

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            progressBar.setVisibility(View.VISIBLE);
        }
        @Override
        protected String doInBackground(Void... voids) {
            HttpURLConnection urlConnection = null;
            BufferedReader reader = null;

            try {
                String apiUrl;
                if ("all".equals(category)) {
                    apiUrl = "https://exercisedb.p.rapidapi.com/exercises?limit=20";
                } else {
                    apiUrl = "https://exercisedb.p.rapidapi.com/exercises/bodyPart/" + category + "?limit=20";
                }

                URL url = new URL(apiUrl);
                urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.setRequestMethod("GET");
                urlConnection.setRequestProperty("X-RapidAPI-Key", API_KEY);
                urlConnection.setRequestProperty("X-RapidAPI-Host", API_HOST);

                urlConnection.connect();

                InputStreamReader inputStream = new InputStreamReader(urlConnection.getInputStream());
                reader = new BufferedReader(inputStream);
                StringBuilder stringBuilder = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    stringBuilder.append(line).append("\n");
                }

                return stringBuilder.toString();
            } catch (Exception e) {
                Log.e(TAG, "Error fetching exercise list: ", e);
                return null;
            } finally {
                if (urlConnection != null) {
                    urlConnection.disconnect();
                }
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (Exception e) {
                        Log.e(TAG, "Error closing reader: ", e);
                    }
                }
            }
        }


        @Override
        protected void onPostExecute(String result) {
            progressBar.setVisibility(View.GONE);

            if (result != null) {
                try {
                    JSONArray jsonArray = new JSONArray(result);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject exerciseJson = jsonArray.getJSONObject(i);
                        String id = exerciseJson.getString("id");
                        String name = exerciseJson.getString("name");
                        String gifUrl = exerciseJson.getString("gifUrl");
                        String target = exerciseJson.getString("target");

                        Exercise exercise = new Exercise(id, name, gifUrl, target);
                        exerciseList.add(exercise);
                    }
                    exerciseAdapter.notifyDataSetChanged();
                } catch (JSONException e) {
                    Log.e(TAG, "Error parsing JSON: ", e);
                }
            } else {
                Log.e(TAG, "Error: Result is null");
            }
        }
    }
}
