package sn.isep.isepcash;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
                List<Compte> comptes = new ArrayList<>();
                comptes.add(new Compte("771234567","Awa Diop","STD",200000));
                comptes.add(new Compte("781112233","Moussa Fall","PRM",300000));
                comptes.add(new Compte("701234500","Fatou Sarr","MAR",15000));
                comptes.add(new Compte("761010101","Ibrahima Ndiaye","STD",0));
                comptes.add(new Compte("751112222","Khady Ba","PRM",0));
                comptes.add(new Compte("771234567","Doublon","STD",0));
                for (Compte compte : comptes) {
                    System.out.println(gerer.ajouter(compte));
                }
                //System.out.println(gerer.ajouter(new Compte("769852309", "Ndeye N'Diaye", "STD", 0)));
                Map<String, long[]> statistiques = gerer.statistiquesParType();

                statistiques.forEach((type, valeurs) ->
                    System.out.println(type + " : " + valeurs[0]
                        + " compte(s), " + valeurs[1] + " FCFA")
                );

            }catch (SQLException e){
                System.out.println("Erreur de connexion à la base de données : " + e.getMessage());
            }
        }catch(IOException  e){
             
             System.out.println("Erreur de lecture du fichier : " + e.getMessage());
        }

    }
}