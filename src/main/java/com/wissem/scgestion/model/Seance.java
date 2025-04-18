package com.wissem.scgestion.model;

import java.util.Date;

public class Seance {
    private int id;
    private int cour_id;
    private Date date;
    private String professeur;

    public Seance() {
    }

    public Seance(int id, int cour_id, Date date, String professeur) {
        this.id = id;
        this.cour_id = cour_id;
        this.date = date;
        this.professeur = professeur;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCour_id() {
        return cour_id;
    }

    public void setCour_id(int cour_id) {
        this.cour_id = cour_id;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getProfesseur() {
        return professeur;
    }

    public void setProfesseur(String professeur) {
        this.professeur = professeur;
    }

    @Override
    public String toString() {
        return "Seance{" +
                "id=" + id +
                ", cour_id=" + cour_id +
                ", date=" + date +
                ", professeur='" + professeur + '\'' +
                '}';
    }
}
