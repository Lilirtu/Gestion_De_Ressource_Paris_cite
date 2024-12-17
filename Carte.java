import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Carte {
    private final int largeur;
    private final int hauteur;
    private Case[][] cases;

    public Carte(int l, int h) {
        largeur = l;
        hauteur = h;

        cases = new Case[largeur][hauteur];
        genererCarte();
    }

    private void genererCarte() {
        List<Case> casesDispo = new ArrayList<>();

        // Collecter toutes les cases dans une liste
        for (int i = 0; i < largeur; i++) {
            for (int j = 0; j < hauteur; j++) {
                cases[i][j] = new Case(i, j);
                casesDispo.add(cases[i][j]);
            }
        }

        

        // Mélanger les cases pour une répartition aléatoire
        Collections.shuffle(casesDispo);

        // Ressources obligatoires (au moins une de chaque sur la map)
        List<Ressource> ressourcesObligatoires = new ArrayList<>();
        ressourcesObligatoires.add(new Fruit("apple"));
        ressourcesObligatoires.add(new Fruit("cherry"));
        ressourcesObligatoires.add(new Fruit("strawberry"));
        ressourcesObligatoires.add(new Minerai("coal"));
        ressourcesObligatoires.add(new Minerai("diamond"));
        ressourcesObligatoires.add(new Minerai("iron"));

        for (Ressource ressource : ressourcesObligatoires) {
            Case caseChoisie = casesDispo.remove(0); // Prendre une case aléatoire disponible
            caseChoisie.setRessource(ressource);
        }

        // Remplir les autres cases aléatoirement
        Random random = new Random();
        for (Case uneCase : casesDispo) {
            if (random.nextDouble() < 0.1) { // 10% de chance
                if (random.nextBoolean()) {
                    uneCase.setRessource(Fruit.genererAleatoire());
                } else {
                    uneCase.setRessource(Minerai.genererAleatoire());
                }
            }
        }
    }

    /* 
    // Methode pour générer la carte (pour l'instant vide)
    private void genererCarte() {
        for (int i = 0; i < largeur; i++) {
            for (int j = 0; j < hauteur; j++) {
                cases[i][j] = new Case(i, j);
            }
        }
    }
    */

    // Getters
    public int getHauteur() {
        return hauteur;
    }

    public int getLargeur() {
        return largeur;
    }

    // Obtenir une case spécifique
    public Case getCase(int x, int y) {
        if (x < 0 || x >= largeur || y < 0 || y >= hauteur) {
            return null;
        }
        return cases[x][y];
    }
}
