import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class MenuJeu extends JFrame {

    public MenuJeu() throws ConfigurationInvalideException {
        JFrame MenuPrincipale = new JFrame("Gestion de ressources");
        MenuPrincipale.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        MenuPrincipale.setSize(500, 500);
        MenuPrincipale.setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.decode("#228B22"));

        JLabel element1 = new JLabel("Gestion de ressources");
        element1.setBounds(125, 95, 323, 46);
        element1.setForeground(Color.decode("#F5F5DC"));
        element1.setFont(new Font("Arial", Font.BOLD, 24));
        panel.add(element1);

        JButton element2 = new JButton("Nouveau");
        element2.setBounds(199, 170, 105, 29);
        element2.setBackground(Color.decode("#704214"));
        element2.setForeground(Color.decode("#F5F5DC"));
        element2.setFocusPainted(false);
        element2.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent e) {
            Carte carte;
            try {
                MenuPrincipale.setVisible(false);
                carte = new Carte(10,10);
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        Affichage affichage = new Affichage(carte);
                        affichage.setVisible(true);
                        affichage.startThread();
                    }
                    
                });
            }catch (ConfigurationInvalideException e1) {e1.printStackTrace();} }
        });
        panel.add(element2);

        JButton element3 = new JButton("Continuer");
        element3.setBounds(199, 220, 105, 29);
        element3.setBackground(Color.decode("#704214"));
        element3.setForeground(Color.decode("#F5F5DC"));
        element3.setFocusPainted(false);
        element3.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent e) {
            Sauvegarde chargerPartie = new Sauvegarde();
            try {
                Carte carte = chargerPartie.chargerPartie();
                if(carte != null){
                    MenuPrincipale.dispose();
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        Affichage affichage = new Affichage(carte);
                        affichage.setVisible(true);
                        affichage.startThread();
                    }
                    
                });
                }
            } catch (ConfigurationInvalideException exception) {
                exception.printStackTrace();
            }
            
        }
        }); 
        panel.add(element3);

        JButton element4 = new JButton("Reglage");
        element4.setBounds(199, 270, 105, 29);
        element4.setBackground(Color.decode("#704214"));
        element4.setForeground(Color.decode("#F5F5DC"));
        element4.setFocusPainted(false);
        element4.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent e) {}
        });
        panel.add(element4);

        JButton element5 = new JButton("Quitter");
        element5.setBounds(199, 320, 105, 29);
        element5.setBackground(Color.decode("#704214"));
        element5.setForeground(Color.decode("#F5F5DC"));
        element5.setFocusPainted(false);
        element5.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent e) {
            System.exit(0);
        }
        }); 
        panel.add(element5);

        MenuPrincipale.add(panel);
        MenuPrincipale.setVisible(true);
    }
}
