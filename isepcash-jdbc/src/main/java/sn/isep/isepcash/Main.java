package sn.isep.isepcash;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        System.out.println("Bonjour IsepCash");
        try {
            ConnexionBD bd = ConnexionBD.depuisFichier("db.properties");
            try (Connection conn = bd.ouvrir()) {
                DatabaseMetaData dbMeta = conn.getMetaData();
                System.out.println(
                        "Connectée à " + dbMeta.getDatabaseProductName() + " " + dbMeta.getDatabaseProductVersion());
                GestionComptes gerer = new GestionComptes(bd);
                gerer.creerTable();
                List<String> mesColonnes = gerer.colonnes();
                mesColonnes.forEach(System.out::println);
                List<Compte> comptes = new ArrayList<>();
                comptes.add(new Compte("771234567", "Awa Diop", "STD", 200000));
                comptes.add(new Compte("781112233", "Moussa Fall", "PRM", 300000));
                comptes.add(new Compte("701234500", "Fatou Sarr", "MAR", 15000));
                comptes.add(new Compte("761010101", "Ibrahima Ndiaye", "STD", 0));
                comptes.add(new Compte("751112222", "Khady Ba", "PRM", 0));
                comptes.add(new Compte("771234567", "Doublon", "STD", 0));
                for (Compte compte : comptes) {
                    System.out.println(gerer.ajouter(compte));
                }
                // System.out.println(gerer.ajouter(new Compte("769852309", "Ndeye N'Diaye",
                // "STD", 0)));
                Map<String, long[]> statistiques = gerer.statistiquesParType();

                statistiques.forEach((type, valeurs) -> System.out.println(type + " : " + valeurs[0]
                        + " compte(s), " + valeurs[1] + " FCFA"));
                System.out.println("Depot sur 761010101 : "
                        + gerer.deposer("761010101", 50000) + " ligne(s)");
                System.out.println("Depot sur 700000000 : "
                        + gerer.deposer("700000000", 50000) + " ligne(s)");
                System.out.println("Nouveau titulaire : "
                        + gerer.changerTitulaire("701234500", "Fatou Sarr Diallo")
                        + " ligne(s)");

                // 4. Ajouter un bonus de 1 000 FCFA aux comptes PRM
                System.out.println("Bonus PRM : "
                        + gerer.bonusParType("PRM", 1000) + " ligne(s)");

                // 5. Afficher les comptes après modification
                System.out.println("\n--- Comptes après UPDATE ---");

                for (Compte c : gerer.lister()) {
                    System.out.println(c);
                }
                // PARTIE 7 : DELETE

                System.out.println("\n--- PARTIE 7 : DELETE ---");

                // 1. Supprimer un compte existant
                System.out.println("Suppression 751112222 : "
                        + gerer.supprimer("751112222") + " ligne(s)");

                // 2. Essayer de supprimer le même compte une deuxième fois
                System.out.println("Suppression 751112222 : "
                        + gerer.supprimer("751112222") + " ligne(s)");

                // 3. Retirer 15 000 FCFA du compte 701234500
                gerer.deposer("701234500", -15000);

                // 4. Supprimer les comptes dont le solde est nul
                System.out.println("Soldes nuls supprimes : "
                        + gerer.supprimerSoldesNuls());

                // 5. Afficher les comptes restants
                System.out.println("\n--- Comptes restants ---");

                for (Compte c : gerer.lister()) {
                    System.out.println(c);
                }
            } catch (SQLException e) {
                System.out.println("Erreur de connexion à la base de données : " + e.getMessage());
            }
        } catch (IOException e) {

            System.out.println("Erreur de lecture du fichier : " + e.getMessage());
        }

    }
}