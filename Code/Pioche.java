import java.util.ArrayList;
import java.util.List;

public class Pioche extends Recette{

    public Pioche(){
        super("Pioche", ingredient(), 100, 20000,"Temporise");
    }

    public static List<Ingredient<Ressource,Integer>> ingredient(){
        List<Ingredient<Ressource,Integer>> ingredient = new ArrayList<>();
        ingredient.add(new Ingredient<Ressource,Integer>(new Fer(),3));
        ingredient.add(new Ingredient<Ressource,Integer>(new Charbon(),1));
        ingredient.add(new Ingredient<Ressource,Integer>(new Diamant(),1));
        return ingredient;
    }

    @Override
    public String getNom() {
        return "Pioche";
    }
}