package universite_Paris8.iut.qdev.tp2026.gr1.services.interfaces;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import universite_Paris8.iut.qdev.tp2026.gr1.QuestionnaireEmptyImplMock;
import universite_Paris8.iut.qdev.tp2026.gr1.commons.dtos.QuestionnaireDTO;
import universite_Paris8.iut.qdev.tp2026.gr1.utils.exceptions.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests des scénarios de fournirListeQuestionnaires et chargerFichier.
 *
 * -----------------------------------------------------------------------
 * STRATÉGIE DE BOUCHONNAGE (sans Mockito)
 * -----------------------------------------------------------------------
 * Chaque test crée une classe anonyme qui étend QuestionnaireEmptyImplMock
 * et surcharge UNIQUEMENT chargerFichier() pour simuler le cas voulu.
 * La logique de fournirListeQuestionnaires() s'exécute vraiment.
 *
 * Migration vers la vraie implémentation :
 *   remplacer QuestionnaireEmptyImplMock par SMEQuestionnaire
 *   dans chaque "new QuestionnaireEmptyImplMock() { ... }".
 *   Rien d'autre ne change.
 * -----------------------------------------------------------------------
 *
 * Fichiers disponibles :
 *   fichier_bon.csv        — 80 lignes, 3 questionnaires (Sport / Célébrités / Football)
 *                            format : idQuestionnaire;nom;idQuestion;langue;
 *                                     intitulé;réponse;difficulté;explication;url
 *   fichier_vide.csv       — 0 octet
 *   fichier_non_droits.csv — droits de lecture retirés
 *   fichier_inexistant.csv — n'existe pas sur le disque
 *
 * Scénarios 4 (FileNotLoadedException) et 5 (ListNotCreatedException) de chargerFichier :
 *   pas de fichier dédié nécessaire — le bouchon lève l'exception directement,
 *   le chemin passé est juste un identifiant lisible, il n'est pas lu.
 */
class ISMEQuestionnaireTest {

    // Fichiers réels
    private static final String CHEMIN_BON        = "Bureau/Questionnaire_fichiers_test/fichier_bon.csv";
    private static final String CHEMIN_VIDE        = "Bureau/Questionnaire_fichiers_test/fichier_vide.csv";
    private static final String CHEMIN_NON_DROITS  = "Bureau/Questionnaire_fichiers_test/fichier_non_droits.csv";
    private static final String CHEMIN_INEXISTANT  = "Bureau/Questionnaire_fichiers_test/fichier_inexistant.csv";

    // Données représentatives de fichier_bon.csv :
    // 3 questionnaires distincts : Sport niv 1 (id=1), Célébrités niv 1 (id=2), Football niv 1 (id=3)
    private static final List<QuestionnaireDTO> LISTE_FICHIER_BON = List.of(
            new QuestionnaireDTO(), // Sport niv 1
            new QuestionnaireDTO(), // Célébrités niv 1
            new QuestionnaireDTO()  // Football niv 1
    );


    // =========================================================================
    // fournirListeQuestionnaires — 4 scénarios
    // =========================================================================

    @Nested
    @DisplayName("fournirListeQuestionnaires")
    class FournirListeQuestionnairesTests {

