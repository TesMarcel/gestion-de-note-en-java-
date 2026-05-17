package cm.uny.notes.model;

/**
 * Modèle représentant une note d'étudiant.
 * Contient la note de contrôle continu, l'examen final et la note calculée.
 */
public class Note {

    private int id;
    private int etudiantId;
    private String etudiantNom;
    private String etudiantMatricule;
    private int matiereId;
    private String matiereIntitule;
    private int semestreId;
    private String semestreLibelle;
    private Double noteCC;      // Contrôle continu (max 20)
    private Double noteTP;      // Travaux Pratiques (max 20)
    private Double noteExam;    // Examen final (max 20)
    private Double noteRattrapage; // Note de rattrapage
    private Double noteFinale;  // Calculée : CC*40% + Exam*60%
    private String mention;     // Très Bien / Bien / Assez Bien / Passable / Échec
    private String saisierLe;

    public Note() {}

    public Note(int etudiantId, int matiereId, int semestreId,
                Double noteCC, Double noteTP, Double noteExam) {
        this.etudiantId = etudiantId;
        this.matiereId = matiereId;
        this.semestreId = semestreId;
        this.noteCC = noteCC;
        this.noteTP = noteTP;
        this.noteExam = noteExam;
        calculerNoteFinale();
    }

    /**
     * Calcule automatiquement la note finale : CC (40%) + Examen (60%)
     * Si une note de rattrapage existe, elle peut remplacer la note d'examen (si supérieure).
     */
    public void calculerNoteFinale() {
        Double examUtilise = noteExam;
        if (noteRattrapage != null) {
            if (examUtilise == null || noteRattrapage > examUtilise) {
                examUtilise = noteRattrapage;
            }
        }

        if (noteCC != null && examUtilise != null) {
            // Si TP existe, on pourrait l'intégrer, mais ici on reste sur la formule standard
            // ou on peut faire (CC+TP)/2 si souhaité. Pour l'instant on garde la logique DB.
            noteFinale = Math.round((noteCC * 0.4 + examUtilise * 0.6) * 100.0) / 100.0;
            mention = calculerMention(noteFinale);
        } else if (examUtilise != null) {
            noteFinale = examUtilise;
            mention = calculerMention(noteFinale);
        }
    }

    private String calculerMention(double note) {
        if (note >= 16) return "Très Bien";
        if (note >= 14) return "Bien";
        if (note >= 12) return "Assez Bien";
        if (note >= 10) return "Passable";
        return "Échec";
    }

    // ── Getters / Setters ────────────────────────────────────────
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEtudiantId() { return etudiantId; }
    public void setEtudiantId(int etudiantId) { this.etudiantId = etudiantId; }

    public String getEtudiantNom() { return etudiantNom; }
    public void setEtudiantNom(String etudiantNom) { this.etudiantNom = etudiantNom; }

    public String getEtudiantMatricule() { return etudiantMatricule; }
    public void setEtudiantMatricule(String etudiantMatricule) { this.etudiantMatricule = etudiantMatricule; }

    public int getMatiereId() { return matiereId; }
    public void setMatiereId(int matiereId) { this.matiereId = matiereId; }

    public String getMatiereIntitule() { return matiereIntitule; }
    public void setMatiereIntitule(String matiereIntitule) { this.matiereIntitule = matiereIntitule; }

    public int getSemestreId() { return semestreId; }
    public void setSemestreId(int semestreId) { this.semestreId = semestreId; }

    public String getSemestreLibelle() { return semestreLibelle; }
    public void setSemestreLibelle(String semestreLibelle) { this.semestreLibelle = semestreLibelle; }

    public Double getNoteCC() { return noteCC; }
    public void setNoteCC(Double noteCC) { this.noteCC = noteCC; calculerNoteFinale(); }

    public Double getNoteTP() { return noteTP; }
    public void setNoteTP(Double noteTP) { this.noteTP = noteTP; calculerNoteFinale(); }

    public Double getNoteExam() { return noteExam; }
    public void setNoteExam(Double noteExam) { this.noteExam = noteExam; calculerNoteFinale(); }

    public Double getNoteRattrapage() { return noteRattrapage; }
    public void setNoteRattrapage(Double noteRattrapage) { this.noteRattrapage = noteRattrapage; calculerNoteFinale(); }

    public Double getNoteFinale() { return noteFinale; }
    public void setNoteFinale(Double noteFinale) { this.noteFinale = noteFinale; }

    public String getMention() { return mention; }
    public void setMention(String mention) { this.mention = mention; }

    public String getSaisierLe() { return saisierLe; }
    public void setSaisierLe(String saisierLe) { this.saisierLe = saisierLe; }

    public boolean estValide() { return noteFinale != null && noteFinale >= 10.0; }
}
