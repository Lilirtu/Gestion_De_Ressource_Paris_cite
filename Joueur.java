public class Joueur {
    private Case caseActuelle;
    private InventaireCraft inventaireCraft;

    public Joueur(Case caseDepart){
        this.caseActuelle = caseDepart;
        this.inventaireCraft = new InventaireCraft();
    }

    //Getter 
    public Case getCaseActuelle() {return caseActuelle;}
    public int getPositionX() {return caseActuelle.getX();}
    public int getPositionY() {return caseActuelle.getY();}
    public InventaireCraft getInventaireCraft(){ return this.inventaireCraft;}

    //Setter 
    public void setCaseAct(Case nvCase) {this.caseActuelle = nvCase;}

    
}