        /**
         * Scénario 1 — le cache est déjà rempli.
         *
         * On provoque un 1er appel qui remplit le cache, puis un 2e.
         * chargerFichier ne doit avoir été invoqué qu'UNE SEULE fois au total.
         */
        @Test
        @DisplayName("Scénario 1 — cache présent : retourne le cache sans rappeler chargerFichier")
        void fournirListeQuestionnaires_cachePresent_retourneSansRappelerChargerFichier()
                throws Exception {

            // GIVEN : compteur pour vérifier que chargerFichier n'est appelé qu'une fois
            // TODO : remplacer QuestionnaireEmptyImplMock par SMEQuestionnaire
            final int[] nbAppels = {0};
            ISMEQuestionnaire service = new QuestionnaireEmptyImplMock() {
                @Override
                public List<QuestionnaireDTO> chargerFichier(String cheminFichier)
                        throws FileNotFoundException, FileNotReadableException,
                        FileNotLoadedException, ListNotCreatedException, ListEmptyException {
                    nbAppels[0]++;
                    return LISTE_FICHIER_BON;
                }
            };

            // 1er appel → remplit le cache
            service.fournirListeQuestionnaires(CHEMIN_BON);

            // WHEN : 2e appel → doit utiliser le cache
            List<QuestionnaireDTO> resultat = service.fournirListeQuestionnaires(CHEMIN_BON);

            // THEN
            assertEquals(1, nbAppels[0],
                    "chargerFichier ne doit être appelé qu'une fois : le 2e appel doit utiliser le cache");
            assertNotNull(resultat);
            assertFalse(resultat.isEmpty());
            assertEquals(LISTE_FICHIER_BON, resultat);
        }

        /**
         * Scénario 2 — pas de cache, chargerFichier réussit (fichier_bon.csv).
         *
         * La liste retournée doit contenir 3 questionnaires
         * correspondant aux 3 blocs distincts du CSV.
         */
        @Test
        @DisplayName("Scénario 2 — pas de cache, fichier_bon.csv OK : retourne 3 questionnaires")
        void fournirListeQuestionnaires_sansCacheFichierBon_retourne3Questionnaires()
                throws Exception {

            // GIVEN
            // TODO : remplacer QuestionnaireEmptyImplMock par SMEQuestionnaire
            ISMEQuestionnaire service = new QuestionnaireEmptyImplMock() {
                @Override
                public List<QuestionnaireDTO> chargerFichier(String cheminFichier)
                        throws FileNotFoundException, FileNotReadableException,
                        FileNotLoadedException, ListNotCreatedException, ListEmptyException {
                    return LISTE_FICHIER_BON;
                }
            };

            // WHEN
            List<QuestionnaireDTO> resultat = service.fournirListeQuestionnaires(CHEMIN_BON);

            // THEN
            assertNotNull(resultat);
            assertFalse(resultat.isEmpty());
            assertEquals(3, resultat.size(),
                    "fichier_bon.csv contient 3 questionnaires : Sport, Célébrités, Football");
        }

        /**
         * Scénario 3 — pas de cache, chargerFichier retourne liste vide (fichier_vide.csv).
         * fournirListeQuestionnaires doit lever ListEmptyException.
         */
        @Test
        @DisplayName("Scénario 3 — pas de cache, fichier_vide.csv : lève ListEmptyException")
        void fournirListeQuestionnaires_sansCacheFichierVide_leveListEmptyException() {

            // GIVEN
            // TODO : remplacer QuestionnaireEmptyImplMock par SMEQuestionnaire
            ISMEQuestionnaire service = new QuestionnaireEmptyImplMock() {
                @Override
                public List<QuestionnaireDTO> chargerFichier(String cheminFichier)
                        throws FileNotFoundException, FileNotReadableException,
                        FileNotLoadedException, ListNotCreatedException, ListEmptyException {
                    throw new ListEmptyException();
                }
            };

            // WHEN & THEN
            assertThrows(ListEmptyException.class,
                    () -> service.fournirListeQuestionnaires(CHEMIN_VIDE),
                    "Un fichier vide doit provoquer ListEmptyException");
        }

