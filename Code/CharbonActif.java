import java.util.ArrayList;
import java.util.List;

public class CharbonActif extends Recette{

    public CharbonActif(){
        super("CharbonActif", ingredient(), 90, 40000);
    }

    public static List<Ingredient<String,Integer>> ingredient(){
        List<Ingredient<String,Integer>> ingredient = new ArrayList<>();
        ingredient.add(new Ingredient<String,Integer>("coal",2));
        ingredient.add(new Ingredient<String,Integer>("iron",1));
        return ingredient;
    }
}