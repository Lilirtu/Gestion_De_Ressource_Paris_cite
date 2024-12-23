import java.util.Random;

import javax.swing.SwingUtilities;


public class Machine implements Runnable{
    final private String nom;
    final private String typeConfig; // basique, XL, fragile, polyvalente, rapide
    private InventaireCraft inventaire;
    private boolean estCassee;
    private int prix;
    private Case casesRessource;
    // TODO Mettre un attribut qui représentera le temps de fonction d'une machine
    private int stockMax;
    private int stockActuel;
    private Thread MachineThread;
    private boolean runningMachine;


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
        System.out.println("started");
        System.out.println(this.stockMax);
        MachineThread = new Thread(this);
        MachineThread.start();
    }

        @Override
        public void run() {
            while(runningMachine && !estCassee){
                        try {
                           Thread.sleep(4000);
                            if(getNom().equals("recolteuse")){
                                if(this.getConfig().equals("basique")||this.getConfig().equals("xl")){
                                    Thread.sleep(5000);
                                    synchronized(casesRessource){
                                        if(casesRessource.isRessourceReady()){
                                            casesRessource.takeRessource();
                                            this.stockActuel++;
                                            casesRessource.runningRessource = true;
                                            casesRessource.startThread();
                                            this.continuer();
                                        }
                                    }
                                } 
                                else if(this.getConfig().equals("fragile")){
                                    Thread.sleep(5000);
                                    synchronized(casesRessource){
                                        if(casesRessource.isRessourceReady()){
                                            casesRessource.takeRessource();
                                            this.stockActuel++;
                                            casesRessource.runningRessource = true;
                                            casesRessource.startThread();
                                            this.machineCasse();
                                            this.continuer();
                                        }
                                    }
                                } 
                                else if(this.getConfig().equals("rapide")){
                                    synchronized(casesRessource){
                                        if(casesRessource.isRessourceReady()){
                                            casesRessource.takeRessource();
                                            this.stockActuel++;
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
            System.out.println("est casse");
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
            System.out.println("prendre stock");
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

    // Setters
    public void setStockMax(int max) {stockMax = max;}
    public void setRunning(boolean b){this.runningMachine = b;}
    public void removeStock(){this.stockActuel=0;}
    public void configCasesRessource(Case cases){
        System.out.println("congigurer");
        this.casesRessource = cases;
    }
}
