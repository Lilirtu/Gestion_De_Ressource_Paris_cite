import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Exception personnalisée pour le solde insuffisant
class SoldeInsuffisantException extends Exception {
    public SoldeInsuffisantException(String message) {
        super(message);
    }
}

// Exception personnalisée pour les ressources insuffisantes
class RessourceInsuffisanteException extends Exception {
    public RessourceInsuffisanteException(String message) {
        super(message);
    }
}

public class Joueur {
    private Case caseActuelle;
    private InventaireCraft inventaireCraft;
    private int argent;
    private boolean canMove;

    public Joueur(Case caseDepart){
        this.argent = 10000; // En attendant la fonction vendre
        this.caseActuelle = caseDepart;
        caseDepart.setCaseDepart();
        this.canMove = true;
        this.inventaireCraft = new InventaireCraft();
    }

    public boolean canBuy(Machine machine) {
        return argent >= machine.getPrix();
    } 

    public boolean getcanMove() {
        return canMove;
    }

    public void setCanMove(boolean b) {
        this.canMove = b;
    }

    public boolean aMachine() {
        return !(inventaireCraft.getMachine().isEmpty());
    }

    public boolean aRessource() {
        return !(inventaireCraft.getRessources().isEmpty());
    }

    public void acheterMachine(Machine machine) throws SoldeInsuffisantException {
        if (canBuy(machine)) {
            argent -= machine.getPrix();
            try {
                if (machine instanceof Usine) {
                    Usine mach = new Usine(machine.getConfig());
                    inventaireCraft.addMachine(mach);
                } else if (machine instanceof Recolteuse) {
                    Recolteuse mach = new Recolteuse(machine.getConfig());
                    inventaireCraft.addMachine(mach);
                }
            } catch (ConfigurationInvalideException e) {
                System.out.println("machine ne peut pas être créée");
            }
        } else {
            throw new SoldeInsuffisantException("Vous ne pouvez pas acheter cela.");
        }
    }

    // Ramasser la machine
    public void ramasserMachine(Machine mach) {
        prendreStock(mach);
        inventaireCraft.addMachine(mach);
    }

    public void vendreRessource(Ressource res, int quantite) {
        int nbVendus = 0;
        for (Ressource r : new ArrayList<>(inventaireCraft.getRessources())) {
            if (r.getNom().equals(res.getNom()) && nbVendus < quantite) {
                argent += r.getPrix();
                inventaireCraft.removeRessource(r);
                nbVendus++;
            }
        }
    }

    public void vendreRecette(Recette rec, int quantite) {
        int nbVendus = 0;
        for (Recette r : new ArrayList<>(inventaireCraft.getRecette())) {
            if (r.toString().equals(rec.toString()) && nbVendus < quantite) {
                argent += r.getPrix();
                inventaireCraft.removeRecette(r);
                nbVendus++;
            }
        }
    }

    public void poserMachine(Machine machine, Case caseSelec) {
        caseSelec.poserMachine(machine);
        inventaireCraft.removeMachine(machine);
    }

    public boolean possedeRessource(Ressource res) {
        for (Ressource r : inventaireCraft.getRessources()) {
            if (r.equals(res)) {
                return true;
            }
        }
        return false;
    }

    public boolean possedeMachine(Machine machine) {
        for (Machine m : inventaireCraft.getMachine()) {
            if (m == machine) {
                return true;
            }
        }
        return false;
    }

    public void prendreStock(Machine mach){
        if (mach.getNom().equals("recolteuse")) {
            for(int i = 0; i < mach.getStockActuelle(); i++){
                this.inventaireCraft.addRessource(mach.getCasesRessource().ressource);
            }
            mach.removeStock();
            mach.setRunning(true);
            mach.startThread();
        } else {
            Usine machine = (Usine) mach;
            // Prendre toutes les ressources dans la machine
            for(Ressource ressource : new ArrayList<>(mach.getInventaire().getRessources())){
                this.inventaireCraft.addRessource(ressource);
                mach.getInventaire().removeRessource(ressource);
            }
            // Prendre toutes les potentielles recettes créées
            prendreRecettes(mach);
        }

    }

    public void prendreRecettes(Machine mach) {
        List<Recette> recettesTemp = new ArrayList<>(mach.getInventaire().getRecette());
        for (Recette recette : recettesTemp) {
            inventaireCraft.addRecette(recette);
            mach.getInventaire().removeRecette(recette);
            mach.soustraireAuStock();
        }
    }

