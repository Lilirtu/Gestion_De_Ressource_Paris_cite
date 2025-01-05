import java.util.Random;


public class Machine implements Runnable{
    final private String nom;
    final private String typeConfig; // basique, XL, fragile, polyvalente, rapide
    private InventaireCraft inventaire;
    protected boolean estCassee;
    private int prix;
    private Case casesRessource;
    protected int tempsMis; // Temps qu'une machine prend pour faire une recette / récolter une ressource
    private int stockMax;
    private int stockActuel;
    protected Thread MachineThread;
    protected boolean runningMachine;


    public Machine(String nom, String typeConfig,  InventaireCraft i, int price, int stockMax, int temps) {
        this.nom = nom;
        this.typeConfig = typeConfig;
        this.inventaire = i;
        this.prix = price;
        this.estCassee = false;
        this.runningMachine = false;
        this.stockMax = stockMax;
        this.stockActuel = 0;
        this.tempsMis = temps;
    }


    public void startThread(){
        MachineThread = new Thread(this);
        MachineThread.start();
    }

    @Override
    public void run() {
        while(runningMachine && !estCassee){
            try {
                Thread.sleep(4000);
                if(getNom().equals("recolteuse")){
                    if(this.getConfig().equals("fragile")){
                        Thread.sleep(tempsMis);
                        synchronized(casesRessource){
                            if(casesRessource.isRessourceReady()){
                                Ressource ressource = casesRessource.getRessource();
                                casesRessource.takeRessource();
                                ajouterRessource(ressource);
                                casesRessource.runningRessource = true;
                                casesRessource.startThread();
                                this.machineCasse();
                                this.continuer();
                            }
                        }
                    } 

                    else {
                        Thread.sleep(tempsMis);
                        synchronized(casesRessource){
                            if(casesRessource.isRessourceReady()){
                                Ressource ressource = casesRessource.getRessource();
                                casesRessource.takeRessource();
                                System.out.println(casesRessource.estOccupee);
                                ajouterRessource(ressource);
                                casesRessource.runningRessource = true;
                                casesRessource.startThread();
                                this.continuer();
                            }
                        }
                    } 
                }       
            } catch (InterruptedException e) {
                System.out.println("interrupted1");
                e.printStackTrace();
            }
        }
    }    
        
            


    // Machine fragile peut être cassée à tout moment
    public void machineCasse() {
        Random random = new Random();
        if (random.nextDouble() < 0.2) { // 20% de chance que la machine se casse
            this.estCassee = true;
        }
    }

    public void ajouterRecette(Recette recette) {
        inventaire.addRecette(recette);
        ajoutAuStock();
    }

    public void ajouterRessource(Ressource ressource) {
        ajoutAuStock();
        inventaire.addRessource(ressource);
    }

    public void retirerRessource(Ressource ressource) {
        soustraireAuStock();
        inventaire.removeRessource(ressource);
    }

    public boolean stockMaxAttein(){
        return this.stockActuel>=this.stockMax;
    }

    //reimplementer la logique de laborieuse et temporise pour des recoltes de machines
    public void recolte(Case cases){
        if(!this.stockMaxAttein()){
            if(cases.estOccupee){
                Ressource ressource = cases.getRessource();
                cases.takeRessource();
                ajouterRessource(ressource);
                cases.startThread();

            }
        }
    }

    public void continuer(){
        if(stockMaxAttein()){
            this.runningMachine = false;
        }
    }

    public void doneerCoupDePier(){
        this.estCassee = false;
        this.runningMachine  = true;
        this.startThread();
    }

    public void ajoutAuStock() {
        if (!stockMaxAttein()) {
            stockActuel++;
        }
    }

    public void soustraireAuStock() {
        if (!(stockActuel < 0)) {
            stockActuel--;
        }
    }

    // Getters
    public String getNom() {return nom;}
    public String getConfig() {return this.typeConfig;}
    public InventaireCraft getInventaire() {return inventaire;}
    public int getPrix() {return prix;}
    public int getStockMax() {return stockMax;}
    public int getStockActuelle(){return stockActuel;}
    public Case getCasesRessource(){return this.casesRessource;}
    public boolean getEstCasse(){return this.estCassee;}
    public String getType() {return "Machine";}

    // Setters
    public void setCaseRessource(Case caseR) {casesRessource = caseR;}
    public void setStockMax(int max) {stockMax = max;}
    public void setTemps(int temps) {tempsMis = temps;}
    public void setRunning(boolean b){this.runningMachine = b;}
    public void removeStock(){this.stockActuel=0;}
    public void configCasesRessource(Case cases){
        this.casesRessource = cases;
    }
}
