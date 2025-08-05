package com.gym.gymfitness;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class profileActivity extends AppCompatActivity {
    boolean connection = false;
    EditText weightEditText, heightEditText;
    TextView nameTextView, weightLossCalTextView, maintainCalTextView, weightGainCalTextView;

    FirebaseAuth auth;
    DatabaseReference db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize Views
        nameTextView = findViewById(R.id.tv_name);
        weightEditText = findViewById(R.id.profileWeight);
        heightEditText = findViewById(R.id.profileHeight);
        weightLossCalTextView = findViewById(R.id.weightLossCal);
        maintainCalTextView = findViewById(R.id.maintainCal);
        weightGainCalTextView = findViewById(R.id.weightGainCal);

        auth = FirebaseAuth.getInstance();
        db = FirebaseDatabase.getInstance().getReference();

        // Load user name from SharedPreferences or intent
        SharedPreferences sharedPreferences = getSharedPreferences("user", MODE_PRIVATE);
        String name = sharedPreferences.getString("name", "");

        nameTextView.setText(name);

        if (!NetworkUtil.isNetworkConnected(this)) {
            Toast.makeText(this, "No internet connection!", Toast.LENGTH_LONG).show();
            connection = false;
        } else {
            connection = true;
        }

        fetchCalorieInfo();

        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateCaloricNeeds();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };
        weightEditText.addTextChangedListener(textWatcher);
        heightEditText.addTextChangedListener(textWatcher);

        setupBottomNavigationView();

        Button saveButton = findViewById(R.id.btn_save);
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveCalorieInfo();
            }
        });

        Button signOutButton = findViewById(R.id.tv_sign_out);
        signOutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                auth.signOut();
                startActivity(new Intent(profileActivity.this, SignIn.class));
                finish();
            }
        });
    }

    public void saveCalorieInfo() {
        String uid = auth.getCurrentUser().getUid();
        Map<String, Object> user = new HashMap<>();
        user.put("weight", weightEditText.getText().toString());
        user.put("height", heightEditText.getText().toString());
        user.put("weightLossCalories", weightLossCalTextView.getText().toString());
        user.put("maintainCalories", maintainCalTextView.getText().toString());
        user.put("weightGainCalories", weightGainCalTextView.getText().toString());

        db.child("users").child(uid).setValue(user)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(profileActivity.this, "Calorie info saved successfully!", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(profileActivity.this, "Error saving calorie info", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    public void fetchCalorieInfo() {
        String uid = auth.getCurrentUser().getUid();
        db.child("users").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String weight = snapshot.child("weight").getValue(String.class);
                    String height = snapshot.child("height").getValue(String.class);
                    String weightLossCalories = snapshot.child("weightLossCalories").getValue(String.class);
                    String maintainCalories = snapshot.child("maintainCalories").getValue(String.class);
                    String weightGainCalories = snapshot.child("weightGainCalories").getValue(String.class);

                    weightEditText.setText(weight);
                    heightEditText.setText(height);
                    weightLossCalTextView.setText(weightLossCalories);
                    maintainCalTextView.setText(maintainCalories);
                    weightGainCalTextView.setText(weightGainCalories);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(profileActivity.this, "Error fetching calorie info", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void updateCaloricNeeds() {
        try {
            int weight = Integer.parseInt(weightEditText.getText().toString());
            int height = Integer.parseInt(heightEditText.getText().toString());

            int weightLossCalories = calculateCalories(weight, height, 1.2, 0.85); // 15% deficit
            int maintainCalories = calculateCalories(weight, height, 1.2, 1.0);    // Maintenance
            int weightGainCalories = calculateCalories(weight, height, 1.2, 1.15); // 15% surplus

            weightLossCalTextView.setText(String.format("%d kCal", weightLossCalories));
            maintainCalTextView.setText(String.format("%d kCal", maintainCalories));
            weightGainCalTextView.setText(String.format("%d kCal", weightGainCalories));
        } catch (NumberFormatException e) {
            // Don't show a toast message if the fields are empty or incorrect
        }
    }

    private void setupBottomNavigationView() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            Intent intent = null;

            if (itemId == R.id.navigation_home) {
                intent = new Intent(this, MainActivity.class);
            } else if (itemId == R.id.navigation_workout) {
                intent = new Intent(this, WorkoutCategories.class);
            } else if (itemId == R.id.navigation_plan) {
                intent = new Intent(this, workoutPlans.class);
            } else if (itemId == R.id.navigation_profile) {
                // Current activity, no action needed
                return true;
            } else {
                return false;
            }

            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
            }

            return true;

        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.navigation_profile);
    }

    private int calculateCalories(int weight, int height, double activityFactor, double goalFactor) {
        // Simplified calculation using only weight and height
        int baseCalories = (int) ((10 * weight + 6.25 * height) * activityFactor);
        return (int) (baseCalories * goalFactor);
    }
}
