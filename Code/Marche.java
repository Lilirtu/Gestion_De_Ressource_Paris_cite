import java.util.List;

public class Marche {
    List<Machine> aVendre;
    Case caseActuelle;

    // Getters 
    public Case getCaseMarche() {return caseActuelle;}
    public List<Machine> getInventaire() {return aVendre;}

    // Setter
    public void setCaseMarche(Case caseMarche) {
        caseActuelle = caseMarche;
    }
}
