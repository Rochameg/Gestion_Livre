package com.bibliotheque.controller;

import com.bibliotheque.dao.LivreDAO;
import com.bibliotheque.dao.TypeLivreDAO;
import com.bibliotheque.model.Livre;
import com.bibliotheque.model.TypeLivre;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.Optional;


public class BibliothequeController {
    
    // Table et colonnes
    @FXML
    private TableView<Livre> tableLivres;
    @FXML
    private TableColumn<Livre, Long> colId;
    @FXML
    private TableColumn<Livre, String> colTitre;
    @FXML
    private TableColumn<Livre, String> colAuteur;
    @FXML
    private TableColumn<Livre, Integer> colAnnee;
    @FXML
    private TableColumn<Livre, Double> colPrix;
    @FXML
    private TableColumn<Livre, String> colType;
    
    // Champs de formulaire
    @FXML
    private TextField txtTitre;
    @FXML
    private TextField txtAuteur;
    @FXML
    private TextField txtAnnee;
    @FXML
    private TextField txtPrix;
    @FXML
    private ComboBox<TypeLivre> cmbTypeLivre;
    
    // Recherche
    @FXML
    private TextField txtRecherche;
    
    // Boutons
    @FXML
    private Button btnAjouter;
    @FXML
    private Button btnModifier;
    @FXML
    private Button btnSupprimer;
    @FXML
    private Button btnNouveau;
    
    // DAOs
    private LivreDAO livreDAO = new LivreDAO();
    private TypeLivreDAO typeLivreDAO = new TypeLivreDAO();
    
    // ObservableList pour la table
    private ObservableList<Livre> livresObservableList = FXCollections.observableArrayList();
    
    // Livre sélectionné
    private Livre livreSelectionne = null;

    @FXML
    public void initialize() {
        // Configuration des colonnes de la table
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colAuteur.setCellValueFactory(new PropertyValueFactory<>("auteur"));
        colAnnee.setCellValueFactory(new PropertyValueFactory<>("annee"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colType.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getTypeLivre().getNom()
            )
        );
        
        // Lier la liste observable à la table
        tableLivres.setItems(livresObservableList);
        
        // Charger les types de livres dans le ComboBox
        chargerTypesLivres();
        
        // Charger tous les livres
        chargerTousLesLivres();
        
        // Gestionnaire de sélection dans la table
        tableLivres.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> afficherLivre(newValue)
        );
        
