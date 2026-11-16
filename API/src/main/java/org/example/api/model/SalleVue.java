package org.example.api.model;

public class SalleVue {

    private int id;
    private String nom;
    private int capacite;
    private double prix;
    private String equipements;
    private String statut;

    public SalleVue() {
    }

    public SalleVue(int id, String nom, int capacite,
                    double prix, String equipements, String statut) {
        this.id = id;
        this.nom = nom;
        this.capacite = capacite;
        this.prix = prix;
        this.equipements = equipements;
        this.statut = statut;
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

    public int getCapacite() {
        return capacite;
    }

    public void setCapacite(int capacite) {
        this.capacite = capacite;
    }

    public double getPrix() {
        return prix;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }

    public String getEquipements() {
        return equipements;
    }

    public void setEquipements(String equipements) {
        this.equipements = equipements;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }
}
