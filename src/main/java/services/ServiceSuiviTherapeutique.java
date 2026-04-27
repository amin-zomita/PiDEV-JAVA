package services;

import models.SuiviTherapeutique;
import utils.MyDatabase;

import java.sql.*;
import java.util.ArrayList;

public class ServiceSuiviTherapeutique {

    Connection conn = MyDatabase.getInstance().getConnection();

    public void ajouter(SuiviTherapeutique s) throws SQLException {
        String req = "INSERT INTO suivi_therapeutique (date_debut, date_fin, type_suivi, objectif_therapeutique, statut) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(req);
        ps.setTimestamp(1, new Timestamp(s.getDateDebut().getTime()));
        ps.setTimestamp(2, s.getDateFin() != null ? new Timestamp(s.getDateFin().getTime()) : null);
        ps.setString(3, s.getTypeSuivi());
        ps.setString(4, s.getObjectifTherapeutique());
        ps.setString(5, s.getStatut());
        ps.executeUpdate();
    }

    public ArrayList<SuiviTherapeutique> afficherAll() throws SQLException {
        ArrayList<SuiviTherapeutique> list = new ArrayList<>();
        ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM suivi_therapeutique");
        while (rs.next()) {
            list.add(new SuiviTherapeutique(
                rs.getInt("id"),
                rs.getTimestamp("date_debut"),
                rs.getTimestamp("date_fin"),
                rs.getString("type_suivi"),
                rs.getString("objectif_therapeutique"),
                rs.getString("statut")
            ));
        }
        return list;
    }

    public void modifier(SuiviTherapeutique s) throws SQLException {
        String req = "UPDATE suivi_therapeutique SET date_debut=?, date_fin=?, type_suivi=?, objectif_therapeutique=?, statut=? WHERE id=?";
        PreparedStatement ps = conn.prepareStatement(req);
        ps.setTimestamp(1, new Timestamp(s.getDateDebut().getTime()));
        ps.setTimestamp(2, s.getDateFin() != null ? new Timestamp(s.getDateFin().getTime()) : null);
        ps.setString(3, s.getTypeSuivi());
        ps.setString(4, s.getObjectifTherapeutique());
        ps.setString(5, s.getStatut());
        ps.setInt(6, s.getId());
        ps.executeUpdate();
    }

    public void supprimer(int id) throws SQLException {
        PreparedStatement ps = conn.prepareStatement("DELETE FROM suivi_therapeutique WHERE id=?");
        ps.setInt(1, id);
        ps.executeUpdate();
    }
}
