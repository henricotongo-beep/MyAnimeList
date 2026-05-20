// SplashActivity.java
// Premier écran affiché au lancement de l'app.
// Il affiche le logo 2 secondes puis redirige vers MainActivity.

package com.pepe.myanimelist;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;

    public class SplashActivity extends AppCompatActivity {

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_splash);

            // Handler = outil pour exécuter du code après un délai
            // Ici on attend 2000ms (2 secondes) avant de passer à MainActivity
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    // Créer l'intention d'aller vers MainActivity
                    Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                    startActivity(intent);
                    // Fermer SplashActivity pour qu'on ne puisse pas y revenir
                    finish();
                }
            }, 2000); // 2000 millisecondes = 2 secondes
        }
    }

