import java.util.Random;

public class Minerai extends Ressource {
    public Minerai(String nom) {
        super(nom);
    }

    @Override
    public String getType() {
        return "Minerai";
    }

    // Méthode pour générer un minerai aléatoire
    public static Minerai genererAleatoire() {
        Random random = new Random();
        int choix = random.nextInt(3); // 0, 1 ou 2
        switch (choix) {
            case 0: return new Minerai("diamond");
            case 1: return new Minerai("iron");
            case 2: return new Minerai("coal");
            default: return null; // Ne devrait pas arriver
        }
    }
}
