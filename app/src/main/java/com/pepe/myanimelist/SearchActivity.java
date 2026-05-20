// SearchActivity.java
// Écran de recherche : envoie une requête à l'API TMDB et affiche les résultats.
// La requête réseau se fait dans un thread en arrière-plan (Executors).

package com.pepe.myanimelist;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class SearchActivity extends AppCompatActivity {

    private EditText editRecherche;
    private ProgressBar progressBar;
    private RecyclerView recyclerResultats;
    private AnimeAdapter adapter;
    private List<Anime> resultats = new ArrayList<>();

    // Ta clé API TMDB (lue depuis SharedPreferences)
    private String cleApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        // Configurer la Toolbar avec bouton retour
        Toolbar toolbar = findViewById(R.id.toolbarSearch);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("🔍 Rechercher un animé");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // flèche retour
        }

        // Lire la clé API depuis SharedPreferences
        SharedPreferences prefs = getSharedPreferences("AnimeTrackPrefs", MODE_PRIVATE);
        cleApi = prefs.getString("cle_api", "");

        // Si la clé API n'est pas encore configurée
        if (cleApi.isEmpty()) {
            Toast.makeText(this,
                    "Configure ta clé API dans les Paramètres d'abord !",
                    Toast.LENGTH_LONG).show();
        }

        // Récupérer les vues
        editRecherche = findViewById(R.id.editRecherche);
        progressBar = findViewById(R.id.progressBar);
        recyclerResultats = findViewById(R.id.recyclerResultats);
        Button btnRechercher = findViewById(R.id.btnRechercher);

        // Configurer le RecyclerView
        recyclerResultats.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AnimeAdapter(this, resultats, new AnimeAdapter.OnAnimeClickListener() {
            @Override
            public void onClic(Anime anime) {
                // Aller à l'écran détail avec l'animé sélectionné
                Intent intent = new Intent(SearchActivity.this, DetailActivity.class);
                intent.putExtra("anime", anime);
                intent.putExtra("depuis_recherche", true); // Pour savoir d'où on vient
                startActivity(intent);
            }

            @Override
            public void onCliqueContextuel(Anime anime, View vue) {
                // Pas de menu contextuel sur les résultats de recherche
            }
        });
        recyclerResultats.setAdapter(adapter);

        // Clic sur le bouton Rechercher
        btnRechercher.setOnClickListener(v -> lancerRecherche());

        // Appuyer sur "Entrée" du clavier lance aussi la recherche
        editRecherche.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                lancerRecherche();
                return true;
            }
            return false;
        });
    }

    // Lance la recherche TMDB
    private void lancerRecherche() {
        String requete = editRecherche.getText().toString().trim();
        if (requete.isEmpty()) {
            Toast.makeText(this, "Tape le nom d'un animé", Toast.LENGTH_SHORT).show();
            return;
        }
        if (cleApi.isEmpty()) {
            Toast.makeText(this, "Configure ta clé API dans les Paramètres", Toast.LENGTH_LONG).show();
            return;
        }
        rechercherSurTMDB(requete);
    }

    // Effectue la requête HTTP vers TMDB dans un thread en arrière-plan
    private void rechercherSurTMDB(String requete) {
        // Afficher l'indicateur de chargement
        progressBar.setVisibility(View.VISIBLE);

        // Handler pour revenir sur le thread principal depuis le thread en arrière-plan
        Handler mainHandler = new Handler(Looper.getMainLooper());

        // Executors.newSingleThreadExecutor() crée un thread en arrière-plan
        // Android interdit les requêtes réseau sur le thread principal (= l'UI)
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                // Construire l'URL de recherche TMDB
                // On filtre sur le genre animation (16) ET on cherche par titre
                String urlString = "https://api.themoviedb.org/3/search/movie"
                        + "?api_key=" + cleApi
                        + "&query=" + java.net.URLEncoder.encode(requete, "UTF-8")
                        + "&language=fr-FR"
                        + "&with_genres=16"; // 16 = Animation

                URL url = new URL(urlString);
                HttpURLConnection connexion = (HttpURLConnection) url.openConnection();
                connexion.setRequestMethod("GET");
                connexion.setConnectTimeout(5000); // 5 secondes max pour se connecter
                connexion.setReadTimeout(5000);    // 5 secondes max pour lire

                int codeReponse = connexion.getResponseCode();

                if (codeReponse == 200) { // 200 = succès HTTP
                    // Lire la réponse JSON
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connexion.getInputStream())
                    );
                    StringBuilder sb = new StringBuilder();
                    String ligne;
                    while ((ligne = reader.readLine()) != null) {
                        sb.append(ligne);
                    }
                    reader.close();

                    // Parser le JSON
                    final List<Anime> nouveauxResultats = parserResultatsTMDB(sb.toString());

                    // Revenir sur le thread principal pour mettre à jour l'UI
                    mainHandler.post(() -> {
                        progressBar.setVisibility(View.GONE);
                        resultats.clear();
                        resultats.addAll(nouveauxResultats);
                        adapter.mettreAJourListe(new ArrayList<>(resultats));

                        if (resultats.isEmpty()) {
                            Toast.makeText(this, "Aucun résultat trouvé", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    mainHandler.post(() -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "Erreur serveur : " + codeReponse, Toast.LENGTH_SHORT).show();
                    });
                }
                connexion.disconnect();

            } catch (java.net.UnknownHostException e) {
                // Pas de connexion internet
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this,
                            "Pas de connexion internet. Vérifie ton réseau.",
                            Toast.LENGTH_LONG).show();
                });
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    // Parser la réponse JSON de TMDB et la convertir en liste d'Anime
    private List<Anime> parserResultatsTMDB(String jsonString) {
        List<Anime> liste = new ArrayList<>();
        try {
            JSONObject jsonObj = new JSONObject(jsonString);
            JSONArray results = jsonObj.getJSONArray("results");

            for (int i = 0; i < results.length(); i++) {
                JSONObject film = results.getJSONObject(i);

                int id = film.getInt("id");
                String titre = film.optString("title", "Titre inconnu");
                // "title" pour les films, "name" pour les séries
                if (titre.equals("Titre inconnu")) {
                    titre = film.optString("name", "Titre inconnu");
                }
                String synopsis = film.optString("overview", "Pas de synopsis disponible.");
                String affiche = film.optString("poster_path", "");
                double note = film.optDouble("vote_average", 0);
                String date = film.optString("release_date", "");
                if (date.isEmpty()) date = film.optString("first_air_date", "");

                liste.add(new Anime(id, titre, synopsis, affiche, note, date));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return liste;
    }

    // Gérer la flèche retour dans la Toolbar
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // Fermer cette activité et retourner à la précédente
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}