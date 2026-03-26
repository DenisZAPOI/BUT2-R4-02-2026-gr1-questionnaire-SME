package universite_Paris8.iut.qdev.tp2026.gr1.mocks;
import universite_Paris8.iut.qdev.tp2026.gr1.commons.dtos.QuestionnaireDTO;
import universite_Paris8.iut.qdev.tp2026.gr1.services.interfaces.QuestionnaireEmptyImplMock;
import universite_Paris8.iut.qdev.tp2026.gr1.utils.exceptions.*;

import java.util.List;

/**
 * Simule un chargerFichier qui réussit et retourne une liste non vide.
 * Correspond à fichier_bon.csv (3 questionnaires : Sport, Célébrités, Football).
 */
public class MockChargerFichierOk extends QuestionnaireEmptyImplMock {

    private final List<QuestionnaireDTO> liste;

    public MockChargerFichierOk(List<QuestionnaireDTO> liste) {
        this.liste = liste;
    }

    @Override
    public List<QuestionnaireDTO> chargerFichier(String cheminFichier)
            throws FileNotFoundException, FileNotReadableException,
                   FileNotLoadedException, ListNotCreatedException, ListEmptyException {
        return liste;
    }
}
