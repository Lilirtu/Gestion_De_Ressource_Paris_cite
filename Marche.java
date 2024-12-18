public class Marche {
    InventaireCraft aVendre;
    Case caseActuelle;

    // Getters 
    public Case getCaseMarche() {return caseActuelle;}
    public InventaireCraft getInventaire() {return aVendre;}

    // Setter
    public void setCaseMarche(Case caseMarche) {
        caseActuelle = caseMarche;
    }
}
