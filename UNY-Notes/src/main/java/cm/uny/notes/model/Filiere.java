package cm.uny.notes.model;

/**
 * Modèle représentant une filière universitaire.
 * Exemple : Informatique - Licence, Mathématiques - Master
 */
public class Filiere {

    public enum Niveau { LICENCE, MASTER, DOCTORAT }

    private int id;
    private String code;
    private String libelle;
    private Niveau niveau;

    public Filiere() {}

    public Filiere(int id, String code, String libelle, Niveau niveau) {
        this.id = id;
        this.code = code;
        this.libelle = libelle;
        this.niveau = niveau;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public Niveau getNiveau() { return niveau; }
    public void setNiveau(Niveau niveau) { this.niveau = niveau; }

    public String getLibelleComplet() {
        return libelle + " – " + niveau.name();
    }

    @Override
    public String toString() { return getLibelleComplet(); }
}
