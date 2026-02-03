package com.bibliotheque.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "type_livre")
public class TypeLivre implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "nom", nullable = false, unique = true, length = 100)
    private String nom;
    
    @OneToMany(mappedBy = "typeLivre", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Livre> livres = new HashSet<>();
    

    public TypeLivre() {
    }
    
    public TypeLivre(String nom) {
        this.nom = nom;
    }
    
    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNom() {
        return nom;
    }
    
    public void setNom(String nom) {
        this.nom = nom;
    }
    
    public Set<Livre> getLivres() {
        return livres;
    }
    
    public void setLivres(Set<Livre> livres) {
        this.livres = livres;
    }
    
    @Override
    public String toString() {
        return nom;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TypeLivre typeLivre = (TypeLivre) o;
        return id != null && id.equals(typeLivre.id);
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
