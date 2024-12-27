import java.util.ArrayList;
import java.util.List;

class IngredientIncomplet extends Exception{
    public IngredientIncomplet(String message){
        super(message);
    }
}

public class InventaireCraft {
    private List<Ressource> ressourcesDisponible;
    private List<Machine> machinesDisponibles;
    private List<Recette> recetteDisponible;

    public InventaireCraft(){
        this.ressourcesDisponible = new ArrayList<>();
        this.machinesDisponibles = new ArrayList<>();
        this.recetteDisponible = new ArrayList<>();
    }

    public void addRessource(Ressource res){
        ressourcesDisponible.add(res);
    }
    public void removeRessource(Ressource res){
        Ressource supprimer = null;
        for(Ressource ressource : ressourcesDisponible){
            if(res.getNom().equals(ressource.getNom())){
                supprimer = ressource;
                break;
            }
        }
        ressourcesDisponible.remove(supprimer);
    }

    public void addMachine(Machine machine){
        machinesDisponibles.add(machine);
    }
    public void removeMachine(Machine machine){
        machinesDisponibles.remove(machine);
    }

    public void addRecette(Recette rec){
        recetteDisponible.add(rec);
    }
    public void removeRecette(Recette rec){
        recetteDisponible.remove(rec);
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

    public int compteRecette(Recette rec){
        int count = 0;
        for (Recette recette: recetteDisponible){
            if(recette.getNom().equals(rec.getNom())){
                count ++;
            }
        }
        return count;
    }

    public int stock(Ressource res){
        int count = 0;
        for (Ressource ressource: ressourcesDisponible){
            if(ressource.getNom().equals(res.getNom())){
                count++;
            }
        }
        return count;
    }

    @SuppressWarnings("rawtypes")
    public void preparer(Recette recette)throws IngredientIncomplet{
        String ingredientManquant = "";
        for(Ingredient ingredient : recette.getListIngredients()){
            Ingredient ing = verifierIngredientPresent(ingredient);
            if(ing!= null){
                ingredientManquant += ing.getQuantite() + " " + ((Ressource) ing.getRessource()).getNom()+", ";
            }
        }
        if(ingredientManquant != ""){
            throw new IngredientIncomplet("Vous ne pouvez pas preparer cette recette. il vous manque: " + ingredientManquant );

        }
        else{
            removeIngredient(recette);
            Thread waitThread = new Thread(new Runnable(){ 
                public void run(){
                    while (true) {
                        try {
                            // POUR LES RECETTE TEMPORISE LE RECETTE SERA PRESENTE APRES UN TEMPS UNIQUE A CHAQUE RECETTE
                            if(recette.getTypeRecettes().equals("Temporise")){
                                Thread.sleep(recette.getTempsDePreparation());
                                addRecette(recette);
                                break;
                            }
                            // POUR LES RESOURCES INSTANTANEE LA RECETTE EST DISPONIBLE IMMEDIATEMENT
                            else{
                                addRecette(recette);
                                break;
                            }
                        } catch (Exception e) {
                            System.out.println("Interrupted");
                            break;
                        }
                    }
                }
                
            });
            waitThread.start();
            
        }
    }

    @SuppressWarnings("rawtypes")
    public String preparerUsine(Recette recette , Machine mach){
        String ingredientManquant = "";
        for(Ingredient ingredient : recette.getListIngredients()){
            Ingredient ing = verifierIngredientPresent(ingredient);
            if(ing!= null){
                ingredientManquant += ing.getQuantite() + " " + ((Ressource) ing.getRessource()).getNom()+", ";
            }
        }
        if(ingredientManquant != ""){
            return ingredientManquant;
        }
        else{
            removeIngredient(recette);
            Thread waitThread = new Thread(new Runnable(){ 
                public void run(){
                    while (true) {
                        try {
                            // POUR LES RECETTE TEMPORISE LE RECETTE SERA PRESENTE APRES UN TEMPS UNIQUE A CHAQUE RECETTE
                            if(recette.getTypeRecettes().equals("Temporise")){
                                Thread.sleep(recette.getTempsDePreparation());
                                //ajouter dans le stock
                                break;
                            }
                            // POUR LES RESOURCES INSTANTANEE LA RECETTE EST DISPONIBLE IMMEDIATEMENT
                            else{
                                //ajouter dans le stock
                                break;
                            }
                        } catch (Exception e) {
                            System.out.println("Interrupted");
                            break;
                        }
                    }
                }
                
            });
            waitThread.start();
            return null;
        }
    }

    @SuppressWarnings("rawtypes")
    public Ingredient verifierIngredientPresent(Ingredient ing){
        Ressource res = (Ressource) ing.getRessource();
        Integer qant = (Integer) ing.getQuantite();
        int stock = stock(res);

        if(stock>=qant){
            return null;
        }
        else{
            Ingredient manquant = new Ingredient<Ressource,Integer>(res, qant-stock);
            return manquant;
        }
    }

    @SuppressWarnings("rawtypes")
    public void removeIngredient(Recette rec){
        Ressource aSupprimer = null;
        for(Ingredient ing : rec.getListIngredients()){
            Integer qant = (Integer) ing.getQuantite();
            Ressource res = (Ressource) ing.getRessource();
            while (qant>0) {
                for (Ressource ressource: ressourcesDisponible){
                    if(ressource.getNom().equals(res.getNom())){
                        aSupprimer = ressource;
                    }
                }
                removeRessource(aSupprimer);
                qant--;
            }
        }
    }


    public List<Machine> getMachine() {return machinesDisponibles;}
    public List<Ressource> getRessources() {return ressourcesDisponible;}
    public List<Recette> getRecettes() {return recetteDisponible;}

    
}
