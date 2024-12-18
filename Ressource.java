public abstract class Ressource {
    private String nom;
    private int prix;

    public Ressource(String nom, int prix) {
        this.nom = nom;
        this.prix = prix;
    }

    public String getNom() {
        return nom;
    }
    public int getPrix() {
        return prix;
    }

    public abstract String getType(); // Méthode abstraite pour forcer les sous-classes à définir leur type
}