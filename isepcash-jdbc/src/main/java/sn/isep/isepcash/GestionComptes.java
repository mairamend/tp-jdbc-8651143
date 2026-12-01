package sn.isep.isepcash;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GestionComptes {
    private final ConnexionBD bd;
    public GestionComptes(ConnexionBD bd ){
        this.bd = bd;
    }
    private int executer(String sql) throws SQLException{
        try (Connection conn = bd.ouvrir(); Statement  stmt = conn.createStatement()){
           return  stmt.executeUpdate(sql);
        }
    }
    public void creerTable() throws SQLException{
        executer("DROP TABLE IF EXISTS compte");
        executer("CREATE TABLE compte (\n" + //
                        "numero VARCHAR(9) PRIMARY KEY,\n" + 
                        "titulaire VARCHAR(80) NOT NULL,\n" + 
                        "type CHAR(3) NOT NULL,\n" + 
                        "solde BIGINT NOT NULL DEFAULT 0)");
    }
    public List<String> colonnes() throws SQLException{
        List<String> columns = new ArrayList<>();
        String sql = "SHOW COLUMNS FROM compte";
        try(Connection conn = bd.ouvrir();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)){
            
            
            while (rs.next()) {
                columns.add(rs.getString("Field") + " " +rs.getString("Type"));
            }
            
        }
        return  columns;
    } 
    public boolean ajouter(Compte c) throws SQLException{
        String sql = "INSERT INTO compte (numero, titulaire, type, solde) VALUES ('"+ c.getNumero() + "', '" + c.getTitulaire() + "', '" + c.getType() +"', " + c.getSolde() + ")";
        
        return executer(sql) > 0;
       
    }
}
//Dans GestionComptes , écrivez boolean ajouter(Compte c) : elle construit la requête et
//l'exécute avec executer . Attention aux apostrophes : une valeur texte s'écrit entre
//'...' dans la requête, un nombre sans.