    // Compter une ressource spécifique
    public int compterRessource(Ressource ressource) {
        return inventaireCraft.compteRessource(ressource);
    }

    // Compter les machines par type (récolteuse / usine) et par config
    public int countMachine(String config) {
        int count = 0;
        // Créer une Map pour regrouper les machines par type
        Map<String, Integer> machineGroups = new HashMap<>();
        for (Machine machine : inventaireCraft.getMachine()) {
            // Clé unique basée sur le nom et la configuration
            String key = machine.getNom() + "-" + machine.getConfig();
            machineGroups.merge(key, 1, Integer::sum);
        }

        // Liste pour stocker une instance unique de chaque ressource et machine
        List<Machine> uniqueItems = new ArrayList<>();

        // Ajouter une instance unique de chaque machine
        Set<String> processedMachines = new HashSet<>();
        for (Machine machine : inventaireCraft.getMachine()) {
            String key = machine.getNom() + "-" + machine.getConfig();
            if (!processedMachines.contains(key)) {
                uniqueItems.add(machine);
                processedMachines.add(key);
            }
        }
        for (int i = 0; i < uniqueItems.size(); i++) {
            if (i < uniqueItems.size()) {
                Machine item = uniqueItems.get(i);
                Machine machine = item;
                String key = machine.getNom() + "-" + machine.getConfig();
                count = machineGroups.get(key);
            }
        }
        return count;
    }

    public boolean canCraft(Recette recette) {
        for (Ingredient<Ressource, Integer> ing : recette.getListIngredients()) {
            // Si le joueur ne possède aucune instance d'une ressource nécessaire au craft
            if (!possedeRessource(ing.getRessource())) {return false;}
            else {
                // Si le joueur possède un nombre trop bas de ressources nécessaires
                if (inventaireCraft.compteRessource(ing.getRessource()) < ing.getQuantite()) {
                    return false;
                }
            }
        }
        return true;
    }

    public void craft(Recette recette) {
        for (Ingredient<Ressource, Integer> ing : recette.getListIngredients()) {
            for (int i = 0; i < ing.getQuantite(); i++) {
                inventaireCraft.removeRessource(ing.getRessource());
            }
        }
        Thread waitThread = new Thread(new Runnable() {
            public void run() {
                while (true) { 
                    try {
                        // POUR LES RECETTES TEMPORISEE LA RECETTE SERA PRESENTE APRES UN TEMPS UNIQUE A CHAQUE RECETTE
                        if (recette.getTypeRecettes().equals("Temporise")) {
                            Thread.sleep(recette.getTempsDePreparation());
                            inventaireCraft.addRecette(recette);
                            break;
                        }
                        // POUR LES RECETTES INSTANTANEE LA RECETTE EST DISPONIBLE IMMEDIATEMENT
                        else {
                            inventaireCraft.addRecette(recette);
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

    public boolean peutMettreRessources(Recette recette) {
        for (Ingredient<Ressource, Integer> ing : recette.getListIngredients()) {
            // Si le joueur possède au moins une ressource nécessaire au craft il peut mettre dans la machine
            if (possedeRessource(ing.getRessource())) {return true;}
        }
        return false;
    }

    public void ajouterMachine(Machine machine) {
        inventaireCraft.addMachine(machine);
    }

    public void ajouterRecette(Recette recette) {
        inventaireCraft.addRecette(recette);
    }

    public void ajouterRessource(Ressource ressource) {
        inventaireCraft.addRessource(ressource);
    }

    public void retirerRessource(Ressource ressource) {
        inventaireCraft.removeRessource(ressource);
    }

    //Getter 
    public Case getCaseActuelle() {return caseActuelle;}
    public int getPositionX() {return caseActuelle.getX();}
    public int getPositionY() {return caseActuelle.getY();}
    public int getArgent() {return argent;}
    public InventaireCraft getInventaireCraft(){ return this.inventaireCraft;}
    public List<Ressource> getInventaireRessources() {return this.inventaireCraft.getRessources();}
    public List<Machine> getInventaireMachines() {return this.inventaireCraft.getMachine();}

    //Setter 
    public void setCaseAct(Case nvCase) {this.caseActuelle = nvCase;}
    public void setArgent(int argent) {this.argent = argent;}

    
}
