package com.gym.gymfitness;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageView;

import java.util.Calendar;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {
    private ImageView imageViewWorkoutPlan;
    private TextView textViewWorkoutPlan;
    private CardView cardViewAllWorkout;
    private CardView upperBodyCardView;
    private CardView lowerBodyCardView;



    boolean connection = false;
    TextView greetingName;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imageViewWorkoutPlan = findViewById(R.id.imageViewWorkoutPlan);
        cardViewAllWorkout = findViewById(R.id.cardView1);
        upperBodyCardView = findViewById(R.id.cardView2);
        lowerBodyCardView = findViewById(R.id.cardView3);


        // Set the image and text based on the current day
        setWorkoutPlan();



        if (!NetworkUtil.isNetworkConnected(this)) {
            Toast.makeText(this, "No internet connection!", Toast.LENGTH_LONG).show();
            connection = false;
        } else {
            connection = true;

            upperBodyCardView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Navigate to UpperBodyActivity
                    startActivity(new Intent(MainActivity.this, upperbody.class));
                }
            });

            lowerBodyCardView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Navigate to LowerBodyActivity
                    startActivity(new Intent(MainActivity.this, lowerbody.class));
                }
            });
            cardViewAllWorkout.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, ExerciseList.class);
                intent.putExtra("category", "all");
                startActivity(intent);
            });

            // Get the user's email and name from SharedPreferences
            SharedPreferences sharedPreferences = getSharedPreferences("user", MODE_PRIVATE);
            String name = sharedPreferences.getString("name", "");
            greetingName = findViewById(R.id.greetingName);
            greetingName.setText(name);

            BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
            bottomNavigationView.setSelectedItemId(R.id.navigation_home);
            bottomNavigationView.setOnNavigationItemSelectedListener(item -> {

                if (!connection) {
                    Toast.makeText(this, "No internet connection!", Toast.LENGTH_LONG).show();
                }

                else {
                    int itemId = item.getItemId();
                    Intent intent = null;
                    if (itemId == R.id.navigation_home) {
                        // No action if we're already on the home

                        return true;
                    } else if (itemId == R.id.navigation_workout) {
                        intent = new Intent(MainActivity.this, WorkoutCategories.class);

                    } else if (itemId == R.id.navigation_plan) {
                        intent = new Intent(MainActivity.this, workoutPlans.class);

                    } else if (itemId == R.id.navigation_profile) {
                        intent = new Intent(MainActivity.this, profileActivity.class);

                    }

                    if (intent != null) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);

                    }
                    return true;
                }
                    return false;

            });


        }


    }


    private void setWorkoutPlan() {
        // Get the current day of the week
        Calendar calendar = Calendar.getInstance();
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);

        // Define arrays for days and image resources
        String[] days = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
        int[] images = {
                R.drawable.sunday, R.drawable.monday, R.drawable.tuesday,
                R.drawable.wednesday, R.drawable.thursday, R.drawable.friday, R.drawable.saturday
        };

        // Calendar.DAY_OF_WEEK returns 1 for Sunday, 2 for Monday, ..., 7 for Saturday
        String today = days[dayOfWeek - 1]; // Adjusting for zero-based index
        int imageRes = images[dayOfWeek - 1]; // Adjusting for zero-based index
        CardView cardViewWorkoutPlan = findViewById(R.id.cardViewWorkoutPlan);
        cardViewWorkoutPlan.setOnClickListener(v -> {
            openDailyExercisesActivity(today);
        });
        // Set the text and image
        imageViewWorkoutPlan.setImageResource(imageRes);
    }
    private void openDailyExercisesActivity(String day) {
        Intent intent = new Intent(this, DailyExercisesActivity.class);
        intent.putExtra("day", day);
        startActivity(intent);
    }
    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.navigation_home);
    }
}