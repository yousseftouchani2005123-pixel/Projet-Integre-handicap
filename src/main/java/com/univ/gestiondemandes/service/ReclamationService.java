package com.univ.gestiondemandes.service;

import com.univ.gestiondemandes.model.dao.HistoriqueStatutDAO;
import com.univ.gestiondemandes.model.dao.HistoriqueStatutDAOImpl;
import com.univ.gestiondemandes.model.dao.ReclamationDAO;
import com.univ.gestiondemandes.model.dao.ReclamationDAOImpl;
import com.univ.gestiondemandes.model.entities.ChangementStatut;
import com.univ.gestiondemandes.model.entities.Reclamation;
import com.univ.gestiondemandes.model.enums.CibleHistorique;
import com.univ.gestiondemandes.model.enums.StatutReclamation;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ReclamationService {

    private final ReclamationDAO reclamationDAO;
    private final HistoriqueStatutDAO historiqueDAO;

    public ReclamationService() {
        this(new ReclamationDAOImpl(), new HistoriqueStatutDAOImpl());
    }

    public ReclamationService(ReclamationDAO r, HistoriqueStatutDAO h) {
        this.reclamationDAO = r;
        this.historiqueDAO  = h;
    }

    public List<Reclamation> mesReclamations(int etudiantId) throws SQLException {
        return reclamationDAO.findByEtudiant(etudiantId);
    }

    public List<Reclamation> toutesReclamations(StatutReclamation filter) throws SQLException {
        return reclamationDAO.findAllForAdmin(filter);
    }

    public Optional<Reclamation> findById(int id) throws SQLException {
        return reclamationDAO.findById(id);
    }

    public int create(Reclamation r) throws SQLException {
        r.setStatut(StatutReclamation.NOUVELLE);
        int id = reclamationDAO.insert(r);

        historiqueDAO.insert(new ChangementStatut(
            CibleHistorique.RECLAMATION, id, null, StatutReclamation.NOUVELLE.name(),
            null, "Reclamation creee par l'etudiant"
        ));
        return id;
    }

    public boolean update(Reclamation r) throws SQLException {
        return reclamationDAO.update(r);
    }

    public boolean delete(int id) throws SQLException {
        return reclamationDAO.delete(id);
    }

    public boolean deleteAsAdmin(int id) throws SQLException {
        return reclamationDAO.deleteAsAdmin(id);
    }

    public boolean changeStatut(int reclamationId, StatutReclamation nouveau,
                                int adminId, String commentaire) throws SQLException {
        Optional<Reclamation> existing = reclamationDAO.findById(reclamationId);
        if (existing.isEmpty()) return false;
        String ancien = existing.get().getStatut() != null ? existing.get().getStatut().name() : null;

        boolean ok = reclamationDAO.updateStatut(reclamationId, nouveau, adminId);
        if (!ok) return false;

        historiqueDAO.insert(new ChangementStatut(
            CibleHistorique.RECLAMATION, reclamationId, ancien, nouveau.name(),
            adminId, commentaire
        ));
        return true;
    }

    public List<ChangementStatut> historique(int reclamationId) throws SQLException {
        return historiqueDAO.findByCible(CibleHistorique.RECLAMATION, reclamationId);
    }
}
