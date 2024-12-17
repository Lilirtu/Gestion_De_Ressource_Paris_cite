public abstract class Ressource {
    private String nom;

    public Ressource(String nom) {
        this.nom = nom;
    }

    public String getNom() {
        return nom;
    }

    public abstract String getType(); // Méthode abstraite pour forcer les sous-classes à définir leur type
}