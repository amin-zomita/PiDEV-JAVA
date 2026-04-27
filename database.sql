-- Run this in MySQL Workbench or phpMyAdmin

CREATE DATABASE IF NOT EXISTS esprit;
USE esprit;

CREATE TABLE IF NOT EXISTS suivi_therapeutique (
    id INT AUTO_INCREMENT PRIMARY KEY,
    date_debut DATETIME NOT NULL,
    date_fin DATETIME,
    type_suivi VARCHAR(100) NOT NULL,
    objectif_therapeutique VARCHAR(255) NOT NULL,
    statut VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS prescription_medicale (
    id INT AUTO_INCREMENT PRIMARY KEY,
    date_prescription DATETIME NOT NULL,
    medicaments VARCHAR(255) NOT NULL,
    recommandations VARCHAR(255),
    suivi VARCHAR(255),
    suivi_therapeutique_id INT NOT NULL,
    FOREIGN KEY (suivi_therapeutique_id) REFERENCES suivi_therapeutique(id) ON DELETE CASCADE
);
