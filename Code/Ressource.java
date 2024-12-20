public abstract class Ressource {
    private String nom;
    private int prix;
    private int tempsDeRegeneration; // temps unique pour chaque ressource

    public Ressource(String nom, int prix, int temps) {
        this.nom = nom;
        this.prix = prix;
        this.tempsDeRegeneration = temps;
    }

    public String getNom() {
        return nom;
    }
    public int getPrix() {
        return prix;
    }
    public int getTempsRegeneration(){
        return tempsDeRegeneration;
    }

    public abstract String getType(); // Méthode abstraite pour forcer les sous-classes à définir leur type
}