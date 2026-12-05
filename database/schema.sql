CREATE DATABASE IF NOT EXISTS gestion_parc
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gestion_parc;

CREATE TABLE IF NOT EXISTS chauffeurs (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    date_naissance DATE NOT NULL,
    cin VARCHAR(30) NOT NULL UNIQUE,
    permis VARCHAR(30) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS vehicules (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    matricule VARCHAR(30) NOT NULL UNIQUE,
    marque VARCHAR(100) NOT NULL,
    puissance INT NOT NULL,
    couleur VARCHAR(50) NOT NULL,
    tonnage DECIMAL(8,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS missions (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    chauffeur_id INT NOT NULL,
    vehicule_id INT NOT NULL,
    date_mission DATE NOT NULL,
    heure TIME NOT NULL,
    CONSTRAINT uq_mission_vehicule_jour UNIQUE (vehicule_id, date_mission),
    CONSTRAINT fk_mission_chauffeur FOREIGN KEY (chauffeur_id) REFERENCES chauffeurs(id),
    CONSTRAINT fk_mission_vehicule FOREIGN KEY (vehicule_id) REFERENCES vehicules(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
