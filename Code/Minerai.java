
public class Minerai extends Ressource {
    public Minerai(String nom, int prix) {
        super(nom, prix);
    }

    @Override
    public String getType() {
        return "Minerai";
    }

}
