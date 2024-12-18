import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Affichage extends JFrame {
    private Carte carte;
    private JPanel grilleCarte;

    public Affichage(Carte carte) {
        this.carte = carte;

        // Configuration de la fenêtre
        setTitle("Gestion de ressources");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Création du panneau principal
        setLayout(new BorderLayout());

        // Création de la grille
        creerGrille();

        //A revoir 
        addKeyListener(new KeyAdapter(){
            @Override
            public void keyPressed(java.awt.event.KeyEvent e){
                deplacerJoueur(e);
            }
        });
        // Dimensionnement et positionnement
        pack();
        setLocationRelativeTo(null);

        setFocusable(true);
        requestFocusInWindow();
    }



    // Affichage des images superposées
    class CasePanel extends JPanel {
        private Image imageDeFond;
        private Image imageRessource;
    
        public CasePanel(String cheminImageFond, String cheminImageRessource) {
            // Charger les images avec ImageIcon
            this.imageDeFond = new ImageIcon(cheminImageFond).getImage();
            if (cheminImageRessource != null) {
                this.imageRessource = new ImageIcon(cheminImageRessource).getImage();
            }
            setPreferredSize(new Dimension(50, 50)); // Taille fixe pour chaque case
        }
    
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            // Dessiner l'image de fond (pleine taille de la case)
            if (imageDeFond != null) {
                g.drawImage(imageDeFond, 0, 0, getWidth(), getHeight(), this);
            }

            // Dessiner l'image de la ressource centrée (si elle existe)
            if (imageRessource != null) {
                int largeurRessource = getWidth() / 2;  // Taille réduite (50% de la largeur)
                int hauteurRessource = getHeight() / 2; // Taille réduite (50% de la hauteur)

                // Calcul des coordonnées pour centrer l'image
                int x = (getWidth() - largeurRessource) / 2;
                int y = (getHeight() - hauteurRessource) / 2;

                // Dessiner l'image de la ressource
                g.drawImage(imageRessource, x, y, largeurRessource, hauteurRessource, this);
            }
        }
    }

    private void creerGrille() {
        if(grilleCarte != null){
            remove(grilleCarte);
        }
        // Création du panneau de grille
        grilleCarte = new JPanel(new GridLayout(carte.getHauteur(), carte.getLargeur()));

        // Remplissage de la grille
        for (int i = 0; i < carte.getHauteur(); i++) {
            for (int j = 0; j < carte.getLargeur(); j++) {
                Case caseActuelle = carte.getCase(j, i);

                String cheminImageFond = "ressources/Images/herbe.jpg";
                String cheminImageRessource = "";
                if(caseActuelle.estOcupeeParJoeur){
                    cheminImageRessource = "ressources/Images/avatar.jpg";
                }
                else if(caseActuelle.estOccupee){
                    cheminImageRessource = "ressources/Images/" + caseActuelle.getRessource().getNom() + ".png";
                }
                else{
                    cheminImageRessource = null;
                }

                // Créer un CasePanel
                CasePanel casePanel = new CasePanel(cheminImageFond, cheminImageRessource);

                // Ajouter un écouteur d'évènement pour afficher les détails de la case
                casePanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        afficherDetailsCase(caseActuelle);
                    }
                });

                // Ajouter le JLabel au panneau de grille
                grilleCarte.add(casePanel);
            }
        }

        // Ajout de la grille à la fenêtre
        add(grilleCarte, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    // Pour le changement de position 
    public void deplacerJoueur(KeyEvent e){
        boolean moved = false;
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
                if(carte.canMove(0, -1)){
                    carte.changePositionJoueur(0,-1);
                    moved = true;
                }
                break;

            case KeyEvent.VK_DOWN:
                if(carte.canMove(0, 1)){
                    carte.changePositionJoueur(0,1);
                    moved = true;
                }
                break;  

            case KeyEvent.VK_LEFT:
                if(carte.canMove(-1, 0)){
                    carte.changePositionJoueur(-1,0);
                    moved = true;
                }
                break;

            case KeyEvent.VK_RIGHT:
                if(carte.canMove(1,0)){
                    carte.changePositionJoueur(1, 0);
                    moved = true;
                }
                break;      

            default:
                break;
        }
        if(moved){
            creerGrille();
        }
   }
    
    // Méthode pour afficher les détails d'une case (pour les tests)
    private void afficherDetailsCase(Case caseSelectionnee) {
        String ressource = "";

        // Création d'une boîte de dialogue avec les détails
        JDialog dialogueDetails = new JDialog(this, "Détails de la Case", true);
        dialogueDetails.setLayout(new GridLayout(0, 1));

        if (caseSelectionnee.estOccupee()) {
            ressource = "contient " + caseSelectionnee.getRessource().getNom();
        }

        if(caseSelectionnee.estOcupeeParJoeur()){
            ressource = "contient vous";
        }


        // Ajout des informations
        dialogueDetails.add(new JLabel("Position : (" + caseSelectionnee.getX() + ", " + caseSelectionnee.getY() + ") " + ressource));

        // Bouton de fermeture
        JButton fermerBouton = new JButton("Fermer");
        fermerBouton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dialogueDetails.dispose();
            }
        });
        dialogueDetails.add(fermerBouton);

        // Dimensionnement et affichage
        dialogueDetails.pack();
        dialogueDetails.setLocationRelativeTo(this);
        dialogueDetails.setVisible(true);
    }

}
