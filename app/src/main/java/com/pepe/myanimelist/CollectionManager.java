// CollectionManager.java
// Ce fichier gère la persistance locale de la collection d'animés.
// On utilise les fichiers internes Android (Context.MODE_PRIVATE).

package com.pepe.myanimelist;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CollectionManager {

    // Nom du fichier de sauvegarde sur le téléphone
    private static final String FICHIER = "collection.json";
    private Context context;

    public CollectionManager(Context context) {
        this.context = context;
    }

    // Lire tous les animés sauvegardés
    public List<Anime> lireCollection() {
        List<Anime> liste = new ArrayList<>();
        try {
            // Ouvrir le fichier interne en lecture
            FileInputStream fis = context.openFileInput(FICHIER);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            StringBuilder sb = new StringBuilder();
            String ligne;
            while ((ligne = reader.readLine()) != null) {
                sb.append(ligne);
            }
            reader.close();

            // Parser le JSON
            JSONArray jsonArray = new JSONArray(sb.toString());
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                Anime anime = jsonVersAnime(obj);
                liste.add(anime);
            }
        } catch (FileNotFoundException e) {
            // Fichier n'existe pas encore = collection vide, c'est normal
        } catch (Exception e) {
            e.printStackTrace();
        }
        return liste;
    }

    // Sauvegarder toute la liste
    public void sauvegarderCollection(List<Anime> liste) {
        try {
            JSONArray jsonArray = new JSONArray();
            for (Anime anime : liste) {
                jsonArray.put(animeVersJson(anime));
            }
            // Écrire dans le fichier interne
            FileOutputStream fos = context.openFileOutput(FICHIER, Context.MODE_PRIVATE);
            fos.write(jsonArray.toString().getBytes());
            fos.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Ajouter un animé à la collection
    public void ajouterAnime(Anime anime) {
        List<Anime> liste = lireCollection();
        // Vérifier qu'il n'est pas déjà dans la collection
        for (Anime a : liste) {
            if (a.getTmdbId() == anime.getTmdbId()) {
                return; // Déjà présent, on ne duplique pas
            }
        }
        liste.add(anime);
        sauvegarderCollection(liste);
    }

    // Supprimer un animé par son ID TMDB
    public void supprimerAnime(int tmdbId) {
        List<Anime> liste = lireCollection();
        liste.removeIf(a -> a.getTmdbId() == tmdbId);
        sauvegarderCollection(liste);
    }

    // Mettre à jour un animé existant
    public void mettreAJourAnime(Anime modifie) {
        List<Anime> liste = lireCollection();
        for (int i = 0; i < liste.size(); i++) {
            if (liste.get(i).getTmdbId() == modifie.getTmdbId()) {
                liste.set(i, modifie);
                break;
            }
        }
        sauvegarderCollection(liste);
    }

    // Convertir un objet JSON en Anime
    private Anime jsonVersAnime(JSONObject obj) throws Exception {
        Anime anime = new Anime();
        anime.setTmdbId(obj.getInt("tmdbId"));
        anime.setTitre(obj.getString("titre"));
        anime.setSynopsis(obj.optString("synopsis", ""));
        anime.setAffiche(obj.optString("affiche", ""));
        anime.setNoteTmdb(obj.optDouble("noteTmdb", 0));
        anime.setDateSortie(obj.optString("dateSortie", ""));
        anime.setStatut(obj.optString("statut", "À voir"));
        anime.setNotePersonnelle((float) obj.optDouble("notePersonnelle", 0));
        anime.setAvis(obj.optString("avis", ""));
        anime.setDateVisionnage(obj.optString("dateVisionnage", ""));
        return anime;
    }

    // Convertir un Anime en objet JSON
    private JSONObject animeVersJson(Anime anime) throws Exception {
        JSONObject obj = new JSONObject();
        obj.put("tmdbId", anime.getTmdbId());
        obj.put("titre", anime.getTitre());
        obj.put("synopsis", anime.getSynopsis());
        obj.put("affiche", anime.getAffiche());
        obj.put("noteTmdb", anime.getNoteTmdb());
        obj.put("dateSortie", anime.getDateSortie());
        obj.put("statut", anime.getStatut());
        obj.put("notePersonnelle", anime.getNotePersonnelle());
        obj.put("avis", anime.getAvis());
        obj.put("dateVisionnage", anime.getDateVisionnage());
        return obj;
    }
}