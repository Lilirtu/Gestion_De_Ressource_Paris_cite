
class ConfigurationInvalideException extends Exception {
    public ConfigurationInvalideException(String message) {
        super(message);
    }
}

public class Recolteuse extends Machine {
    public Recolteuse(String config) throws ConfigurationInvalideException {
        super("recolteuse", config, new InventaireCraft(), prixConfig(config), stockConfig(config), tempsConfig(config));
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


    // Pas utile pour l'instant, à voir si on garde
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
                return 500;
            case "rapide":
                return 600;
            case "xl":
                return 900;
            case "fragile":
                return 200;
            case "polyvalente":
                return 1200;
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
    private static int tempsConfig(String config) throws ConfigurationInvalideException {
        if (config == null) {
            throw new IllegalArgumentException("La configuration ne peut pas être null");
        }

        switch (config.toLowerCase()) {
            case "basique":
                return 5000;
            case "rapide":
                return 2000;
            case "xl":
                return 6000;
            case "fragile":
                return 5000;
            case "polyvalente":
                return 5000;
            default:
                throw new ConfigurationInvalideException("Configuration non reconnue : " + config);
        }
    }

    @Override
    public String getType() {return "Récolteuse";}
}
