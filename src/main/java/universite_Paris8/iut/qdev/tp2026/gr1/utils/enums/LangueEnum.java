package universite_Paris8.iut.qdev.tp2026.gr1.utils.enums;

/**
 * Enumération des langues disponibles.
 * L'identifiant correspond au numéro de choix du joueur (1 à 5).
 */
public enum LangueEnum {

    FRANCAIS(1, "Français", "Fr"),
    ANGLAIS(2, "Anglais", "En"),
    ESPAGNOL(3, "Espagnol", "Es"),
    ALLEMAND(4, "Allemand", "De"),
    ITALIEN(5, "Italien", "It");

    private final int identifiant;
    private final String libelleLong;
    private final String libelleCourt;

    LangueEnum(int identifiant, String libelleLong, String libelleCourt) {
        this.identifiant = identifiant;
        this.libelleLong = libelleLong;
        this.libelleCourt = libelleCourt;
    }

    public int getIdentifiant() {
        return identifiant;
    }

    public String getLibelleLong() {
        return libelleLong;
    }

    public String getLibelleCourt() {
        return libelleCourt;
    }

    /**
     * Retourne la langue correspondant à l'identifiant donné.
     *
     * @param identifiant identifiant entre 1 et 5
     * @return la Langue correspondante
     * @throws IllegalArgumentException si l'identifiant est invalide
     */
    public static LangueEnum fromIdentifiant(int identifiant) {
        for (LangueEnum langue : values()) {
            if (langue.identifiant == identifiant) {
                return langue;
            }
        }
        throw new IllegalArgumentException("Identifiant de langue invalide : " + identifiant + ". Valeur attendue : 1 à 5.");
    }
}
