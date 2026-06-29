package com.example.gestionnairenotes;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notes")
public class Note {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String titre;
    private String contenu;
    private String couleur;
    private String dateCreation;
    private boolean estFavori;

    // Constructeur
    public Note(String titre, String contenu, String couleur, String dateCreation, boolean estFavori) {
        this.titre = titre;
        this.contenu = contenu;
        this.couleur = couleur;
        this.dateCreation = dateCreation;
        this.estFavori = estFavori;
    }

    // Getters
    public int getId() { return id; }
    public String getTitre() { return titre; }
    public String getContenu() { return contenu; }
    public String getCouleur() { return couleur; }
    public String getDateCreation() { return dateCreation; }
    public boolean isEstFavori() { return estFavori; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setTitre(String titre) { this.titre = titre; }
    public void setContenu(String contenu) { this.contenu = contenu; }
    public void setCouleur(String couleur) { this.couleur = couleur; }
    public void setDateCreation(String dateCreation) { this.dateCreation = dateCreation; }
    public void setEstFavori(boolean estFavori) { this.estFavori = estFavori; }
}