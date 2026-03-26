package universite_Paris8.iut.qdev.tp2026.gr1;

import universite_Paris8.iut.qdev.tp2026.gr1.commons.dtos.QuestionDTO;
import universite_Paris8.iut.qdev.tp2026.gr1.commons.dtos.QuestionnaireDTO;
import universite_Paris8.iut.qdev.tp2026.gr1.services.interfaces.ISMEQuestionnaire;
import universite_Paris8.iut.qdev.tp2026.gr1.utils.exceptions.*;

import java.util.ArrayList;
import java.util.List;

public class QuestionnaireEmptyImplMock implements ISMEQuestionnaire {

    // Cache : null = pas encore chargé, liste vide ou non vide = déjà chargé
    private List<QuestionnaireDTO> cache = null;

    /**
     * Fournit la liste des questionnaires.
     *
     * - Si le cache est déjà rempli → renvoi immédiat (scénario 1)
     * - Sinon → appelle chargerFichier() et gère les cas suivants :
     *     - liste non vide  → mise en cache et renvoi (scénario 2)
     *     - ListEmptyException remontée par chargerFichier → propagée (scénario 3)
     *     - toute autre exception de chargerFichier → ListNotCreatedException (scénario 4)
     */
    @Override
    public List<QuestionnaireDTO> fournirListeQuestionnaires(String cheminFichier)
            throws ListEmptyException, ListNotCreatedException {

        // Scénario 1 : cache présent → renvoi immédiat
        if (cache != null) {
            return cache;
        }

        // Pas de cache : on délègue à chargerFichier
        try {
            List<QuestionnaireDTO> liste = chargerFichier(cheminFichier);

            // Scénario 3 : chargerFichier a réussi mais liste vide
            if (liste.isEmpty()) {
                throw new ListEmptyException();
            }

            // Scénario 2 : liste non vide → on met en cache et on renvoie
            cache = liste;
            return cache;

        } catch (ListEmptyException e) {
            // On laisse remonter telle quelle (scénario 3)
            throw e;

        } catch (Exception e) {
            // Scénario 4 : toute autre exception → ListNotCreatedException
            throw new ListNotCreatedException();
        }
    }

    /**
     * Charge le fichier CSV et construit la liste des questionnaires.
     *
     * Format attendu (séparateur ";") :
     *   idQuestionnaire ; nomQuestionnaire ; idQuestion ; langue ;
     *   intitulé ; réponse ; difficulté ; explication ; url
     *
     * Exemple (fichier_bon.csv) :
     *   1;Sport niv 1;1;fr;Question...;Réponse;1;Explication;https://...
     *
     * Cette implémentation est un bouchon : elle retourne toujours une liste vide.
     * Le dev remplacera cette classe par SMEQuestionnaire qui lira réellement le fichier.
     *
     * Les scénarios 2 à 6 sont simulés dans les tests via des classes anonymes
     * qui surchargent cette méthode.
     */
    @Override
    public List<QuestionnaireDTO> chargerFichier(String cheminFichier)
            throws FileNotFoundException, FileNotReadableException,
            FileNotLoadedException, ListNotCreatedException, ListEmptyException {
        // Bouchon : retourne une liste vide
        // → les tests surchargent cette méthode pour simuler les différents cas
        return new ArrayList<>();
    }

    @Override
    public QuestionnaireDTO fournirUnQuestionnaire(int idQuestionnaire)
            throws ListEmptyException, QuestionnaireException {
        return null;
    }

    @Override
    public void majStatQuestions(int idQuestionnaire, int idQuestion, boolean reponseCorrecte)
            throws QuestionnaireException {
    }

    @Override
    public List<QuestionDTO> fournirStatsQuestions(int idQuestionnaire)
            throws ListEmptyException, QuestionnaireException {
        return List.of();
    }
}