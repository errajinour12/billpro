package com.example.billpro.repository;

import com.example.billpro.model.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository; // <-- Ajoute cet import (optionnel mais propre)
import org.springframework.data.repository.query.Param; // <-- AJOUTEZ CETTE LIGNE

public interface PaiementRepository extends JpaRepository<Paiement, String> {
    @Query("SELECT p FROM Paiement p WHERE p.facture.id_facture = :factureId")
    List<Paiement> findByFactureId(@Param("factureId") String factureId);
}