
public class Case implements Runnable{
    int x;
    int y;
    boolean estOccupee; // pour savoir si la cases contient une ressource non recolte
    boolean estOcupeeParJoeur;
    boolean estMarche;
    boolean estMachine;
    boolean estUneCaseRessource; // pour savoir si la cases est une case qui genere des ressource 
    boolean estExit;
    Ressource ressource;
    boolean recolteBoutton;
    private Machine machine;
    Thread RessourceThread; // thread qui marche en parallèle avec le thread principal
    boolean runningRessource; // Pour savoir quand regénérer des ressources
    

    public Case(int x, int y) {
        this.x = x;
        this.y = y;
        this.estOccupee = false;
        this.estOcupeeParJoeur = false;
        this.estUneCaseRessource = false;
        this.estMarche = false;
        this.estExit = false;
        this.machine = null;
        this.ressource = null;
        this.runningRessource = false;
        this.recolteBoutton = true;
        
    }

    public void startThread(){
        RessourceThread = new Thread(this);
        RessourceThread.start();
    }

    // commentaire 
    @Override
    public void run() {
        while(runningRessource) {
            try{
                Thread.sleep(this.ressource.getTempsRegeneration()); 
                synchronized(this){
                    regenererUneRessource();
                    runningRessource = false;
                }
                //System.out.println("regeneration ressource");
            }catch(InterruptedException e){
                System.out.println("Interrupted");
                break;
            }
        }
    }

    public void poserMachine(Machine mach) {
        this.machine = mach;
        this.estMachine = true;
        this.estOccupee = false;
        this.estOcupeeParJoeur = false;
        this.estMarche = false;
        mach.setRunning(true);
        mach.startThread();
    }

    public Machine retirerMachine() {
        Machine tmp = this.machine;
        this.machine = null;
        this.estMachine = false;
        estOccupee = false;
        return tmp;
    } 

    public void setRessource(Ressource ressource) {
        this.estUneCaseRessource = true;
        this.estOccupee = true;
        this.ressource = ressource;
    }
    
    public synchronized void takeRessource(){
        this.estOccupee = false;

    }
    public synchronized boolean isRessourceReady() {
        return estOccupee && !runningRessource;
    }

    public synchronized void regenererUneRessource(){
        if(this.estUneCaseRessource && !this.estOccupee){
            this.setRessource(this.ressource);
        }
        this.runningRessource = false; // quand la regeneration est faite on met running en pause pour arreter la regeneration inutile de ressource tt le temps;

    }

    public String toString(){
        return this.ressource.getNom();
    }

    public void setCaseDepart() {
        estMarche = false;
        estExit = false;
        estMachine = false;
        estOcupeeParJoeur = true;
        estOccupee = false;
        estUneCaseRessource = false;
    }

    public void setCaseRessource(Ressource ressource) {
        estMarche = false;
        estExit = false;
        estMachine = false;
        estOcupeeParJoeur = false;
        estOccupee = true;
        estUneCaseRessource = true;
        this.ressource = ressource;
    }

    public void setCaseMarche() {
        estMarche = true;
        estExit = false;
        estMachine = false;
        estOcupeeParJoeur = false;
        estOccupee = true;
        estUneCaseRessource = false;
    }

    public void setMachine(String nom, String config) throws ConfigurationInvalideException{
        estMarche = false;
        estExit = false;
        estMachine = true;
        estOcupeeParJoeur = false;
        estOccupee = true;
        estUneCaseRessource = false;
        if (nom.equals("recolteuse")) {
            machine = new Recolteuse(config);
        } else {
            machine = new Usine(config);
        }
    }

    public void setExit() {
        estMarche = false;
        estExit = true;
        estMachine = false;
        estOcupeeParJoeur = false;
        estOccupee = true;
        estUneCaseRessource = false;
    }


    // Getters
    public int getX() {return x;}
    public int getY() {return y;}
    public boolean estOccupee() {return estOccupee;}
    public boolean estOcupeeParJoeur(){return estOcupeeParJoeur;}
    public boolean estUneCaseRessource(){return estUneCaseRessource;}
    public boolean estMachine() {return estMachine;}
    public boolean estMarche() {return this.estMarche;}
    public boolean estExit() {return estExit;}
    public Ressource getRessource() {return this.ressource;}
    public Machine getMachine() {return this.machine;}

}
