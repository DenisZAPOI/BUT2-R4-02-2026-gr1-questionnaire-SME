package universite_Paris8.iut.qdev.tp2026.gr1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import universite_Paris8.iut.qdev.tp2026.gr1.commons.dtos.QuestionnaireDTO;
import universite_Paris8.iut.qdev.tp2026.gr1.mocks.*;
import universite_Paris8.iut.qdev.tp2026.gr1.services.interfaces.ISMEQuestionnaire;
import universite_Paris8.iut.qdev.tp2026.gr1.utils.exceptions.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires complets pour ISMEQuestionnaire.
 * Utilise une variable globale pour faciliter le passage des mocks à la vraie implé.
 */
class ISMEQuestionnaireTest {

    private static final String CHEMIN_BON       = "Bureau/Questionnaire_fichiers_test/fichier_bon.csv";
    private static final String CHEMIN_VIDE      = "Bureau/Questionnaire_fichiers_test/fichier_vide.csv";
    private static final String CHEMIN_NON_DROITS = "Bureau/Questionnaire_fichiers_test/fichier_non_droits.csv";
    private static final String CHEMIN_INEXISTANT = "Bureau/Questionnaire_fichiers_test/fichier_inexistant.csv";

    private static final List<QuestionnaireDTO> LISTE_FICHIER_BON = List.of(
            new QuestionnaireDTO(),
            new QuestionnaireDTO(),
            new QuestionnaireDTO()
    );

    // Variable globale pour l'implémentation à tester
    private ISMEQuestionnaire service;

    @BeforeEach
    void setUp() {
        // --- CONFIGURATION DU SERVICE ---
        // Pour l'instant on initialise avec un mock par défaut (Ok)
        this.service = new MockChargerFichierOk(LISTE_FICHIER_BON);

        // MODE RÉEL (DÉBOUCHONNAGE) :
        // Quand SMEQuestionnaire est prêt, décommente la ligne suivante :
        // this.service = new SMEQuestionnaire();
    }

    // =========================================================================
    // fournirListeQuestionnaires — 4 scénarios
    // =========================================================================

    @Nested
    @DisplayName("fournirListeQuestionnaires")
    class FournirListeQuestionnairesTests {

        @Test
        @DisplayName("Scénario 1 — cache présent : retourne le cache sans rappeler chargerFichier")
        void fournirListeQuestionnaires_cachePresent_retourneSansRappelerChargerFichier() throws Exception {
            // GIVEN : On remplit le cache une première fois
            service.fournirListeQuestionnaires(CHEMIN_BON);

            // WHEN : Deuxième appel
            List<QuestionnaireDTO> resultat = service.fournirListeQuestionnaires(CHEMIN_BON);

            // THEN
            assertNotNull(resultat);
            assertEquals(LISTE_FICHIER_BON, resultat);
        }

        @Test
        @DisplayName("Scénario 2 — pas de cache, fichier_bon.csv OK : retourne 3 questionnaires")
        void fournirListeQuestionnaires_sansCacheFichierBon_retourne3Questionnaires() throws Exception {
            // service est déjà initialisé en MockChargerFichierOk dans setUp()
            List<QuestionnaireDTO> resultat = service.fournirListeQuestionnaires(CHEMIN_BON);
            assertEquals(3, resultat.size());
        }

        @Test
        @DisplayName("Scénario 3 — pas de cache, fichier_vide.csv : lève ListEmptyException")
        void fournirListeQuestionnaires_sansCacheFichierVide_leveListEmptyException() {
            service = new MockChargerFichierListEmptyException();
            assertThrows(ListEmptyException.class, () -> service.fournirListeQuestionnaires(CHEMIN_VIDE));
        }

        @Test
        @DisplayName("Scénario 4 — pas de cache, chargerFichier en erreur : lève ListNotCreatedException")
        void fournirListeQuestionnaires_sansCacheErreur_leveListNotCreatedException() {
            service = new MockChargerFichierFileNotFoundException();
            assertThrows(ListNotCreatedException.class, () -> service.fournirListeQuestionnaires(CHEMIN_INEXISTANT));
        }
    }

    // =========================================================================
    // chargerFichier — 6 scénarios
    // =========================================================================

    @Nested
    @DisplayName("chargerFichier")
    class ChargerFichierTests {

        @Test
        @DisplayName("Scénario 1 — fichier_bon.csv : retourne 3 questionnaires")
        void chargerFichier_fichierBon_retourne3Questionnaires() throws Exception {
            // Utilise MockChargerFichierOk par défaut
            List<QuestionnaireDTO> resultat = service.chargerFichier(CHEMIN_BON);
            assertEquals(3, resultat.size());
        }

        @Test
        @DisplayName("Scénario 2 — fichier inexistant : lève FileNotFoundException")
        void chargerFichier_cheminIntrouvable_leveFileNotFoundException() {
            service = new MockChargerFichierFileNotFoundException();
            assertThrows(FileNotFoundException.class, () -> service.chargerFichier(CHEMIN_INEXISTANT));
        }

        @Test
        @DisplayName("Scénario 3 — fichier_non_droits.csv : lève FileNotReadableException")
        void chargerFichier_fichierSansDroits_leveFileNotReadableException() {
            service = new MockChargerFichierFileNotReadableException();
            assertThrows(FileNotReadableException.class, () -> service.chargerFichier(CHEMIN_NON_DROITS));
        }

        @Test
        @DisplayName("Scénario 4 — parsing impossible : lève FileNotLoadedException")
        void chargerFichier_fichierNonChargeable_leveFileNotLoadedException() {
            service = new MockChargerFichierFileNotLoadedException();
            assertThrows(FileNotLoadedException.class, () -> service.chargerFichier(CHEMIN_BON));
        }

        @Test
        @DisplayName("Scénario 5 — construction des DTO impossible : lève ListNotCreatedException")
        void chargerFichier_listeNonCreable_leveListNotCreatedException() {
            service = new MockChargerFichierListNotCreatedException();
            assertThrows(ListNotCreatedException.class, () -> service.chargerFichier(CHEMIN_BON));
        }

        @Test
        @DisplayName("Scénario 6 — fichier_vide.csv : lève ListEmptyException")
        void chargerFichier_fichierVide_leveListEmptyException() {
            service = new MockChargerFichierListEmptyException();
            assertThrows(ListEmptyException.class, () -> service.chargerFichier(CHEMIN_VIDE));
        }
    }
}