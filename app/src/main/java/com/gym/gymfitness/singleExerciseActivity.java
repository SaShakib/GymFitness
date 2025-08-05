package com.gym.gymfitness;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import pl.droidsonroids.gif.GifImageView;

public class singleExerciseActivity extends AppCompatActivity {

    private static final String TAG = "SingleExerciseActivity";
    private static final String API_URL = "https://exercisedb.p.rapidapi.com/exercises/exercise/";
    private static final String API_KEY = "eb49521562msh313dc79b9ff4c2bp1f7e91jsn0550d3e3f1f1";
    private static final String API_HOST = "exercisedb.p.rapidapi.com";

    private GifImageView topImageView;
    private TextView topTextView, titleTextView, subtitleTextView, detailTitle, detailSubtitle;
    private String exerciseId, name, gifUrl, targetMuscles;

    private FirebaseAuth auth;
    private DatabaseReference db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_single_exercise);

        topImageView = findViewById(R.id.topImageView);
        topTextView = findViewById(R.id.topTextView);
        titleTextView = findViewById(R.id.titleTextView);
        subtitleTextView = findViewById(R.id.subtitleTextView);
        detailTitle = findViewById(R.id.detailTitle);
        detailSubtitle = findViewById(R.id.detailSubtitle);

        auth = FirebaseAuth.getInstance();
        db = FirebaseDatabase.getInstance().getReference();

        exerciseId = getIntent().getStringExtra("EXERCISE_ID");
        Log.d(TAG, "onCreate: exerciseId: " + exerciseId);
        new FetchSingleExerciseTask().execute();

        Button addToPlan = findViewById(R.id.addToPlan);
        addToPlan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddToPlanDialog();
            }
        });
    }

    private void showAddToPlanDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.popup_add_exercise, null);
        builder.setView(dialogView);

        Spinner daySpinner = dialogView.findViewById(R.id.daySpinner);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.days_of_week, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        daySpinner.setAdapter(adapter);

        builder.setPositiveButton("Save", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int id) {
                String selectedDay = daySpinner.getSelectedItem().toString();
                saveExerciseToDatabase(selectedDay);
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int id) {
                dialog.dismiss();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void saveExerciseToDatabase(String day) {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference ref = database.getReference().child("Users");

        String uid = auth.getCurrentUser().getUid();
        String wref = ref.child(uid).child("workouts").child(day).push().getKey();
        Exercise exercise = new Exercise(exerciseId, name, gifUrl, targetMuscles);

        ref.child(uid).child("workouts").child(day).child(wref).setValue(exercise)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Log.d(TAG, "saveExerciseToDatabase: " + day);

                        Toast.makeText(singleExerciseActivity.this, "Exercise added to " + day + " plan!", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(singleExerciseActivity.this, "Error adding exercise to plan", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private class FetchSingleExerciseTask extends AsyncTask<Void, Void, String> {

        @Override
        protected String doInBackground(Void... voids) {
            HttpURLConnection urlConnection = null;
            BufferedReader reader = null;

            try {
                URL url = new URL(API_URL + exerciseId);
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
                Log.e(TAG, "Error fetching exercise details: ", e);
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
            if (result != null) {
                try {
                    JSONObject exerciseJson = new JSONObject(result);
                    name = exerciseJson.getString("name");
                    gifUrl = exerciseJson.getString("gifUrl");
                    targetMuscles = exerciseJson.getString("target");
                    JSONArray instructions = exerciseJson.getJSONArray("instructions");

                    topTextView.setText(name);
                    Glide.with(singleExerciseActivity.this).asGif().load(gifUrl).into(topImageView);
                    titleTextView.setText("TARGET MUSCLES:");
                    subtitleTextView.setText(targetMuscles);

                    StringBuilder formattedInstructions = new StringBuilder();
                    for (int i = 0; i < instructions.length(); i++) {
                        formattedInstructions.append(i + 1).append(". ").append(instructions.getString(i)).append("\n");
                    }
                    detailSubtitle.setText(formattedInstructions.toString());

                } catch (JSONException e) {
                    Log.e(TAG, "Error parsing JSON: ", e);
                }
            } else {
                Log.e(TAG, "Error: Result is null");
            }
        }
    }
}