        // Désactiver les boutons Modifier et Supprimer au démarrage
        btnModifier.setDisable(true);
        btnSupprimer.setDisable(true);
    }
    

    private void chargerTypesLivres() {
        List<TypeLivre> types = typeLivreDAO.findAll();
        cmbTypeLivre.setItems(FXCollections.observableArrayList(types));
    }
    

    private void chargerTousLesLivres() {
        List<Livre> livres = livreDAO.findAll();
        livresObservableList.clear();
        livresObservableList.addAll(livres);
    }
    

    private void afficherLivre(Livre livre) {
        if (livre != null) {
            livreSelectionne = livre;
            txtTitre.setText(livre.getTitre());
            txtAuteur.setText(livre.getAuteur());
            txtAnnee.setText(String.valueOf(livre.getAnnee()));
            txtPrix.setText(String.valueOf(livre.getPrix()));
            cmbTypeLivre.setValue(livre.getTypeLivre());
            
            btnModifier.setDisable(false);
            btnSupprimer.setDisable(false);
            btnAjouter.setDisable(true);
        }
    }
    

    @FXML
    private void ajouterLivre() {
        if (validerChamps()) {
            Livre livre = new Livre();
            remplirLivreDepuisFormulaire(livre);
            
            if (livreDAO.save(livre)) {
                afficherMessage("Succès", "Livre ajouté avec succès", Alert.AlertType.INFORMATION);
                chargerTousLesLivres();
                nouveauLivre();
            } else {
                afficherMessage("Erreur", "Erreur lors de l'ajout du livre", Alert.AlertType.ERROR);
            }
        }
    }
    

    @FXML
    private void modifierLivre() {
        if (livreSelectionne != null && validerChamps()) {
            remplirLivreDepuisFormulaire(livreSelectionne);
            
            if (livreDAO.update(livreSelectionne)) {
                afficherMessage("Succès", "Livre modifié avec succès", Alert.AlertType.INFORMATION);
                chargerTousLesLivres();
                nouveauLivre();
            } else {
                afficherMessage("Erreur", "Erreur lors de la modification du livre", Alert.AlertType.ERROR);
            }
        }
    }

    //psql -U postgres -d bibliotheque_db -f database/insert_test_data.sql

    @FXML
    private void supprimerLivre() {
        if (livreSelectionne != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation");
            alert.setHeaderText("Supprimer le livre");
            alert.setContentText("Êtes-vous sûr de vouloir supprimer ce livre ?");
            
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                if (livreDAO.delete(livreSelectionne.getId())) {
                    afficherMessage("Succès", "Livre supprimé avec succès", Alert.AlertType.INFORMATION);
                    chargerTousLesLivres();
                    nouveauLivre();
                } else {
                    afficherMessage("Erreur", "Erreur lors de la suppression du livre", Alert.AlertType.ERROR);
                }
            }
        }
    }
    

    @FXML
    private void nouveauLivre() {
        livreSelectionne = null;
        txtTitre.clear();
        txtAuteur.clear();
        txtAnnee.clear();
        txtPrix.clear();
        cmbTypeLivre.setValue(null);
        
        btnModifier.setDisable(true);
        btnSupprimer.setDisable(true);
        btnAjouter.setDisable(false);
        
        tableLivres.getSelectionModel().clearSelection();
    }
    

    @FXML
    private void rechercherLivres() {
        String motRecherche = txtRecherche.getText().trim();
        
        if (motRecherche.isEmpty()) {
            chargerTousLesLivres();
        } else {
            List<Livre> livres = livreDAO.searchByAll(motRecherche);
            livresObservableList.clear();
            livresObservableList.addAll(livres);
        }
    }
    

    private void remplirLivreDepuisFormulaire(Livre livre) {
        livre.setTitre(txtTitre.getText().trim());
        livre.setAuteur(txtAuteur.getText().trim());
        livre.setAnnee(Integer.parseInt(txtAnnee.getText().trim()));
        livre.setPrix(Double.parseDouble(txtPrix.getText().trim()));
        livre.setTypeLivre(cmbTypeLivre.getValue());
    }
    

    private boolean validerChamps() {
        StringBuilder erreurs = new StringBuilder();
        
        if (txtTitre.getText().trim().isEmpty() || txtTitre.getText().trim().length() < 2) {
            erreurs.append("- Le titre doit contenir au minimum 2 caractères\n");
        }
        
        if (txtAuteur.getText().trim().isEmpty()) {
            erreurs.append("- L'auteur est obligatoire\n");
        }
        
        try {
            int annee = Integer.parseInt(txtAnnee.getText().trim());
            if (annee < 1900 || annee >= 2026) {
                erreurs.append("- L'année doit être entre 1900 et 2026\n");
            }
        } catch (NumberFormatException e) {
            erreurs.append("- L'année doit être un nombre valide\n");
        }
        
        try {
            double prix = Double.parseDouble(txtPrix.getText().trim());
            if (prix < 0) {
                erreurs.append("- Le prix doit être positif\n");
            }
        } catch (NumberFormatException e) {
            erreurs.append("- Le prix doit être un nombre valide\n");
        }
        
        if (cmbTypeLivre.getValue() == null) {
            erreurs.append("- Le type de livre est obligatoire\n");
        }
        
        if (erreurs.length() > 0) {
            afficherMessage("Erreurs de validation", erreurs.toString(), Alert.AlertType.WARNING);
            return false;
        }
        
        return true;
    }
    

    private void afficherMessage(String titre, String contenu, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(contenu);
        alert.showAndWait();
    }
}
