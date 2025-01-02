import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;


public class Carte {
    private int largeur;
    private int hauteur;
    private Case[][] cases;
    private Case caseDepart;
    private Case Exit;
    private Marche marche;
    private Joueur joueur;
    private List<Ressource> ListeDesRessource;
    private List<Recette> ListeDesRecettes;

    /* ----- DEBUT BLOC POUR LA SAUVEGARDE ------ */
    // Constructeur qui crée une carte vierge pour la sauvegarde
    public Carte(int l, int h, boolean sauvegarde) {
        if (sauvegarde) {
            this.largeur = l;
            this.hauteur = h;
            cases = new Case[largeur][hauteur];
            for (int i = 0; i < largeur; i++) {
                for (int j = 0; j < hauteur; j++) {
                    Case nvCase = new Case(i, j);
                    cases[i][j] = nvCase;
                }
            }
            this.ListeDesRessource = ressourceList();
            this.ListeDesRecettes = recetteList();
        }
    }

    public void setMarche(Case caseMarche) throws ConfigurationInvalideException {
        Marche marche = new Marche();
        this.marche = marche;
        marche.setCaseMarche(caseMarche);
    }

    public void setCaseDepart(Case caseD) {
        this.caseDepart = caseD;
        caseDepart.setCaseDepart();
    }

    public void setJoueur(Joueur joueur) {
        this.joueur = joueur;
    }
    /* ----- FIN BLOC POUR LA SAUVEGARDE ------ */


    public Carte(int l, int h) throws ConfigurationInvalideException {
        largeur = l;
        hauteur = h;
        cases = new Case[largeur][hauteur];
        this.ListeDesRessource = ressourceList();
        this.ListeDesRecettes = recetteList();
        marche = new Marche();

        // Mettre la case de départ sur une case random de l'extrêmité gauche de la carte
        int min = 0;
        int max = h-1;
        Random random = new Random();
        int valueDepart = random.nextInt(max + min) + min;
        int valueMarche = random.nextInt(max + min) + min;
        caseDepart = new Case(0, valueDepart); // Case de départ forcément sur la première colonne
        marche.setCaseMarche(new Case(l-1, valueMarche)); // Le marché est forcément sur la dernière colonne
        this.Exit = new Case(this.largeur-1, this.hauteur-1);
        genererCarte();
    }

    public List<Ressource> ressourceList(){
        ListeDesRessource = new ArrayList<>();
        ListeDesRessource.add(new Pomme());
        ListeDesRessource.add(new Cerise());
        ListeDesRessource.add(new Fraise());
        ListeDesRessource.add(new Charbon());
        ListeDesRessource.add(new Diamant());
        ListeDesRessource.add(new Fer());
        return ListeDesRessource;
    }

    public List<Recette> recetteList() {
        ListeDesRecettes = new ArrayList<>();
        ListeDesRecettes.add(new CharbonActif());
        ListeDesRecettes.add(new Couronne());
        ListeDesRecettes.add(new JusDeFruit());
        ListeDesRecettes.add(new Pioche());
        ListeDesRecettes.add(new TarteAuFruit());
        ListeDesRecettes.add(new BijouxAuDiament());
        return ListeDesRecettes;
    }

