package com.example.billpro.service.manager;

import com.example.billpro.model.Employe;
import com.example.billpro.model.HistoriqueEmploye;
import com.example.billpro.model.Manager;
import com.example.billpro.repository.EmployeRepository;
import com.example.billpro.repository.HistoriqueEmployeRepository;
import com.example.billpro.repository.ManagerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder; // Importez cette interface

import java.util.Date;
import java.util.List;
import java.util.UUID;




@Service
@Transactional
public class ManagerEmployeServiceImpl implements ManagerEmployeService {

    @Autowired
    private EmployeRepository employeRepository;

    @Autowired
    private HistoriqueEmployeRepository historiqueEmployeRepository;

    @Autowired
    private ManagerRepository managerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // =======================================================
    // MÉTHODE UTILITAIRE POUR RÉCUPÉRER LE MANAGER CONNECTÉ
    // =======================================================

    /**
     * Récupère l'entité Manager actuellement connectée via Spring Security.
     */
    private Manager getManagerFromContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }

        // 1. Essayer de caster directement l'objet Principal en Manager (si Manager implémente UserDetails)
        if (authentication.getPrincipal() instanceof Manager) {
            return (Manager) authentication.getPrincipal();
        }

        // 2. Sinon, utiliser l'ID (le nom d'utilisateur qui est l'EMAIL) pour le chercher dans la DB
        try {
            // L'email est stocké dans le Principal.getName()
            String managerEmail = authentication.getName();

            // 💡 CORRECTION : Utiliser findByEmail au lieu de findById
            return managerRepository.findByEmail(managerEmail).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    // =======================================================
    // MÉTHODES D'ACTION (CREATE, UPDATE, DELETE, DEACTIVATE)
    // =======================================================

    @Override
    public Employe createEmploye(Employe employe) {
        // Récupérer le Manager connecté
        Manager manager = getManagerFromContext();

        employe.setId_emp(UUID.randomUUID().toString());
        employe.setActif(true);
        employe.setDate_embauche(new Date());

        // =======================================================
        // 💡 CORRECTION : HACHAGE DU MOT DE PASSE
        // =======================================================
        if (employe.getMdp() != null && !employe.getMdp().trim().isEmpty()) {
            String hashedPassword = passwordEncoder.encode(employe.getMdp());
            employe.setMdp(hashedPassword); // Remplacer le mot de passe en clair par le hash
        }
        // =======================================================

        Employe saved = employeRepository.save(employe);

        // Historique création
        HistoriqueEmploye hist = new HistoriqueEmploye();
        hist.setId(UUID.randomUUID().toString());
        hist.setType_operation("CRÉATION");
        hist.setDate_operation(new Date());
        hist.setEmploye(saved);

        // Assigner le Manager (Fonctionne maintenant car 'manager' n'est plus null)
        hist.setManager(manager);

        historiqueEmployeRepository.save(hist);

        return saved;
    }

    @Override
    public Employe updateEmploye(String idEmp, Employe employeDetails) {
        // Récupérer le Manager connecté
        Manager manager = getManagerFromContext();

        Employe employe = employeRepository.findById(idEmp)
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        employe.setNom(employeDetails.getNom());
        employe.setPrenom(employeDetails.getPrenom());
        employe.setEmail(employeDetails.getEmail());
        employe.setTel(employeDetails.getTel());
        employe.setCin(employeDetails.getCin());
        employe.setDate_naissance(employeDetails.getDate_naissance());
        if (employeDetails.getActif() != null) {
            employe.setActif(employeDetails.getActif());
        }

        // ... (gestion du mot de passe)

        Employe updated = employeRepository.save(employe);

        HistoriqueEmploye hist = new HistoriqueEmploye();
        hist.setId(UUID.randomUUID().toString());
        hist.setType_operation("MODIFICATION");
        hist.setDate_operation(new Date());
        hist.setEmploye(updated);

        // Assigner le Manager
        hist.setManager(manager);

        historiqueEmployeRepository.save(hist);

        return updated;
    }

    @Override
    public void deleteEmploye(String idEmp) {
        // Récupérer le Manager connecté
        Manager manager = getManagerFromContext(); // 👈 AJOUTÉ POUR L'AUTHENTIFICATION

        Employe employe = employeRepository.findById(idEmp)
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        // 1. Supprimer TOUS les historiques liés à cet employé (approche pour contourner l'erreur JPA)
        List<HistoriqueEmploye> historiques = historiqueEmployeRepository.findByEmploye_IdEmp(idEmp);
        historiqueEmployeRepository.deleteAll(historiques);

        // 2. Créer UN DERNIER historique de suppression SANS référence à l'employé
        HistoriqueEmploye hist = new HistoriqueEmploye();
        hist.setId(UUID.randomUUID().toString());
        hist.setType_operation("SUPPRESSION");
        hist.setDate_operation(new Date());

        // Assigner le Manager
        hist.setManager(manager); // 👈 AJOUTÉ POUR L'AUTHENTIFICATION

        // NE PAS mettre hist.setEmploye(employe) pour éviter la référence
        historiqueEmployeRepository.save(hist);

        // 3. Maintenant on peut supprimer l'employé en toute sécurité
        employeRepository.delete(employe);
    }

    @Override
    public Employe deactivateEmploye(String idEmp) {
        // Récupérer le Manager connecté
        Manager manager = getManagerFromContext();

        // 1. Trouver l'employé existant
        Employe employeToDeactivate = employeRepository.findById(idEmp)
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        // 2. Vérifier s'il n'est pas déjà inactif
        if (Boolean.FALSE.equals(employeToDeactivate.getActif())) {
            throw new RuntimeException("L'employé est déjà inactif.");
        }

        // 3. Mettre l'attribut ACTIF à false (désactivation)
        employeToDeactivate.setActif(false);

        // 4. Sauvegarder la modification
        Employe deactivatedEmploye = employeRepository.save(employeToDeactivate);

        // 5. Créer l'historique de DÉSACTIVATION
        HistoriqueEmploye hist = new HistoriqueEmploye();
        hist.setId(UUID.randomUUID().toString());
        hist.setType_operation("DÉSACTIVATION");
        hist.setDate_operation(new Date());
        hist.setEmploye(deactivatedEmploye);

        // Assigner le Manager
        hist.setManager(manager);

        // 6. Sauvegarder l'historique
        historiqueEmployeRepository.save(hist);

        return deactivatedEmploye;
    }

    // =======================================================
    // MÉTHODES DE LECTURE (GETTERS)
    // =======================================================

    @Override
    public List<Employe> getAllEmployes() {
        return employeRepository.findAll();
    }

    @Override
    public Page<Employe> getAllEmployes(Pageable pageable) {
        return employeRepository.findAll(pageable);
    }

    @Override
    public Employe getEmployeById(String idEmp) {
        return employeRepository.findById(idEmp)
                .orElseThrow(() -> new RuntimeException("Employé non trouvé : " + idEmp));
    }
}