import java.util.ArrayList;
import java.util.List;

public class TarteAuFruit extends Recette{
    
    public TarteAuFruit(){
        super("TarteAuFruit",ingredient(),150,30000);
    }
        
    public static List<Ingredient<String,Integer>> ingredient(){
        List<Ingredient<String,Integer>> ingredient = new ArrayList<>();
        ingredient.add(new Ingredient<String,Integer>("apple",3));
        ingredient.add(new Ingredient<String,Integer>("cherry",2));
        ingredient.add(new Ingredient<String,Integer>("strawberry",2));
        return ingredient;
    }
}
