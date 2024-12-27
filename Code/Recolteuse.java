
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


    // TODO : Changer les temps de fonctions de la machine
    // Changer de configuration pour les machines polyvalentes
    public void changerConfig(String config) throws ConfigurationInvalideException{
        if (this.getConfig().equals("polyvalente")) {
            if (canConfigLike(config)) {
                switch (config) {
                    case "fragile" :
                        this.setStockMax(25);
                        break;
                    case "rapide" :
                        this.setStockMax(15);
                        break;
                    case "basique" :
                        this.setStockMax(25);
                        break;
                    case "xl" :
                        this.setStockMax(60);
                    default:
                        throw new AssertionError();
                }
            }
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

    // TODO : Configuration du temps mis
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
}
