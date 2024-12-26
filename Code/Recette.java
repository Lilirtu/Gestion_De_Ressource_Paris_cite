import java.util.ArrayList;
import java.util.List;

public class Recette {
    private String nom;
    private int prix;
    private int tempsDePreparation;
    private List<Ingredient<Ressource,Integer>> ingredient;


    public Recette (String nom, List<Ingredient<Ressource,Integer>> ingredient, int prix, int tempsDePreparation){
        this.nom = nom;
        this.ingredient = ingredient;
        this.prix = prix;
        this.tempsDePreparation = tempsDePreparation;
    }

    public String getNom(){
        return this.nom;
    }

    public List<Ingredient<Ressource,Integer>> getListIngredients(){
        return this.ingredient;
    }

    public int getPrix(){
        return this.prix;
    }

    public int getTempsDePreparation(){
        return this.tempsDePreparation;
    }
    
}