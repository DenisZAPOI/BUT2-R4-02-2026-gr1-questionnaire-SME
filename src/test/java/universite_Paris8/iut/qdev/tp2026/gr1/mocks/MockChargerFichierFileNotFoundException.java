package universite_Paris8.iut.qdev.tp2026.gr1.mocks;

import universite_Paris8.iut.qdev.tp2026.gr1.services.interfaces.QuestionnaireEmptyImplMock;
import universite_Paris8.iut.qdev.tp2026.gr1.commons.dtos.QuestionnaireDTO;
import universite_Paris8.iut.qdev.tp2026.gr1.utils.exceptions.*;

import java.util.List;

/**
 * Simule un chargerFichier sur un fichier introuvable.
 * Correspond à fichier_inexistant.csv.
 */
public class MockChargerFichierFileNotFoundException extends QuestionnaireEmptyImplMock {

    @Override
    public List<QuestionnaireDTO> chargerFichier(String cheminFichier)
            throws FileNotFoundException, FileNotReadableException,
                   FileNotLoadedException, ListNotCreatedException, ListEmptyException {
        throw new FileNotFoundException(cheminFichier);
    }
}
