
public class Fruit extends Ressource {
    public Fruit(String nom, int prix) {
        super(nom,prix);
    }

    @Override
    public String getType() {
        return "Fruit";
    }
}
