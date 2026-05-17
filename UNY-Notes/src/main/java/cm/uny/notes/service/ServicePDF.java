package cm.uny.notes.service;

import cm.uny.notes.model.Etudiant;
import cm.uny.notes.model.Note;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service de génération des bulletins de notes en PDF.
 * Utilise la bibliothèque iText 5.
 */
public class ServicePDF {

    private static final Logger LOGGER = Logger.getLogger(ServicePDF.class.getName());

    // Couleurs UY1
    private static final BaseColor BLEU_CIEL = new BaseColor(0, 180, 216);
    private static final BaseColor NOIR_MAT  = new BaseColor(13, 13, 13);
    private static final BaseColor GRIS_CLAIR = new BaseColor(240, 240, 240);

    private static final Font POLICE_TITRE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BLEU_CIEL);
    private static final Font POLICE_EN_TETE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.WHITE);
    private static final Font POLICE_CORPS = FontFactory.getFont(FontFactory.HELVETICA, 10, NOIR_MAT);
    private static final Font POLICE_GRAS = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, NOIR_MAT);

    /**
     * Génère le bulletin de notes d'un étudiant pour un semestre donné.
     *
     * @param etudiant  l'étudiant concerné
     * @param notes     la liste de ses notes
     * @param semestre  libellé du semestre
     * @param cheminFichier  chemin de sauvegarde du PDF
     */
    public void genererBulletin(Etudiant etudiant, List<Note> notes,
                                 String semestre, String cheminFichier) {
        try {
            Document doc = new Document(PageSize.A4, 40, 40, 60, 60);
            PdfWriter.getInstance(doc, new FileOutputStream(cheminFichier));
            doc.open();

            // ── En-tête université ─────────────────────────────────────
            ajouterEnTete(doc, semestre);

            // ── Informations étudiant ──────────────────────────────────
            ajouterInfosEtudiant(doc, etudiant);

            // ── Tableau des notes ──────────────────────────────────────
            ajouterTableauNotes(doc, notes);

            // ── Récapitulatif ──────────────────────────────────────────
            ServiceNotes serviceNotes = new ServiceNotes();
            double moyenne = serviceNotes.calculerMoyenne(notes);
            String mention = serviceNotes.calculerMention(moyenne);
            boolean admis = serviceNotes.estAdmis(moyenne);
            ajouterRecapitulatif(doc, moyenne, mention, admis);

            // ── Pied de page ───────────────────────────────────────────
            ajouterPiedDePage(doc);

            doc.close();
            LOGGER.info("Bulletin généré : " + cheminFichier);
        } catch (DocumentException | IOException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la génération du bulletin PDF", e);
            throw new RuntimeException("Impossible de générer le bulletin PDF.", e);
        }
    }

    private void ajouterEnTete(Document doc, String semestre) throws DocumentException {
        // Titre principal
        Paragraph titre = new Paragraph("UNIVERSITÉ DE YAOUNDÉ I", POLICE_TITRE);
        titre.setAlignment(Element.ALIGN_CENTER);
        doc.add(titre);

        Paragraph sous = new Paragraph("Relevé de Notes Officiel", FontFactory.getFont(FontFactory.HELVETICA, 11, BaseColor.DARK_GRAY));
        sous.setAlignment(Element.ALIGN_CENTER);
        doc.add(sous);

        Paragraph sem = new Paragraph("Semestre : " + semestre,
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BLEU_CIEL));
        sem.setAlignment(Element.ALIGN_CENTER);
        sem.setSpacingAfter(15);
        doc.add(sem);

        // Ligne de séparation colorée
        Chunk ligne = new Chunk(new LineSeparator(2f, 100f, BLEU_CIEL, Element.ALIGN_CENTER, -2));
        doc.add(new Paragraph(ligne));
        doc.add(Chunk.NEWLINE);
    }

    private void ajouterInfosEtudiant(Document doc, Etudiant etudiant) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(15);

        ajouterCelluleInfo(table, "Nom et Prénom", etudiant.getNomComplet());
        ajouterCelluleInfo(table, "Matricule", etudiant.getMatricule());
        ajouterCelluleInfo(table, "Filière", etudiant.getFiliereLibelle() != null ? etudiant.getFiliereLibelle() : "-");
        ajouterCelluleInfo(table, "Année d'étude", etudiant.getAnneeEtude() + "ème année");

        doc.add(table);
    }

    private void ajouterCelluleInfo(PdfPTable table, String label, String valeur) {
        PdfPCell cellLabel = new PdfPCell(new Phrase(label, POLICE_GRAS));
        cellLabel.setBackgroundColor(GRIS_CLAIR);
        cellLabel.setBorderColor(BaseColor.LIGHT_GRAY);
        cellLabel.setPadding(6);
        table.addCell(cellLabel);

        PdfPCell cellVal = new PdfPCell(new Phrase(valeur != null ? valeur : "-", POLICE_CORPS));
        cellVal.setBorderColor(BaseColor.LIGHT_GRAY);
        cellVal.setPadding(6);
        table.addCell(cellVal);
    }

    private void ajouterTableauNotes(Document doc, List<Note> notes) throws DocumentException {
        PdfPTable table = new PdfPTable(new float[]{3, 1, 1, 1.5f, 1.5f});
        table.setWidthPercentage(100);
        table.setSpacingAfter(15);

        // En-têtes colonnes
        String[] entetes = {"Matière", "Note CC", "Note Exam", "Moyenne", "Mention"};
        for (String entete : entetes) {
            PdfPCell cell = new PdfPCell(new Phrase(entete, POLICE_EN_TETE));
            cell.setBackgroundColor(BLEU_CIEL);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(8);
            table.addCell(cell);
        }

        // Lignes de notes
        boolean ligneAlternee = false;
        for (Note note : notes) {
            BaseColor bg = ligneAlternee ? GRIS_CLAIR : BaseColor.WHITE;
            ajouterCelluleNote(table, note.getMatiereIntitule(), bg, Element.ALIGN_LEFT);
            ajouterCelluleNote(table, formatNote(note.getNoteCC()), bg, Element.ALIGN_CENTER);
            ajouterCelluleNote(table, formatNote(note.getNoteExam()), bg, Element.ALIGN_CENTER);
            ajouterCelluleNote(table, formatNote(note.getNoteFinale()), bg, Element.ALIGN_CENTER);
            ajouterCelluleNote(table, note.getMention() != null ? note.getMention() : "-", bg, Element.ALIGN_CENTER);
            ligneAlternee = !ligneAlternee;
        }

        doc.add(table);
    }

    private void ajouterCelluleNote(PdfPTable table, String texte, BaseColor bg, int alignement) {
        PdfPCell cell = new PdfPCell(new Phrase(texte, POLICE_CORPS));
        cell.setBackgroundColor(bg);
        cell.setHorizontalAlignment(alignement);
        cell.setPadding(6);
        cell.setBorderColor(BaseColor.LIGHT_GRAY);
        table.addCell(cell);
    }

    private void ajouterRecapitulatif(Document doc, double moyenne,
                                       String mention, boolean admis) throws DocumentException {
        PdfPTable recap = new PdfPTable(3);
        recap.setWidthPercentage(70);
        recap.setHorizontalAlignment(Element.ALIGN_CENTER);
        recap.setSpacingAfter(20);

        // Moyenne générale
        PdfPCell cellMoy = new PdfPCell(new Phrase("Moyenne Générale\n" + String.format("%.2f/20", moyenne),
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BLEU_CIEL)));
        cellMoy.setHorizontalAlignment(Element.ALIGN_CENTER);
        cellMoy.setPadding(10);
        recap.addCell(cellMoy);

        // Mention
        PdfPCell cellMen = new PdfPCell(new Phrase("Mention\n" + mention,
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, NOIR_MAT)));
        cellMen.setHorizontalAlignment(Element.ALIGN_CENTER);
        cellMen.setPadding(10);
        recap.addCell(cellMen);

        // Décision
        BaseColor couleurDec = admis ? new BaseColor(0, 150, 80) : new BaseColor(200, 40, 40);
        PdfPCell cellDec = new PdfPCell(new Phrase("Décision\n" + (admis ? "ADMIS(E)" : "NON ADMIS(E)"),
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, couleurDec)));
        cellDec.setHorizontalAlignment(Element.ALIGN_CENTER);
        cellDec.setPadding(10);
        recap.addCell(cellDec);

        doc.add(recap);
    }

    private void ajouterPiedDePage(Document doc) throws DocumentException {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm"));
        Paragraph pied = new Paragraph(
            "Document généré le " + date + " par UNY-Notes v1.0 – Université de Yaoundé I",
            FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.GRAY)
        );
        pied.setAlignment(Element.ALIGN_CENTER);
        pied.setSpacingBefore(20);
        doc.add(pied);

        // Zone signatures
        PdfPTable sigTable = new PdfPTable(2);
        sigTable.setWidthPercentage(100);
        sigTable.setSpacingBefore(30);

        PdfPCell sigChef = new PdfPCell(new Phrase("Le Chef de Département\n\n\n_____________________",
            POLICE_CORPS));
        sigChef.setHorizontalAlignment(Element.ALIGN_CENTER);
        sigChef.setBorder(Rectangle.NO_BORDER);
        sigTable.addCell(sigChef);

        PdfPCell sigDoyen = new PdfPCell(new Phrase("Le Doyen de la Faculté\n\n\n_____________________",
            POLICE_CORPS));
        sigDoyen.setHorizontalAlignment(Element.ALIGN_CENTER);
        sigDoyen.setBorder(Rectangle.NO_BORDER);
        sigTable.addCell(sigDoyen);

        doc.add(sigTable);
    }

    /**
     * Génère un Procès-Verbal (PV) de notes pour une matière.
     */
    public void genererPV(cm.uny.notes.model.Matiere matiere, List<Note> notes, String cheminFichier) {
        try {
            Document doc = new Document(PageSize.A4.rotate(), 30, 30, 50, 50); // Paysage
            PdfWriter.getInstance(doc, new FileOutputStream(cheminFichier));
            doc.open();

            // En-tête
            Paragraph univ = new Paragraph("UNIVERSITÉ DE YAOUNDÉ I", POLICE_TITRE);
            univ.setAlignment(Element.ALIGN_CENTER);
            doc.add(univ);

            Paragraph titre = new Paragraph("PROCÈS-VERBAL RÉCAPITULATIF DES NOTES", 
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, NOIR_MAT));
            titre.setAlignment(Element.ALIGN_CENTER);
            doc.add(titre);

            Paragraph infos = new Paragraph(
                String.format("Matière : [%s] %s | Crédits : %d | Enseignant : %s\nSemestre : %s",
                matiere.getCode(), matiere.getIntitule(), matiere.getCredits(), 
                matiere.getEnseignantNom() != null ? matiere.getEnseignantNom() : "Non spécifié",
                matiere.getSemestreLibelle()),
                POLICE_CORPS
            );
            infos.setAlignment(Element.ALIGN_CENTER);
            infos.setSpacingAfter(20);
            doc.add(infos);

            // Tableau PV
            PdfPTable table = new PdfPTable(new float[]{1, 3.5f, 1, 1, 1, 1, 1.2f, 1.5f});
            table.setWidthPercentage(100);

            String[] entetes = {"Matricule", "Nom et Prénom", "CC", "TP", "Exam", "Ratt.", "Moyenne", "Décision"};
            for (String h : entetes) {
                PdfPCell c = new PdfPCell(new Phrase(h, POLICE_EN_TETE));
                c.setBackgroundColor(BLEU_CIEL);
                c.setHorizontalAlignment(Element.ALIGN_CENTER);
                c.setPadding(6);
                table.addCell(c);
            }

            for (Note n : notes) {
                table.addCell(new PdfPCell(new Phrase(n.getEtudiantMatricule(), POLICE_CORPS)));
                table.addCell(new PdfPCell(new Phrase(n.getEtudiantNom(), POLICE_CORPS)));
                table.addCell(creerCelluleNoteCentree(formatNote(n.getNoteCC())));
                table.addCell(creerCelluleNoteCentree(formatNote(n.getNoteTP())));
                table.addCell(creerCelluleNoteCentree(formatNote(n.getNoteExam())));
                table.addCell(creerCelluleNoteCentree(formatNote(n.getNoteRattrapage())));
                
                PdfPCell cMoy = creerCelluleNoteCentree(formatNote(n.getNoteFinale()));
                if (n.getNoteFinale() != null && n.getNoteFinale() >= 10) cMoy.setBackgroundColor(new BaseColor(230, 255, 230));
                table.addCell(cMoy);

                String dec = (n.getNoteFinale() != null && n.getNoteFinale() >= 10) ? "VALIDÉ" : "ÉCHEC";
                PdfPCell cDec = new PdfPCell(new Phrase(dec, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9)));
                cDec.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cDec);
            }

            doc.add(table);
            
            Paragraph pied = new Paragraph("\nDocument généré le " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) 
                + " - Signature de l'enseignant : _________________________", POLICE_CORPS);
            pied.setAlignment(Element.ALIGN_RIGHT);
            doc.add(pied);

            doc.close();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur génération PV", e);
        }
    }

    private PdfPCell creerCelluleNoteCentree(String texte) {
        PdfPCell c = new PdfPCell(new Phrase(texte, POLICE_CORPS));
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setPadding(4);
        return c;
    }

    private String formatNote(Double note) {
        if (note == null) return "–";
        return String.format("%.2f", note);
    }
}

