package com.gym.gymfitness;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;

public class Splash_screeen extends AppCompatActivity {

    private final int SPLASH_DISPLAY_LENGTH = 1000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screeen);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Create an Intent that will start the LoginActivity.
                SharedPreferences sharedPreferences = getSharedPreferences("user", MODE_PRIVATE);

                boolean logout = sharedPreferences.getBoolean("logout", true);
                Intent mainIntent = new Intent(Splash_screeen.this, MainActivity.class);
                if(logout) {
                   mainIntent  = new Intent(Splash_screeen.this, SignIn.class);
                }
                Splash_screeen.this.startActivity(mainIntent);
                Splash_screeen.this.finish();
            }
        }, SPLASH_DISPLAY_LENGTH);
    }

}
