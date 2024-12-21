
public abstract class Fruit extends Ressource {
    public Fruit(String nom, int prix, int temps) {
        super(nom,prix,temps);
    }

    @Override
    public String getType() {
        return "Fruit";
    }
    @Override
    public String getTypeRecolte(){
        return "Temporisee";
    }
}
