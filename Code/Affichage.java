import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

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


    private void GrilleDuJeu(){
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
                    } else if (caseActuelle.estOccupee) {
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
                    } else if (caseActuelle.estOccupee) {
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
            afficherEcranMachine(caseSelectionnee.getMachine());

            // Dimensionnement et affichage
            dialogueDetails.pack();
            dialogueDetails.setLocationRelativeTo(this);
            dialogueDetails.setVisible(true);
        }
        else if(caseSelectionnee.estExit()){
            afficherExit();
        }

        else { // Pour la ressource
            if (caseSelectionnee.estOccupee()) {
                ressource = "contient" + caseSelectionnee.getRessource().getNom();

                // Bouton de Recolte
                if (carte.nextJoueur(caseSelectionnee.getX(), caseSelectionnee.getY())) {
                    JButton recolteBouton = new JButton("recolte");
                    recolteBouton.addActionListener(new ActionListener() {
                        public void actionPerformed(ActionEvent e) {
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
                if (carte.getJoueur().aMachine() ) {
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

        JButton Sauvegarder = new JButton("Sauvegarder");
        quitter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //A faire quand sauvegarde est fait
            }
            
        });
        Bouton.add(Sauvegarder);
        
        exit.pack();
        exit.add(Bouton);
        exit.setLocationRelativeTo(this);
        exit.setVisible(true);

    }

    public void afficherInventaireCraft() {
        JDialog dialogueDetails = new JDialog(this, "InventaireCraft Du Joueur", true);
        dialogueDetails.setLayout(new GridLayout(2, 1)); // Deux JPanels en dessous l'un de l'autre
        dialogueDetails.setPreferredSize(new Dimension(500, 500)); // Dimension de la dialogue

        // Premier JPanel avec un JScrollPane
        JPanel panel2 = new JPanel(new GridLayout(0, 1)); // Contiendra plusieurs lignes d'images et de texte
        JScrollPane scrollPane1 = new JScrollPane();

        // Créer et ajouter les éléments (JLabel) dans le JScrollPane
        for (Ressource res : carte.getListeRessource()) {
            panel2.add(prepareLabel(res));
        }

        for (Machine ma : carte.getJoueur().getInventaireCraft().getMachine()) {
            panel2.add(prepareLabel(ma));
        }

        for (Recette rec : carte.getJoueur().getInventaireCraft().getRecettes()) {
            panel2.add(prepareLabel(rec));
        }

        scrollPane1.setViewportView(panel2);
        dialogueDetails.add(scrollPane1);

        // Deuxième JPanel avec un JScrollPane Pour Les Craft Later
        JPanel panel3 = new JPanel(new GridLayout(0, 1)); // Contiendra plusieurs lignes d'images et de texte
        JScrollPane scrollPane2 = new JScrollPane();

        for (Recette rec : carte.getListRecette()){
            JPanel ligneRecette = new JPanel(new BorderLayout());

            ligneRecette.add(prepareLabel(rec), BorderLayout.CENTER);

            // Créer et configurer le bouton d'achat
            JButton btnPoser = new JButton("preparer");
            btnPoser.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    try {
                        carte.getJoueur().getInventaireCraft().preparer(rec);
                        JOptionPane.showMessageDialog(dialogueDetails, 
                            "preparation en cours", 
                            "preparation reusitte", 
                            JOptionPane.INFORMATION_MESSAGE);
                            dialogueDetails.dispose();
                    } catch (IngredientIncomplet e1) {
                        JOptionPane.showMessageDialog(dialogueDetails,
                            "Erreur lors de la preparation : " + e1.getMessage(),
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                    }
                    dialogueDetails.dispose();
                }
            }
            );
            ligneRecette.add(btnPoser, BorderLayout.EAST);
            panel3.add(ligneRecette);
        }

        scrollPane2.setViewportView(panel3);
        dialogueDetails.add(scrollPane2);

        // Afficher le dialogue
        dialogueDetails.pack();
        dialogueDetails.setLocationRelativeTo(this);
        dialogueDetails.setVisible(true);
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
        // Vérifier si le joueur a des ressources à vendre
        if (carte.getJoueur().getInventaireRessources().isEmpty() && carte.getJoueur().getInventaireCraft().getRecettes().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vous n'avez aucune ressource ou recette à vendre", "Aucune ressource",
            JOptionPane.INFORMATION_MESSAGE);
            return; // Ferme la méthode sans afficher la fenêtre
        }

        // Création de la fenêtre de vente
        JDialog dialogueDetails = new JDialog(this, "Marché - Vente", true);
        dialogueDetails.setLayout(new GridLayout(2, 1)); // Deux JPanels en dessous l'un de l'autre
        dialogueDetails.setPreferredSize(new Dimension(500, 500));
    
        // Exemple : Affichage des ressources du joueur pour la vente
        JPanel panelRessources = new JPanel(new GridLayout(0, 1));
        JScrollPane scrollPaneRessources = new JScrollPane();
    
        for (Ressource ressource : carte.getJoueur().getInventaireRessources()) {
            JPanel ligneRessource = new JPanel(new BorderLayout());
    
            JLabel labelRessource = prepareLabel(ressource);
            ligneRessource.add(labelRessource, BorderLayout.CENTER);
    
            JButton btnVendre = new JButton("Vendre");
            btnVendre.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {

                        // Logique de vente ici
                        carte.getJoueur().vendreRessource(ressource);
                        JOptionPane.showMessageDialog(dialogueDetails, "Ressource vendue avec succès !");
                        dialogueDetails.dispose();
                        afficherMarcheAVendreVente();

                }
            });
    
            ligneRessource.add(btnVendre, BorderLayout.EAST);
            panelRessources.add(ligneRessource);
        }

        for (Recette rec : carte.getJoueur().getInventaireCraft().getRecettes()) {
            JPanel ligneRecette = new JPanel(new BorderLayout());
    
            JLabel labelRecette = prepareLabel(rec);
            ligneRecette.add(labelRecette, BorderLayout.CENTER);
    
            JButton btnVendre = new JButton("Vendre");
            btnVendre.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {

                        // Logique de vente ici
                        carte.getJoueur().vendreRecette(rec);
                        JOptionPane.showMessageDialog(dialogueDetails, "Recette vendue avec succès !");
                        dialogueDetails.dispose();
                        afficherMarcheAVendreVente();

                }
            });
    
            ligneRecette.add(btnVendre, BorderLayout.EAST);
            panelRessources.add(ligneRecette);
        }


    
        scrollPaneRessources.setViewportView(panelRessources);
        dialogueDetails.add(scrollPaneRessources);
    
        // Deuxième JPanel pour d'autres options si nécessaire
        JPanel panelOptions = new JPanel(new GridLayout(0, 1));
        JScrollPane scrollPaneOptions = new JScrollPane();
    
        scrollPaneOptions.setViewportView(panelOptions);
        dialogueDetails.add(scrollPaneOptions);
    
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
            if(carte.nextRessource(x, y)){
                JPanel ligneMachine = new JPanel(new BorderLayout());
        
                // Ajouter les informations de la machine à gauche
                ligneMachine.add(prepareLabel(machine), BorderLayout.CENTER);

                // Créer et configurer le bouton d'achat
                JButton btnPoser = new JButton("Poser");
                    btnPoser.addActionListener(new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            dialogueDetails.dispose();
                            afficherConfigurationMachine(x,y,machine); // des qu'on veut pose la machine elle doit etre configurer et apres elle sera poser
                        }
                    });
                ligneMachine.add(btnPoser, BorderLayout.EAST);
                panel2.add(ligneMachine);
            }
            else if(!machine.getNom().equals("recolteuse")){
                JPanel ligneMachine = new JPanel(new BorderLayout());
                ligneMachine.add(prepareLabel(machine), BorderLayout.CENTER);
                JButton btnPoser = new JButton("Poser");
                btnPoser.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        dialogueDetails.dispose();
                       afficherConfigurationMachine(x,y,machine); // des qu'on veut pose la machine elle doit etre configurer et apres elle sera poser
                    }
                }
                );
                ligneMachine.add(btnPoser, BorderLayout.EAST);
            
        
            // Ajouter la ligne complète au panel principal
            panel2.add(ligneMachine);
            }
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

        if(machine.getNom().equals("recolteuse")){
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
            configration.pack();
            configration.add(btnValider,BorderLayout.SOUTH);
            configration.setVisible(true);
        }
        else{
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
                        machine.configRecette(selectedRecette);
                        configration.dispose();
                    } else {
                        JOptionPane.showMessageDialog(configration, "Veuillez sélectionner une ressource!");
                    }
                }
            });
            configration.pack();
            configration.add(btnValider,BorderLayout.SOUTH);
            configration.setVisible(true);
        }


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

    @SuppressWarnings("rawtypes")
    public void afficherEcranMachine(Machine mach){
        if(mach.getNom().equals("recolteuse")){
            JDialog ecran = new JDialog(this,"ecranMachine",true);
        ecran.setLayout(new GridLayout(3,1));
        ecran.setSize(300, 100);
        ecran.setLocationRelativeTo(this);
        ecran.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel typeMachine = new JLabel("contient " + mach.getNom() + " de type : " + mach.getConfig());
        JLabel stockActuelle = new JLabel("Le stock actuelle de la machine est: " + mach.getStockActuelle());
        ecran.add(typeMachine);
        ecran.add(stockActuelle);
        
        if(mach.stockMaxAttein()){
            JButton prendreStock = new JButton("Prendre Stock");
            prendreStock.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                carte.getJoueur().prendreStock(mach);
                ecran.dispose();
                
            }
        });
        ecran.add(prendreStock);
        }

        if (mach.getEstCasse()){
            JButton coupDePier = new JButton("Donner Un Coup De Pier");
            coupDePier.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                   mach.doneerCoupDePier();
                   ecran.dispose();
                }
            });
            ecran.add(coupDePier,BorderLayout.AFTER_LAST_LINE);
        }
        ecran.pack();
        ecran.setVisible(true);
        }

        else{
            JDialog dialogueDetails = new JDialog(this, "InventaireCraft Du L'usine", true);
            dialogueDetails.setLayout(new GridLayout(2, 1)); // Deux JPanels en dessous l'un de l'autre
            dialogueDetails.setPreferredSize(new Dimension(500, 500)); // Dimension de la dialogue

            // Premier JPanel avec un JScrollPane
            JPanel panel2 = new JPanel(new GridLayout(0, 1)); // Contiendra plusieurs lignes d'images et de texte
            JLabel recette = new JLabel("Cette machine prepare :" + mach.getRecette().getNom());
            JLabel stock = new JLabel("Stock actuelle:" + mach.getStockActuelle());

            panel2.add(recette);
            panel2.add(stock);

        if (mach.getEstCasse()){
            JButton coupDePier = new JButton("Donner Un Coup De Pier");
            coupDePier.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                   mach.doneerCoupDePier();
                   dialogueDetails.dispose();
                }
            });
            dialogueDetails.add(coupDePier,BorderLayout.AFTER_LAST_LINE);
        }

        dialogueDetails.add(panel2);

        JPanel panel3 = new JPanel(); // Contiendra plusieurs lignes d'images et de texte
        panel3.setLayout(new BoxLayout(panel3, BoxLayout.Y_AXIS));
        JScrollPane scrollPane2 = new JScrollPane(panel3);

        for(Ingredient ingredient : mach.getRecette().getListIngredients()){
            Ressource res = (Ressource)ingredient.getRessource();
            JPanel ligneIngredient = new JPanel(new BorderLayout());

            JLabel ing = new JLabel(res.getNom() + ": " + mach.getInventaire().stock(res));
            ligneIngredient.add(ing,BorderLayout.WEST);
            if (carte.nextJoueur(mach.getLocation().getX(),mach.getLocation().getY())){
                JButton btnAjouter = new JButton("Ajouter");
                btnAjouter.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        if(carte.getJoueur().possedeRessource(res)){
                            carte.getJoueur().getInventaireCraft().removeRessource(res);
                            mach.getInventaire().addRessource(res);
                            JOptionPane.showMessageDialog(dialogueDetails, "Ressource ajoute avec succès !");
                            dialogueDetails.dispose();
                            afficherEcranMachine(mach);
                        }
                        else{
                            JOptionPane.showMessageDialog(dialogueDetails, "Vous ne posseder pas cette ressource");
                        }
                }});
                ligneIngredient.add(btnAjouter, BorderLayout.EAST);
            }
            
            panel3.add(ligneIngredient);
        }

        dialogueDetails.add(scrollPane2);

        // Afficher le dialogue
        dialogueDetails.pack();
        dialogueDetails.setLocationRelativeTo(this);
        dialogueDetails.setVisible(true);
        }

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
        label.setText(res.getNom() + " : " + carte.getJoueur().getInventaireCraft().compteMachine(res));
        return label;
    }

    private JLabel prepareLabel(Recette rec) {
        ImageIcon Image1 = new ImageIcon("ressources/images/loot/" + rec.getNom() + ".png");
        ImageIcon resizedImage = new ImageIcon(Image1.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH)); // Redimensionner
                                                                                                                 // l'image
        JLabel label = new JLabel(resizedImage);
        label.setText(rec.getNom() + " : " + carte.getJoueur().getInventaireCraft().compteRecette(rec));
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
