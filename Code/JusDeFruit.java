import java.util.ArrayList;
import java.util.List;

public class JusDeFruit extends Recette{

    public JusDeFruit(){
        super("JusDeFruit", ingredient(), 60, 0,"Instantane");
    }

    public static List<Ingredient<Ressource,Integer>> ingredient(){
        List<Ingredient<Ressource,Integer>> ingredient = new ArrayList<>();
        ingredient.add(new Ingredient<Ressource,Integer>(new Fraise(),5));
        ingredient.add(new Ingredient<Ressource,Integer>(new Cerise(),3));
        return ingredient;
    }

    @Override
    public String getNom() {
        return "Jus de fruits";
    }
}
// 5 fraises, 3 cerises