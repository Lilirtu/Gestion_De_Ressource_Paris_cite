public class Usine extends Machine{
    Recette recetteChoisie;

    public Usine(String config) throws ConfigurationInvalideException {
        super("usine", config, new InventaireCraft(), prixConfig(config), stockConfig(config), tempsConfig(config));
    }

    public void setRecette(Recette rec) {
        recetteChoisie = rec;
    }


    @Override
    public void startThread(){
        MachineThread = new Thread(this);
        MachineThread.start();
    }

    @Override
    public void run() {
        while(runningMachine && !estCassee) {
            System.out.println("Création de recette");
            try {
                Thread.sleep(2000);
                // Si la recette n'est pas instantanée, on endort le thread
                if (!(recetteChoisie.getTypeRecettes().equals("Instantane"))) {
                    int tempsPreparation = recetteChoisie.getTempsDePreparation();
                    int tempsTotal = tempsPreparation / tempsMis;

                    // Machine qui prépare
                    Thread.sleep(tempsTotal);
                }
                creerRecette(); // Si elle a les ingrédients, créer la recette

                // Temps de récupération de la machine 
                int tempsRecup = 10000 - (tempsMis * 1000);
                Thread.sleep(tempsRecup);

                if (getConfig().equals("fragile")) {
                    machineCasse(); // 20% de chance que la machine se casse
                }
                continuer(); // Vérifie que le stock n'est pas plein
                
            } catch (InterruptedException e) {
                System.out.println("Interrupted");
                e.printStackTrace();
                break;
            }
        }
        System.out.println("Thread arrêté");
    }

    public boolean aIngredients() {
        for (Ingredient<Ressource, Integer> ing : recetteChoisie.getListIngredients()) {
            if (getInventaire().compteRessource(ing.getRessource()) < ing.getQuantite()) {
                return false;
            }
        }
        return true;
    }

    public void creerRecette() {
        if (aIngredients()) {
            runningMachine = true;
            getInventaire().addRecette(recetteChoisie);
            ajoutAuStock();
            // On retire les ressources utilisées
            for (Ingredient<Ressource, Integer> ing : recetteChoisie.getListIngredients()) {
                for (int i = 0; i < ing.getQuantite(); i++) {
                    getInventaire().removeRessource(ing.getRessource());
                    soustraireAuStock();
                }
            }
        }
        runningMachine = false;
    }

    public int recetteCount() {
        int count = 0;
        for (Recette recette : getInventaire().getRecette()) {
            count += getInventaire().compteRecette(recette);
        }
        return count;
    }

    public boolean peutEtrePlacee(Case caseVisee) {
        return (caseVisee.estOccupee() || caseVisee.estMachine() || caseVisee.estMarche() || caseVisee.estOcupeeParJoeur());
    }

    // Changer de configuration pour les machines polyvalentes
    public void changerConfig(String config) {
        if (this.getConfig().equals("polyvalente")) {
            int nvStock = 0;
            int nvTemps = 0;
            switch (config.toLowerCase()) {
                case "basique":
                    nvStock = 25;
                    nvTemps = 5000;
                    break;
                case "rapide":
                    nvStock = 15;
                    nvTemps = 2000;
                    break;
                case "xl":
                    nvStock = 60;
                    nvTemps = 6000;
                    break;
                case "fragile":
                    nvStock = 25;
                    nvTemps = 5000;
                    break;
            }
            setStockMax(nvStock);
            setTemps(nvTemps);
        }
    }

    // Vérifier qu'on peut changer de config pour les machines polyvalentes
    public boolean canConfigLike(String config) throws ConfigurationInvalideException {
        if (config == null) {
            throw new IllegalArgumentException("La configuration ne peut pas être null");
        }

        // On ne peut pas passer à une machine si elle possède un stock trop élevé par rapport à son stockMax
        // (Exemple : passer d'une config xl avec un stockActuel à 40 à une config basique avec un stockMax à 25 est impossible)
        if (config.equals("rapide") && this.getStockActuelle()> 15) {
            return false;
        } else if ((config.equals("basique") || config.equals("fragile")) && this.getStockActuelle() > 25) {
            return false;
        }
        else if (!config.equals("xl")) {
            throw new ConfigurationInvalideException("Configuration non reconnue : " + config);
        }
        return true;
    }



    /* ---------- Fonctions pour le constructeur ---------- */

    // Configuration du prix
    private static int prixConfig(String config) throws ConfigurationInvalideException {
        if (config == null) {
            throw new IllegalArgumentException("La configuration ne peut pas être null");
        }

        switch (config.toLowerCase()) {
            case "basique":
                return 700;
            case "rapide":
                return 800;
            case "xl":
                return 1100;
            case "fragile":
                return 400;
            case "polyvalente":
                return 1400;
            default:
                throw new ConfigurationInvalideException("Configuration non reconnue : " + config);
        }
    }

    // Configuration du stock maximum
    private static int stockConfig(String config) throws ConfigurationInvalideException {
        if (config == null) {
            throw new IllegalArgumentException("La configuration ne peut pas être null");
        }

        switch (config.toLowerCase()) {
            case "basique":
                return 25;
            case "rapide":
                return 15;
            case "xl":
                return 60;
            case "fragile":
                return 25;
            case "polyvalente":
                return 25;
            default:
                throw new ConfigurationInvalideException("Configuration non reconnue : " + config);
        }
    }

    // Configuration du temps mis par la machine
    // Temps en moins par rapport au temps de préparation de la recette
    private static int tempsConfig(String config) throws ConfigurationInvalideException {
        if (config == null) {
            throw new IllegalArgumentException("La configuration ne peut pas être null");
        }

        switch (config.toLowerCase()) {
            case "basique":
                return 3;
            case "rapide":
                return 5;
            case "xl":
                return 2;
            case "fragile":
                return 3;
            case "polyvalente":
                return 3;
            default:
                throw new ConfigurationInvalideException("Configuration non reconnue : " + config);
        }
    }

    // Getter
    @Override
    public String getType() {return "Usine";}
    public Recette getRecetteChoisie() {return recetteChoisie;}

}
