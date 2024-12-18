import java.util.Random;

public class Case {
    int x;
    int y;
    boolean estOccupee;
    boolean estOcupeeParJoeur;
    Ressource ressource;

    public Case(int x, int y) {
        this.x = x;
        this.y = y;
        this.estOccupee = false;
        this.estOcupeeParJoeur = false;
        this.ressource = null;

        // Initialiser potentiellement une ressource
        genererRessource();
    }

    public void setRessource(Ressource ressource) {
        this.estOccupee = true;
        this.ressource = ressource;
    }

    public void enleverRessource() {
        if (estOccupee) {
            this.ressource = null;
            this.estOccupee = false;
        }
    }

    private void genererRessource() {
        Random random = new Random();

        // Générer une probabilité de 20%
        if (random.nextDouble() < 0.2) { // 20% de chance
            // Décider si c'est un Fruit ou un Minerai (50%/50%)
            if (random.nextBoolean()) {
                this.setRessource(Fruit.genererAleatoire()); // Exemple de fruit
            } else {
                this.setRessource(Minerai.genererAleatoire()); // Exemple de minerai
            }
        }
    }

    // Getters
    public int getX() {return x;}

    public int getY() {return y;}

    public boolean estOccupee() {return estOccupee;}

    public boolean estOcupeeParJoeur(){return estOcupeeParJoeur;}

    public Ressource getRessource() {return this.ressource;}

}
