package universite_Paris8.iut.qdev.tp2026.gr1.commons.dtos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classe gérant les thèmes possibles pour une question.
 * Permet d'ajouter, supprimer et consulter les thèmes dynamiquement.
 */
public class ThemeQuestionDTO {

    private String libelle;

    private static final List<ThemeQuestionDTO> themes = new ArrayList<>();

    // ── Constructeur ─────────────────────────────────────────────────────────

    public ThemeQuestionDTO(String libelle) {
        this.libelle = libelle;
    }

    // ── Gestion des thèmes ───────────────────────────────────────────────────

    /**
     * Ajoute un nouveau thème à la liste s'il n'existe pas déjà.
     *
     * @param libelle le nom du thème à ajouter
     * @return true si le thème a été ajouté, false s'il existait déjà
     */
    public static boolean ajouterTheme(String libelle) {
        if (existeTheme(libelle)) return false;
        themes.add(new ThemeQuestionDTO(libelle));
        return true;
    }

    /**
     * Supprime un thème de la liste par son libellé.
     *
     * @param libelle le nom du thème à supprimer
     * @return true si le thème a été supprimé, false s'il était introuvable
     */
    public static boolean supprimerTheme(String libelle) {
        return themes.removeIf(t -> t.libelle.equalsIgnoreCase(libelle));
    }

    /**
     * Vérifie si un thème existe déjà dans la liste.
     *
     * @param libelle le nom du thème à rechercher
     * @return true si le thème existe, false sinon
     */
    public static boolean existeTheme(String libelle) {
        return themes.stream().anyMatch(t -> t.libelle.equalsIgnoreCase(libelle));
    }

    /**
     * Retourne un thème par son libellé.
     *
     * @param libelle le nom du thème recherché
     * @return le {@link ThemeQuestionDTO} correspondant, ou null si introuvable
     */
    public static ThemeQuestionDTO getTheme(String libelle) {
        return themes.stream()
                .filter(t -> t.libelle.equalsIgnoreCase(libelle))
                .findFirst()
                .orElse(null);
    }

    /**
     * Retourne la liste complète des thèmes (non modifiable).
     *
     * @return une vue non modifiable de la liste des thèmes
     */
    public static List<ThemeQuestionDTO> getThemes() {
        return Collections.unmodifiableList(themes);
    }

    // ── Getter / Setter ──────────────────────────────────────────────────────

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    // ── toString ─────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "ThemeQuestion{libelle='" + libelle + "'}";
    }
}
