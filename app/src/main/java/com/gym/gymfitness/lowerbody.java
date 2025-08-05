package com.gym.gymfitness;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class lowerbody extends AppCompatActivity {

    private CardView lowerLegsCard, upperLegsCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lowerbody); // Make sure this matches your layout file name

        initViews();
        setupListeners();
    }

    private void initViews() {
        // Initialize the CardView references
        lowerLegsCard = findViewById(R.id.lowerlegs);
        upperLegsCard = findViewById(R.id.upperlegs);
    }

    private void setupListeners() {
        // Set onClickListeners for each CardView
        lowerLegsCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Placeholder action, replace with your own logic
                processExercise("lower legs");
            }
        });

        upperLegsCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processExercise("upper legs");
            }
        });
    }

    private void processExercise(String category) {

        Intent i = new Intent(lowerbody.this, ExerciseList.class);
        i.putExtra("category", category);
    }
}