    private void genererCarte() throws ConfigurationInvalideException {
        List<Case> casesDispo = new ArrayList<>();

        // Collecter toutes les cases dans une liste
        for (int i = 0; i < largeur; i++) {
            for (int j = 0; j < hauteur; j++) {
                if(i == caseDepart.getX() && j == caseDepart.getY()){ // Initialiser la case de départ et le joueur
                    cases[i][j] = caseDepart;
                    joueur = new Joueur(caseDepart);
                    cases[i][j].estOcupeeParJoeur = true;
                    cases[i][j].estOccupee = false;
                    cases[i][j].estUneCaseRessource = false;
                    cases[i][j].estMarche = false;
                    cases[i][j].estMachine = false;
                } else if (i == marche.getCaseMarche().getX() && j == marche.getCaseMarche().getY()) {
                    cases[i][j] = marche.getCaseMarche();
                    cases[i][j].estMarche = true;
                    cases[i][j].estOcupeeParJoeur = false;
                    cases[i][j].estOccupee = false;
                    cases[i][j].estUneCaseRessource = false;
                    cases[i][j].estMachine = false;
                }    
                else if(i == this.largeur-1 && j == this.hauteur-1){
                    cases[i][j] = new Case(i,j);
                    cases[i][j].estExit= true;
                    cases[i][j].estOcupeeParJoeur = false;
                    cases[i][j].estOccupee = false;
                    cases[i][j].estUneCaseRessource = false;
                    cases[i][j].estMarche = false;
                    cases[i][j].estMachine = false;
                }
                else{
                    cases[i][j] = new Case(i, j);
                    casesDispo.add(cases[i][j]);
                }
            }
        }

        // Mélanger les cases pour une répartition aléatoire
        Collections.shuffle(casesDispo);

        // Ressources obligatoires (au moins une de chaque sur la map)
        for (Ressource ressource : ListeDesRessource) {
            Case caseChoisie = casesDispo.remove(0); // Prendre une case aléatoire disponible
            caseChoisie.setRessource(ressource);
        }

        // Remplir les autres cases aléatoirement
        Random random = new Random();
        for (Case uneCase : casesDispo) {
            if (random.nextDouble() < 0.1) { // 20% de chance d'avoir une ressource sur la case 
                // 50% de chance que ça soit un minerai
                if (random.nextBoolean()) {
                    if (random.nextDouble() < 0.1) { // 10% de chance pour du diamant
                        uneCase.setRessource(new Diamant());
                    } else if ((random.nextDouble() < 0.30)) { // 30% de chance pour du fer
                        uneCase.setRessource(new Fer());
                    } else {uneCase.setRessource(new Charbon());}
                // Sinon c'est un fruit
                } else {
                    if (random.nextDouble() < 0.3) {
                        uneCase.setRessource(new Fraise());
                    } else if (random.nextDouble() < 0.5) {
                        uneCase.setRessource(new Cerise());
                    } else {uneCase.setRessource(new Pomme());}
                }
            }
        }
    }


    // Vérifier la position est dans la carte
    public boolean inCarte(int x, int y){ //avec les nouvelles coordonne apres deplacement
        return x >= 0 && x < cases.length && y >= 0  && y < cases[0].length;
    }

    // Pour vérifier si le joueur peut se déplacer en haut
    public boolean canMove(int x, int y){
        int newXJoueur = joueur.getPositionX()+x;
        int newYJoueur = joueur.getPositionY()+y;
        return inCarte(newXJoueur,newYJoueur) && cases[newXJoueur][newYJoueur].estOccupee != true && 
        !cases[newXJoueur][newYJoueur].estMarche() && !cases[newXJoueur][newYJoueur].estMachine() && !cases[newXJoueur][newYJoueur].estExit();
    }

    public void changePositionJoueur(int x, int y){
        int oldX = joueur.getPositionX();
        int oldY = joueur.getPositionY();
        cases[oldX][oldY].estOcupeeParJoeur = false;

        int newX = oldX + x;
        int newY = oldY + y;
        joueur.setCaseAct(new Case(newX, newY));
        cases[newX][newY].estOcupeeParJoeur = true;
    }

    public void poserMachine(int x, int y, Machine machine) {
        if (!nextJoueur(x, y)) {
            if (joueur.possedeMachine(machine)) {
                joueur.poserMachine(machine, cases[x][y]);
            }
        }
    }

    public boolean nextJoueur(int x, int y){
        return (cases[x][y].estOccupee || cases[x][y].estMarche() || cases[x][y].estMachine()) && 
            (((y-1 == joueur.getPositionY() && x == joueur.getPositionX() )|| (y+1 == joueur.getPositionY() && x == joueur.getPositionX())|| // en haut en bas
                (x-1 == joueur.getPositionX() && y == joueur.getPositionY()) || (x+1 == joueur.getPositionX()) && y == joueur.getPositionY())); // a gauche a droite
    }

    public boolean nextMarche(int x, int y) {
        return (cases[x][y].estMarche()) && 
            (((y-1 == joueur.getPositionY() && x == joueur.getPositionX() )|| (y+1 == joueur.getPositionY() && x == joueur.getPositionX())|| // en haut en bas
                (x-1 == joueur.getPositionX() && y == joueur.getPositionY()) || (x+1 == joueur.getPositionX()) && y == joueur.getPositionY())); // a gauche a droite
    }

