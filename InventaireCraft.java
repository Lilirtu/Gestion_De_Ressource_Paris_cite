import java.util.ArrayList;
import java.util.List;

public class InventaireCraft {
    private List<Ressource> ressourcesDisponible;

    public InventaireCraft(){
        this.ressourcesDisponible = new ArrayList<>();
    }

    public void addRessource(Ressource res){
        ressourcesDisponible.add(res);
    }
    public void removeRessource(Ressource res){
        ressourcesDisponible.remove(res);
    }

    public int compteRessource(Ressource res){
        int count = 0;
        for (Ressource Ressource: ressourcesDisponible){
            if(Ressource.getNom().equals(res.getNom())){
                count ++;
            }
        }
        return count;
    }




    
}
