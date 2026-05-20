// DetailActivity.java
// Affiche les détails d'un animé et permet d'ajouter des données personnelles.

package com.pepe.myanimelist;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.bumptech.glide.Glide;
import java.util.Calendar;

public class DetailActivity extends AppCompatActivity {

    private Anime anime;
    private CollectionManager collectionManager;
    private String dateVisionnageChoisie = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // Récupérer l'animé passé par l'Intent
        anime = (Anime) getIntent().getSerializableExtra("anime");
        if (anime == null) {
            Toast.makeText(this, "Erreur : animé introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        collectionManager = new CollectionManager(this);

        // Configurer la Toolbar
        Toolbar toolbar = findViewById(R.id.toolbarDetail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(anime.getTitre());
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Remplir les informations TMDB
        TextView textTitre = findViewById(R.id.textTitreDetail);
        TextView textDate = findViewById(R.id.textDateSortie);
        TextView textNote = findViewById(R.id.textNoteTmdb);
        TextView textSynopsis = findViewById(R.id.textSynopsis);
        ImageView imageGrande = findViewById(R.id.imageGrandeAffiche);

        textTitre.setText(anime.getTitre());
        textDate.setText("📅 Sortie : " + anime.getDateSortie());
        textNote.setText("⭐ Note TMDB : " + anime.getNoteTmdb() + "/10");
        textSynopsis.setText(anime.getSynopsis());

        // Charger l'affiche avec Glide
        Glide.with(this)
                .load("https://image.tmdb.org/t/p/w500" + anime.getAffiche())
                .placeholder(R.drawable.ic_launcher_background)
                .into(imageGrande);

        // Configurer le Spinner pour le statut
        Spinner spinnerStatut = findViewById(R.id.spinnerStatut);
        String[] statuts = {"À voir", "En cours", "Vu"};
        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, statuts
        );
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatut.setAdapter(adapterSpinner);

        // Pré-sélectionner le statut actuel de l'animé
        for (int i = 0; i < statuts.length; i++) {
            if (statuts[i].equals(anime.getStatut())) {
                spinnerStatut.setSelection(i);
            }
        }

        // RatingBar personnelle
        RatingBar ratingBar = findViewById(R.id.ratingPersonnelDetail);
        ratingBar.setRating(anime.getNotePersonnelle());

        // EditText pour l'avis
        EditText editAvis = findViewById(R.id.editAvis);
        editAvis.setText(anime.getAvis());

        // DatePickerDialog pour la date de visionnage
        TextView textDateChoisie = findViewById(R.id.textDateChoisie);
        if (!anime.getDateVisionnage().isEmpty()) {
            textDateChoisie.setText(anime.getDateVisionnage());
            dateVisionnageChoisie = anime.getDateVisionnage();
        }

        Button btnDate = findViewById(R.id.btnChoisirDate);
        btnDate.setOnClickListener(v -> {
            // Ouvrir le calendrier avec la date d'aujourd'hui par défaut
            Calendar cal = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, year, month, day) -> {
                        // month commence à 0, donc on ajoute 1
                        dateVisionnageChoisie = day + "/" + (month + 1) + "/" + year;
                        textDateChoisie.setText(dateVisionnageChoisie);
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
            );
            dialog.show();
        });

        // CheckBox favori et Switch recommander (facultatif, pour la complétude des widgets)
        CheckBox checkFavori = findViewById(R.id.checkFavori);
        Switch switchRecommander = findViewById(R.id.switchRecommander);

        // Bouton Ajouter à la collection
        Button btnAjouter = findViewById(R.id.btnAjouter);
        btnAjouter.setOnClickListener(v -> {
            // Récupérer les données personnelles saisies
            anime.setStatut(spinnerStatut.getSelectedItem().toString());
            anime.setNotePersonnelle(ratingBar.getRating());
            anime.setAvis(editAvis.getText().toString());
            anime.setDateVisionnage(dateVisionnageChoisie);

            // Sauvegarder dans la collection locale
            collectionManager.ajouterAnime(anime);

            Toast.makeText(this,
                    anime.getTitre() + " ajouté à ta collection ! 🎌",
                    Toast.LENGTH_SHORT).show();

            // Retourner à l'écran précédent
            finish();
        });
    }

    // Sauvegarder l'état en cas de rotation de l'écran
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        // Sauvegarder la date choisie pour ne pas la perdre si l'écran tourne
        outState.putString("dateVisionnage", dateVisionnageChoisie);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        // Restaurer la date après rotation
        dateVisionnageChoisie = savedInstanceState.getString("dateVisionnage", "");
        if (!dateVisionnageChoisie.isEmpty()) {
            TextView textDateChoisie = findViewById(R.id.textDateChoisie);
            textDateChoisie.setText(dateVisionnageChoisie);
        }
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