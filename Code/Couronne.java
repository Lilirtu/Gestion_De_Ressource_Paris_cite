import java.util.ArrayList;
import java.util.List;

public class Couronne extends Recette{

    public Couronne(){
        super("Couronne", ingredient(), 250, 150000);
    }

    public static List<Ingredient<String,Integer>> ingredient(){
        List<Ingredient<String,Integer>> ingredient = new ArrayList<>();
        ingredient.add(new Ingredient<String,Integer>("diamond",2));
        ingredient.add(new Ingredient<String,Integer>("iron",3));
        ingredient.add(new Ingredient<String,Integer>("apple",1));
        return ingredient;
    }
}