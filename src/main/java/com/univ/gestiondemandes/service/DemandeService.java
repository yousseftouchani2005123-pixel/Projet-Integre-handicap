package com.univ.gestiondemandes.service;

import com.univ.gestiondemandes.model.dao.DemandeDAO;
import com.univ.gestiondemandes.model.dao.DemandeDAOImpl;
import com.univ.gestiondemandes.model.dao.DemandeFilter;
import com.univ.gestiondemandes.model.dao.HistoriqueStatutDAO;
import com.univ.gestiondemandes.model.dao.HistoriqueStatutDAOImpl;
import com.univ.gestiondemandes.model.dao.PieceJustificativeDAO;
import com.univ.gestiondemandes.model.dao.PieceJustificativeDAOImpl;
import com.univ.gestiondemandes.model.entities.ChangementStatut;
import com.univ.gestiondemandes.model.entities.Demande;
import com.univ.gestiondemandes.model.entities.PieceJustificative;
import com.univ.gestiondemandes.model.enums.CibleHistorique;
import com.univ.gestiondemandes.model.enums.StatutDemande;
import com.univ.gestiondemandes.util.FileUploadHelper;

import java.util.Optional;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DemandeService {

    private static final Logger LOGGER = Logger.getLogger(DemandeService.class.getName());

    private final DemandeDAO demandeDAO;
    private final PieceJustificativeDAO pieceDAO;
    private final HistoriqueStatutDAO historiqueDAO;

    public DemandeService() {
        this(new DemandeDAOImpl(), new PieceJustificativeDAOImpl(), new HistoriqueStatutDAOImpl());
    }

    public DemandeService(DemandeDAO d, PieceJustificativeDAO p, HistoriqueStatutDAO h) {
        this.demandeDAO    = d;
        this.pieceDAO      = p;
        this.historiqueDAO = h;
    }

    public List<Demande> mesDemandes(int etudiantId) throws SQLException {
        return demandeDAO.findByEtudiant(etudiantId);
    }

    public List<Demande> toutesDemandes(DemandeFilter filter) throws SQLException {
        return demandeDAO.findAllForAdmin(filter == null ? DemandeFilter.empty() : filter);
    }

    public boolean changeStatut(int demandeId, StatutDemande nouveau, int adminId, String commentaire) throws SQLException {
        Optional<Demande> existing = demandeDAO.findById(demandeId);
        if (existing.isEmpty()) return false;
        String ancien = existing.get().getStatut() != null ? existing.get().getStatut().name() : null;

        boolean ok = demandeDAO.updateStatut(demandeId, nouveau, adminId);
        if (!ok) return false;

        historiqueDAO.insert(new ChangementStatut(
            CibleHistorique.DEMANDE, demandeId, ancien, nouveau.name(), adminId, commentaire
        ));
        return true;
    }

    public List<ChangementStatut> historique(int demandeId) throws SQLException {
        return historiqueDAO.findByCible(CibleHistorique.DEMANDE, demandeId);
    }

    public List<PieceJustificative> getPieces(int demandeId) throws SQLException {
        return pieceDAO.findByDemande(demandeId);
    }

    public Demande loadWithPieces(int demandeId) throws SQLException {
        Demande d = demandeDAO.findById(demandeId)
            .orElseThrow(() -> new SQLException("Demande " + demandeId + " introuvable"));
        d.setPieces(pieceDAO.findByDemande(demandeId));
        return d;
    }

    public int create(Demande d, List<File> files) throws SQLException, IOException {
        d.setStatut(StatutDemande.EN_ATTENTE);
        int id = demandeDAO.insert(d);
        d.setId(id);
        try {
            attachFiles(id, files);
            return id;
        } catch (Exception e) {
            boolean rollbackOk = false;
            try {
                rollbackOk = demandeDAO.delete(id);
            } catch (Exception rollbackEx) {
                LOGGER.log(Level.SEVERE, "Rollback de la demande " + id + " ECHOUE — orpheline en BD", rollbackEx);
            }
            LOGGER.log(Level.SEVERE,
                "Echec creation demande, rollback=" + (rollbackOk ? "OK" : "KO") + " (id=" + id + ")", e);
            throw e;
        }
    }

    public boolean update(Demande d, List<File> newFiles) throws SQLException, IOException {
        if (!demandeDAO.update(d)) return false;
        attachFiles(d.getId(), newFiles);
        return true;
    }

    public boolean delete(int demandeId) throws SQLException {
        return demandeDAO.delete(demandeId);
    }

    public boolean deleteAsAdmin(int demandeId) throws SQLException {
        return demandeDAO.deleteAsAdmin(demandeId);
    }

    private void attachFiles(int demandeId, List<File> files) throws IOException, SQLException {
        if (files == null || files.isEmpty()) return;
        for (File f : files) {
            String stored = FileUploadHelper.copy(f, demandeId);
            pieceDAO.insert(new PieceJustificative(0, f.getName(), stored, demandeId));
        }
    }
}
