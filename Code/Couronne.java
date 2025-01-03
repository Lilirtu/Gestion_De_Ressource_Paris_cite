import java.util.ArrayList;
import java.util.List;

public class Couronne extends Recette{

    public Couronne(){
        super("Couronne", ingredient(), 250, 15000,"Temporise");
    }

    public static List<Ingredient<Ressource,Integer>> ingredient(){
        List<Ingredient<Ressource,Integer>> ingredient = new ArrayList<>();
        ingredient.add(new Ingredient<Ressource,Integer>(new Diamant(),2));
        ingredient.add(new Ingredient<Ressource,Integer>(new Fer(),3));
        ingredient.add(new Ingredient<Ressource,Integer>(new Pomme(),1));
        return ingredient;
    }

    @Override
    public String getNom() {
        return "Couronne";
    }
}