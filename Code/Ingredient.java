public class Ingredient<String,Integer> {
    private String ressources;
    private Integer quantite;

    public Ingredient(String res, Integer quantite){
        this.ressources = res;
        this.quantite = quantite;
    }
    
    public String getRessource(){
        return ressources;
    }
    public Integer getQuantite(){
        return quantite;
    }
}
