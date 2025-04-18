package com.wissem.scgestion.model;

public class Cour {
    private int id;
    private String nom;
    private String description;
    private String duree;
    private int user_id;

    public Cour() {
    }

    public Cour(int id, String nom, String description, String duree, int user_id) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.duree = duree;
        this.user_id = user_id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDuree() {
        return duree;
    }

    public void setDuree(String duree) {
        this.duree = duree;
    }

    public int getUser_id() {
        return user_id;
    }

    public void setUser_id(int user_id) {
        this.user_id = user_id;
    }

    @Override
    public String toString() {
        return "Seance{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", description='" + description + '\'' +
                ", duree='" + duree + '\'' +
                ", user_id=" + user_id +
                '}';
    }
}
