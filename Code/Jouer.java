import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Jouer extends JFrame{

    // Méthode principale de test
    public static void main(String[] args) throws ConfigurationInvalideException {

        // Création de la carte
        Carte carte = new Carte(10, 10);
        
        // Lancement de l'affichage
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Affichage affichage = new Affichage(carte);
                affichage.setVisible(true);
                affichage.startThread();
            }

        });
    }
}
