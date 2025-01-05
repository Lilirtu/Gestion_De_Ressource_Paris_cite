import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class Sauvegarde extends JFrame {
    Carte carte;

    public void sauvegarderPartie(Carte carte) {
        File fileToSave = new File("ressources/sauvegardes/sauvegarde.txt"); // Fichier fixe pour la sauvegarde
            try {
                // Créer un fichier de sauvegarde
                FileWriter writer = new FileWriter(fileToSave);
    
                // informations sur le joueur
                writer.write("Argent:" + carte.getJoueur().getArgent() + "\n");
                writer.write("Ressources:\n");
                for (Ressource ressource : carte.getJoueur().getInventaireRessources()) {
                    writer.write(ressource.getNom() + "\n");
                }
                writer.write("Machines:\n");
                for (Machine machine : carte.getJoueur().getInventaireMachines()) {
                    writer.write(machine.getNom() + ", " + machine.getConfig() + "\n");
                }
                writer.write("Recettes:\n");
                for (Recette recette : carte.getJoueur().getInventaireCraft().getRecette()) {
                    writer.write(recette.toString() + "\n");
                }
    
                // informations sur la carte
                writer.write("Carte:\n");
                writer.write("Dimension:" + carte.getLargeur() + ":" + carte.getHauteur() + "\n");
                for (int i = 0; i < carte.getHauteur(); i++) {
                    for (int j = 0; j < carte.getLargeur(); j++) {
                        Case caseActuelle = carte.getCase(j, i);
                        writer.write("Case(" + j + "," + i + "): ");
                        // Vérifier le type de case et écrire les informations correspondantes
                        if (caseActuelle.estUneCaseRessource()) {
                            writer.write("Ressource:" + caseActuelle.getRessource().getNom() + "; ");
                        }
                        if (caseActuelle.getX() == carte.getCaseDepart().getX() && caseActuelle.getY() == carte.getCaseDepart().getY()) {
                            writer.write("Start; ");
                        }
                        if (caseActuelle.estMarche()) {
                            writer.write("Marché; ");
                        }
                        if (caseActuelle.estMachine()) {
                            String typeMachine = caseActuelle.getMachine().getNom();
                            Machine machine = caseActuelle.getMachine();
                            writer.write("Machine:" + typeMachine + " : " + caseActuelle.getMachine().getConfig() + "; ");
                            // Enregistrer la production
                            if (machine instanceof Recolteuse) {
                                Case ressourceProduite = machine.getCasesRessource();
                                writer.write("Production:Ressource:" + ressourceProduite.getX() + "," + ressourceProduite.getY() + ":" + ressourceProduite.getRessource().getNom() + "; ");
                            } else if (machine instanceof Usine) {
                                Recette recetteProduite = ((Usine) machine).getRecetteChoisie();
                                writer.write("Production:Recette:" + recetteProduite.toString() + "; ");
                            }

                            // Enregistrer l'inventaire de la machine
                            System.out.println(machine.getInventaire().stock());
                            for (Ressource ressource : machine.getInventaire().getRessources()) {
                                writer.write("RessourceMachine:" + ressource.getNom() + "; ");
                            }
                            for (Recette recette : machine.getInventaire().getRecette()) {
                                writer.write("RecetteMachine:" + recette.toString() + "; ");
                            }
                        }
                        if (caseActuelle.estExit()) {
                            writer.write("Sortie;");
                        }
                        writer.write("\n");
                    }
                }
    
                // Fermer le writer
                writer.close();
                JOptionPane.showMessageDialog(this, "Partie sauvegardée avec succès !");
    
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Erreur lors de la sauvegarde : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
    }

    @SuppressWarnings("resource")
    public Carte chargerPartie() throws ConfigurationInvalideException {
        File fichierSauvegarde = new File("ressources/sauvegardes/sauvegarde.txt");
        if (!fichierSauvegarde.exists()) {
            JOptionPane.showMessageDialog(null, "Le fichier n'existe pas", "Erreur",JOptionPane.ERROR_MESSAGE);
            return null;
        }
        else{
            try {
                // Ouvrir le fichier de sauvegarde
                BufferedReader reader = new BufferedReader(new FileReader(fichierSauvegarde));
                String line;
                int largeur = 0;
                int hauteur = 0;
                Case caseDepart = new Case(0, 0);

                // Recherche des dimensions de la carte en premier
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("Dimension:")) {
                        String[] dimensions = line.substring("Dimension:".length()).split(":");
                        largeur = Integer.parseInt(dimensions[0].trim());
                        hauteur = Integer.parseInt(dimensions[1].trim());
                    } if (line.startsWith("Case(")) {
                        // Extraction des coordonnées
                        String[] coords = line.substring(line.indexOf('(') + 1, line.indexOf(')')).split(",");
                        int x = Integer.parseInt(coords[0].trim());
                        int y = Integer.parseInt(coords[1].trim());
                        Case caseActuelle = new Case(x, y);

                        // Extraction des informations de la case
                        String infoCase = line.substring(line.indexOf(':') + 1).trim();
                        String[] elements = infoCase.split(";");

                        for (String element : elements) {
                            element = element.trim();
                            if (element.equals("Start")) {
                                caseDepart = caseActuelle;
                            }
                        }
                    }
                }

                // Créer une nouvelle carte (vierge) avec les dimensions trouvées
                if (largeur > 0 && hauteur > 0) {
                    this.carte = new Carte(largeur, hauteur, true);
                    this.carte.setCaseDepart(caseDepart);
                    this.carte.setJoueur(new Joueur(caseDepart));
                } else {
                    throw new ConfigurationInvalideException("Dimensions de la carte non trouvées ou invalides");
                }

                // Retourner au début du fichier pour la lecture complète
                reader.close();
                reader = new BufferedReader(new FileReader(fichierSauvegarde));

                // Lire les informations sur le joueur
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("Argent")) {
                        int argent = Integer.parseInt(line.split(":")[1].trim());
                        carte.getJoueur().setArgent(argent);

                    } else if (line.startsWith("Ressources:")) {
                        // Lire les ressources
                        while ((line = reader.readLine()) != null && !line.startsWith("Machines:")) {
                            String[] parts = line.split(",");
                            String nomRessource = parts[0].trim();
                            carte.getJoueur().ajouterRessource(creerRessource(nomRessource));
                        }

                    } else if (line.startsWith("Machines:")) {
                        // Lire les machines
                        while ((line = reader.readLine()) != null && !line.startsWith("Recettes:")) {
                            if (!line.trim().isEmpty()) {
                                String[] machineInfo = line.split(",");
                                if (machineInfo.length >= 2) {
                                    String nomMachine = machineInfo[0].trim();
                                    String configMachine = machineInfo[1].trim();

                                    // Ajouter la machine à l'inventaire du joueur
                                    if (nomMachine.equals("recolteuse")) {
                                        Recolteuse recolteuse = new Recolteuse(configMachine); 
                                        carte.getJoueur().ajouterMachine(recolteuse);
                                    } else if (nomMachine.equals("usine")) {
                                        carte.getJoueur().ajouterMachine(new Usine(configMachine));
                                    }
                                } 
                            }                
                        }
                    }
                    else if (line.startsWith("Recettes:")) {
                        // Lire les recettes
                        while ((line = reader.readLine()) != null && !line.startsWith("Carte:")) {
                            if (!line.trim().isEmpty()) {
                                String nomRecette = line.trim();
                                Recette recette = creerRecette(nomRecette);
                                if (recette != null) {
                                    carte.getJoueur().ajouterRecette(recette);
                                }
                            }
                        }
                    }
                    else if (line.startsWith("Case(")) {
                        // Extraction des coordonnées
                        String[] coords = line.substring(line.indexOf('(') + 1, line.indexOf(')')).split(",");
                        int x = Integer.parseInt(coords[0].trim());
                        int y = Integer.parseInt(coords[1].trim());
                        Case caseActuelle = carte.getCase(x, y);

                        // Extraction des informations de la case
                        String infoCase = line.substring(line.indexOf(':') + 1).trim();
                        String[] elements = infoCase.split(";");

                        for (String element : elements) {
                            element = element.trim();
                            if (element.startsWith("Ressource:")) {
                                String nomRessource = element.split(":")[1].trim();
                                Ressource ressource = creerRessource(nomRessource);
                                if (ressource != null) {
                                    caseActuelle.setCaseRessource(ressource);
                                }
                            }
                            else if (element.equals("Start")) {
                                carte.setCaseDepart(caseActuelle);
                            }
                            else if (element.equals("Marché")) {
                                carte.setMarche(caseActuelle);
                                caseActuelle.setCaseMarche();
                            }
                            else if (element.startsWith("Machine:")) {
                                String[] machineInfo = element.split(":");
                                if (machineInfo.length >= 3) { // Rappel : "Machine:nom:configuration"
                                    String nomMachine = machineInfo[1].trim();
                                    String configMachine = machineInfo[2].trim();
                                    
                                    // Placer la machine sur la carte
                                    caseActuelle.setMachine(nomMachine, configMachine);
                                    caseActuelle.getMachine().setRunning(true);
                                    caseActuelle.getMachine().startThread();                           
                                }
                            }
                            else if (element.startsWith("Production:")) {
                                String[] productionInfo = element.split(":");
                                if (productionInfo[1].equals("Ressource")) {
                                    String[] coordsCase = productionInfo[2].split(",");
                                    int caseX = Integer.parseInt(coordsCase[0]);
                                    int caseY = Integer.parseInt(coordsCase[1]);
                                    Ressource ressourceMachine = creerRessource(productionInfo[3]);
                                    Case caseRessourceMachine = new Case(caseX, caseY);
                                    caseRessourceMachine.setRessource(ressourceMachine);
                                    Recolteuse recolteuse = (Recolteuse) caseActuelle.getMachine();
                                    recolteuse.setCaseRessource(caseRessourceMachine);

                                    System.out.println("Case(" + recolteuse.getCasesRessource().getX() + "," + recolteuse.getCasesRessource().getY() + ")");

                                    // Commencer le thread des récolteuses
                                    recolteuse.setRunning(true);
                                    recolteuse.startThread();

                                } else if (productionInfo[1].equals("Recette")) {
                                    String nomRecette = productionInfo[2];
                                    Usine usine = (Usine) caseActuelle.getMachine();
                                    usine.setRecette(creerRecette(nomRecette));
                                    // Commencer le thread des usines
                                    usine.setRunning(usine.aIngredients());
                                    usine.startThread();
                                }
                            }
                            else if (element.startsWith("RessourceMachine:")) {
                                String nomRessourceMachine = element.split(":")[1].trim();
                                Ressource ressourceMachine = creerRessource(nomRessourceMachine);
                                System.out.println(nomRessourceMachine);
                                if (ressourceMachine != null) {
                                    caseActuelle.getMachine().ajouterRessource(ressourceMachine);
                                }
                            }
                            else if (element.startsWith("RecetteMachine")) {
                                String nomRecetteMachine = element.split(":")[1].trim();
                                Recette recettemachine = creerRecette(nomRecetteMachine);
                                if (recettemachine != null) {
                                    caseActuelle.getMachine().ajouterRecette(recettemachine);
                                }
                            }
                            else if (element.equals("Sortie")) {
                                caseActuelle.setExit();
                            }
                        }
                    }
                }
                // Fermer le reader
                reader.close();
                JOptionPane.showMessageDialog(this, "Partie chargée avec succès");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Erreur lors du chargement : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Format de données invalide : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
            return carte;
        }
        }

    // Méthode pour créer une ressource à partir de son nom
    private Ressource creerRessource(String nomRessource) {
        switch (nomRessource.toLowerCase()) {
            case "apple":
                return new Pomme();
            case "coal":
                return new Charbon();
            case "cherry":
                return new Cerise();
            case "strawberry":
                return new Fraise();
            case "diamond":
                return new Diamant();
            case "iron":
                return new Fer();    
            default:
                return null;
        }
    }

    // Méthode pour créer une recette à partir de son nom
    private Recette creerRecette(String nomRecette) {
        switch (nomRecette) {
            case "TarteAuFruit":
                return new TarteAuFruit();
            case "Pioche":
                return new Pioche();
            case "JusDeFruit":
                return new JusDeFruit();
            case "BijouxAuDiament":
                return new BijouxAuDiament();
            case "CharbonActif":
                return new CharbonActif();
            case "Couronne":
                return new Couronne(); 
            default:
                return null;
        }
    }
}
