
public abstract class Minerai extends Ressource {
    public Minerai(String nom, int prix, int temps) {
        super(nom, prix, temps);
    }

    @Override
    public String getType() {
        return "Minerai";
    }
    @Override
    public String getTypeRecolte(){
        return "Laborieurse";
    }

}
