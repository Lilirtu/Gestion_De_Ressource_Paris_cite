import java.util.Random;

public class Machine {
    final private String nom;
    final private String typeConfig; // basique, XL, fragile, polyvalente, rapide
    private InventaireCraft inventaire;
    private boolean estCassee;
    private int prix;
    // TODO Mettre un attribut qui représentera le temps de fonction d'une machine
    private int stockMax;

    public Machine(String nom, String typeConfig,  InventaireCraft i, int price, int stockMax) {
        this.nom = nom;
        this.typeConfig = typeConfig;
        this.inventaire = i;
        this.prix = price;
        this.estCassee = false;
    }


    // Machine fragile peut être cassée à tout moment
    public void machineCasse() {
        Random random = new Random();
        if (random.nextDouble() < 0.2) { // 20% de chance que la machine se casse
            this.estCassee = true;
        }
    }

    // Compter le stock actuel d'une machine
    public int stockActuel() {
        return inventaire.stock();
    }

    // Getters
    public String getNom() {return nom;}
    public String getConfig() {return this.typeConfig;}
    public InventaireCraft getInventaire() {return inventaire;}
    public int getPrix() {return prix;}
    public int getStockMax() {return stockMax;}

    // Setters
    public void setStockMax(int max) {stockMax = max;}
    
}
