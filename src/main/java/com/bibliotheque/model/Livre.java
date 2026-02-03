package com.bibliotheque.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.io.Serializable;


@Entity
@Table(name = "livre")
public class Livre implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "titre", nullable = false, length = 255)
    @NotBlank(message = "Le titre est obligatoire")
    @Size(min = 2, message = "Le titre doit contenir au minimum 2 caractères")
    private String titre;
    
    @Column(name = "auteur", nullable = false, length = 200)
    @NotBlank(message = "L'auteur est obligatoire")
    private String auteur;
    
    @Column(name = "annee")
    @NotNull(message = "L'année est obligatoire")
    @Min(value = 1900, message = "L'année doit être au minimum 1900")
    @Max(value = 2026, message = "L'année doit être au maximum 2026")
    private Integer annee;
    
    @Column(name = "prix")
    @NotNull(message = "Le prix est obligatoire")
    @Min(value = 0, message = "Le prix doit être positif")
    private Double prix;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "type_livre_id", nullable = false)
    @NotNull(message = "Le type de livre est obligatoire")
    private TypeLivre typeLivre;
    

    public Livre() {
    }
    
    public Livre(String titre, String auteur, Integer annee, Double prix, TypeLivre typeLivre) {
        this.titre = titre;
        this.auteur = auteur;
        this.annee = annee;
        this.prix = prix;
        this.typeLivre = typeLivre;
    }
    
    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitre() {
        return titre;
    }
    
    public void setTitre(String titre) {
        this.titre = titre;
    }
    
    public String getAuteur() {
        return auteur;
    }
    
    public void setAuteur(String auteur) {
        this.auteur = auteur;
    }
    
    public Integer getAnnee() {
        return annee;
    }
    
    public void setAnnee(Integer annee) {
        this.annee = annee;
    }
    
    public Double getPrix() {
        return prix;
    }
    
    public void setPrix(Double prix) {
        this.prix = prix;
    }
    
    public TypeLivre getTypeLivre() {
        return typeLivre;
    }
    
    public void setTypeLivre(TypeLivre typeLivre) {
        this.typeLivre = typeLivre;
    }
    
    @Override
    public String toString() {
        return "Livre{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", auteur='" + auteur + '\'' +
                ", annee=" + annee +
                ", prix=" + prix +
                ", typeLivre=" + (typeLivre != null ? typeLivre.getNom() : "null") +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Livre livre = (Livre) o;
        return id != null && id.equals(livre.id);
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
