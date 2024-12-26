import java.util.ArrayList;
import java.util.List;

public class JusDeFruit extends Recette{

    public JusDeFruit(){
        super("JusDeFruit", ingredient(), 60, 50000);
    }

    public static List<Ingredient<String,Integer>> ingredient(){
        List<Ingredient<String,Integer>> ingredient = new ArrayList<>();
        ingredient.add(new Ingredient<String,Integer>("strawberry",5));
        ingredient.add(new Ingredient<String,Integer>("cherry",3));
        return ingredient;
    }
}
// 5 fraises, 3 cerises