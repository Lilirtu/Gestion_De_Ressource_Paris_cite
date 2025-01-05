import java.awt.*;
import java.awt.event.*;
import java.lang.module.Configuration;
import java.nio.file.attribute.FileOwnerAttributeView;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import javax.sound.midi.Receiver;
import javax.swing.*;
import javax.swing.event.CaretListener;
import javax.swing.event.MenuListener;
import javax.swing.plaf.basic.BasicInternalFrameUI;

public class Affichage extends JFrame  implements Runnable{
    private Carte carte;
    private JPanel grilleCarte;
    Thread gameThread; // thread du jeu principale 
    boolean running; // boolean pour savoir quand arreter le thread et quand le continue

    public Affichage(Carte carte) {
        running = true;
        this.carte = carte;

        // Configuration de la fenêtre
        setTitle("Gestion de ressources");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        // Création du panneau principal
        setLayout(new BorderLayout());

        // Création de la grille
        GrilleDuJeu();

        // A revoir
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                deplacerJoueur(e);

            }
        });
        // Dimensionnement et positionnement
        pack();
        setLocationRelativeTo(null);
        setFocusable(true);
        requestFocusInWindow();
    }

    public void startThread(){
        gameThread = new Thread(this);
        gameThread.start();
    }

    // commentaire 
    @Override
    public void run() {
                while(running){
            try{
                Thread.sleep(100);
                SwingUtilities.invokeLater(()-> GrilleDuJeu()); // il faut toujours faire update la carte quand un truc est fais a l'ecran
                //System.out.println("updates grille");
            }catch(InterruptedException e){
                System.out.println("Interrupted");
                break;
            }
        }
    }


    private void GrilleDuJeu() {
        // le if fait l'update de la carte si elle est deja cree au debut du jeu
        if(grilleCarte != null){
            //faire juste l'update
            for (int i = 0; i < carte.getHauteur(); i++) {
                for (int j = 0; j < carte.getLargeur(); j++) {
                    // Get the current case
                    Case caseActuelle = carte.getCase(j, i);
                    
                    // Get the corresponding CasePanel from the grid
                    CasePanel casePanel = (CasePanel) grilleCarte.getComponent(i * carte.getLargeur() + j);
        
                    // Determine the background and resource images
                    String sol = "herbe_full.jpg";
                    if (caseActuelle == carte.getCaseDepart()) {sol = "herbe_depart.jpg";}
                    if (caseActuelle.estUneCaseRessource){sol = "herbe.jpg";}
                    String cheminImageFond = "ressources/images/sol/" + sol;
        
                    String cheminImageRessource = null;
                    if (caseActuelle.estOcupeeParJoeur) {
                        cheminImageRessource = "ressources/images/joueur/farmer.png";
                    } else if (caseActuelle.estMarche()) {
                        cheminImageRessource = "ressources/images/batiments/marche.png";
                    } else if (caseActuelle.estUneCaseRessource() && caseActuelle.estOccupee()) {
                        cheminImageRessource = "ressources/images/loot/" + caseActuelle.getRessource().getNom() + ".png";
                    } else if (caseActuelle.estMachine()) {
                        cheminImageRessource = "ressources/images/batiments/" + caseActuelle.getMachine().getNom() + ".png";
                    }
                    else if(caseActuelle.estExit()){
                        cheminImageRessource = "ressources/images/batiments/exit.png";
                    }
        
                    // Update the images in the CasePanel
                    casePanel.updateImages(cheminImageFond, cheminImageRessource);
                }
            }

        }
        // cette parti est responsable de la premiere creation de la grille 
        else{
            // Création du panneau de grille
            grilleCarte = new JPanel(new GridLayout(carte.getHauteur(), carte.getLargeur()));
            // Remplissage de la grille
            for (int i = 0; i < carte.getHauteur(); i++) {
                for (int j = 0; j < carte.getLargeur(); j++) {
                    Case caseActuelle = carte.getCase(j, i);

                    String sol = "herbe_full.jpg";
                    if (caseActuelle == carte.getCaseDepart()) {sol = "herbe_depart.jpg";}
                    if (caseActuelle.estUneCaseRessource){sol = "herbe.jpg";}
                    String cheminImageFond = "ressources/images/sol/" + sol;

                    String cheminImageRessource = "";
                    if (caseActuelle.estOcupeeParJoeur) {
                        cheminImageRessource = "ressources/images/joueur/farmer.png";
                    } else if (caseActuelle.estMarche()) {
                        cheminImageRessource = "ressources/images/batiments/marche.png";
                    } else if (caseActuelle.estUneCaseRessource() && caseActuelle.estOccupee()) {
                        cheminImageRessource = "ressources/images/loot/" + caseActuelle.getRessource().getNom() + ".png";
                    } else if (caseActuelle.estMachine()) {
                        cheminImageRessource = "ressources/images/batiments/" + caseActuelle.getMachine().getNom() + ".png";
                    }
                    else if(caseActuelle.estExit()){
                        cheminImageRessource = "ressources/images/batiments/exit.png";
                    }
                    else {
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
        }
        revalidate();
        repaint();
    }    


    // Pour le changement de position
    public void deplacerJoueur(KeyEvent e) {
        if (!carte.getJoueur().getcanMove()) {
            return;
        }
        else{
            switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
                if (carte.canMove(0, -1)) {
                    carte.changePositionJoueur(0, -1);
                }
                break;
    
            case KeyEvent.VK_DOWN:
                if (carte.canMove(0, 1)) {
                    carte.changePositionJoueur(0, 1);
                }
                break;
    
            case KeyEvent.VK_LEFT:
                if (carte.canMove(-1, 0)) {
                    carte.changePositionJoueur(-1, 0);
                }
                break;
    
            case KeyEvent.VK_RIGHT:
                if (carte.canMove(1, 0)) {
                    carte.changePositionJoueur(1, 0);
                }
                break;
    
            default:
                break;
            }
        }
    }
    

    // Méthode pour afficher les détails d'une case (pour les tests)
    private void afficherDetailsCase(Case caseSelectionnee) {
        String ressource = "";

        // Création d'une boîte de dialogue avec les détails
        JDialog dialogueDetails = new JDialog(this, "Détails de la Case", true);
        dialogueDetails.setLayout(new GridLayout(0, 1));

        // Pour Inventaire du Joueur !!!!!!!!!!!!! revoir comment revenir a la ligne
        if (caseSelectionnee.estOcupeeParJoeur()) { afficherInventaireCraft(); }

        // Afficher ce que le marché a à vendre
        else if (caseSelectionnee.estMarche() && carte.nextJoueur(caseSelectionnee.getX(), caseSelectionnee.getY())) {afficherChoixAchatVente();}

        else if (caseSelectionnee.estMachine()) {
            if (caseSelectionnee.getMachine().getType().equals("Usine")) {
                Usine mach = (Usine) caseSelectionnee.getMachine();
                mach.setRunning(mach.aIngredients());
                mach.startThread();
            }
            afficherEcranMachine(caseSelectionnee.getMachine(), caseSelectionnee);

            // Dimensionnement et affichage
            /*
            dialogueDetails.pack();
            dialogueDetails.setLocationRelativeTo(this);
            dialogueDetails.setVisible(true);
            */
        }
        else if(caseSelectionnee.estExit()){
            afficherExit();
        }

        else { // Pour la ressource
            if (caseSelectionnee.estOccupee()) {
                ressource = "contient" + caseSelectionnee.getRessource().getNom();

                // Bouton de Recolte
                if (caseSelectionnee.recolteBoutton && carte.nextJoueur(caseSelectionnee.getX(), caseSelectionnee.getY())) {
                    JButton recolteBouton = new JButton("recolte");
                    recolteBouton.addActionListener(new ActionListener() {
                        public void actionPerformed(ActionEvent e) {
                            caseSelectionnee.recolteBoutton = false;
                            if(caseSelectionnee.ressource.getTypeRecolte().equals("Laborieurse")){
                                carte.getJoueur().setCanMove(false);
                            }
                            dialogueDetails.dispose();    
                            Thread waitThread = new Thread(new Runnable(){ 
                                public void run(){
                                    while (true) {
                                        try {
                                            // POUR LES RESSOURCES LABORIEUSE LE JOUEUR NE PEUX PLUS BOUGER PENDANT 10 SECONDE 
                                            if(caseSelectionnee.ressource.getTypeRecolte().equals("Laborieurse")){
                                                Thread.sleep(10000);
                                                carte.getJoueur().setCanMove(true); // pour que le joueur puisse bouger de nouveau
                                                carte.ajoutRessource(caseSelectionnee);
                                                break;
                                            }
                                            // POUR LES RESOURCES TEMPORISE LE JOUEUR PEUT CONTINUER DE JOUER MAIS LA RECOLTE SELECTIONNER VA ETRE RECOLTER DANS 10 SECONDE
                                            else if(caseSelectionnee.ressource.getTypeRecolte().equals("Temporisee")){ 
                                                Thread.sleep(10000);
                                                caseSelectionnee.getRessource().setAvailable(true); // pour que la ressource soit recolter apres un certain temps
                                                carte.ajoutRessource(caseSelectionnee);
                                                break;
                                            }
                                        } catch (Exception e) {
                                            System.out.println("Interrupted");
                                            break;
                                        }
                                    }
                                }
                                
                            });
                            waitThread.start();
                            
                        }
                    });
                    dialogueDetails.add(recolteBouton);
                }
            } else {
                if (carte.getJoueur().aMachine() /*&& carte.nextRessource(caseSelectionnee.getX(), caseSelectionnee.getY())*/) {
                    JButton poser = new JButton("poser une machine");
                    poser.addActionListener(new ActionListener() {
                        public void actionPerformed(ActionEvent e) {
                            dialogueDetails.dispose();
                            afficherInventaireMachine(caseSelectionnee.getX(), caseSelectionnee.getY());
                        }
                    });
                    dialogueDetails.add(poser);
                }
                
            }
            // Ajout des informations
            dialogueDetails.add(new JLabel(
                    "Position : (" + caseSelectionnee.getX() + ", " + caseSelectionnee.getY() + ") " + ressource));

            // Bouton de fermeture
            JButton fermerBouton = new JButton("Fermer");
            fermerBouton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    dialogueDetails.dispose(); // perfome la fermeture de la fenetre
                }
            });
            dialogueDetails.add(fermerBouton);

            // Dimensionnement et affichage
            dialogueDetails.pack();
            dialogueDetails.setLocationRelativeTo(this);
            dialogueDetails.setVisible(true);
        }
    }

    public void afficherExit(){
        JDialog exit = new JDialog(this,"Exit",true);
        exit.setPreferredSize(new Dimension(100,100));
        exit.setLayout(new GridLayout(0, 1));

        JPanel Bouton = new JPanel();

        JButton quitter = new JButton("Exit");
        quitter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
            
        });
        Bouton.add(quitter);

        JButton sauvegarder = new JButton("Sauvegarder");
        sauvegarder.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //TODO : A faire quand sauvegarde est fait
                Sauvegarde sauvegarde = new Sauvegarde();
                sauvegarde.sauvegarderPartie(carte);
            }
            
        });
        Bouton.add(sauvegarder);
        
        exit.pack();
        exit.add(Bouton);
        exit.setLocationRelativeTo(this);
        exit.setVisible(true);

    }
    

    public void afficherInventaireCraft() {
        // Création de la fenêtre principale
        JDialog dialogueInventaire = new JDialog(this, "Inventaire", true);
        dialogueInventaire.setLayout(new BorderLayout(10, 10));
        dialogueInventaire.setPreferredSize(new Dimension(600, 500));
        dialogueInventaire.getContentPane().setBackground(new Color(198, 198, 198));
    
        // Panel principal qui contiendra la grille d'inventaire
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(198, 198, 198));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    
        // Création du panel d'inventaire avec une grille
        JPanel inventairePanel = new JPanel(new GridLayout(6, 9, 4, 4));
        inventairePanel.setBackground(new Color(198, 198, 198));
    
        // Créer une Map pour regrouper les ressources par nom
        Map<String, Integer> ressourceGroups = new HashMap<>();
        for (Ressource res : carte.getJoueur().getInventaireRessources()) {
            ressourceGroups.merge(res.getNom(), 1, Integer::sum);
        }
    
        // Créer une Map pour regrouper les machines par type
        Map<String, Integer> machineGroups = new HashMap<>();
        for (Machine machine : carte.getJoueur().getInventaireCraft().getMachine()) {
            // Clé unique basée sur le nom et la configuration
            String key = machine.getNom() + "-" + machine.getConfig();
            machineGroups.merge(key, 1, Integer::sum);
        }

        // Créer une Map pour regrouper les recettes par type
        Map<String, Integer> recetteGroups = new HashMap<>();
        for (Recette recette : carte.getJoueur().getInventaireCraft().getRecette()) {
            recetteGroups.merge(recette.getNom(), 1, Integer::sum);
        }
    
        // Liste pour stocker une instance unique de chaque ressource et machine
        List<Object> uniqueItems = new ArrayList<>();
        
        // Ajouter une instance unique de chaque ressource
        Set<String> processedResources = new HashSet<>();
        for (Ressource res : carte.getJoueur().getInventaireRessources()) {
            if (!processedResources.contains(res.getNom())) {
                uniqueItems.add(res);
                processedResources.add(res.getNom());
            }
        }
    
        // Ajouter une instance unique de chaque machine
        Set<String> processedMachines = new HashSet<>();
        for (Machine machine : carte.getJoueur().getInventaireCraft().getMachine()) {
            String key = machine.getNom() + "-" + machine.getConfig();
            if (!processedMachines.contains(key)) {
                uniqueItems.add(machine);
                processedMachines.add(key);
            }
        }

        // Ajouter une instance unique de chaque recette
        Set<String> processedRecettes = new HashSet<>();
        for (Recette recette : carte.getJoueur().getInventaireCraft().getRecette()) {
            if (!processedRecettes.contains(recette.getNom())) {
                uniqueItems.add(recette);
                processedRecettes.add(recette.getNom());
            }
        }
        
        // Créer et ajouter les slots
        for (int i = 0; i < 54; i++) { // 6 lignes × 9 colonnes = 54 slots
            JPanel slot = new JPanel(new BorderLayout());
            slot.setPreferredSize(new Dimension(50, 50));
            slot.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(139, 139, 139), 2),
                BorderFactory.createLineBorder(new Color(55, 55, 55), 1)
            ));
            slot.setBackground(new Color(139, 139, 139));
    
            if (i < uniqueItems.size()) {
                Object item = uniqueItems.get(i);
                if (item instanceof Ressource) {
                    Ressource res = (Ressource) item;
                    int count = ressourceGroups.get(res.getNom());
                    JPanel itemPanel = createInventoryItem(res, count);
                    slot.add(itemPanel, BorderLayout.CENTER);
                } else if (item instanceof Machine) {
                    Machine machine = (Machine) item;
                    String key = machine.getNom() + "-" + machine.getConfig();
                    int count = machineGroups.get(key);
                    JPanel itemPanel = createInventoryItem(machine, count);
                    slot.add(itemPanel, BorderLayout.CENTER);
                } else if (item instanceof Recette) {
                    Recette rec = (Recette) item;
                    int count = recetteGroups.get(rec.getNom());
                    JPanel itemPanel = createInventoryItem(rec, count);
                    slot.add(itemPanel, BorderLayout.CENTER);
                }
            }
    
            inventairePanel.add(slot);
        }
    
        // Scroll pane pour l'inventaire
        JScrollPane scrollPane = new JScrollPane(inventairePanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        mainPanel.add(scrollPane, BorderLayout.CENTER);
    
        // Ajout de l'argent du joueur en haut
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(new Color(198, 198, 198));
        JLabel argentLabel = new JLabel("Argent: " + carte.getJoueur().getArgent() + " pièces");
        argentLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(argentLabel);

        // Bouton pour ouvrir la fenêtre de craft
        JButton btnCraft = new JButton("Craft de Recettes");
        btnCraft.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialogueInventaire.dispose();
                afficherFenetreCraft();
            }
        });
        topPanel.add(btnCraft, BorderLayout.EAST);
        mainPanel.add(topPanel, BorderLayout.NORTH);
    
        // Bouton de fermeture en bas
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(new Color(198, 198, 198));
        JButton closeButton = new JButton("Fermer");
        closeButton.addActionListener(e -> dialogueInventaire.dispose());
        bottomPanel.add(closeButton);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
    
        dialogueInventaire.add(mainPanel);
        dialogueInventaire.pack();
        dialogueInventaire.setLocationRelativeTo(this);
        dialogueInventaire.setVisible(true);
    }
    
    // Méthode helper pour créer un item d'inventaire (ressource)
    private JPanel createInventoryItem(Ressource res, int count) {
        JPanel itemPanel = new JPanel(null); // Layout null pour positionnement absolu
        itemPanel.setOpaque(false);
        itemPanel.setPreferredSize(new Dimension(50, 50));
    
        // Charger et redimensionner l'image
        ImageIcon originalIcon = new ImageIcon("ressources/images/loot/" + res.getNom() + ".png");
        Image scaledImage = originalIcon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
        ImageIcon scaledIcon = new ImageIcon(scaledImage);
        
        // Créer le label pour l'image et le centrer
        JLabel imageLabel = new JLabel(scaledIcon);
        imageLabel.setBounds(9, 9, 32, 32); // Position centrée
        itemPanel.add(imageLabel);
        
        // Ajouter le compteur en bas à droite
        if (count > 1) {
            JLabel countLabel = new JLabel(String.valueOf(count));
            countLabel.setForeground(Color.WHITE);
            countLabel.setFont(new Font("Arial", Font.BOLD, 12));
            countLabel.setHorizontalAlignment(SwingConstants.RIGHT);

            // Positionner le compteur en bas à droite, par dessus l'image (pour éviter que l'image soit crop)
            Dimension countSize = countLabel.getPreferredSize();
            countLabel.setBounds(40 - countSize.width, 40 - countSize.height, countSize.width + 4, countSize.height);

            // Ajouter le fond semi-transparent pour améliorer la lisibilité
            countLabel.setOpaque(true);
            countLabel.setBackground(new Color(0, 0, 0, 128));
            itemPanel.add(countLabel);
        }
        
        return itemPanel;
    }

    private JPanel createInventoryItem(Recette recette, int count) {
        JPanel itemPanel = new JPanel(null); // Layout null pour positionnement absolu
        itemPanel.setOpaque(false);
        itemPanel.setPreferredSize(new Dimension(50, 50));
    
        // Charger et redimensionner l'image
        ImageIcon originalIcon = new ImageIcon("ressources/images/loot/" + recette.toString() + ".png");
        Image scaledImage = originalIcon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
        ImageIcon scaledIcon = new ImageIcon(scaledImage);
        
        // Créer le label pour l'image et le centrer
        JLabel imageLabel = new JLabel(scaledIcon);
        imageLabel.setBounds(9, 9, 32, 32); // Position centrée
        itemPanel.add(imageLabel);
        
        // Ajouter le compteur en bas à droite
        if (count > 1) {
            JLabel countLabel = new JLabel(String.valueOf(count));
            countLabel.setForeground(Color.WHITE);
            countLabel.setFont(new Font("Arial", Font.BOLD, 12));
            countLabel.setHorizontalAlignment(SwingConstants.RIGHT);

            // Positionner le compteur en bas à droite, par dessus l'image (pour éviter que l'image soit crop)
            Dimension countSize = countLabel.getPreferredSize();
            countLabel.setBounds(40 - countSize.width, 40 - countSize.height, countSize.width + 4, countSize.height);

            // Ajouter le fond semi-transparent pour améliorer la lisibilité
            countLabel.setOpaque(true);
            countLabel.setBackground(new Color(0, 0, 0, 128));
            itemPanel.add(countLabel);
        }
        
        return itemPanel;
    }
    
    // Méthode helper pour créer un item d'inventaire (machine)
    private JPanel createInventoryItem(Machine machine, int count) {
        JPanel itemPanel = new JPanel(null); // Layout null pour positionnement absolu
        itemPanel.setOpaque(false);
        itemPanel.setPreferredSize(new Dimension(50, 50));
    
        // Charger et redimensionner l'image
        ImageIcon originalIcon = new ImageIcon("ressources/images/batiments/" + machine.getNom() + ".png");
        Image scaledImage = originalIcon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
        ImageIcon scaledIcon = new ImageIcon(scaledImage);
        
        // Créer le label pour l'image et le centrer
        JLabel imageLabel = new JLabel(scaledIcon);
        imageLabel.setBounds(9, 9, 32, 32); // Position centrée
        itemPanel.add(imageLabel);
        
        // Ajouter le compteur en bas à droite
        if (count > 1) {
            JLabel countLabel = new JLabel(String.valueOf(count));
            countLabel.setForeground(Color.WHITE);
            countLabel.setFont(new Font("Arial", Font.BOLD, 12));
            countLabel.setHorizontalAlignment(SwingConstants.RIGHT);
           
            // Positionner le compteur en bas à droite, par dessus l'image
            Dimension countSize = countLabel.getPreferredSize();
            countLabel.setBounds(40 - countSize.width, 40 - countSize.height, countSize.width + 4, countSize.height);

            // Ajouter un fond semi-transparent pour améliorer la lisibilité
            countLabel.setOpaque(true);
            countLabel.setBackground(new Color(0, 0, 0, 120));
            itemPanel.add(countLabel);

            itemPanel.setComponentZOrder(countLabel, 0);
        }
        
        return itemPanel;
    }

    private void afficherFenetreCraft() {
        JDialog craftDialog = new JDialog(this, "Craft de Recettes", true);
        craftDialog.setLayout(new BorderLayout());
        craftDialog.setPreferredSize(new Dimension(400, 300));

        // Panneau pour la liste des recettes
        JPanel recipePanel = new JPanel(new GridLayout(0, 1)); // Une colonne pour chaque recette
        JScrollPane scrollPane = new JScrollPane(recipePanel);
        craftDialog.add(scrollPane, BorderLayout.CENTER);

        // Récupérer les recettes disponibles
        List<Recette> recettes = carte.getListRecette();

        // Ajouter chaque recette à la liste
        for (Recette recette : recettes) {
            JPanel recipeRow = new JPanel(new FlowLayout(FlowLayout.LEFT));

            JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            ImageIcon imageIcon = new ImageIcon("ressources/images/loot/" + recette.toString() + ".png");
            ImageIcon resisedIcon = new ImageIcon(imageIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH));
            JLabel recipeLabel = new JLabel(resisedIcon);
            infoPanel.add(recipeLabel);
            JLabel textLabel = new JLabel(recette.getNom());
            infoPanel.add(textLabel);
            recipeRow.add(infoPanel, BorderLayout.CENTER);

            // Bouton pour voir les ingrédients
            JButton ingredientsButton = new JButton("Voir Ingrédients");
            ingredientsButton.addActionListener(e -> afficherIngredientsRecette(recette));

            // Bouton pour créer la recette
            JButton createButton = new JButton("Créer Recette");
            createButton.addActionListener(e -> {
                if (carte.getJoueur().canCraft(recette)) { // Vérifiez si le joueur peut créer la recette
                    carte.getJoueur().craft(recette);
                    if (recette.getTypeRecettes().equals("Temporise")) {
                        JOptionPane.showMessageDialog(craftDialog, "Recette en cours de préparation");
                    } else {
                        JOptionPane.showMessageDialog(craftDialog, "Recette créée avec succès !");
                    }
                    craftDialog.dispose();
                    
                } else {
                    JOptionPane.showMessageDialog(craftDialog, "Vous n'avez pas les ingrédients nécessaires.", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            });

            // Ajouter les composants à la ligne de recette
            recipeRow.add(recipeLabel);
            recipeRow.add(ingredientsButton);
            recipeRow.add(createButton);
            recipePanel.add(recipeRow);
        }

        // Bouton pour fermer la fenêtre
        JButton closeButton = new JButton("Fermer");
        closeButton.addActionListener(e -> craftDialog.dispose());
        craftDialog.add(closeButton, BorderLayout.SOUTH);
        craftDialog.pack();
        craftDialog.setLocationRelativeTo(this);
        craftDialog.setVisible(true);
    }

    private void afficherIngredientsRecette(Recette recette) {
        JDialog ingredientsDialog = new JDialog(this, "Ingrédients de " + recette.getNom(), true);
        ingredientsDialog.setLayout(new BorderLayout());
        ingredientsDialog.setPreferredSize(new Dimension(300, 200));
    
        // Panneau pour afficher les ingrédients
        JPanel ingredientsPanel = new JPanel(new GridLayout(0, 1));
        for (Ingredient<Ressource, Integer> ingredient : recette.getListIngredients()) {
            JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            ImageIcon imageIcon = new ImageIcon("ressources/images/loot/" + ingredient.getRessource().getNom() + ".png");
            ImageIcon resisedIcon = new ImageIcon(imageIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH));
            JLabel recipeLabel = new JLabel(resisedIcon);
            infoPanel.add(recipeLabel);
            JLabel ingredientLabel = new JLabel(ingredient.getRessource().getNom() + " (Quantité : " + ingredient.getQuantite() + ")");
            infoPanel.add(ingredientLabel);
            ingredientsPanel.add(infoPanel, BorderLayout.CENTER); 
        }
    
        JScrollPane scrollPane = new JScrollPane(ingredientsPanel); 
        ingredientsDialog.add(scrollPane, BorderLayout.CENTER);
    
        // Bouton pour fermer la fenêtre
        JButton closeButton = new JButton("Fermer");
        closeButton.addActionListener(e -> ingredientsDialog.dispose());
        ingredientsDialog.add(closeButton, BorderLayout.SOUTH); 
        ingredientsDialog.pack();   
        ingredientsDialog.setLocationRelativeTo(this);
        ingredientsDialog.setVisible(true);
    }


    public void afficherMarcheAVendre() {
        JDialog dialogueDetails = new JDialog(this, "Marché", true);
        dialogueDetails.setLayout(new GridLayout(2, 1)); // Deux JPanels en dessous l'un de l'autre
        dialogueDetails.setPreferredSize(new Dimension(500, 500)); // Dimension de la dialogue

        // Premier JPanel qui contiendra les machines à vendre
        JPanel panel2 = new JPanel(new GridLayout(0, 1)); // Contiendra plusieurs lignes d'images et de texte
        JScrollPane scrollPane1 = new JScrollPane();

        // Créer et ajouter les éléments (JLabel) dans le JScrollPane
        for (Machine machine : carte.getMarche().getInventaire()) {
            JPanel ligneMachine = new JPanel(new BorderLayout());
        
            // Ajouter les informations de la machine à gauche
            JLabel labelMachine = prepareLabelMachine(machine);
            ligneMachine.add(labelMachine, BorderLayout.CENTER);
            
            // Créer et configurer le bouton d'achat
            JButton btnAcheter = new JButton("Acheter");
            btnAcheter.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    // Logique d'achat à implémenter
                    try {
                        carte.getMarche().acheterMachine(machine, carte.getJoueur());
                        JOptionPane.showMessageDialog(dialogueDetails, 
                            "Machine achetée avec succès !", 
                            "Achat réussi", 
                            JOptionPane.INFORMATION_MESSAGE);
                        // Rafraîchir l'affichage après l'achat
                        dialogueDetails.dispose();
                        afficherMarcheAVendre();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialogueDetails,
                            "Erreur lors de l'achat : " + ex.getMessage(),
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
            ligneMachine.add(btnAcheter, BorderLayout.EAST);
        
            // Ajouter la ligne complète au panel principal
            panel2.add(ligneMachine);
        }

        scrollPane1.setViewportView(panel2);
        dialogueDetails.add(scrollPane1);

        // Deuxième JPanel qui contiendra des potentielles recettes à vendre
        JPanel panel3 = new JPanel(new GridLayout(0, 1)); // Contiendra plusieurs lignes d'images et de texte
        JScrollPane scrollPane2 = new JScrollPane();

        scrollPane2.setViewportView(panel3);
        dialogueDetails.add(scrollPane2);

        // Afficher le dialogue
        dialogueDetails.pack();
        dialogueDetails.setLocationRelativeTo(this);
        dialogueDetails.setVisible(true);
    }


    public void afficherMarcheAVendreVente() {
        List<Ressource> inventaire = carte.getJoueur().getInventaireRessources();
        List<Recette> inventaireRecette = carte.getJoueur().getInventaireCraft().getRecette();

        // Vérifier si le joueur a des ressources à vendre
        if (inventaire.isEmpty() && inventaireRecette.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vous n'avez aucune ressource à vendre", "Aucune ressource",
            JOptionPane.INFORMATION_MESSAGE);
            return; // Ferme la méthode sans afficher la fenêtre
        }

        // Créer une Map pour compter les occurrences de chaque recette
        Map<String, Integer> recetteCount = new HashMap<>();
        Map<String, Recette> recetteMap = new HashMap<>();

        // Compter les recettes uniques
        for (Recette recette : inventaireRecette) {
            String nomRecette = recette.toString();
            recetteCount.merge(nomRecette, 1, Integer::sum);
            if (!recetteMap.containsKey(nomRecette)) {
                recetteMap.put(nomRecette, recette);
            }
        }

        // Créer une Map pour compter les occurrences de chaque ressource
        Map<String, Integer> ressourceCount = new HashMap<>();
        Map<String, Ressource> ressourceMap = new HashMap<>();

        // Compter les ressources uniques
        for (Ressource ressource : inventaire) {
            String nomRessource = ressource.getNom();
            ressourceCount.merge(nomRessource, 1, Integer::sum);
            if (!ressourceMap.containsKey(nomRessource)) {
                ressourceMap.put(nomRessource, ressource);
            }
        }

        // Création de la fenêtre de vente
        JDialog dialogueDetails = new JDialog(this, "Marché - Vente", true);
        dialogueDetails.setLayout(new BorderLayout(10, 10)); // Ajouter des marges entre les composants 
        dialogueDetails.setPreferredSize(new Dimension(500, 500));
    
        // Panel du haut pour l'argent
        JPanel topPanel = new JPanel();
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel argentLabel = new JLabel("Argent disponible : " + carte.getJoueur().getArgent() + " pièces", SwingConstants.CENTER);
        argentLabel.setFont(new Font(argentLabel.getFont().getName(), Font.BOLD, 16));
        topPanel.add(argentLabel);
        dialogueDetails.add(topPanel, BorderLayout.NORTH);


        // Panel central pour les ressources
        JPanel panelRessources = new JPanel();
        panelRessources.setLayout(new BoxLayout(panelRessources, BoxLayout.Y_AXIS));
        JScrollPane scrollPaneRessources = new JScrollPane(panelRessources);
        scrollPaneRessources.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        // Ajouter chaque type de ressource unique
        for (Map.Entry<String, Integer> entry : recetteCount.entrySet()) {
            String nomRecette = entry.getKey();
            int quantite = entry.getValue();
            Recette recette = recetteMap.get(nomRecette);

            // Créer un panel pour chaque ressource
            JPanel ligneRecette = new JPanel(new BorderLayout(5, 5));
            ligneRecette.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

            // Créer un panel pour l'image et le texte
            JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

            // AJouter l'image
            ImageIcon imageIcon = new ImageIcon("ressources/images/loot/" + nomRecette + ".png");
            ImageIcon resizedIcon = new ImageIcon(imageIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH));
            JLabel imageLabel = new JLabel(resizedIcon);
            infoPanel.add(imageLabel);

            // Ajouter le texte avec la quantité
            JLabel textLabel = new JLabel(nomRecette + " (Quantité : " + quantite + ")");
            infoPanel.add(textLabel);
            ligneRecette.add(infoPanel, BorderLayout.CENTER);

            // Panel pour les boutons
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

            // Bouton pour vendre un seul
            JButton btnVendreUn = new JButton("Vendre 1");
            btnVendreUn.addActionListener(e -> {
                carte.getJoueur().vendreRecette(recette, 1);
                dialogueDetails.dispose();
                afficherMarcheAVendreVente();
            });
            buttonPanel.add(btnVendreUn);

            // Bouton pour tout vendre si quantité > 1
            if (quantite > 1) {
                JButton btnVendreTout = new JButton("Vendre tout (" + quantite + ")");
                btnVendreTout.addActionListener(e -> {
                    for (int i = 0; i < quantite; i++) {
                        carte.getJoueur().vendreRecette(recette, quantite);
                    }
                    dialogueDetails.dispose();
                    afficherMarcheAVendreVente();
                });
                buttonPanel.add(btnVendreTout);
            }

            ligneRecette.add(buttonPanel, BorderLayout.EAST);
            panelRessources.add(ligneRecette);

            // Ajouter un séparateur entre les ressources
            if (recetteCount.size() > 1) {
                panelRessources.add(new JSeparator(SwingConstants.HORIZONTAL));
            }
        }

        // Ajouter chaque type de ressource unique
        for (Map.Entry<String, Integer> entry : ressourceCount.entrySet()) {
            String nomRessource = entry.getKey();
            int quantite = entry.getValue();
            Ressource ressource = ressourceMap.get(nomRessource);

            // Créer un panel pour chaque ressource
            JPanel ligneRessource = new JPanel(new BorderLayout(5, 5));
            ligneRessource.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

            // Créer un panel pour l'image et le texte
            JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

            // AJouter l'image
            ImageIcon imageIcon = new ImageIcon("ressources/images/loot/" + nomRessource + ".png");
            ImageIcon resizedIcon = new ImageIcon(imageIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH));
            JLabel imageLabel = new JLabel(resizedIcon);
            infoPanel.add(imageLabel);

            // Ajouter le texte avec la quantité
            JLabel textLabel = new JLabel(nomRessource + " (Quantité : " + quantite + ")");
            infoPanel.add(textLabel);
            ligneRessource.add(infoPanel, BorderLayout.CENTER);

            // Panel pour les boutons
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

            // Bouton pour vendre un seul
            JButton btnVendreUn = new JButton("Vendre 1");
            btnVendreUn.addActionListener(e -> {
                carte.getJoueur().vendreRessource(ressource, 1);
                dialogueDetails.dispose();
                afficherMarcheAVendreVente();
            });
            buttonPanel.add(btnVendreUn);

            // Bouton pour tout vendre si quantité > 1
            if (quantite > 1) {
                JButton btnVendreTout = new JButton("Vendre tout (" + quantite + ")");
                btnVendreTout.addActionListener(e -> {
                    for (int i = 0; i < quantite; i++) {
                        carte.getJoueur().vendreRessource(ressource, quantite);
                    }
                    dialogueDetails.dispose();
                    afficherMarcheAVendreVente();
                });
                buttonPanel.add(btnVendreTout);
            }

            ligneRessource.add(buttonPanel, BorderLayout.EAST);
            panelRessources.add(ligneRessource);

            // Ajouter un séparateur entre les ressources
            if (ressourceCount.size() > 1) {
                panelRessources.add(new JSeparator(SwingConstants.HORIZONTAL));
            }
        }

        dialogueDetails.add(scrollPaneRessources, BorderLayout.CENTER);

        

        // Bouton pour fermer
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JButton btnFermer = new JButton("Fermer");
        btnFermer.setPreferredSize(new Dimension(100, 30));
        btnFermer.addActionListener(e -> dialogueDetails.dispose());
        bottomPanel.add(btnFermer);
        dialogueDetails.add(bottomPanel, BorderLayout.SOUTH);

        dialogueDetails.pack();
        dialogueDetails.setLocationRelativeTo(this);
        dialogueDetails.setVisible(true);
    }
 
    public void afficherInventaireMachine(int x, int y) {
        JDialog dialogueDetails = new JDialog(this, "Machines disponibles", true);
        dialogueDetails.setLayout(new GridLayout(2, 1)); // Deux JPanels en dessous l'un de l'autre
        dialogueDetails.setPreferredSize(new Dimension(500, 500)); // Dimension de la dialogue

        // Premier JPanel qui contiendra les machines à vendre
        JPanel panel2 = new JPanel(new GridLayout(0, 1)); // Contiendra plusieurs lignes d'images et de texte
        JScrollPane scrollPane1 = new JScrollPane();

        // Créer et ajouter les éléments (JLabel) dans le JScrollPane
        for (Machine machine : carte.getJoueur().getInventaireMachines()) {
            JPanel ligneMachine = new JPanel(new BorderLayout());
        
            // Ajouter les informations de la machine à gauche
            JLabel labelMachine = prepareLabel(machine);
            ligneMachine.add(labelMachine, BorderLayout.CENTER);

            // Créer et configurer le bouton d'achat
            JButton btnPoser = new JButton("Poser");
            btnPoser.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    dialogueDetails.dispose();
                    afficherConfigurationMachine(x,y,machine); // des qu'on veut pose la machine elle doit etre configurer et apres elle sera poser
                    // De base, une machine polyvalente est configurée comme une machine basique
                }
            }
            );
            ligneMachine.add(btnPoser, BorderLayout.EAST);
        
            // Ajouter la ligne complète au panel principal
            panel2.add(ligneMachine);
        }
        scrollPane1.setViewportView(panel2);
        dialogueDetails.add(scrollPane1);
    
        dialogueDetails.pack();
        dialogueDetails.setLocationRelativeTo(this);
        dialogueDetails.setVisible(true);
    }

    public void afficherConfigurationMachine(int x, int y, Machine machine){
        JDialog configration = new JDialog(this,"Configurer la machine", true);
        configration.setLayout(new GridLayout(2,1));
        configration.setPreferredSize(new Dimension(100,200));
        configration.setLocationRelativeTo(this);
        configration.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        JScrollPane scrollPane;

        if (machine.getNom().equals("recolteuse") && carte.casesRessourceAdj(x,y).isEmpty()) {
            JOptionPane.showMessageDialog(configration, "Aucune ressource détectée aux alentours");
            configration.dispose();
        } else if (machine.getNom().equals("recolteuse")) {
            JList<Case> list = new JList<>(carte.casesRessourceAdj(x,y).toArray(new Case[0]));
            list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            scrollPane = new JScrollPane(list);
            configration.add(scrollPane);
            JButton btnValider = new JButton("Valider");
            btnValider.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    Case selectedCase = list.getSelectedValue();
                    if (selectedCase != null) {
                        JOptionPane.showMessageDialog(configration, "Vous avez choisi : " + selectedCase.getRessource().getNom());
                        carte.poserMachine(x, y, machine);
                        machine.configCasesRessource(selectedCase);
                        // Continuez en fonction de l'objet sélectionné
                        configration.dispose();
                    } else {
                        JOptionPane.showMessageDialog(configration, "Veuillez sélectionner une ressource!");
                    }
                }
            });
            configration.add(btnValider,BorderLayout.SOUTH);
            configration.pack();
            configration.setVisible(true);
            
        } else {
            Usine mach = (Usine) machine;
            JList<Recette> list = new JList<>(carte.getListRecette().toArray(new Recette[0]));
            list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            scrollPane = new JScrollPane(list);
            configration.add(scrollPane);

            JButton btnValider = new JButton("Valider");
            btnValider.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    Recette selectedRecette = list.getSelectedValue();
                    if (selectedRecette != null) {
                        JOptionPane.showMessageDialog(configration, "Vous avez choisi : " + selectedRecette.getNom());
                        carte.poserMachine(x, y, machine);
                        mach.setRecette(selectedRecette);
                        configration.dispose();
                    } else {
                        JOptionPane.showMessageDialog(configration, "Veuillez sélectionner une recette");
                    }
                }
            });
            configration.add(btnValider,BorderLayout.SOUTH);
            configration.pack();
            configration.setVisible(true);   
        }
    }


    public void afficherConfigPolyvalente(Machine machine) {
        JDialog configuration = new JDialog(this,"Configurer la machine", true);
        configuration.setLayout(new GridLayout(2,1));
        configuration.setPreferredSize(new Dimension(100,200));
        configuration.setLocationRelativeTo(this);
        configuration.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        JScrollPane scrollPane;

        List<String> liste = Arrays.asList("Basique", "Fragile", "XL", "Rapide");
        JList<String> list = new JList<>(liste.toArray(new String[0]));
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scrollPane = new JScrollPane(list);
        configuration.add(scrollPane);

        JButton btnValider = new JButton("Valider");
        btnValider.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                
                String selectedValue = list.getSelectedValue();
                if (selectedValue != null) {
                    String lowerCase = selectedValue.toLowerCase();
                    configuration.dispose();
                    JOptionPane.showMessageDialog(configuration, "Vous avez configuré votre machine comme : " + selectedValue);
                    if (machine.getNom().equals("recolteuse")) {
                        Recolteuse mach = (Recolteuse) machine;
                        mach.changerConfig(lowerCase);
                    } else {
                        Usine mach = (Usine) machine;
                        mach.changerConfig(lowerCase);
                    }
                }
            }
        });
        configuration.pack();
        configuration.add(btnValider,BorderLayout.SOUTH);
        configuration.setVisible(true);
   }


    public void afficherChoixAchatVente() {
        JDialog dialogueChoix = new JDialog(this, "Choix d'Action", true);
        dialogueChoix.setLayout(new BorderLayout());
        dialogueChoix.setSize(300, 100);
        dialogueChoix.setLocationRelativeTo(this);

        //Somme d'argent du joueur 
        JLabel SommeArgent = new JLabel("Vous possedez: " + carte.getJoueur().getArgent(),JLabel.CENTER);

        JPanel PanelBoutton = new JPanel(new FlowLayout(FlowLayout.CENTER,10,10));
    
        // Bouton pour l'achat
        JButton btnAcheter = new JButton("Acheter");
        btnAcheter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialogueChoix.dispose();
                afficherMarcheAVendre(); // Affiche la fenêtre d'achat
            }
        });
    
        // Bouton pour la vente
        JButton btnVendre = new JButton("Vendre");
        btnVendre.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialogueChoix.dispose();
                afficherMarcheAVendreVente(); // Affiche la fenêtre de vente
            }
        });

        //Ajout des bouttons dans leur panel
        PanelBoutton.add(btnVendre);
        PanelBoutton.add(btnAcheter);

        //Ajout du Label et des Boutons
        dialogueChoix.add(SommeArgent, BorderLayout.NORTH);
        dialogueChoix.add(PanelBoutton, BorderLayout.CENTER);
        dialogueChoix.setVisible(true);
    }

    public void afficherEcranMachine(Machine machine, Case caseSelec) {
        if (machine.getNom().equals("recolteuse")) {
            Recolteuse mach = (Recolteuse) machine;
            JDialog ecran = new JDialog(this,"ecranMachine",true);
            ecran.setLayout(new GridLayout(3,1));
            ecran.setSize(300, 100);
            ecran.setLocationRelativeTo(this);
            ecran.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    
            // Panel pour les informations principales
            JPanel infoPanel = new JPanel(new GridLayout(0, 1, 2, 2));
            infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    
            // Informations de la machine
            JLabel typeMachine = new JLabel("Type de machine : " + mach.getNom() + " (" + mach.getConfig() + ")");
            typeMachine.setFont(new Font(typeMachine.getFont().getName(), Font.BOLD, 14));
            JLabel recolte = new JLabel("La machine récolte actuellement : " + mach.getCasesRessource().getRessource().getNom());
            recolte.setFont(new Font(typeMachine.getFont().getName(), Font.BOLD, 14));
            infoPanel.add(typeMachine);
            infoPanel.add(recolte);
    
            // Barre de progression du stock
            JProgressBar progressBar = new JProgressBar(0, mach.getStockMax());
            progressBar.setValue(mach.getStockActuelle());
            progressBar.setStringPainted(true);
            progressBar.setString(mach.getStockActuelle() + " / " + mach.getStockMax());
            infoPanel.add(new JLabel("Progression du stock :"));
            infoPanel.add(progressBar);
    
            // État de la machine
            String etatMachine = mach.getEstCasse() ? "En panne" : "En fonctionnement";
            JLabel etatLabel = new JLabel("État : " + etatMachine);
            etatLabel.setForeground(mach.getEstCasse() ? Color.RED : new Color(0, 150, 0));
            infoPanel.add(etatLabel);
    
            ecran.add(infoPanel);
    
            // Panel pour les boutons
            JPanel buttonPanel = new JPanel(new GridLayout(0, 1, 5, 5));
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
    
            // Bouton de rammassage de machine
            JButton ramasser = new JButton("Ramasser machine");
                ramasser.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (mach.getStockActuelle() > 0) {
                        int recupere = mach.getStockActuelle();
                        JOptionPane.showMessageDialog(ecran,
                            "Vous avez récupéré " + recupere + " " + mach.getCasesRessource().getRessource().getNom(),
                            "Récupération réussie",
                            JOptionPane.INFORMATION_MESSAGE);
                    }
                    carte.ramasserMachine(caseSelec.getX(), caseSelec.getY());
                    ecran.dispose();
                    GrilleDuJeu();    
                }
            });
            buttonPanel.add(ramasser);
    
            // Bouton de changement de config
            if (mach.getConfig().equals("polyvalente")) {
                JButton changerConfig = new JButton("Changer la configuration");
                changerConfig.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (mach.getStockActuelle() > 0) {
                        int recupere = mach.getStockActuelle();
                        JOptionPane.showMessageDialog(ecran,
                            "Vous avez récupéré " + recupere + " " + mach.getCasesRessource().getRessource().getNom(),
                            "Récupération réussie",
                            JOptionPane.INFORMATION_MESSAGE);
                            carte.getJoueur().prendreStock(mach);
                    }
                    try {
                        afficherConfigPolyvalente((Recolteuse) mach);
                    } catch (Exception exception) {
                        JOptionPane.showMessageDialog(ecran,
                            "Erreur lors du changement",
                            "Erreur",
                            JOptionPane.INFORMATION_MESSAGE);
                    }
                    
                    ecran.dispose();
                    GrilleDuJeu();    
                }
            });
            buttonPanel.add(changerConfig);
            }
    
            // Bouton de récupération du stock
            if (mach.getStockActuelle() > 0) {
                JButton prendreStock = new JButton("Récupérer les ressources (" + mach.getStockActuelle() + " disponibles)");
                prendreStock.setEnabled(mach.getStockActuelle() > 0);
                prendreStock.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        if (mach.getInventaire().getRecette().size() > 0) {
                            int recupere = mach.getStockActuelle();
                            JOptionPane.showMessageDialog(ecran,
                                "Vous avez récupéré " + recupere + " " + mach.getCasesRessource().getRessource().getNom(),
                                "Récupération réussie",
                                JOptionPane.INFORMATION_MESSAGE);
                        }
                        carte.getJoueur().prendreStock(mach);
                        ecran.dispose();
                        GrilleDuJeu();
                    }
                });
                buttonPanel.add(prendreStock);
            }
    
            // Bouton de réparation
            if (mach.getEstCasse()) {
                JButton reparer = new JButton("Réparer la machine");
                reparer.setBackground(new Color(255, 200, 200));
                reparer.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        mach.doneerCoupDePier();
                        JOptionPane.showMessageDialog(ecran,
                            "La machine a été réparée.",
                            "Réparation effectuée",
                            JOptionPane.INFORMATION_MESSAGE);
                        ecran.dispose();
                    }
                });
                buttonPanel.add(reparer);
            }
    
            // Bouton pour fermer
            JButton fermer = new JButton("Fermer");
            fermer.addActionListener(e -> ecran.dispose());
            buttonPanel.add(fermer);
    
            ecran.add(buttonPanel);
            ecran.pack();
            ecran.setVisible(true);
        }
        else if (machine.getNom().equals("usine")) {
            Usine mach = (Usine) machine;
            JDialog ecran = new JDialog(this,"ecranMachine",true);
            ecran.setLayout(new GridLayout(3,1));
            ecran.setSize(300, 100);
            ecran.setLocationRelativeTo(this);
            ecran.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    
            // Panel pour les informations principales
            JPanel infoPanel = new JPanel(new GridLayout(0, 1, 2, 2));
            infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    
            // Informations de la machine
            JLabel typeMachine = new JLabel("Type de machine : " + mach.getNom() + " (" + mach.getConfig() + ")");
            typeMachine.setFont(new Font(typeMachine.getFont().getName(), Font.BOLD, 14));
            JLabel preparation = new JLabel("Cette machine prépare : " + mach.getRecetteChoisie().getNom());
            preparation.setFont(new Font(typeMachine.getFont().getName(), Font.BOLD, 14));
            infoPanel.add(typeMachine);
            infoPanel.add(preparation);
    
            // Barre de progression du stock
            JProgressBar progressBar = new JProgressBar(0, mach.getStockMax());
            progressBar.setValue(mach.getStockActuelle());
            progressBar.setStringPainted(true);
            progressBar.setString(mach.getStockActuelle() + " / " + mach.getStockMax());
            infoPanel.add(new JLabel("Progression du stock :"));
            infoPanel.add(progressBar);
    
            // État de la machine
            String etatMachine = mach.getEstCasse() ? "En panne" : "En fonctionnement";
            JLabel etatLabel = new JLabel("État : " + etatMachine);
            etatLabel.setForeground(mach.getEstCasse() ? Color.RED : new Color(0, 150, 0));
            infoPanel.add(etatLabel);
    
            ecran.add(infoPanel);
    
            // Panel pour les boutons
            JPanel buttonPanel = new JPanel(new GridLayout(0, 1, 5, 5));
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
    
            // Bouton de rammassage de machine
            JButton ramasser = new JButton("Ramasser machine");
                ramasser.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (mach.getStockActuelle() > 0) {
                        int recupere = mach.recetteCount();
                        JOptionPane.showMessageDialog(ecran,
                            "Vous avez récupéré " + recupere + " recettes ainsi que le reste des ressources de la machine",
                            "Récupération réussie",
                            JOptionPane.INFORMATION_MESSAGE);
                    }
                    ecran.dispose();
                    carte.ramasserMachine(caseSelec.getX(), caseSelec.getY());
                    GrilleDuJeu();    
                }
            });
            buttonPanel.add(ramasser);
    
            // Bouton de changement de config
            if (mach.getConfig().equals("polyvalente")) {
                JButton changerConfig = new JButton("Changer la configuration");
                changerConfig.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (mach.getStockActuelle() > 0) {
                        int recupere = mach.getStockActuelle();
                        JOptionPane.showMessageDialog(ecran,
                            "Vous avez récupéré " + recupere + " " + mach.getCasesRessource().getRessource().getNom(),
                            "Récupération réussie",
                            JOptionPane.INFORMATION_MESSAGE);
                            carte.getJoueur().prendreStock(mach);
                    }
                    try {
                        afficherConfigPolyvalente(mach);
                    } catch (Exception exception) {
                        JOptionPane.showMessageDialog(ecran,
                            "Erreur lors du changement",
                            "Erreur",
                            JOptionPane.INFORMATION_MESSAGE);
                    }
                    
                    ecran.dispose();
                    GrilleDuJeu();    
                }
            });
            buttonPanel.add(changerConfig);
            }
    
            // Bouton de récupération du stock
            if (!mach.getInventaire().getRecette().isEmpty()) {
                JButton prendreStock = new JButton("Récupérer les recettes créées (" + mach.recetteCount() + " disponibles)");
                prendreStock.setEnabled(mach.getStockActuelle() > 0);
                prendreStock.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        if (mach.getStockActuelle() > 0) {
                            int recupere = mach.recetteCount();
                            JOptionPane.showMessageDialog(ecran,
                                "Vous avez récupéré " + recupere + " " + mach.getRecetteChoisie().getNom(),
                                "Récupération réussie",
                                JOptionPane.INFORMATION_MESSAGE);
                        }
                        carte.getJoueur().prendreRecettes(mach);
                        ecran.dispose();
                        GrilleDuJeu();
                    }
                });
                buttonPanel.add(prendreStock);
            }
    
            // Bouton de réparation
            if (mach.getEstCasse()) {
                JButton reparer = new JButton("Réparer la machine");
                reparer.setBackground(new Color(255, 200, 200));
                reparer.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        mach.doneerCoupDePier();
                        JOptionPane.showMessageDialog(ecran,
                            "La machine a été réparée.",
                            "Réparation effectuée",
                            JOptionPane.INFORMATION_MESSAGE);
                        ecran.dispose();
                    }
                });
                buttonPanel.add(reparer);
            }

            // Bouton de transfert de ressources
            
            if (carte.getJoueur().peutMettreRessources(mach.getRecetteChoisie()) || mach.getStockActuelle() > 0) {
                JButton ajouterRessources = new JButton("Ajouter des ressources");
                ajouterRessources.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        ecran.dispose();
                        ajouterRessourceAMachine(mach);
                    }
                });
                buttonPanel.add(ajouterRessources);
            }
    
            // Bouton pour fermer
            JButton fermer = new JButton("Fermer");
            fermer.addActionListener(e -> ecran.dispose());
            buttonPanel.add(fermer);
    
            ecran.add(buttonPanel);
            ecran.pack();
            ecran.setVisible(true);
        }
    }

    private void ajouterRessourceAMachine(Usine machine) {
        JDialog fenetre = new JDialog(this, "Ajouter des ressources", true);
        fenetre.setLayout(new BorderLayout(10, 10)); // Deux panneaux côte à côte
        fenetre.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // Panneau des ressources du joueur
        JPanel panelJoueur = new JPanel(new GridLayout(0, 1));
        panelJoueur.setBorder(BorderFactory.createTitledBorder("Ressource du joueur"));
        
        // Ajouter les boutons pour chaque ressource du joueur
        for (Ingredient<Ressource, Integer> ing : machine.getRecetteChoisie().getListIngredients()) {
            Ressource ressource = ing.getRessource();
            if (carte.getJoueur().possedeRessource(ressource)) {
                JPanel ressourcePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                JLabel labelRessource = new JLabel(ressource.getNom() + " (Quantité : " + carte.getJoueur().compterRessource(ressource) + ")");
                
                // Image de la ressource
                ImageIcon imageIcon = new ImageIcon("ressources/images/loot/" + ressource.getNom() + ".png");
                ImageIcon resizedIcon = new ImageIcon(imageIcon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH));
                JLabel imageLabel = new JLabel(resizedIcon);
                ressourcePanel.add(imageLabel);
                ressourcePanel.add(labelRessource);

                JButton boutonAjouter = new JButton("Ajouter");
                boutonAjouter.setPreferredSize(new Dimension(80, 30));

                boutonAjouter.addActionListener(e -> {
                    int maxQuantite = carte.getJoueur().compterRessource(ressource);
                    String input = JOptionPane.showInputDialog(fenetre,
                    "Combien de ressources souhaitez-vous ajouter ? (1-" + maxQuantite + ")", 1);

                    try {
                        int quantite = Integer.parseInt(input);
                        if (quantite >= 1 && quantite <= maxQuantite) {
                            for (int i = 0; i < quantite; i++) {
                                carte.getJoueur().retirerRessource(ressource);
                                machine.ajouterRessource(ressource);
                            }
                            fenetre.dispose();
                            ajouterRessourceAMachine(machine);
                        } else {
                            JOptionPane.showMessageDialog(fenetre, "Quantite invalide.", "Erreur", JOptionPane.ERROR_MESSAGE);

                        }
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(fenetre, "Entrée non valide.", "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                });
                ressourcePanel.add(boutonAjouter, BorderLayout.EAST);
                panelJoueur.add(ressourcePanel);
            }
        }

        // Panneau des ressources de la machine
        JPanel panelMachine = new JPanel(new GridLayout(0, 1));
        panelMachine.setBorder(BorderFactory.createTitledBorder("Ressources de la machine"));
        
        // Créer une Map pour compter les occurrences de chaque ressource
        Map<Ressource, Integer> ressourceCount = new HashMap<>();
        for (Ressource ressource : machine.getInventaire().getRessources()) {
            ressourceCount.put(ressource, ressourceCount.getOrDefault(ressource, 0) + 1);
        }

        // Ajouter les boutons pour chaque ressource de la machine
        for (Map.Entry<Ressource, Integer> entry : ressourceCount.entrySet()) {
            Ressource ressource = entry.getKey();
            int quantite = entry.getValue();

            JPanel ressourcePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JLabel labelRessource = new JLabel(ressource.getNom() + " (Quantité : " + quantite + ")");
            
            // Image de la ressource
            ImageIcon imageIcon = new ImageIcon("ressources/images/loot/" + ressource.getNom() + ".png");
            ImageIcon resizedIcon = new ImageIcon(imageIcon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH));
            JLabel imageLabel = new JLabel(resizedIcon);
            ressourcePanel.add(imageLabel);
            ressourcePanel.add(labelRessource);

            JButton boutonRetirer = new JButton("Retirer");
            boutonRetirer.setPreferredSize(new Dimension(80, 30));

            boutonRetirer.addActionListener(e -> {
                int maxQuantite = quantite;
                String input = JOptionPane.showInputDialog(fenetre,
                "Combien de ressources souhaitez-vous retirer . (1-" + maxQuantite + ")", 1);

                try {
                    int quantiteDemandee = Integer.parseInt(input);
                    if (quantiteDemandee >= 1 && quantiteDemandee <= maxQuantite) {
                        for (int i = 0; i < quantiteDemandee; i++) {
                            machine.retirerRessource(ressource);
                            carte.getJoueur().ajouterRessource(ressource);
                        }
                        fenetre.dispose();
                        ajouterRessourceAMachine(machine);
                    } else {
                        JOptionPane.showMessageDialog(fenetre, "Quantité invalide.", "Erreur", JOptionPane.ERROR_MESSAGE);              
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(fenetre, "Entrée non valide.", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            });
            ressourcePanel.add(labelRessource, BorderLayout.CENTER);
            ressourcePanel.add(boutonRetirer, BorderLayout.EAST);
            panelMachine.add(ressourcePanel);
        }

        // Ajouter les panneaux à la fenêtre
        fenetre.add(panelJoueur, BorderLayout.NORTH);
        fenetre.add(panelMachine, BorderLayout.CENTER);

        // Panneau pour le bouton fermer
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnFermer = new JButton("Fermer");
        btnFermer.addActionListener(e -> fenetre.dispose());
        buttonPanel.add(btnFermer);
        fenetre.add(buttonPanel, BorderLayout.SOUTH);

        fenetre.pack();
        fenetre.setLocationRelativeTo(this);
        fenetre.setVisible(true);
    }


    private JLabel prepareLabel(Ressource res) {
        ImageIcon Image1 = new ImageIcon("ressources/images/loot/" + res.getNom() + ".png");
        ImageIcon resizedImage = new ImageIcon(Image1.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH)); // Redimensionner
                                                                                                                 // l'image
        JLabel label = new JLabel(resizedImage);
        label.setText(res.getNom() + ": " + carte.compteRessource(res));
        return label;
    }

    private JLabel prepareLabel(Machine res) {
        ImageIcon Image1 = new ImageIcon("ressources/images/batiments/" + res.getNom() + ".png");
        ImageIcon resizedImage = new ImageIcon(Image1.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH)); // Redimensionner
                                                                                                                 // l'image
        JLabel label = new JLabel(resizedImage);
        label.setText(res.getNom() + " (" + res.getConfig() +")");
        return label;
    }

    private JLabel prepareLabelMachine(Machine m) {
        ImageIcon Image1 = new ImageIcon("ressources/images/batiments/" + m.getNom() + ".png");
        ImageIcon resizedImage = new ImageIcon(Image1.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH)); // Redimensionner
                                                                                                                 // l'image
        JLabel label = new JLabel(resizedImage);
        label.setText(m.getConfig() + ": " + m.getPrix());
        return label;

    }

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
    public void updateImages(String cheminImageFond, String cheminImageRessource) {
        // Update the background image
        this.imageDeFond = new ImageIcon(cheminImageFond).getImage();
    
        // Update the resource image
        if (cheminImageRessource != null) {
            this.imageRessource = new ImageIcon(cheminImageRessource).getImage();
        } else {
            this.imageRessource = null;
        }
    
        // Trigger a repaint to display the updated images
        repaint();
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
            int largeurRessource = getWidth() / 2; // Taille réduite (50% de la largeur)
            int hauteurRessource = getHeight() / 2; // Taille réduite (50% de la hauteur)

            // Calcul des coordonnées pour centrer l'image
            int x = (getWidth() - largeurRessource) / 2;
            int y = (getHeight() - hauteurRessource) / 2;

            // Dessiner l'image de la ressource
            g.drawImage(imageRessource, x, y, largeurRessource, hauteurRessource, this);
        }
    }
}
