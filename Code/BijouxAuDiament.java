import java.util.ArrayList;
import java.util.List;

public class BijouxAuDiament extends Recette{

    public BijouxAuDiament(){
        super("BijouxAuDiament",ingredient(),150,90000);
    }

    public static List<Ingredient<Ressource,Integer>> ingredient(){
        List<Ingredient<Ressource,Integer>> ingredient = new ArrayList<>();
        ingredient.add(new Ingredient<Ressource,Integer>(new Diamant(),1));
        ingredient.add(new Ingredient<Ressource,Integer>(new Fer(),2));
        return ingredient;
    }

}
