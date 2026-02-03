package com.bibliotheque.dao;

import com.bibliotheque.model.Livre;
import com.bibliotheque.model.TypeLivre;
import com.bibliotheque.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class LivreDAO {
    
    private TypeLivreDAO typeLivreDAO = new TypeLivreDAO();
    

    public boolean save(Livre livre) {
        String sql = "INSERT INTO livre (titre, auteur, annee, prix, type_livre_id) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, livre.getTitre());
            pstmt.setString(2, livre.getAuteur());
            pstmt.setInt(3, livre.getAnnee());
            pstmt.setDouble(4, livre.getPrix());
            pstmt.setLong(5, livre.getTypeLivre().getId());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        livre.setId(generatedKeys.getLong(1));
                    }
                }
                System.out.println("Livre enregistré avec succès : " + livre);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'insertion du livre : " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    

    public List<Livre> findAll() {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT l.*, tl.nom as type_nom FROM livre l " +
                     "INNER JOIN type_livre tl ON l.type_livre_id = tl.id " +
                     "ORDER BY l.titre";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                livres.add(extractLivreFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des livres : " + e.getMessage());
            e.printStackTrace();
        }
        return livres;
    }
    

    public Livre findById(Long id) {
        String sql = "SELECT l.*, tl.nom as type_nom FROM livre l " +
                     "INNER JOIN type_livre tl ON l.type_livre_id = tl.id " +
                     "WHERE l.id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractLivreFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche du livre : " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    

    public boolean update(Livre livre) {
        String sql = "UPDATE livre SET titre = ?, auteur = ?, annee = ?, prix = ?, type_livre_id = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, livre.getTitre());
            pstmt.setString(2, livre.getAuteur());
            pstmt.setInt(3, livre.getAnnee());
            pstmt.setDouble(4, livre.getPrix());
            pstmt.setLong(5, livre.getTypeLivre().getId());
            pstmt.setLong(6, livre.getId());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Livre mis à jour avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour du livre : " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Supprimer un livre
     */
    public boolean delete(Long id) {
        String sql = "DELETE FROM livre WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Livre supprimé avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression du livre : " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Rechercher des livres par mot-clé (titre, auteur ou type)
     */
    public List<Livre> searchByAll(String mot) {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT l.*, tl.nom as type_nom FROM livre l " +
                     "INNER JOIN type_livre tl ON l.type_livre_id = tl.id " +
                     "WHERE LOWER(l.titre) LIKE LOWER(?) " +
                     "OR LOWER(l.auteur) LIKE LOWER(?) " +
                     "OR LOWER(tl.nom) LIKE LOWER(?) " +
                     "ORDER BY l.titre";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + mot + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    livres.add(extractLivreFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche des livres : " + e.getMessage());
            e.printStackTrace();
        }
        return livres;
    }
    
    /**
     * Extraire un objet Livre depuis un ResultSet
     */
    private Livre extractLivreFromResultSet(ResultSet rs) throws SQLException {
        Livre livre = new Livre();
        livre.setId(rs.getLong("id"));
        livre.setTitre(rs.getString("titre"));
        livre.setAuteur(rs.getString("auteur"));
        livre.setAnnee(rs.getInt("annee"));
        livre.setPrix(rs.getDouble("prix"));
        
        // Créer l'objet TypeLivre
        TypeLivre typeLivre = new TypeLivre();
        typeLivre.setId(rs.getLong("type_livre_id"));
        typeLivre.setNom(rs.getString("type_nom"));
        livre.setTypeLivre(typeLivre);
        
        return livre;
    }
}
