import java.util.ArrayList;
import java.util.List;

public class TarteAuFruit extends Recette{
    
    public TarteAuFruit(){
        super("TarteAuFruit",ingredient(),150,10000,"Temporise");
    }
        
    public static List<Ingredient<Ressource,Integer>> ingredient(){
        List<Ingredient<Ressource,Integer>> ingredient = new ArrayList<>();
        ingredient.add(new Ingredient<Ressource,Integer>(new Pomme(),3));
        ingredient.add(new Ingredient<Ressource,Integer>(new Cerise(),2));
        ingredient.add(new Ingredient<Ressource,Integer>(new Fraise(),2));
        return ingredient;
    }

    @Override
    public String getNom() {
        return "Tarte aux fruits";
    }
}
