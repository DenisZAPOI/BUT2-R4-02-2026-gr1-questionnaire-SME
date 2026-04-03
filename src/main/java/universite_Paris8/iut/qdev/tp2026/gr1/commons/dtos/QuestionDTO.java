package universite_Paris8.iut.qdev.tp2026.gr1.commons.dtos;

import java.util.Objects;

/**
 * DTO représentant une Question dans le SME Questionnaire.
 */
public class QuestionDTO {

    private int idQuestionnaire;
    private int idQuestion;
    private String intitule;
    private String bonneReponse;
    private int difficulte;
    private ThemeQuestionDTO theme;
    private String explication;
    private String langue;
    private String reference;

    // ── Constructeurs ────────────────────────────────────────────────────────

    public QuestionDTO() {}

    public QuestionDTO(int idQuestionnaire, int idQuestion, String intitule,
                       String bonneReponse, int difficulte, ThemeQuestionDTO theme,
                       String explication, String langue, String reference) {
        this.idQuestionnaire = idQuestionnaire;
        this.idQuestion      = idQuestion;
        this.intitule        = intitule;
        this.bonneReponse    = bonneReponse;
        this.difficulte      = difficulte;
        this.theme           = theme;
        this.explication     = explication;
        this.langue          = langue;
        this.reference       = reference;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getIdQuestionnaire() { return idQuestionnaire; }
    public void setIdQuestionnaire(int idQuestionnaire) { this.idQuestionnaire = idQuestionnaire; }

    public int getIdQuestion() { return idQuestion; }
    public void setIdQuestion(int idQuestion) { this.idQuestion = idQuestion; }

    public String getIntitule() { return intitule; }
    public void setIntitule(String intitule) { this.intitule = intitule; }

    public String getBonneReponse() { return bonneReponse; }
    public void setBonneReponse(String bonneReponse) { this.bonneReponse = bonneReponse; }

    public int getValeur() { return difficulte; }
    public void setValeur(int difficulte) { this.difficulte = difficulte; }

    public ThemeQuestionDTO getTheme() { return theme; }
    public void setTheme(ThemeQuestionDTO theme) { this.theme = theme; }

    public String getExplication() { return explication; }
    public void setExplication(String explication) { this.explication = explication; }

    public String getLangue() { return langue; }
    public void setLangue(String langue) { this.langue = langue; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    // ── toString ─────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "QuestionDTO{" +
                "idQuestionnaire=" + idQuestionnaire +
                ", idQuestion=" + idQuestion +
                ", intitule='" + intitule + '\'' +
                ", bonneReponse='" + bonneReponse + '\'' +
                ", difficulte=" + difficulte +
                ", theme=" + theme +
                ", explication='" + explication + '\'' +
                ", langue='" + langue + '\'' +
                ", reference='" + reference + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        QuestionDTO that = (QuestionDTO) o;
        return Objects.equals(getIntitule(), that.getIntitule()) && Objects.equals(getLangue(), that.getLangue());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIntitule(), getLangue());
    }
}