package com.gym.gymfitness;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class WorkoutCategories extends AppCompatActivity {
boolean connection = false;
    private CardView cardViewAllWorkout;
    private CardView upperBodyCardView;
    private CardView lowerBodyCardView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout_categories);



        cardViewAllWorkout = findViewById(R.id.cardView1);
        upperBodyCardView = findViewById(R.id.cardView2);
        lowerBodyCardView = findViewById(R.id.cardView3);

        if (!NetworkUtil.isNetworkConnected(this)) {
            Toast.makeText(this, "No internet connection!", Toast.LENGTH_LONG).show();
            connection = false;
        } else {
            connection = true;

            upperBodyCardView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Navigate to UpperBodyActivity
                    startActivity(new Intent(WorkoutCategories.this, upperbody.class));
                }
            });

            lowerBodyCardView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Navigate to LowerBodyActivity
                    startActivity(new Intent(WorkoutCategories.this, lowerbody.class));
                }
            });
            cardViewAllWorkout.setOnClickListener(v -> {
                Intent intent = new Intent(WorkoutCategories.this, ExerciseList.class);
                intent.putExtra("category", "all");
                startActivity(intent);
            });
        }

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            if (!connection) {
                Toast.makeText(this, "No internet connection!", Toast.LENGTH_LONG).show();
            }

            else {
                int itemId = item.getItemId();
                Intent intent = null;
                if (itemId == R.id.navigation_home) {
                    intent = new Intent(WorkoutCategories.this, MainActivity.class);
                } else if (itemId == R.id.navigation_workout) {
                    return true;
                } else if (itemId == R.id.navigation_plan) {

                    intent = new Intent(WorkoutCategories.this, workoutPlans.class);
                } else if (itemId == R.id.navigation_profile) {
                    intent = new Intent(WorkoutCategories.this, profileActivity.class);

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
    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.navigation_workout);
    }

}