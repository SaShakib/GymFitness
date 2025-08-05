package com.gym.gymfitness;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class upperbody extends AppCompatActivity {

    // CardViews for each muscle group
    private CardView chestCard, upperArmsCard, lowerArmsCard, shoulderCard, backCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upperbody); // Ensure your layout file is correctly referenced

        initViews();
        setupListeners();
    }

    private void initViews() {
        chestCard = findViewById(R.id.chest);
        upperArmsCard = findViewById(R.id.upperarms);
        lowerArmsCard = findViewById(R.id.lowerarms);
        shoulderCard = findViewById(R.id.shoulder);
        backCard = findViewById(R.id.back);
    }

    private void setupListeners() {
        chestCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processExercise("chest");
            }
        });
        backCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processExercise("back");
            }
        });
        upperArmsCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processExercise("upper arms");
            }
        });

        lowerArmsCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processExercise("lower arms");
            }
        });

        shoulderCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processExercise("shoulders");
            }
        });
    }

    public void processExercise(String name) {
        Intent i = new Intent(this, ExerciseList.class);
        i.putExtra("category", name);
        startActivity(i);

    }
}