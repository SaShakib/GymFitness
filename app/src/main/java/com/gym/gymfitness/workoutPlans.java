package com.gym.gymfitness;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class workoutPlans extends AppCompatActivity {
    boolean connection = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout_plans);

        if (!NetworkUtil.isNetworkConnected(this)) {
            Toast.makeText(this, "No internet connection!", Toast.LENGTH_LONG).show();
            connection = false;
        } else {
            connection = true;
        }

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            if (!connection) {
                Toast.makeText(this, "No internet connection!", Toast.LENGTH_LONG).show();
                return false;
            } else {
                int itemId = item.getItemId();
                Intent intent = null;

                if (itemId == R.id.navigation_home) {
                    intent = new Intent(workoutPlans.this, MainActivity.class);
                } else if (itemId == R.id.navigation_workout) {
                    intent = new Intent(workoutPlans.this, WorkoutCategories.class);
                } else if (itemId == R.id.navigation_plan) {
                    return true;
                } else if (itemId == R.id.navigation_profile) {
                    intent = new Intent(workoutPlans.this, profileActivity.class);
                }

                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);

                }
                return true;
            }
        });

        findViewById(R.id.cardViewWorkoutPlans1).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDailyExercisesActivity("Sunday");
            }
        });

        findViewById(R.id.cardViewWorkoutPlans2).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDailyExercisesActivity("Monday");
            }
        });

        findViewById(R.id.cardViewWorkoutPlans3).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDailyExercisesActivity("Tuesday");
            }
        });

        findViewById(R.id.cardViewWorkoutPlans4).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDailyExercisesActivity("Wednesday");
            }
        });

        findViewById(R.id.cardViewWorkoutPlans5).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDailyExercisesActivity("Thursday");
            }
        });

        findViewById(R.id.cardViewWorkoutPlans6).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDailyExercisesActivity("Friday");
            }
        });

        findViewById(R.id.cardViewWorkoutPlans7).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDailyExercisesActivity("Saturday");
            }
        });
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
        bottomNavigationView.setSelectedItemId(R.id.navigation_plan);
    }
}