    public boolean nextMachine(int x, int y) {
        return (cases[x][y].estMachine()) && 
            (((y-1 == joueur.getPositionY() && x == joueur.getPositionX() )|| (y+1 == joueur.getPositionY() && x == joueur.getPositionX())|| // en haut en bas
                (x-1 == joueur.getPositionX() && y == joueur.getPositionY()) || (x+1 == joueur.getPositionX()) && y == joueur.getPositionY())); // a gauche a droite
    }

    //Pour avoir la liste des cases qui possede une ressource
    public List<Case> casesRessourceAdj(int x, int y){
        List<Case> list = new ArrayList<>();
        if(x==0){
            if(y==0){
                if(cases[x+1][y].estUneCaseRessource()){
                    list.add(cases[x+1][y]);
                } 
                if(cases[x][y+1].estUneCaseRessource()){
                    list.add(cases[x][y+1]);
                }
            }
            else if(y!=0 && y!= this.hauteur-1){
                if(cases[x][y-1].estUneCaseRessource()){
                    list.add(cases[x][y-1]);
                }
                if(cases[x][y+1].estUneCaseRessource()){
                    list.add(cases[x][y+1]);
                }
                if(cases[x+1][y].estUneCaseRessource()){
                    list.add(cases[x+1][y]);
                }
            }
            else{
                if(cases[x][y-1].estUneCaseRessource()){
                    list.add(cases[x][y-1]);
                } 
                if(cases[x+1][y].estUneCaseRessource()){
                    list.add(cases[x+1][y]);
                }
            }
        }
        else if(y == 0){
            if(x==this.largeur-1){
                if(cases[x-1][y].estUneCaseRessource()){
                    list.add(cases[x-1][y]);
                }
                if(cases[x][y+1].estUneCaseRessource()){
                    list.add(cases[x][y+1]);
                }
            }
            else if(x!=0 && x!=this.largeur-1){
                if(cases[x-1][y].estUneCaseRessource()){
                    list.add(cases[x-1][y]);
                } if(cases[x+1][y].estUneCaseRessource()){
                    list.add(cases[x+1][y]);
                }
                if(cases[x][y+1].estUneCaseRessource()){
                    list.add(cases[x][y+1]);
                }
            }
            else{
                if(cases[x-1][y].estUneCaseRessource()){
                    list.add(cases[x-1][y]);
                } 
                if(cases[x][y+1].estUneCaseRessource()){
                    list.add(cases[x][y+1]);
                }
            }
        }
        else if(y == this.hauteur-1){
            if(x == this.largeur-1){
                if (cases[x][y-1].estUneCaseRessource()){
                    list.add(cases[x][y-1]);
                }
                if(cases[x-1][y].estUneCaseRessource()){
                    list.add(cases[x-1][y]);
                }
            }
            else if(x!=0){
                if(cases[x-1][y].estUneCaseRessource()){
                    list.add(cases[x-1][y]);
                }
                if(cases[x+1][y].estUneCaseRessource()){
                    list.add(cases[x+1][y]);
                }
                if(cases[x][y-1].estUneCaseRessource()){
                    list.add(cases[x][y-1]);
                } 
            }
            else{
                if(cases[x][y-1].estUneCaseRessource()){
                    list.add(cases[x][y-1]);
                }
                if(cases[x+1][y].estUneCaseRessource()){
                    list.add(cases[x+1][y]);
                }
            }
        }
        else if(x == this.largeur-1){
            if(y==0){
                if(cases[x-1][y].estUneCaseRessource()){
                    list.add(cases[x-1][y]);
                }
                if(cases[x][y+1].estUneCaseRessource()){
                    list.add(cases[x][y+1]);
                }
            }
            else if(y==this.hauteur-1){
                if(cases[x][y-1].estUneCaseRessource()){
                    list.add(cases[x][y-1]);
                }
                if(cases[x-1][y].estUneCaseRessource()){
                    list.add(cases[x-1][y]);
                }
            }
            else{
                if(cases[x-1][y].estUneCaseRessource()){
                    list.add(cases[x-1][y]);
                }
                if(cases[x][y+1].estUneCaseRessource()){
                    list.add(cases[x][y+1]);
                }
                if(cases[x][y-1].estUneCaseRessource()){
                    list.add(cases[x][y-1]);
                }
            }
        }
        else{
            if(cases[x-1][y].estUneCaseRessource()){
                list.add(cases[x-1][y]);
            }
            if(cases[x+1][y].estUneCaseRessource()){
                list.add(cases[x+1][y]);
            }
            if(cases[x][y+1].estUneCaseRessource()){
                list.add(cases[x][y+1]);
            }
            if(cases[x][y-1].estUneCaseRessource()){
                list.add(cases[x][y-1]);
            }
        }
        return list;
    }


