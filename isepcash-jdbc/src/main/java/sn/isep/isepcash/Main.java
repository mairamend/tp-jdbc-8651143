package sn.isep.isepcash;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.List;

public class Main{
    public static void main(String[] args) {
        System.out.println("Bonjour IsepCash");
        try {
            ConnexionBD bd = ConnexionBD.depuisFichier("db.properties");
            try (Connection conn  = bd.ouvrir()){
                DatabaseMetaData dbMeta = conn.getMetaData();
                System.out.println("Connectée à " + dbMeta.getDatabaseProductName()+" "+dbMeta.getDatabaseProductVersion());
                GestionComptes gerer = new GestionComptes(bd);
                gerer.creerTable();
                List<String> mesColonnes = gerer.colonnes();
                mesColonnes.forEach(System.out::println);

            }catch (SQLException e){
                System.out.println("Erreur de connexion à la base de données : " + e.getMessage());
            }
        }catch(IOException  e){
             
             System.out.println("Erreur de lecture du fichier : " + e.getMessage());
        }

    }
}