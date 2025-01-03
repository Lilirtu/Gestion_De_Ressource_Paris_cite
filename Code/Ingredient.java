public class Ingredient<Ressource,Integer> {
    private Ressource ressources;
    private Integer quantite;

    public Ingredient(Ressource res, Integer quantite){
        this.ressources = res;
        this.quantite = quantite;
    }
    
    public Ressource getRessource(){
        return ressources;
    }
    public Integer getQuantite(){
        return quantite;
    }
}