    //Pour verifier si on peut mettre une machine sur une cases
    public boolean nextRessource(int x, int y){
        if(x==0){
            if(y==0){
                return cases[x+1][y].estUneCaseRessource() || cases[x][y+1].estUneCaseRessource();
            }
            else if(y!=0 && y!= this.hauteur-1){
                return cases[x][y-1].estUneCaseRessource() || cases[x][y+1].estUneCaseRessource() || cases[x+1][y].estUneCaseRessource();
            }
            else{
                return cases[x][y-1].estUneCaseRessource() || cases[x+1][y].estUneCaseRessource();
            }
        }
        else if(y == 0){
            if(x==this.largeur-1){
                return cases[x-1][y].estUneCaseRessource() || cases[x][y+1].estUneCaseRessource();
            }
            else if(x!=0 && x!=this.largeur-1){
                return cases[x-1][y].estUneCaseRessource() || cases[x+1][y].estUneCaseRessource() || cases[x][y+1].estUneCaseRessource();
            }
            else{
                return cases[x-1][y].estUneCaseRessource() || cases[x][y+1].estUneCaseRessource();
            }
        }
        else if(y == this.hauteur-1){
            if(x == this.largeur-1){
                return cases[x][y-1].estUneCaseRessource() || cases[x-1][y].estUneCaseRessource();
            }
            else if(x!=0){
                return cases[x-1][y].estUneCaseRessource() || cases[x+1][y].estUneCaseRessource() || cases[x][y-1].estUneCaseRessource(); 
            }
            else{
                return cases[x][y-1].estUneCaseRessource() || cases[x+1][y].estUneCaseRessource();
            }
        }
        else if(x == this.largeur-1){
            if(y==0){
                return cases[x-1][y].estUneCaseRessource() || cases[x][y+1].estUneCaseRessource();
            }
            else if(y==this.hauteur-1){
                return cases[x][y-1].estUneCaseRessource() || cases[x-1][y].estUneCaseRessource();
            }
            else{
                return cases[x-1][y].estUneCaseRessource() || cases[x][y+1].estUneCaseRessource() || cases[x][y-1].estUneCaseRessource();
            }
        }
        else{
            return cases[x-1][y].estUneCaseRessource() || cases[x+1][y].estUneCaseRessource() || cases[x][y+1].estUneCaseRessource() || cases[x][y-1].estUneCaseRessource();
        }
    }

    // Ramassage d'une machine si le joueur est à une case adjacente
    public void ramasserMachine(int x, int y) {
        if (nextMachine(x, y)) {
            Machine mach = cases[x][y].retirerMachine();
            joueur.ramasserMachine(mach);
        }
    }


    public void ajoutRessource(Case casse){
        casse.recolteBoutton = true;
        joueur.getInventaireCraft().addRessource(casse.getRessource());
        casse.takeRessource();
        casse.startThread(); // on commence le thread de regeneration de ressource 
        casse.runningRessource = true; // le running de la ressource est true pour commencer la regeneration
    }

    public int compteRessource(Ressource res){
        return this.joueur.getInventaireCraft().compteRessource(res);
    }

    public boolean joueurOnCases(Case caseAct){
        return caseAct.x == joueur.getPositionX() && caseAct.y == joueur.getPositionY();
    }

    // Getters
    public int getHauteur() {return hauteur;}
    public int getLargeur() {return largeur;}
    public Case getCaseDepart() {return caseDepart;}
    public Marche getMarche() {return marche;}
    public Joueur getJoueur() {return joueur;}
    public List<Ressource> getListeRessource(){return this.ListeDesRessource;}
    public List<Recette> getListRecette() {return this.ListeDesRecettes;}

    // Obtenir une case spécifique
    public Case getCase(int x, int y) {
        if (x < 0 || x >= largeur || y < 0 || y >= hauteur) {
            return null;
        }
        return cases[x][y];
    }
}
