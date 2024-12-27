import java.util.List;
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
        this.argent = 900; // En attendant la fonction vendre
        this.caseActuelle = caseDepart;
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
            inventaireCraft.addMachine(machine);
        } else {
            throw new SoldeInsuffisantException("Vous ne pouvez pas acheter cela.");
        }
    }

    // Ramasser la machine se trouvant sur la case
    public void ramasserMachine(Case caseSelec) {
        if (caseSelec.estMachine() && caseSelec.getMachine() != null) {
            inventaireCraft.addMachine(caseSelec.retirerMachine());
        }
    }

    public void vendreRessource(Ressource res) /*throws RessourceInsuffisanteException*/ {
        if (possedeRessource(res)) {
            argent += res.getPrix();
            inventaireCraft.removeRessource(res);
        } /*
        else {
            throw new RessourceInsuffisanteException("Vous ne possédez pas cette ressource");
        }
             */
        
    }

    public void vendreRecette(Recette rec){
        if (possedeRecette(rec)) {
            argent += rec.getPrix();
            inventaireCraft.removeRecette(rec);
        } 
    }

    public void poserMachine(Machine machine, Case caseSelec) {
        caseSelec.poserMachine(machine);
        inventaireCraft.removeMachine(machine);
    }

    public boolean possedeRessource(Ressource res) {
        for (Ressource r : inventaireCraft.getRessources()) {
            if (r.getNom().equals(res.getNom())) {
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

    public boolean possedeRecette(Recette rec) {
        for (Recette r : inventaireCraft.getRecettes()) {
            if (r.getNom() == rec.getNom()) {
                return true;
            }
        }
        return false;
    }

    public void prendreStock(Machine mach){
        for(int i=0; i<mach.getStockActuelle(); i++){
            this.inventaireCraft.addRessource(mach.getCasesRessource().ressource);
        }
        mach.removeStock();
        mach.setRunning(true);
        mach.startThread();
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

    
}
