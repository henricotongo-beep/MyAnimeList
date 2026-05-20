// MainActivity.java
// Écran principal : affiche la collection personnelle d'animés.
// Gère le RecyclerView, le menu contextuel et la navigation.

package com.pepe.myanimelist;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerCollection;
    private AnimeAdapter adapter;
    private CollectionManager collectionManager;
    private List<Anime> listeAnimes;
    private TextView textVide;
    private Anime animeSelectionne; // Pour le menu contextuel

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Commentaire sur le cycle de vie :
        // onCreate est appelé une seule fois à la création de l'activité.
        // C'est ici qu'on initialise tout.

        // Configurer la Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Récupérer les vues
        recyclerCollection = findViewById(R.id.recyclerCollection);
        textVide = findViewById(R.id.textVide);
        FloatingActionButton fab = findViewById(R.id.fabRecherche);

        // Initialiser le gestionnaire de collection
        collectionManager = new CollectionManager(this);

        // Configurer le RecyclerView
        // LinearLayoutManager = les cartes s'affichent en colonne verticale
        recyclerCollection.setLayoutManager(new LinearLayoutManager(this));

        // Charger la collection et créer l'adapter
        listeAnimes = collectionManager.lireCollection();
        adapter = new AnimeAdapter(this, listeAnimes, new AnimeAdapter.OnAnimeClickListener() {
            @Override
            public void onClic(Anime anime) {
                // Clic simple : aller à l'écran détail
                Intent intent = new Intent(MainActivity.this, DetailActivity.class);
                intent.putExtra("anime", anime); // Passer l'animé à l'écran détail
                startActivity(intent);
            }

            @Override
            public void onCliqueContextuel(Anime anime, View vue) {
                // Clic long : garder l'animé sélectionné et afficher le menu contextuel
                animeSelectionne = anime;
                vue.showContextMenu();
            }
        });
        recyclerCollection.setAdapter(adapter);

        // Enregistrer le menu contextuel sur le RecyclerView
        registerForContextMenu(recyclerCollection);

        // Bouton flottant → aller à la recherche
        fab.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, SearchActivity.class));
        });

        // Afficher ou cacher le message "collection vide"
        mettreAJourAffichageVide();
    }

    // onResume est appelé chaque fois qu'on revient sur cet écran.
    // On recharge la collection car l'utilisateur a pu ajouter un animé.
    @Override
    protected void onResume() {
        super.onResume();
        listeAnimes = collectionManager.lireCollection();
        adapter.mettreAJourListe(listeAnimes);
        mettreAJourAffichageVide();
    }

    // onPause est appelé quand l'activité perd le focus (appel, autre app...).
    // Ici on n'a rien de spécial à faire car on sauvegarde dans DetailActivity.
    @Override
    protected void onPause() {
        super.onPause();
        // Commentaire : rien à sauvegarder ici, la collection est gérée par CollectionManager
    }

    // Sauvegarder l'état si le téléphone tourne, par exemple
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        // Commentaire : le RecyclerView se reconstruit depuis le fichier local, pas besoin
        // de sauvegarder la liste ici. Mais si on avait un filtre actif, on le sauvegarderait.
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        // Commentaire : restaurer l'état sauvegardé ci-dessus si nécessaire
    }

    // Créer le menu contextuel (qui apparaît au clic long)
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.menu_contextuel, menu);
    }

    // Gérer les clics sur le menu contextuel
    @Override
    public boolean onContextItemSelected(MenuItem item) {
        if (animeSelectionne == null) return false;

        if (item.getItemId() == R.id.ctxModifierStatut) {
            afficherDialogStatut(animeSelectionne);
            return true;
        } else if (item.getItemId() == R.id.ctxModifierNote) {
            Toast.makeText(this, "Ouvre la fiche pour modifier la note", Toast.LENGTH_SHORT).show();
            return true;
        } else if (item.getItemId() == R.id.ctxSupprimer) {
            // Demander confirmation avant de supprimer
            new AlertDialog.Builder(this)
                    .setTitle("Supprimer")
                    .setMessage("Supprimer " + animeSelectionne.getTitre() + " de ta collection ?")
                    .setPositiveButton("Oui", (dialog, which) -> {
                        collectionManager.supprimerAnime(animeSelectionne.getTmdbId());
                        listeAnimes = collectionManager.lireCollection();
                        adapter.mettreAJourListe(listeAnimes);
                        mettreAJourAffichageVide();
                        Toast.makeText(this, "Supprimé !", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
            return true;
        }
        return super.onContextItemSelected(item);
    }

    // Dialog pour changer le statut d'un animé
    private void afficherDialogStatut(Anime anime) {
        String[] statuts = {"À voir", "En cours", "Vu"};
        new AlertDialog.Builder(this)
                .setTitle("Changer le statut")
                .setItems(statuts, (dialog, which) -> {
                    anime.setStatut(statuts[which]);
                    collectionManager.mettreAJourAnime(anime);
                    adapter.mettreAJourListe(collectionManager.lireCollection());
                    Toast.makeText(this, "Statut mis à jour !", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    // Afficher ou cacher le message "collection vide"
    private void mettreAJourAffichageVide() {
        if (listeAnimes.isEmpty()) {
            textVide.setVisibility(View.VISIBLE);
            recyclerCollection.setVisibility(View.GONE);
        } else {
            textVide.setVisibility(View.GONE);
            recyclerCollection.setVisibility(View.VISIBLE);
        }
    }

    // Créer le menu en haut à droite (options)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    // Gérer les clics sur le menu d'options
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menuParametres) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (item.getItemId() == R.id.menuRecherche) {
            startActivity(new Intent(this, SearchActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}