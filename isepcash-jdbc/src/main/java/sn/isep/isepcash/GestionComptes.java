package sn.isep.isepcash;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GestionComptes {
    private final ConnexionBD bd;

    public GestionComptes(ConnexionBD bd) {
        this.bd = bd;
    }

    private int executer(String sql) throws SQLException {
        try (Connection conn = bd.ouvrir(); Statement stmt = conn.createStatement()) {
            return stmt.executeUpdate(sql);
        }
    }

    public void creerTable() throws SQLException {
        executer("DROP TABLE IF EXISTS compte");
        executer("CREATE TABLE compte (\n" + //
                "numero VARCHAR(9) PRIMARY KEY,\n" +
                "titulaire VARCHAR(80) NOT NULL,\n" +
                "type CHAR(3) NOT NULL,\n" +
                "solde BIGINT NOT NULL DEFAULT 0)");
    }

    public List<String> colonnes() throws SQLException {
        List<String> columns = new ArrayList<>();
        String sql = "SHOW COLUMNS FROM compte";
        try (Connection conn = bd.ouvrir();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                columns.add(rs.getString("Field") + " " + rs.getString("Type"));
            }

        }
        return columns;
    }

    public boolean ajouter(Compte c) throws SQLException {
        if (trouver(c.getNumero()) != null) {
            return false;
        }
        String sql = "INSERT INTO compte (numero, titulaire, type, solde) VALUES ('" + c.getNumero() + "', '"
                + c.getTitulaire() + "', '" + c.getType() + "', " + c.getSolde() + ")";

        return executer(sql) > 0;

    }

    public List<Compte> lister() throws SQLException {
        List<Compte> comptes = new ArrayList<>();
        try (Connection cx = bd.ouvrir();
                Statement st = cx.createStatement();
                ResultSet rs = st.executeQuery("SELECT * FROM compte ORDER BY numero")) {
            while (rs.next()) {
                Compte c = new Compte(rs.getString("numero"),
                        rs.getString("titulaire"),
                        rs.getString("type"), rs.getLong("solde"));
                comptes.add(c);

            }
        }
        return comptes;
    }

    public Compte trouver(String numero) throws SQLException {
        Compte c = null;
        try (Connection cx = bd.ouvrir();
                Statement stmt = cx.createStatement();
                ResultSet rs = stmt.executeQuery("Select * From compte where numero = '" + numero + "'")) {
            if (rs.next()) {
                c = new Compte(rs.getString("numero"),
                        rs.getString("titulaire"),
                        rs.getString("type"), rs.getLong("solde"));
            }
            return c;
        }
    }

    public List<Compte> listerParType(String type) throws SQLException {
        List<Compte> comptesParType = new ArrayList<>();
        try (Connection cx = bd.ouvrir();
                Statement st = cx.createStatement();
                ResultSet rs = st
                        .executeQuery("SELECT * FROM compte where type = '" + type + "' ORDER BY solde desc")) {
            while (rs.next()) {
                Compte c = new Compte(rs.getString("numero"),
                        rs.getString("titulaire"),
                        rs.getString("type"), rs.getLong("solde"));
                comptesParType.add(c);

            }
        }
        return comptesParType;
    }

    public List<Compte> soldeAuMoins(long seuil) throws SQLException {
        List<Compte> comptesSolde = new ArrayList<>();
        try (Connection cx = bd.ouvrir();
                Statement st = cx.createStatement();
                ResultSet rs = st.executeQuery("SELECT * FROM compte where solde >= " + seuil + " ORDER BY numero")) {
            while (rs.next()) {
                Compte c = new Compte(rs.getString("numero"),
                        rs.getString("titulaire"),
                        rs.getString("type"), rs.getLong("solde"));
                comptesSolde.add(c);

            }
        }
        return comptesSolde;

    }

    public Map<String, long[]> statistiquesParType() throws SQLException {
        Map<String, long[]> statistiques = new LinkedHashMap<>();

        String sql = "SELECT type, COUNT(*) AS nombre, SUM(solde) AS total "
                + "FROM compte GROUP BY type ORDER BY type";

        try (Connection cx = bd.ouvrir();
                Statement st = cx.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                String type = rs.getString("type");
                long nombre = rs.getLong("nombre");
                long total = rs.getLong("total");

                statistiques.put(type, new long[] { nombre, total });
            }
        }

        return statistiques;
    }

    public int deposer(String numero, long montant) throws SQLException {

        String sql = "UPDATE compte SET solde = solde + " + montant + " WHERE numero = '" + numero + "'";
        try (Connection cx = bd.ouvrir();
                Statement st = cx.createStatement();) {
            int nbRow = st.executeUpdate(sql);
            return nbRow;
        }
    }

    public int changerTitulaire(String numero, String titulaire) throws SQLException {
        if (titulaire == null || titulaire.isBlank()) {
            throw new IllegalArgumentException("nom de titulaire invalide");
        }
        String sql = "UPDATE compte SET titulaire =  '" + titulaire + "' WHERE numero = '" + numero + "'";
        try (Connection cx = bd.ouvrir();
                Statement st = cx.createStatement();) {
            int nbRow = st.executeUpdate(sql);
            return nbRow;
        }
    }

    int bonusParType(String type, long bonus) throws SQLException {
        if (bonus <= 0) {
            throw new IllegalArgumentException("Le bonus doit être supérieur à zéro.");
        }
        String sql = "UPDATE compte SET solde = solde + " + bonus + " WHERE type= '" + type + "'";
        try (Connection cx = bd.ouvrir();
                Statement st = cx.createStatement();) {
            int nbRow = st.executeUpdate(sql);
            return nbRow;
        }
    }

    public int supprimer(String numero) throws SQLException {
        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException("numero invalide");
        }
        String sql = "DELETE FROM compte WHERE numero = '" + numero + "'";
        try (Connection cx = bd.ouvrir();
                Statement st = cx.createStatement();) {
            int nbRow = st.executeUpdate(sql);
            return nbRow;
        }
    }

    public int supprimerSoldesNuls() throws SQLException {

        String sql = "DELETE FROM compte WHERE solde = 0";
        try (Connection cx = bd.ouvrir();
                Statement st = cx.createStatement();) {
            int nbRow = st.executeUpdate(sql);
            return nbRow;
        }
    }

    public void ajouterColonne(String definition) throws SQLException {
        String sql = "ALTER TABLE compte ADD COLUMN " + definition;
        executer(sql);
    }

    public void modifierColonne(String definition) throws SQLException {
        String sql = "ALTER TABLE compte MODIFY COLUMN " + definition;
        executer(sql);
    }

    public void renommerColonne(String ancien, String nouveau) throws SQLException {
        String sql = "ALTER TABLE compte RENAME COLUMN " + ancien + " TO " + nouveau;
        executer(sql);
    }

    public void supprimerColonne(String nom) throws SQLException {
        String sql = "ALTER TABLE compte DROP COLUMN " + nom;
        executer(sql);
    }
}
