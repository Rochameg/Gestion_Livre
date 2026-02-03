package com.bibliotheque.dao;

import com.bibliotheque.model.TypeLivre;
import com.bibliotheque.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class TypeLivreDAO {

    public boolean save(TypeLivre typeLivre) {
        String sql = "INSERT INTO type_livre (nom) VALUES (?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, typeLivre.getNom());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        typeLivre.setId(generatedKeys.getLong(1));
                    }
                }
                System.out.println("TypeLivre enregistré avec succès : " + typeLivre);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'insertion du TypeLivre : " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    

    public List<TypeLivre> findAll() {
        List<TypeLivre> typeLivres = new ArrayList<>();
        String sql = "SELECT * FROM type_livre ORDER BY nom";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                TypeLivre typeLivre = new TypeLivre();
                typeLivre.setId(rs.getLong("id"));
                typeLivre.setNom(rs.getString("nom"));
                typeLivres.add(typeLivre);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des TypeLivres : " + e.getMessage());
            e.printStackTrace();
        }
        return typeLivres;
    }

    public TypeLivre findById(Long id) {
        String sql = "SELECT * FROM type_livre WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    TypeLivre typeLivre = new TypeLivre();
                    typeLivre.setId(rs.getLong("id"));
                    typeLivre.setNom(rs.getString("nom"));
                    return typeLivre;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche du TypeLivre : " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public boolean update(TypeLivre typeLivre) {
        String sql = "UPDATE type_livre SET nom = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, typeLivre.getNom());
            pstmt.setLong(2, typeLivre.getId());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("TypeLivre mis à jour avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour du TypeLivre : " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    

    public boolean delete(Long id) {
        String sql = "DELETE FROM type_livre WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("TypeLivre supprimé avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression du TypeLivre : " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
}
