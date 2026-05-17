package cm.uny.notes.service;

import cm.uny.notes.dao.EtudiantDAO;
import cm.uny.notes.dao.NoteDAO;
import cm.uny.notes.model.Etudiant;
import cm.uny.notes.model.Note;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service d'import/export Excel pour les notes et listes d'étudiants.
 * Utilise Apache POI (format .xlsx).
 */
public class ServiceExcel {

    private static final Logger LOGGER = Logger.getLogger(ServiceExcel.class.getName());
    private final EtudiantDAO etudiantDAO = new EtudiantDAO();
    private final NoteDAO noteDAO = new NoteDAO();

    /**
     * Exporte la liste des étudiants vers un fichier Excel.
     *
     * @param etudiants    liste des étudiants à exporter
     * @param cheminFichier chemin du fichier .xlsx de sortie
     */
    public void exporterEtudiants(List<Etudiant> etudiants, String cheminFichier) {
        try (Workbook classeur = new XSSFWorkbook()) {
            Sheet feuille = classeur.createSheet("Étudiants");
            CellStyle styleEntete = creerStyleEntete(classeur);

            // En-têtes
            Row entete = feuille.createRow(0);
            String[] cols = {"Matricule", "Nom", "Prénom", "Date Naissance",
                             "Sexe", "Email", "Téléphone", "Filière", "Année"};
            for (int i = 0; i < cols.length; i++) {
                Cell cell = entete.createCell(i);
                cell.setCellValue(cols[i]);
                cell.setCellStyle(styleEntete);
            }

            // Données
            int numLigne = 1;
            for (Etudiant e : etudiants) {
                Row ligne = feuille.createRow(numLigne++);
                ligne.createCell(0).setCellValue(e.getMatricule());
                ligne.createCell(1).setCellValue(e.getNom());
                ligne.createCell(2).setCellValue(e.getPrenom());
                ligne.createCell(3).setCellValue(e.getDateNaissance() != null ? e.getDateNaissance() : "");
                ligne.createCell(4).setCellValue(e.getSexe() != null ? e.getSexe() : "");
                ligne.createCell(5).setCellValue(e.getEmail() != null ? e.getEmail() : "");
                ligne.createCell(6).setCellValue(e.getTelephone() != null ? e.getTelephone() : "");
                ligne.createCell(7).setCellValue(e.getFiliereLibelle() != null ? e.getFiliereLibelle() : "");
                ligne.createCell(8).setCellValue(e.getAnneeEtude());
            }

            // Ajuster largeurs
            for (int i = 0; i < cols.length; i++) feuille.autoSizeColumn(i);

            try (FileOutputStream sortie = new FileOutputStream(cheminFichier)) {
                classeur.write(sortie);
            }
            LOGGER.info("Export Excel étudiants : " + cheminFichier);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de l'export Excel étudiants", e);
            throw new RuntimeException("Impossible d'exporter vers Excel.", e);
        }
    }

    /**
     * Exporte les notes vers un fichier Excel.
     */
    public void exporterNotes(List<Note> notes, String cheminFichier) {
        try (Workbook classeur = new XSSFWorkbook()) {
            Sheet feuille = classeur.createSheet("Notes");
            CellStyle styleEntete = creerStyleEntete(classeur);

            Row entete = feuille.createRow(0);
            String[] cols = {"Matricule", "Étudiant", "Matière", "Semestre", "CC", "Examen", "Finale", "Mention"};
            for (int i = 0; i < cols.length; i++) {
                Cell cell = entete.createCell(i);
                cell.setCellValue(cols[i]);
                cell.setCellStyle(styleEntete);
            }

            int numLigne = 1;
            for (Note n : notes) {
                Row ligne = feuille.createRow(numLigne++);
                ligne.createCell(0).setCellValue(n.getEtudiantMatricule() != null ? n.getEtudiantMatricule() : "");
                ligne.createCell(1).setCellValue(n.getEtudiantNom() != null ? n.getEtudiantNom() : "");
                ligne.createCell(2).setCellValue(n.getMatiereIntitule() != null ? n.getMatiereIntitule() : "");
                ligne.createCell(3).setCellValue(n.getSemestreLibelle() != null ? n.getSemestreLibelle() : "");
                ligne.createCell(4).setCellValue(n.getNoteCC() != null ? n.getNoteCC() : 0);
                ligne.createCell(5).setCellValue(n.getNoteExam() != null ? n.getNoteExam() : 0);
                ligne.createCell(6).setCellValue(n.getNoteFinale() != null ? n.getNoteFinale() : 0);
                ligne.createCell(7).setCellValue(n.getMention() != null ? n.getMention() : "");
            }

            for (int i = 0; i < cols.length; i++) feuille.autoSizeColumn(i);

            try (FileOutputStream sortie = new FileOutputStream(cheminFichier)) {
                classeur.write(sortie);
            }
            LOGGER.info("Export Excel notes : " + cheminFichier);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de l'export Excel notes", e);
            throw new RuntimeException("Impossible d'exporter les notes vers Excel.", e);
        }
    }

    /**
     * Importe des étudiants depuis un fichier Excel (.xlsx).
     * Format attendu : Matricule | Nom | Prénom | Date | Sexe | Email | Téléphone | FiliereId | Année
     */
    public List<Etudiant> importerEtudiants(String cheminFichier) {
        List<Etudiant> etudiants = new ArrayList<>();
        try (Workbook classeur = new XSSFWorkbook(new FileInputStream(cheminFichier))) {
            Sheet feuille = classeur.getSheetAt(0);
            Iterator<Row> iterateur = feuille.iterator();
            if (iterateur.hasNext()) iterateur.next(); // Ignorer l'en-tête

            while (iterateur.hasNext()) {
                Row ligne = iterateur.next();
                Etudiant e = new Etudiant();
                e.setMatricule(getCellValue(ligne, 0));
                e.setNom(getCellValue(ligne, 1));
                e.setPrenom(getCellValue(ligne, 2));
                e.setDateNaissance(getCellValue(ligne, 3));
                e.setSexe(getCellValue(ligne, 4));
                e.setEmail(getCellValue(ligne, 5));
                e.setTelephone(getCellValue(ligne, 6));
                try { e.setFiliereId(Integer.parseInt(getCellValue(ligne, 7))); }
                catch (NumberFormatException ex) { e.setFiliereId(1); }
                try { e.setAnneeEtude(Integer.parseInt(getCellValue(ligne, 8))); }
                catch (NumberFormatException ex) { e.setAnneeEtude(1); }
                if (e.getMatricule() != null && !e.getMatricule().isBlank()) {
                    etudiants.add(e);
                }
            }
            LOGGER.info(etudiants.size() + " étudiants importés depuis " + cheminFichier);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de l'import Excel", e);
            throw new RuntimeException("Impossible d'importer depuis Excel.", e);
        }
        return etudiants;
    }

    private CellStyle creerStyleEntete(Workbook classeur) {
        CellStyle style = classeur.createCellStyle();
        Font police = classeur.createFont();
        police.setBold(true);
        police.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(police);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBottomBorderColor(IndexedColors.LIGHT_BLUE.getIndex());
        return style;
    }

    private String getCellValue(Row ligne, int index) {
        Cell cell = ligne.getCell(index);
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default      -> "";
        };
    }
}
