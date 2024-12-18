import java.awt.event.*;
import javax.swing.SwingUtilities;

public class Jouer {

    // Méthode principale de test
    public static void main(String[] args) {
        // Création de la carte
        Carte carte = new Carte(10, 10);
        
        // Lancement de l'affichage
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Affichage affichage = new Affichage(carte);
                affichage.setVisible(true);
            }
        });
    }
}