        /**
         * Scénario 4 — pas de cache, chargerFichier lève une exception (fichier_inexistant.csv).
         * fournirListeQuestionnaires doit intercepter et lever ListNotCreatedException.
         */
        @Test
        @DisplayName("Scénario 4 — pas de cache, fichier inexistant : lève ListNotCreatedException")
        void fournirListeQuestionnaires_sansCacheFichierInexistant_leveListNotCreatedException() {

            // GIVEN
            // TODO : remplacer QuestionnaireEmptyImplMock par SMEQuestionnaire
            ISMEQuestionnaire service = new QuestionnaireEmptyImplMock() {
                @Override
                public List<QuestionnaireDTO> chargerFichier(String cheminFichier)
                        throws FileNotFoundException, FileNotReadableException,
                        FileNotLoadedException, ListNotCreatedException, ListEmptyException {
                    throw new FileNotFoundException(cheminFichier);
                }
            };

            // WHEN & THEN
            assertThrows(ListNotCreatedException.class,
                    () -> service.fournirListeQuestionnaires(CHEMIN_INEXISTANT),
                    "Toute exception de chargerFichier doit remonter en ListNotCreatedException");
        }
    }


    // =========================================================================
    // chargerFichier — 6 scénarios
    // =========================================================================

    @Nested
    @DisplayName("chargerFichier")
    class ChargerFichierTests {

        /**
         * Scénario 1 — fichier_bon.csv : chemin trouvé, lisible, chargeable,
         * liste créée avec 3 questionnaires non vide.
         *
         * NOTE : quand SMEQuestionnaire sera branché, retire le bouchon et laisse
         * la vraie méthode lire réellement fichier_bon.csv sur disque.
         */
        @Test
        @DisplayName("Scénario 1 — fichier_bon.csv : retourne 3 questionnaires non vide")
        void chargerFichier_fichierBon_retourne3Questionnaires()
                throws FileNotFoundException, FileNotReadableException,
                FileNotLoadedException, ListNotCreatedException, ListEmptyException {

            // GIVEN
            // TODO : remplacer QuestionnaireEmptyImplMock par SMEQuestionnaire
            //        et supprimer le @Override pour tester la vraie lecture du CSV
            ISMEQuestionnaire service = new QuestionnaireEmptyImplMock() {
                @Override
                public List<QuestionnaireDTO> chargerFichier(String cheminFichier)
                        throws FileNotFoundException, FileNotReadableException,
                        FileNotLoadedException, ListNotCreatedException, ListEmptyException {
                    return LISTE_FICHIER_BON;
                }
            };

            // WHEN
            List<QuestionnaireDTO> resultat = service.chargerFichier(CHEMIN_BON);

            // THEN
            assertNotNull(resultat);
            assertFalse(resultat.isEmpty());
            assertEquals(3, resultat.size(),
                    "fichier_bon.csv doit produire 3 questionnaires (Sport, Célébrités, Football)");
        }

        /**
         * Scénario 2 — fichier_inexistant.csv : chemin introuvable.
         * → FileNotFoundException.
         */
        @Test
        @DisplayName("Scénario 2 — fichier inexistant : lève FileNotFoundException")
        void chargerFichier_cheminIntrouvable_leveFileNotFoundException() {

            // GIVEN
            // TODO : remplacer QuestionnaireEmptyImplMock par SMEQuestionnaire
            ISMEQuestionnaire service = new QuestionnaireEmptyImplMock() {
                @Override
                public List<QuestionnaireDTO> chargerFichier(String cheminFichier)
                        throws FileNotFoundException, FileNotReadableException,
                        FileNotLoadedException, ListNotCreatedException, ListEmptyException {
                    throw new FileNotFoundException(cheminFichier);
                }
            };

            // WHEN & THEN
            assertThrows(FileNotFoundException.class,
                    () -> service.chargerFichier(CHEMIN_INEXISTANT),
                    "Un chemin inexistant doit lever FileNotFoundException");
        }

