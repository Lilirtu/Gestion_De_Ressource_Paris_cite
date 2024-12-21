
public class Case {
    int x;
    int y;
    boolean estOccupee;
    boolean estOcupeeParJoeur;
    boolean estMarche;
    boolean estMachine;
    Ressource ressource;
    Thread RessourceThread; // thread qui marche en parallèle avec le thread principal
    boolean runningRessource; // Pour savoir quand regénérer des ressources

    private Machine machine;

    public Case(int x, int y) {
        this.x = x;
        this.y = y;
        this.estOccupee = false;
        this.estOcupeeParJoeur = false;
        this.estMarche = false;
        this.machine = null;
        this.ressource = null;

    }

    public void poserMachine(Machine mach) {
        this.machine = mach;
        this.estMachine = true;
        this.estOccupee = false;
        this.estOcupeeParJoeur = false;
        this.estMarche = false;
    }

    public Machine retirerMachine() {
        Machine tmp = this.machine;
        this.machine = null;
        this.estMachine = false;
        return tmp;
    } 

    public void setRessource(Ressource ressource) {
        this.estOccupee = true;
        this.ressource = ressource;
    }

    public void takeRessource(){
        this.ressource = null;
        this.estOccupee = false;

    }

    // Getters
    public int getX() {return x;}
    public int getY() {return y;}
    public boolean estOccupee() {return estOccupee;}
    public boolean estOcupeeParJoeur(){return estOcupeeParJoeur;}
    public boolean estMachine() {return estMachine;}
    public boolean estMarche() {return estMarche;}
    public Ressource getRessource() {return this.ressource;}
    public Machine getMachine() {return this.machine;}

}
