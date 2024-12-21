import java.util.ArrayList;
import java.util.List;

public class InventaireCraft {
    private List<Ressource> ressourcesDisponible;
    private List<Machine> machinesDisponibles;

    public InventaireCraft(){
        this.ressourcesDisponible = new ArrayList<>();
        this.machinesDisponibles = new ArrayList<>();
    }

    public void addRessource(Ressource res){
        ressourcesDisponible.add(res);
    }
    public void removeRessource(Ressource res){
        ressourcesDisponible.remove(res);
    }

    public void addMachine(Machine machine){
        machinesDisponibles.add(machine);
    }
    public void removeMachine(Machine machine){
        machinesDisponibles.remove(machine);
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

    public int compteMachine(Machine res){
        int count = 0;
        for (Machine Machine: machinesDisponibles){
            if(Machine.getNom().equals(res.getNom())){
                count ++;
            }
        }
        return count;
    }

    public int stock(){
        int count = 0;
        for (Ressource ressource: ressourcesDisponible){
            count++;
        }
        return count;
    }


    public List<Machine> getMachine() {return machinesDisponibles;}
    public List<Ressource> getRessources() {return ressourcesDisponible;}

    
}
