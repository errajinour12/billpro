package com.example.billpro.repository;

import com.example.billpro.model.Facture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository; // <-- Ajoute cet import (optionnel mais propre)
import org.springframework.data.repository.query.Param; // <-- AJOUTEZ CETTE LIGNE
import java.util.List;

@Repository // Optionnel mais recommandé
public interface FactureRepository extends JpaRepository<Facture, String> {

    @Query("SELECT COALESCE(SUM(f.totalTTC), 0) FROM Facture f")
    Double sumTotalTTC();

    // Le nom de la méthode peut être simple, mais la requête HQL est précise.
    @Query("SELECT f FROM Facture f WHERE f.client.id_client = :clientId")
    List<Facture> findByClientId(@Param("clientId") String clientId);

}