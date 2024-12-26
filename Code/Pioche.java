import java.util.ArrayList;
import java.util.List;

public class Pioche extends Recette{

    public Pioche(){
        super("Pioche", ingredient(), 100, 80000);
    }

    public static List<Ingredient<String,Integer>> ingredient(){
        List<Ingredient<String,Integer>> ingredient = new ArrayList<>();
        ingredient.add(new Ingredient<String,Integer>("iron",3));
        ingredient.add(new Ingredient<String,Integer>("coal",1));
        ingredient.add(new Ingredient<String,Integer>("diamond",1));
        return ingredient;
    }
}