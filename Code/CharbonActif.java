import java.util.ArrayList;
import java.util.List;

public class CharbonActif extends Recette{

    public CharbonActif(){
        super("CharbonActif", ingredient(), 90, 0,"Instantane");
    }

    public static List<Ingredient<Ressource,Integer>> ingredient(){
        List<Ingredient<Ressource,Integer>> ingredient = new ArrayList<>();
        ingredient.add(new Ingredient<Ressource,Integer>(new Charbon(),2));
        ingredient.add(new Ingredient<Ressource,Integer>(new Fer(),1));
        return ingredient;
    }

    @Override
    public String getNom() {
        return "Charbon actif";
    }
}