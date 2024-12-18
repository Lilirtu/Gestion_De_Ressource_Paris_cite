import java.util.Random;

public class Fruit extends Ressource {
    public Fruit(String nom, int prix) {
        super(nom,prix);
    }

    @Override
    public String getType() {
        return "Fruit";
    }

    // Méthode pour générer un fruit aléatoire
    public static Fruit genererAleatoire() {
        Random random = new Random();
        int choix = random.nextInt(3); // 0, 1 ou 2
        switch (choix) {
            case 0: return new Fruit("apple",10);
            case 1: return new Fruit("cherry",20);
            case 2: return new Fruit("strawberry",30);
            default: return null; // Ne devrait pas arriver
        }
    }
}
