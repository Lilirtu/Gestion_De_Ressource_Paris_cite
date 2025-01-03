import java.util.ArrayList;
import java.util.List;

public class Marche {
    List<Machine> aVendre;
    Case caseActuelle;

    Marche() throws ConfigurationInvalideException {
        aVendre = new ArrayList<>();
        remplirListe(aVendre);
    }

    // Fonction annexe pour le constructeur
    private static void remplirListe(List<Machine> l) throws ConfigurationInvalideException {
        // Ajout des récolteuses
        l.add(new Recolteuse("basique"));
        l.add(new Recolteuse("fragile"));
        l.add(new Recolteuse("xl"));
        l.add(new Recolteuse("rapide"));
        l.add(new Recolteuse("polyvalente"));

        // Ajout des Usines
        l.add(new Usine("basique"));
        l.add(new Usine("fragile"));
        l.add(new Usine("xl"));
        l.add(new Usine("rapide"));
        l.add(new Usine("polyvalente"));
    }

    // Fonction acheter
    public void acheterMachine(Machine machine, Joueur joueur) throws SoldeInsuffisantException {
        joueur.acheterMachine(machine);
    }

    // Getters 
    public Case getCaseMarche() {return caseActuelle;}
    public List<Machine> getInventaire() {return aVendre;}

    // Setter
    public void setCaseMarche(Case caseMarche) {
        caseActuelle = caseMarche;
    }
}
