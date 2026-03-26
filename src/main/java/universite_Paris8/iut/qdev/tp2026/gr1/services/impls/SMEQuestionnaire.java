package universite_Paris8.iut.qdev.tp2026.gr1.services.impls;

import universite_Paris8.iut.qdev.tp2026.gr1.commons.dtos.QuestionDTO;
import universite_Paris8.iut.qdev.tp2026.gr1.commons.dtos.QuestionnaireDTO;
import universite_Paris8.iut.qdev.tp2026.gr1.commons.dtos.ThemeQuestionDTO;
import universite_Paris8.iut.qdev.tp2026.gr1.services.interfaces.ISMEQuestionnaire;
import universite_Paris8.iut.qdev.tp2026.gr1.utils.exceptions.*;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implémentation du Système Métier Questionnaire.
 */
public class SMEQuestionnaire implements ISMEQuestionnaire {

    // ── Configuration CSV ────────────────────────────────────────────────────
    // À ajuster selon le format réel du fichier
    private static final String SEPARATEUR = ";";   // ex: "," ou ";" ou "\t"
    private static final boolean A_HEADER  = true;  // true si le CSV a une ligne d'en-tête

    // Liste mise en cache après le premier chargement
    private List<QuestionnaireDTO> listeQuestionnaires = null;

    public List<QuestionnaireDTO> getListeQuestionnaires(){
        return listeQuestionnaires;
    }

    /**
     * Fournit la liste de tous les questionnaires disponibles.
     * Si la liste a déjà été chargée, elle est renvoyée directement.
     * Sinon, le service chargerFichier est appelé pour la construire.
     *
     * @param cheminFichier le chemin vers le fichier questionsQuizz_Vx.csv
     * @return une liste de {@link QuestionnaireDTO} non vide
     * @throws ListNotCreatedException  si la liste n'a pas pu être construite
     * @throws ListEmptyException       si la liste est vide
     */
    @Override
    public List<QuestionnaireDTO> fournirListeQuestionnaires(String cheminFichier)
            throws ListNotCreatedException, ListEmptyException {

        // Si la liste a déjà été récupérée, on la renvoie directement
        if (listeQuestionnaires != null) {
            return listeQuestionnaires;
        }

        // Sinon, appel du service chargerFichier
        try {
            listeQuestionnaires = chargerFichier(cheminFichier);
        } catch (FileNotFoundException | FileNotReadableException | FileNotLoadedException e) {
            // Toute erreur de fichier remonte comme ListNotCreatedException
            throw new ListNotCreatedException(e);
        }

        // Vérification que la liste est bien remplie
        if (listeQuestionnaires == null) {
            throw new ListNotCreatedException();
        }

        if (listeQuestionnaires.isEmpty()) {
            throw new ListEmptyException();
        }

        return listeQuestionnaires;
    }

