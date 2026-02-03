DROP TABLE IF EXISTS livre CASCADE;
DROP TABLE IF EXISTS type_livre CASCADE;

CREATE TABLE type_livre (
    id SERIAL PRIMARY KEY,
    nom VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE livre (
    id SERIAL PRIMARY KEY,
    titre VARCHAR(255) NOT NULL CHECK (LENGTH(titre) >= 2),
    auteur VARCHAR(200) NOT NULL,
    annee INTEGER NOT NULL CHECK (annee >= 1900 AND annee <= 2026),
    prix DECIMAL(10, 2) NOT NULL CHECK (prix >= 0),
    type_livre_id INTEGER NOT NULL,
    CONSTRAINT fk_type_livre FOREIGN KEY (type_livre_id) 
        REFERENCES type_livre(id) ON DELETE CASCADE
);

-- Création d'index pour améliorer les performances
CREATE INDEX idx_livre_titre ON livre(titre);
CREATE INDEX idx_livre_auteur ON livre(auteur);
CREATE INDEX idx_livre_type ON livre(type_livre_id);

-- Afficher un message de confirmation
SELECT 'Tables créées avec succès!' AS message;
