// Anime.java
// Cette classe représente un animé dans notre application.
// Elle sert à la fois pour les résultats TMDB et pour la collection personnelle.

package com.pepe.myanimelist;

import java.io.Serializable;

// Serializable permet de passer l'objet entre activités via Intent
public class Anime implements Serializable {

    // --- Données venant de TMDB (internet) ---
    private int tmdbId;          // Identifiant unique TMDB
    private String titre;        // Titre du film/série
    private String synopsis;     // Description
    private String affiche;      // Chemin de l'image (ex: /abc123.jpg)
    private double noteTmdb;     // Note TMDB sur 10
    private String dateSortie;   // Date de sortie

    // --- Données personnelles (sauvegardées localement) ---
    private String statut;       // "À voir", "En cours", "Vu"
    private float notePersonnelle; // Note personnelle sur 5
    private String avis;         // Commentaire écrit par l'utilisateur
    private String dateVisionnage; // Date à laquelle l'utilisateur l'a vu

    // Constructeur vide (obligatoire)
    public Anime() {}

    // Constructeur pour les résultats TMDB
    public Anime(int tmdbId, String titre, String synopsis,
                 String affiche, double noteTmdb, String dateSortie) {
        this.tmdbId = tmdbId;
        this.titre = titre;
        this.synopsis = synopsis;
        this.affiche = affiche;
        this.noteTmdb = noteTmdb;
        this.dateSortie = dateSortie;
        // Valeurs par défaut pour les données personnelles
        this.statut = "À voir";
        this.notePersonnelle = 0;
        this.avis = "";
        this.dateVisionnage = "";
    }

    // --- Getters et Setters ---
    // (clic droit → Generate → Getters and Setters dans Android Studio)

    public int getTmdbId() { return tmdbId; }
    public void setTmdbId(int tmdbId) { this.tmdbId = tmdbId; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getSynopsis() { return synopsis; }
    public void setSynopsis(String synopsis) { this.synopsis = synopsis; }

    public String getAffiche() { return affiche; }
    public void setAffiche(String affiche) { this.affiche = affiche; }

    public double getNoteTmdb() { return noteTmdb; }
    public void setNoteTmdb(double noteTmdb) { this.noteTmdb = noteTmdb; }

    public String getDateSortie() { return dateSortie; }
    public void setDateSortie(String dateSortie) { this.dateSortie = dateSortie; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public float getNotePersonnelle() { return notePersonnelle; }
    public void setNotePersonnelle(float notePersonnelle) { this.notePersonnelle = notePersonnelle; }

    public String getAvis() { return avis; }
    public void setAvis(String avis) { this.avis = avis; }

    public String getDateVisionnage() { return dateVisionnage; }
    public void setDateVisionnage(String dateVisionnage) { this.dateVisionnage = dateVisionnage; }
}