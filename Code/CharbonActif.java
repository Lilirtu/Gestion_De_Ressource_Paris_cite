import java.util.ArrayList;
import java.util.List;

public class CharbonActif extends Recette{

    public CharbonActif(){
        super("CharbonActif", ingredient(), 90, 40000);
    }

    public static List<Ingredient<Ressource,Integer>> ingredient(){
        List<Ingredient<Ressource,Integer>> ingredient = new ArrayList<>();
        ingredient.add(new Ingredient<Ressource,Integer>(new Charbon(),2));
        ingredient.add(new Ingredient<Ressource,Integer>(new Fer(),1));
        return ingredient;
    }
}