    /**
     * Charge le fichier questionsQuizz_Vx.csv et construit la liste des questionnaires.
     *
     * @param cheminFichier le chemin vers le fichier CSV à charger
     * @return une liste de {@link QuestionnaireDTO} construite depuis le fichier
     * @throws FileNotFoundException    si le fichier est introuvable
     * @throws FileNotReadableException si le fichier n'est pas lisible
     * @throws FileNotLoadedException   si le chargement du fichier échoue
     * @throws ListNotCreatedException  si la liste DTO n'a pas pu être créée
     * @throws ListEmptyException       si la liste créée est vide
     */
    @Override
    public List<QuestionnaireDTO> chargerFichier(String cheminFichier)
            throws FileNotFoundException,
            FileNotReadableException,
            FileNotLoadedException,
            ListNotCreatedException,
            ListEmptyException {

        // Vérification existence du fichier
        File fichier = new File(cheminFichier);
        if (!fichier.exists()) {
            throw new FileNotFoundException(cheminFichier);
        }

        // Vérification droits de lecture
        if (!fichier.canRead()) {
            throw new FileNotReadableException(cheminFichier);
        }

        // Chargement du fichier
        // LinkedHashMap pour conserver l'ordre d'insertion : idQuestionnaire -> QuestionnaireDTO
        Map<Integer, QuestionnaireDTO> mapQuestionnaires;
        try (BufferedReader reader = new BufferedReader(new FileReader(fichier))) {

            // Tentative de création de la map de questionnaires DTO
            mapQuestionnaires = new LinkedHashMap<>();

            String ligne;
            boolean premiereLigne = true;

            while ((ligne = reader.readLine()) != null) {

                // Ignorer la ligne d'en-tête si besoin
                if (A_HEADER && premiereLigne) {
                    premiereLigne = false;
                    continue;
                }
                premiereLigne = false;

                // Ignorer les lignes vides
                if (ligne.isBlank()) continue;

                QuestionDTO question = parseLigne(ligne);
                if (question == null) continue;

                int idQuestionnaire = question.getIdQuestionnaire();

                // Si le questionnaire n'existe pas encore, on le crée
                if (!mapQuestionnaires.containsKey(idQuestionnaire)) {
                    String libelle = extraireLibelle(ligne);
                    mapQuestionnaires.put(idQuestionnaire,
                            new QuestionnaireDTO(idQuestionnaire, libelle, new ArrayList<>()));
                }

                // On ajoute la question au questionnaire correspondant
                mapQuestionnaires.get(idQuestionnaire).getQuestions().add(question);
            }

        } catch (IOException e) {
            throw new FileNotLoadedException(cheminFichier, e);
        }

        // Vérification que la map a bien été créée
        if (mapQuestionnaires == null) {
            throw new ListNotCreatedException();
        }

        List<QuestionnaireDTO> liste = new ArrayList<>(mapQuestionnaires.values());

        // Vérification que la liste n'est pas vide
        if (liste.isEmpty()) {
            throw new ListEmptyException();
        }

        return liste;
    }

    @Override
    public QuestionnaireDTO fournirUnQuestionnaire(int idQuestionnaire) throws ListEmptyException, QuestionnaireException {
        return null;
    }

    @Override
    public void majStatQuestions(int idQuestionnaire, int idQuestion, boolean reponseCorrecte) throws QuestionnaireException {

    }

    @Override
    public List<QuestionDTO> fournirStatsQuestions(int idQuestionnaire) throws ListEmptyException, QuestionnaireException {
        return List.of();
    }

    /**
     * Parse une ligne du CSV et retourne un {@link QuestionDTO}.
     * Format CSV : idQuestionnaire ; libelle ; idQuestion ; langue ; intitule ; bonneReponse ; valeur ; explication ; reference
     *
     * @param ligne la ligne brute du fichier CSV
     * @return un {@link QuestionDTO} ou null si la ligne est invalide
     */
    private QuestionDTO parseLigne(String ligne) {
        String[] champs = ligne.split(SEPARATEUR, -1);
        if (champs.length < 8) return null;

        try {
            int    idQuestionnaire = Integer.parseInt(champs[0].trim());
            // champs[1] = libelle du questionnaire (géré dans chargerFichier via extraireLibelle)
            int    idQuestion      = Integer.parseInt(champs[2].trim());
            String langue          = champs[3].trim();
            String intitule        = champs[4].trim();
            String bonneReponse    = champs[5].trim();
            int    valeur          = Integer.parseInt(champs[6].trim());
            String explication     = champs[7].trim();
            String reference       = champs.length > 8 ? champs[8].trim() : "";

            ThemeQuestionDTO theme = new ThemeQuestionDTO(champs[1].trim());

            return new QuestionDTO(idQuestionnaire, idQuestion, intitule,
                    bonneReponse, valeur, theme, explication, langue, reference);

        } catch (Exception e) {
            // Ligne mal formée, on l'ignore
            return null;
        }
    }

    /**
     * Extrait le libellé du questionnaire depuis une ligne CSV (colonne index 1).
     *
     * @param ligne la ligne brute du fichier CSV
     * @return le libellé du questionnaire
     */
    private String extraireLibelle(String ligne) {
        String[] champs = ligne.split(SEPARATEUR, -1);
        return champs.length > 1 ? champs[1].trim() : "";
    }
}