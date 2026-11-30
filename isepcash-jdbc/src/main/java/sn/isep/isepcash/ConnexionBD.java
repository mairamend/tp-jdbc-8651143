package sn.isep.isepcash;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConnexionBD {
    private final String url;
    private final String utilisateur;
    private final String motDePasse;
    public ConnexionBD(String url ,String user, String password){
        this.url = url;
        this.utilisateur = user;
        this.motDePasse = password;
    }
    static ConnexionBD depuisFichier(String ressource) throws IOException{
        Properties props = new Properties();
        try (InputStream flux = ConnexionBD.class.getClassLoader().getResourceAsStream(ressource)){
            if (flux == null) {
                throw new IOException("Fichier introuvable : " + ressource);
            }
            props.load(flux);
        }
        
        return new ConnexionBD(
            props.getProperty("db.url"),
            props.getProperty("db.user"),
            props.getProperty("db.password"));
    }
    Connection ouvrir() throws SQLException{

        return DriverManager.getConnection(url, utilisateur, motDePasse);
    }

}
