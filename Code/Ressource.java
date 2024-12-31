public abstract class Ressource {
    private String nom;
    private int prix;
    private int tempsDeRegeneration; // temps unique pour chaque ressource
    private boolean available;

    public Ressource(String nom, int prix, int temps) {
        this.nom = nom;
        this.prix = prix;
        this.tempsDeRegeneration = temps;
        this.available = false;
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
    public boolean getAvailable(){
        return this.available;
    }
    public void setAvailable(boolean b){
        this.available = b;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if ((obj == null) || getClass() != obj.getClass()) return false;
        Ressource ressource = (Ressource) obj;
        return this.nom.equals(ressource.nom);
    }

    public abstract String getType(); // Méthode abstraite pour forcer les sous-classes à définir leur type

    public abstract String getTypeRecolte();
}