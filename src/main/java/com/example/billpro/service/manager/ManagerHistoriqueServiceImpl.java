package com.example.billpro.service.manager;


import com.example.billpro.repository.*;
import com.example.billpro.service.manager.ManagerHistoriqueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.billpro.model.HistoriqueEmploye; // NOUVEL IMPORT
import com.example.billpro.model.Manager; // NOUVEL IMPORT
import com.example.billpro.repository.HistoriqueEmployeRepository; // NOUVEL IMPORT
import com.example.billpro.repository.ManagerRepository; // NOUVEL IMPORT
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
// ... autres imports
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;


import com.example.billpro.model.HistoriqueClient;
import com.example.billpro.model.HistoriqueProduit;
import com.example.billpro.model.HistoriqueFacture;
import com.example.billpro.repository.*;
import com.example.billpro.service.manager.ManagerHistoriqueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ManagerHistoriqueServiceImpl implements ManagerHistoriqueService {

    @Autowired
    private HistoriqueClientRepository histClientRepo;

    @Autowired
    private HistoriqueProduitRepository histProduitRepo;

    @Autowired
    private HistoriqueFactureRepository histFactureRepo;

    @Autowired
    private ManagerRepository managerRepository;

    @Autowired
    private HistoriqueEmployeRepository histEmployeRepo;

    @Override
    public Page<HistoriqueClient> getAllHistoriqueClients(Pageable p) {
        return histClientRepo.findAllSorted(p);
    }

    @Override
    public Page<HistoriqueProduit> getAllHistoriqueProduits(Pageable p) {
        return histProduitRepo.findAllSorted(p);
    }

    @Override
    public Page<HistoriqueFacture> getAllHistoriqueFactures(Pageable p) {
        return histFactureRepo.findAllSorted(p);
    }

    @Override
    public Page<HistoriqueClient> getHistoriqueClientsByEmploye(String id, Pageable p) {
        return histClientRepo.findByEmployeId(id, p);
    }

    @Override
    public Page<HistoriqueProduit> getHistoriqueProduitsByEmploye(String id, Pageable p) {
        return histProduitRepo.findByEmployeId(id, p);
    }

    @Override
    public Page<HistoriqueFacture> getHistoriqueFacturesByEmploye(String id, Pageable p) {
        return histFactureRepo.findByEmployeId(id, p);
    }

    // 💡 Logique pour récupérer le Manager connecté (doit être la même que dans ManagerEmployeServiceImpl)
    private Manager getManagerFromContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }
        try {
            String managerEmail = authentication.getName();
            return managerRepository.findByEmail(managerEmail).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    // 💡 NOUVELLE MÉTHODE : Récupérer l'historique du Manager connecté
    @Override
    public Page<HistoriqueEmploye> getHistoriqueEmployesByCurrentManager(Pageable p) {
        Manager manager = getManagerFromContext();

        if (manager == null) {
            // Un Manager non trouvé est un problème de sécurité/session.
            throw new SecurityException("Le Manager connecté n'a pas pu être identifié.");
        }

        return histEmployeRepo.findByManager_IdMan(manager.getId_man(), p);
    }
}