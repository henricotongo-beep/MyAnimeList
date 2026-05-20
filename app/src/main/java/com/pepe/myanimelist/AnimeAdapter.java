// AnimeAdapter.java
// L'adaptateur explique au RecyclerView comment afficher chaque élément de la liste.
// Il crée des "ViewHolder" (boîtes qui contiennent les vues d'une carte).

package com.pepe.myanimelist;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class AnimeAdapter extends RecyclerView.Adapter<AnimeAdapter.AnimeViewHolder> {

    private Context context;
    private List<Anime> listeAnimes;
    private OnAnimeClickListener listener; // Interface pour gérer les clics

    // Interface pour communiquer les clics vers l'activité
    public interface OnAnimeClickListener {
        void onClic(Anime anime);               // Clic simple → aller au détail
        void onCliqueContextuel(Anime anime, View vue); // Clic long → menu contextuel
    }

    // Constructeur
    public AnimeAdapter(Context context, List<Anime> listeAnimes, OnAnimeClickListener listener) {
        this.context = context;
        this.listeAnimes = listeAnimes;
        this.listener = listener;
    }

    // Étape 1 : Android crée une nouvelle carte (ViewHolder)
    @NonNull
    @Override
    public AnimeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // "Gonfler" le XML item_anime.xml pour en faire une vue Java
        View vue = LayoutInflater.from(context).inflate(R.layout.item_anime, parent, false);
        return new AnimeViewHolder(vue);
    }

    // Étape 2 : Android remplit la carte avec les données de l'animé à la position donnée
    @Override
    public void onBindViewHolder(@NonNull AnimeViewHolder holder, int position) {
        Anime anime = listeAnimes.get(position);

        // Remplir les champs texte
        holder.textTitre.setText(anime.getTitre());
        holder.textStatut.setText(anime.getStatut());
        holder.ratingPersonnel.setRating(anime.getNotePersonnelle());

        // Charger l'image de l'affiche avec Glide
        // Glide télécharge l'image depuis internet et la met dans l'ImageView
        String urlImage = "https://image.tmdb.org/t/p/w500" + anime.getAffiche();
        Glide.with(context)
                .load(urlImage)
                .placeholder(R.drawable.ic_launcher_background) // image pendant chargement
                .error(R.drawable.ic_launcher_background)        // image si erreur
                .into(holder.imageAffiche);

        // Clic simple : aller à l'écran détail
        holder.itemView.setOnClickListener(v -> listener.onClic(anime));

        // Clic long : afficher le menu contextuel
        holder.itemView.setOnLongClickListener(v -> {
            listener.onCliqueContextuel(anime, v);
            return true; // true = on a consommé l'événement
        });
    }

    // Étape 3 : combien d'éléments dans la liste ?
    @Override
    public int getItemCount() {
        return listeAnimes.size();
    }

    // Mettre à jour la liste et rafraîchir l'affichage
    public void mettreAJourListe(List<Anime> nouvelleListe) {
        this.listeAnimes = nouvelleListe;
        notifyDataSetChanged(); // Dit au RecyclerView de se redessiner
    }

    // ViewHolder = boîte qui contient les références aux vues d'une carte
    public static class AnimeViewHolder extends RecyclerView.ViewHolder {
        ImageView imageAffiche;
        TextView textTitre;
        TextView textStatut;
        RatingBar ratingPersonnel;

        public AnimeViewHolder(@NonNull View itemView) {
            super(itemView);
            // Relier le Java au XML via les IDs
            imageAffiche = itemView.findViewById(R.id.imageAffiche);
            textTitre = itemView.findViewById(R.id.textTitre);
            textStatut = itemView.findViewById(R.id.textStatut);
            ratingPersonnel = itemView.findViewById(R.id.ratingPersonnel);
        }
    }
}