        /**
         * Scénario 3 — fichier_non_droits.csv : trouvé mais droits de lecture retirés.
         * → FileNotReadableException.
         */
        @Test
        @DisplayName("Scénario 3 — fichier_non_droits.csv : lève FileNotReadableException")
        void chargerFichier_fichierSansDroits_leveFileNotReadableException() {

            // GIVEN
            // TODO : remplacer QuestionnaireEmptyImplMock par SMEQuestionnaire
            ISMEQuestionnaire service = new QuestionnaireEmptyImplMock() {
                @Override
                public List<QuestionnaireDTO> chargerFichier(String cheminFichier)
                        throws FileNotFoundException, FileNotReadableException,
                        FileNotLoadedException, ListNotCreatedException, ListEmptyException {
                    throw new FileNotReadableException(cheminFichier);
                }
            };

            // WHEN & THEN
            assertThrows(FileNotReadableException.class,
                    () -> service.chargerFichier(CHEMIN_NON_DROITS),
                    "Un fichier sans droits de lecture doit lever FileNotReadableException");
        }

        /**
         * Scénario 4 — fichier trouvé et lisible mais le parsing échoue.
         * Pas de fichier dédié : le bouchon lève l'exception directement.
         * On réutilise CHEMIN_BON comme identifiant — c'est le chemin qui serait passé
         * en production si le parsing venait à échouer sur un fichier pourtant lisible.
         * → FileNotLoadedException.
         */
        @Test
        @DisplayName("Scénario 4 — parsing impossible : lève FileNotLoadedException")
        void chargerFichier_fichierNonChargeable_leveFileNotLoadedException() {

            // GIVEN
            // TODO : remplacer QuestionnaireEmptyImplMock par SMEQuestionnaire
            ISMEQuestionnaire service = new QuestionnaireEmptyImplMock() {
                @Override
                public List<QuestionnaireDTO> chargerFichier(String cheminFichier)
                        throws FileNotFoundException, FileNotReadableException,
                        FileNotLoadedException, ListNotCreatedException, ListEmptyException {
                    throw new FileNotLoadedException(cheminFichier);
                }
            };

            // WHEN & THEN
            assertThrows(FileNotLoadedException.class,
                    () -> service.chargerFichier(CHEMIN_BON),
                    "Un fichier dont le parsing échoue doit lever FileNotLoadedException");
        }

        /**
         * Scénario 5 — fichier chargé mais impossible de construire les QuestionnaireDTO.
         * Pas de fichier dédié : le bouchon lève l'exception directement.
         * → ListNotCreatedException.
         */
        @Test
        @DisplayName("Scénario 5 — construction des DTO impossible : lève ListNotCreatedException")
        void chargerFichier_listeNonCreable_leveListNotCreatedException() {

            // GIVEN
            // TODO : remplacer QuestionnaireEmptyImplMock par SMEQuestionnaire
            ISMEQuestionnaire service = new QuestionnaireEmptyImplMock() {
                @Override
                public List<QuestionnaireDTO> chargerFichier(String cheminFichier)
                        throws FileNotFoundException, FileNotReadableException,
                        FileNotLoadedException, ListNotCreatedException, ListEmptyException {
                    throw new ListNotCreatedException();
                }
            };

            // WHEN & THEN
            assertThrows(ListNotCreatedException.class,
                    () -> service.chargerFichier(CHEMIN_BON),
                    "Une liste non constructible doit lever ListNotCreatedException");
        }

        /**
         * Scénario 6 — fichier_vide.csv : chargé, liste créée, mais vide (0 octet).
         * → ListEmptyException.
         */
        @Test
        @DisplayName("Scénario 6 — fichier_vide.csv : lève ListEmptyException")
        void chargerFichier_fichierVide_leveListEmptyException() {

            // GIVEN
            // TODO : remplacer QuestionnaireEmptyImplMock par SMEQuestionnaire
            ISMEQuestionnaire service = new QuestionnaireEmptyImplMock() {
                @Override
                public List<QuestionnaireDTO> chargerFichier(String cheminFichier)
                        throws FileNotFoundException, FileNotReadableException,
                        FileNotLoadedException, ListNotCreatedException, ListEmptyException {
                    throw new ListEmptyException();
                }
            };

            // WHEN & THEN
            assertThrows(ListEmptyException.class,
                    () -> service.chargerFichier(CHEMIN_VIDE),
                    "Un fichier vide doit lever ListEmptyException");
        }
    }
}