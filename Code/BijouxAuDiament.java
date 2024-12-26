import java.util.ArrayList;
import java.util.List;

public class BijouxAuDiament extends Recette{

    public BijouxAuDiament(){
        super("BijouxAuDiament",ingredient(),150,90000);
    }

    public static List<Ingredient<String,Integer>> ingredient(){
        List<Ingredient<String,Integer>> ingredient = new ArrayList<>();
        ingredient.add(new Ingredient<String,Integer>("diamond",1));
        ingredient.add(new Ingredient<String,Integer>("iron",2));
        return ingredient;
    }

}
