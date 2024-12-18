public class Joueur {
    private int positionX;
    private int positionY;
    private Case caseInitial;
    private InventaireCraft inventaireCraft;

    public Joueur(Case caseInitial){
        this.caseInitial = caseInitial;
        this.positionX = caseInitial.getX();
        this.positionY = caseInitial.getY();
        this.inventaireCraft = new InventaireCraft();
    }

    //Getter 
    public int getPositionX() {return this.positionX;}
    public int getPositionY() {return this.positionY;}
    public InventaireCraft getInventaireCraft(){ return this.inventaireCraft;}
    public Case getCaseInitial() {return this.caseInitial;}

    //Setter 
    public void setPositionX(int x){this.positionX = x;}
    public void setPositionY(int y){this.positionY = y;}

    
}
