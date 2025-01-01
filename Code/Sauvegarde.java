import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class Sauvegarde extends JFrame {
    Carte carte;

    Sauvegarde(Carte carte) {
        this.carte = carte;
    }

    public void sauvegarderPartie() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Choisissez un emplacement pour sauvegarder votre partie");
        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            try {
                // Créer un fichier de sauvegarde
                FileWriter writer = new FileWriter(fileToSave);
    
                // informations sur le joueur
                writer.write("Argent : " + carte.getJoueur().getArgent() + "\n");
                writer.write("Ressources :\n");
                for (Ressource ressource : carte.getJoueur().getInventaireRessources()) {
                    writer.write(ressource.getNom() + "\n");
                }
                writer.write("Machines :\n");
                for (Machine machine : carte.getJoueur().getInventaireMachines()) {
                    writer.write(machine.getNom() + ", " + machine.getConfig() + "\n");
                }
                writer.write("Recettes :\n");
                for (Recette recette : carte.getJoueur().getInventaireCraft().getRecette()) {
                    writer.write(recette.toString() + "\n");
                }
    
                // informations sur la carte
                writer.write("Carte :\n");
                for (int i = 0; i < carte.getHauteur(); i++) {
                    for (int j = 0; j < carte.getLargeur(); j++) {
                        Case caseActuelle = carte.getCase(i, j);
                        writer.write("Case(" + j + "," + i + "): ");
    
                        // Vérifier le type de case et écrire les informations correspondantes
                        if (caseActuelle.estUneCaseRessource()) {
                            writer.write("Ressource :" + caseActuelle.getRessource().getNom() + "; ");
                        }
                        if (caseActuelle.estMarche()) {
                            writer.write("Marché; ");
                        }
                        if (caseActuelle.estMachine()) {
                            writer.write("Machine :" + caseActuelle.getMachine().getNom() + " : " + caseActuelle.getMachine().getConfig() + "; ");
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
        
    }

    public void chargerpartie() throws ConfigurationInvalideException {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Choisissez un fichier de sauvegarde à charger");
        int userSelection = fileChooser.showOpenDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToLoad = fileChooser.getSelectedFile();
            try {
                // Ouvrir le fichier de sauvegarde
                BufferedReader reader = new BufferedReader(new FileReader(fileToLoad));
                String line;

                // Lire les informations sur le joueur
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("Argent")) {
                        int argent = Integer.parseInt(line.split(":")[ 1].trim());
                        carte.getJoueur().setArgent(argent);

                    } else if (line.startsWith("Ressources :")) {
                        // Lire les ressources
                        while ((line = reader.readLine()) != null && !line.startsWith("Machine :")) {
                            String[] parts = line.split(",");
                            String nomRessource = parts[0].trim();
                            switch (nomRessource) {
                                case "apple":
                                    carte.getJoueur().ajouterRessource(new Pomme());
                                    break;
                                case "coal":
                                    carte.getJoueur().ajouterRessource(new Charbon());
                                    break;
                                case "cherry":
                                    carte.getJoueur().ajouterRessource(new Cerise());
                                    break;
                                case "strawberry":
                                    carte.getJoueur().ajouterRessource(new Fraise());
                                    break;
                                case "diamond":
                                    carte.getJoueur().ajouterRessource(new Diamant());
                                    break;
                                case "iron":
                                    carte.getJoueur().ajouterRessource(new Fer());
                                    break;
                                default:
                                    throw new AssertionError();
                            }
                        }

                    } else if (line.startsWith("Machines :")) {
                        // Lire les machines
                        while ((line = reader.readLine()) != null && !line.startsWith("Recettes :")) {
                            String[] parts = line.split(",");
                            String nomMachine = parts[0].trim();
                            String configMachine = parts[1].trim();
                            // Ajouter la machine à l'inventaire du joueur
                            if (nomMachine.equals("recolteuse")) {
                                Recolteuse recolteuse = new Recolteuse(configMachine); 
                                carte.getJoueur().ajouterMachine(recolteuse);
                            } else {
                                carte.getJoueur().ajouterMachine(new Usine(configMachine));
                            }
                            
                        }
                    }
                    else if (line.startsWith("Recettes :")) {
                        // Lire les recettes
                        while ((line = reader.readLine()) != null && !line.startsWith("Carte :")) {
                            String nomRecette = line.trim();
                            switch (nomRecette) {
                                case "TarteAuFruit":
                                    carte.getJoueur().ajouterRecette(new TarteAuFruit());
                                    break;
                                case "Pioche":
                                    carte.getJoueur().ajouterRecette(new Pioche());
                                    break;
                                case "JusDeFruit":
                                    carte.getJoueur().ajouterRecette(new JusDeFruit());;
                                    break;
                                case "BijouxAuDiament":
                                    carte.getJoueur().ajouterRecette(new BijouxAuDiament());
                                    break;
                                case "CharbonActif":
                                    carte.getJoueur().ajouterRecette(new CharbonActif());
                                    break;
                                case "Couronne":
                                    carte.getJoueur().ajouterRecette(new Couronne());
                                    break;
                                default:
                                    throw new AssertionError();
                            }
                        }
                    }
                    else if (line.startsWith("Carte :")) {
                        // Lire les informations de la carte
                        while ((line = reader.readLine()) != null) {
                            String[] parts = line.split(":");
                            String caseInfo = parts[0].trim();
                            String[] coords = caseInfo.substring(caseInfo.indexOf('(') + 1, caseInfo.indexOf('(')).split(",");
                            int x = Integer.parseInt(coords[0]);
                            int y = Integer.parseInt(coords[1]);
                            Case caseActuelle = carte.getCase(x, y);

                            // Vérifier les informations de la case
                            String[] details = parts[1].trim().split("; ");
                            for (String detail : details) {
                                if (detail.startsWith("Ressource :")) {
                                    String nomRessource = detail.split(":")[1].trim();
                                    switch (nomRessource) {
                                        case "apple":
                                            caseActuelle.setRessource(new Pomme());
                                            break;
                                        case "coal":
                                            caseActuelle.setRessource(new Charbon());
                                            break;
                                        case "cherry":
                                            caseActuelle.setRessource(new Cerise());
                                            break;
                                        case "strawberry":
                                            caseActuelle.setRessource(new Fraise());
                                            break;
                                        case "diamond":
                                            caseActuelle.setRessource(new Diamant());
                                            break;
                                        case "iron":
                                            caseActuelle.setRessource(new Fer());
                                            break;
                                        default:
                                            throw new AssertionError();
                                    }
                                } else if (detail.equals("Marché")) {
                                    caseActuelle.setCaseMarche();
                                } else if (detail.startsWith("Machine :")) {
                                    String nomMachine = detail.split(":")[1].trim();
                                    String configMachine = detail.split(":")[2].trim();
                                    caseActuelle.setMachine(nomMachine, configMachine);
                                } else if (detail.equals("Sortie")) {
                                    caseActuelle.setExit();
                                }
                            }
                        }
                    }
                }
                // Fermer le reader
                reader.close();
                JOptionPane.showMessageDialog(this, "Partie chargée avec succès");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Erreur lors du chargement : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
