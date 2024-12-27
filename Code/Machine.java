import java.util.Random;

import javax.swing.SwingUtilities;


public class Machine implements Runnable{
    final private String nom;
    final private String typeConfig; // basique, XL, fragile, polyvalente, rapide
    private InventaireCraft inventaire;
    private boolean estCassee;
    private int prix;
    private Case casesRessource;
    private Recette recetteUsine;
    private int stockMax;
    private int stockActuel;
    private Thread MachineThread;
    private boolean runningMachine;
    private Case location;


    public Machine(String nom, String typeConfig,  InventaireCraft i, int price, int stockMax) {
        this.nom = nom;
        this.typeConfig = typeConfig;
        this.inventaire = i;
        this.prix = price;
        this.estCassee = false;
        this.runningMachine = false;
        this.stockMax = stockMax;
        this.stockActuel = 0;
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
                            if(this.getConfig().equals("basique")||this.getConfig().equals("xl")){
                                Thread.sleep(5000);
                                if(getNom().equals("recolteuse")){
                                    synchronized(casesRessource){
                                        if(casesRessource.isRessourceReady()){
                                            fonctionnementMachine();
                                        }
                                    }   
                                }
                                else{
                                    //TODO le job de l'usine
                                }
                            } 
                            else if(this.getConfig().equals("fragile")){
                                Thread.sleep(5000);
                                if(getNom().equals("recolteuse")){
                                    synchronized(casesRessource){
                                        if(casesRessource.isRessourceReady()){
                                            fonctionnementMachine();
                                        }
                                    }
                                }
                                else{
                                    //TODO le job de l'usine
                                }
                            } 
                            else if(this.getConfig().equals("rapide")){
                                if(getNom().equals("recolteuse")){
                                    synchronized(casesRessource){
                                        if(casesRessource.isRessourceReady()){
                                            fonctionnementMachine();
                                        }
                                    }
                                } 
                                else{
                                    //TODO le job de l'usine
                                }
                            }    
                        } catch (InterruptedException e) {
                            System.out.println("interrupted1");
                            e.printStackTrace();
                        }
            }
        }    
        
    public void fonctionnementMachine(){
        casesRessource.takeRessource();
        this.stockActuel++;
        casesRessource.runningRessource = true;
        casesRessource.startThread();
        if(this.typeConfig.equals("fragile")){
            this.machineCasse();
        }
        this.continuer();
    }
            


    // Machine fragile peut être cassée à tout moment
    public void machineCasse() {
        Random random = new Random();
        if (random.nextDouble() < 0.2) { // 20% de chance que la machine se casse
            this.estCassee = true;
        }
    }

    public boolean stockMaxAttein(){
        return this.stockActuel>=this.stockMax;
    }

    //reimplementer la logique de laborieuse et temporise pour des recoltes de machines
    public void recolte(Case cases){
        if(!this.stockMaxAttein()){
            if(cases.estOccupee){
                cases.takeRessource();
                this.stockActuel++;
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

    // Getters
    public String getNom() {return nom;}
    public String getConfig() {return this.typeConfig;}
    public InventaireCraft getInventaire() {return inventaire;}
    public int getPrix() {return prix;}
    public int getStockMax() {return stockMax;}
    public int getStockActuelle(){return stockActuel;}
    public Case getCasesRessource(){return this.casesRessource;}
    public boolean getEstCasse(){return this.estCassee;}
    public Recette getRecette(){return this.recetteUsine;}
    public Case getLocation(){return this.location;}

    // Setters
    public void setStockMax(int max) {stockMax = max;}
    public void setRunning(boolean b){this.runningMachine = b;}
    public void removeStock(){this.stockActuel=0;}
    public void setLocation(Case c){this.location=c;}
    public void configCasesRessource(Case cases){
        this.casesRessource = cases;
    }
    public void configRecette(Recette rec){
        this.recetteUsine = rec;
    }
}
