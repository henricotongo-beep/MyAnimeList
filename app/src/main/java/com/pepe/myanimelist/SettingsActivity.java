// SettingsActivity.java
// Gère les préférences utilisateur sauvegardées via SharedPreferences.
// SharedPreferences = paires clé/valeur simples persistantes sur le téléphone.

package com.pepe.myanimelist;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class SettingsActivity extends AppCompatActivity {

    // Nom du fichier de préférences (SharedPreferences)
    private static final String PREFS_NOM = "AnimeTrackPrefs";

    private EditText editNom, editCleApi;
    private RadioGroup radioGroup;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Configurer la Toolbar
        Toolbar toolbar = findViewById(R.id.toolbarSettings);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Paramètres");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Ouvrir le fichier SharedPreferences
        prefs = getSharedPreferences(PREFS_NOM, MODE_PRIVATE);

        // Récupérer les vues
        editNom = findViewById(R.id.editNomUtilisateur);
        editCleApi = findViewById(R.id.editCleApi);
        radioGroup = findViewById(R.id.radioGroupThematique);
        Button btnSauvegarder = findViewById(R.id.btnSauvegarder);

        // Charger les valeurs déjà sauvegardées
        // Le deuxième argument est la valeur par défaut si la clé n'existe pas
        editNom.setText(prefs.getString("nom_utilisateur", ""));
        editCleApi.setText(prefs.getString("cle_api", ""));

        String thematique = prefs.getString("thematique", "anime");
        if (thematique.equals("manga")) {
            radioGroup.check(R.id.radioManga);
        } else if (thematique.equals("mixte")) {
            radioGroup.check(R.id.radioMixte);
        } else {
            radioGroup.check(R.id.radioAnime);
        }

        // Bouton sauvegarder
        btnSauvegarder.setOnClickListener(v -> sauvegarderParametres());
    }

    // Sauvegarder les paramètres avec SharedPreferences
    private void sauvegarderParametres() {
        // Editor = outil pour modifier les SharedPreferences
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("nom_utilisateur", editNom.getText().toString().trim());
        editor.putString("cle_api", editCleApi.getText().toString().trim());

        // Déterminer la thématique choisie
        int selectedId = radioGroup.getCheckedRadioButtonId();
        if (selectedId == R.id.radioManga) {
            editor.putString("thematique", "manga");
        } else if (selectedId == R.id.radioMixte) {
            editor.putString("thematique", "mixte");
        } else {
            editor.putString("thematique", "anime");
        }

        // apply() sauvegarde en arrière-plan (commit() est synchrone)
        editor.apply();

        Toast.makeText(this, "Paramètres sauvegardés ✅", Toast.LENGTH_SHORT).show();
        finish(); // Retourner à l'écran précédent
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}