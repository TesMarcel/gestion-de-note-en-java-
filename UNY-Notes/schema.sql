-- ================================================================
--  UNY-Notes – Schéma PostgreSQL COMPLET
--  Université de Yaoundé I
--  Moteur : PostgreSQL 14+
-- ================================================================

-- Extension pour UUID (optionnel, identifiants alternatifs)
-- CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ---------------------------------------------------------------
-- 1. TABLE DES FILIÈRES
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS filieres (
    id          SERIAL PRIMARY KEY,
    code        VARCHAR(20)  NOT NULL UNIQUE,
    libelle     VARCHAR(100) NOT NULL,
    niveau      VARCHAR(10)  NOT NULL CHECK (niveau IN ('LICENCE','MASTER','DOCTORAT')),
    actif       BOOLEAN NOT NULL DEFAULT TRUE,
    cree_le     TIMESTAMP DEFAULT NOW()
);

COMMENT ON TABLE  filieres IS 'Filières universitaires (ex: Informatique, Mathématiques)';
COMMENT ON COLUMN filieres.niveau IS 'Niveau académique : LICENCE, MASTER ou DOCTORAT';

-- ---------------------------------------------------------------
-- 2. TABLE DES SEMESTRES
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS semestres (
    id        SERIAL PRIMARY KEY,
    annee     VARCHAR(9)  NOT NULL,   -- Format : "2024-2025"
    numero    SMALLINT    NOT NULL CHECK (numero IN (1, 2)),
    actif     BOOLEAN     NOT NULL DEFAULT FALSE,
    cree_le   TIMESTAMP DEFAULT NOW(),
    UNIQUE (annee, numero)
);

COMMENT ON TABLE semestres IS 'Semestres académiques par année universitaire';

-- ---------------------------------------------------------------
-- 3. TABLE DES UTILISATEURS (admin / enseignant / étudiant)
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS utilisateurs (
    id              SERIAL PRIMARY KEY,
    nom_utilisateur VARCHAR(60)  NOT NULL UNIQUE,
    mot_de_passe    TEXT         NOT NULL,    -- Hash BCrypt
    role            VARCHAR(15)  NOT NULL CHECK (role IN ('ADMIN','ENSEIGNANT','ETUDIANT')),
    nom_complet     VARCHAR(150) NOT NULL,
    email           VARCHAR(120) UNIQUE,
    telephone       VARCHAR(20),
    actif           BOOLEAN NOT NULL DEFAULT TRUE,
    derniere_connexion TIMESTAMP,
    cree_le         TIMESTAMP DEFAULT NOW()
);

COMMENT ON TABLE  utilisateurs IS 'Comptes utilisateurs du système (admin, enseignants, étudiants)';
COMMENT ON COLUMN utilisateurs.mot_de_passe IS 'Hash BCrypt du mot de passe (jamais en clair)';

-- ---------------------------------------------------------------
-- 4. TABLE DES ÉTUDIANTS
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS etudiants (
    id              SERIAL PRIMARY KEY,
    matricule       VARCHAR(20)  NOT NULL UNIQUE,
    nom             VARCHAR(80)  NOT NULL,
    prenom          VARCHAR(120) NOT NULL,
    date_naissance  DATE,
    lieu_naissance  VARCHAR(100),
    sexe            CHAR(1) CHECK (sexe IN ('M','F')),
    email           VARCHAR(120) UNIQUE,
    telephone       VARCHAR(20),
    adresse         TEXT,
    nationalite     VARCHAR(60) DEFAULT 'Camerounaise',
    filiere_id      INTEGER NOT NULL REFERENCES filieres(id) ON DELETE RESTRICT,
    annee_etude     SMALLINT NOT NULL DEFAULT 1 CHECK (annee_etude BETWEEN 1 AND 5),
    utilisateur_id  INTEGER REFERENCES utilisateurs(id) ON DELETE SET NULL,
    statut          VARCHAR(20) NOT NULL DEFAULT 'INSCRIT'
                    CHECK (statut IN ('INSCRIT','SUSPENDU','DIPLOME','ABANDONNE')),
    photo_url       TEXT,
    inscrit_le      TIMESTAMP DEFAULT NOW(),
    mis_a_jour_le   TIMESTAMP DEFAULT NOW()
);

COMMENT ON TABLE  etudiants IS 'Étudiants inscrits à l''université';
COMMENT ON COLUMN etudiants.matricule IS 'Numéro d''identification unique de l''étudiant';
COMMENT ON COLUMN etudiants.annee_etude IS 'Année d''étude actuelle (1 à 5)';

-- ---------------------------------------------------------------
-- 5. TABLE DES ENSEIGNANTS (extension profil)
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS enseignants (
    id              SERIAL PRIMARY KEY,
    utilisateur_id  INTEGER NOT NULL UNIQUE REFERENCES utilisateurs(id) ON DELETE CASCADE,
    matricule       VARCHAR(20) UNIQUE,
    grade           VARCHAR(50),  -- Professeur, Maître de conférences, Assistant…
    specialite      VARCHAR(120),
    bureau          VARCHAR(50),
    actif           BOOLEAN NOT NULL DEFAULT TRUE
);

COMMENT ON TABLE enseignants IS 'Profil détaillé des enseignants';

-- ---------------------------------------------------------------
-- 6. TABLE DES MATIÈRES / UE
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS matieres (
    id              SERIAL PRIMARY KEY,
    code            VARCHAR(20)  NOT NULL UNIQUE,
    intitule        VARCHAR(150) NOT NULL,
    description     TEXT,
    credits         SMALLINT NOT NULL DEFAULT 3 CHECK (credits > 0),
    coefficient     NUMERIC(4,2) NOT NULL DEFAULT 1.0 CHECK (coefficient > 0),
    volume_horaire  SMALLINT,         -- Heures de cours total
    poids_cc        NUMERIC(4,2) NOT NULL DEFAULT 0.40 CHECK (poids_cc BETWEEN 0 AND 1),
    poids_exam      NUMERIC(4,2) NOT NULL DEFAULT 0.60 CHECK (poids_exam BETWEEN 0 AND 1),
    filiere_id      INTEGER NOT NULL REFERENCES filieres(id) ON DELETE RESTRICT,
    semestre_id     INTEGER NOT NULL REFERENCES semestres(id) ON DELETE RESTRICT,
    enseignant_id   INTEGER REFERENCES enseignants(id) ON DELETE SET NULL,
    actif           BOOLEAN NOT NULL DEFAULT TRUE,
    cree_le         TIMESTAMP DEFAULT NOW(),
    CONSTRAINT poids_valides CHECK (poids_cc + poids_exam = 1.0)
);

COMMENT ON TABLE  matieres IS 'Unités d''enseignement';
COMMENT ON COLUMN matieres.poids_cc   IS 'Pondération du contrôle continu (défaut 40%)';
COMMENT ON COLUMN matieres.poids_exam IS 'Pondération de l''examen final (défaut 60%)';

-- ---------------------------------------------------------------
-- 7. TABLE DES NOTES
-- ---------------------------------------------------------------
-- Migration : Ajout des colonnes pour la compatibilité
ALTER TABLE notes ADD COLUMN IF NOT EXISTS note_tp NUMERIC(5,2) CHECK (note_tp BETWEEN 0 AND 20);
ALTER TABLE notes ADD COLUMN IF NOT EXISTS note_rattrapage NUMERIC(5,2) CHECK (note_rattrapage BETWEEN 0 AND 20);

CREATE TABLE IF NOT EXISTS notes (
    id            SERIAL PRIMARY KEY,
    etudiant_id   INTEGER      NOT NULL REFERENCES etudiants(id)  ON DELETE CASCADE,
    matiere_id    INTEGER      NOT NULL REFERENCES matieres(id)   ON DELETE CASCADE,
    semestre_id   INTEGER      NOT NULL REFERENCES semestres(id)  ON DELETE RESTRICT,
    note_cc       NUMERIC(5,2) CHECK (note_cc   BETWEEN 0 AND 20),
    note_tp       NUMERIC(5,2) CHECK (note_tp   BETWEEN 0 AND 20),
    note_exam     NUMERIC(5,2) CHECK (note_exam BETWEEN 0 AND 20),
    note_rattrapage NUMERIC(5,2) CHECK (note_rattrapage BETWEEN 0 AND 20),
    note_finale   NUMERIC(5,2),
    mention       VARCHAR(20),
    valide        BOOLEAN DEFAULT FALSE,
    saisi_par     INTEGER REFERENCES utilisateurs(id) ON DELETE SET NULL,
    saisie_le     TIMESTAMP DEFAULT NOW(),
    modifie_le    TIMESTAMP DEFAULT NOW(),
    UNIQUE (etudiant_id, matiere_id, semestre_id)
);

-- Fonction pour calculer automatiquement la note finale et la mention
CREATE OR REPLACE FUNCTION fn_calculer_note_finale()
RETURNS TRIGGER AS $$
DECLARE
    v_poids_cc   NUMERIC(4,2);
    v_poids_exam NUMERIC(4,2);
    v_exam_final NUMERIC(5,2);
BEGIN
    -- Récupérer les poids de la matière
    SELECT poids_cc, poids_exam INTO v_poids_cc, v_poids_exam
    FROM matieres WHERE id = NEW.matiere_id;

    -- Détermination de la note d'examen à utiliser (rattrapage si présent et meilleur)
    v_exam_final := COALESCE(NEW.note_exam, 0);
    IF NEW.note_rattrapage IS NOT NULL AND NEW.note_rattrapage > v_exam_final THEN
        v_exam_final := NEW.note_rattrapage;
    END IF;

    -- Calcul de la note finale (Moyenne CC/TP à 40% et Examen à 60% par défaut si poids non spécifiés)
    -- Ici on suit la logique : (CC+TP)/2 * poids_cc + Exam * poids_exam
    IF (NEW.note_cc IS NOT NULL OR NEW.note_tp IS NOT NULL) AND v_exam_final IS NOT NULL THEN
        -- Si les deux CC et TP sont là, on fait la moyenne des deux pour la partie CC
        IF NEW.note_cc IS NOT NULL AND NEW.note_tp IS NOT NULL THEN
            NEW.note_finale := ROUND((((NEW.note_cc + NEW.note_tp) / 2.0) * v_poids_cc) + (v_exam_final * v_poids_exam), 2);
        ELSIF NEW.note_cc IS NOT NULL THEN
            NEW.note_finale := ROUND((NEW.note_cc * v_poids_cc) + (v_exam_final * v_poids_exam), 2);
        ELSE
            NEW.note_finale := ROUND((NEW.note_tp * v_poids_cc) + (v_exam_final * v_poids_exam), 2);
        END IF;
    ELSIF v_exam_final IS NOT NULL THEN
        NEW.note_finale := ROUND(v_exam_final, 2);
    ELSE
        NEW.note_finale := NULL;
    END IF;

    -- Détermination de la mention et validation
    IF NEW.note_finale IS NOT NULL THEN
        NEW.valide := (NEW.note_finale >= 10);
        IF NEW.note_finale >= 16 THEN NEW.mention := 'Très Bien';
        ELSIF NEW.note_finale >= 14 THEN NEW.mention := 'Bien';
        ELSIF NEW.note_finale >= 12 THEN NEW.mention := 'Assez Bien';
        ELSIF NEW.note_finale >= 10 THEN NEW.mention := 'Passable';
        ELSE NEW.mention := 'Échec';
        END IF;
    ELSE
        NEW.valide := FALSE;
        NEW.mention := NULL;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Déclencheur pour le calcul automatique
DROP TRIGGER IF EXISTS trg_calcul_note ON notes;
CREATE TRIGGER trg_calcul_note
BEFORE INSERT OR UPDATE ON notes
FOR EACH ROW EXECUTE FUNCTION fn_calculer_note_finale();

-- ---------------------------------------------------------------
-- 8. TABLE DES LOGS D'ACTIVITÉ (audit)
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS logs_activite (
    id              SERIAL PRIMARY KEY,
    utilisateur_id  INTEGER REFERENCES utilisateurs(id) ON DELETE SET NULL,
    action          VARCHAR(60) NOT NULL,   -- ex: 'CONNEXION', 'NOTE_MODIFIEE'
    entite          VARCHAR(60),            -- ex: 'notes', 'etudiants'
    entite_id       INTEGER,
    details         TEXT,
    ip_adresse      VARCHAR(45),
    effectue_le     TIMESTAMP DEFAULT NOW()
);

COMMENT ON TABLE logs_activite IS 'Journal d''audit des actions utilisateurs';

-- ================================================================
--  INDEX – Amélioration des performances
-- ================================================================
CREATE INDEX IF NOT EXISTS idx_etudiants_nom         ON etudiants(nom, prenom);
CREATE INDEX IF NOT EXISTS idx_etudiants_matricule    ON etudiants(matricule);
CREATE INDEX IF NOT EXISTS idx_etudiants_filiere      ON etudiants(filiere_id);
CREATE INDEX IF NOT EXISTS idx_matieres_filiere       ON matieres(filiere_id);
CREATE INDEX IF NOT EXISTS idx_matieres_semestre      ON matieres(semestre_id);
CREATE INDEX IF NOT EXISTS idx_notes_etudiant         ON notes(etudiant_id);
CREATE INDEX IF NOT EXISTS idx_notes_matiere          ON notes(matiere_id);
CREATE INDEX IF NOT EXISTS idx_notes_semestre         ON notes(semestre_id);
CREATE INDEX IF NOT EXISTS idx_notes_etudiant_sem     ON notes(etudiant_id, semestre_id);
CREATE INDEX IF NOT EXISTS idx_utilisateurs_nom       ON utilisateurs(nom_utilisateur);
CREATE INDEX IF NOT EXISTS idx_logs_utilisateur       ON logs_activite(utilisateur_id);
CREATE INDEX IF NOT EXISTS idx_logs_date              ON logs_activite(effectue_le DESC);

-- ================================================================
--  VUES – Requêtes fréquentes pré-calculées
-- ================================================================

-- Vue : Moyenne pondérée par étudiant et semestre
CREATE OR REPLACE VIEW v_moyennes_semestre AS
SELECT
    e.id                AS etudiant_id,
    e.matricule,
    e.nom || ' ' || e.prenom                AS nom_complet,
    f.libelle || ' – ' || f.niveau          AS filiere,
    s.annee || ' – Semestre ' || s.numero   AS semestre,
    s.id                                    AS semestre_id,
    COUNT(n.id)                             AS nb_matieres,
    ROUND(
        SUM(n.note_finale * m.coefficient) /
        NULLIF(SUM(m.coefficient), 0), 2
    )                                       AS moyenne_ponderee,
    SUM(CASE WHEN n.valide THEN m.credits ELSE 0 END) AS credits_valides,
    CASE
        WHEN ROUND(SUM(n.note_finale * m.coefficient) /
             NULLIF(SUM(m.coefficient), 0), 2) >= 10
        THEN 'ADMIS(E)'
        ELSE 'NON ADMIS(E)'
    END                                     AS decision
FROM notes n
JOIN etudiants e ON e.id = n.etudiant_id
JOIN matieres  m ON m.id = n.matiere_id
JOIN filieres  f ON f.id = e.filiere_id
JOIN semestres s ON s.id = n.semestre_id
GROUP BY e.id, e.matricule, e.nom, e.prenom, f.libelle, f.niveau, s.id, s.annee, s.numero;

-- Vue : Classement par filière et semestre
CREATE OR REPLACE VIEW v_classement AS
SELECT
    etudiant_id, matricule, nom_complet, filiere, semestre, semestre_id,
    moyenne_ponderee, credits_valides, decision,
    RANK() OVER (
        PARTITION BY filiere, semestre_id
        ORDER BY moyenne_ponderee DESC NULLS LAST
    ) AS rang
FROM v_moyennes_semestre;

-- Vue : Tableau de bord statistiques
CREATE OR REPLACE VIEW v_statistiques AS
SELECT
    (SELECT COUNT(*) FROM etudiants WHERE statut = 'INSCRIT')          AS total_etudiants,
    (SELECT COUNT(*) FROM matieres  WHERE actif = TRUE)                 AS total_matieres,
    (SELECT ROUND(AVG(note_finale)::NUMERIC, 2) FROM notes
       WHERE note_finale IS NOT NULL)                                   AS moyenne_generale,
    (SELECT COUNT(*) FROM notes WHERE note_finale IS NULL
       AND note_cc IS NULL AND note_exam IS NULL)                       AS notes_en_attente,
    (SELECT COUNT(*) FROM utilisateurs WHERE actif = TRUE)              AS utilisateurs_actifs;

-- ================================================================
--  FONCTION – Mise à jour automatique du champ modifie_le
-- ================================================================
CREATE OR REPLACE FUNCTION fn_mise_a_jour_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    NEW.modifie_le = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Déclencheur sur la table notes
DROP TRIGGER IF EXISTS trg_notes_modifie_le ON notes;
CREATE TRIGGER trg_notes_modifie_le
BEFORE UPDATE ON notes
FOR EACH ROW EXECUTE FUNCTION fn_mise_a_jour_timestamp();

-- Déclencheur sur la table etudiants
DROP TRIGGER IF EXISTS trg_etudiants_modifie_le ON etudiants;
CREATE TRIGGER trg_etudiants_modifie_le
BEFORE UPDATE ON etudiants
FOR EACH ROW EXECUTE FUNCTION fn_mise_a_jour_timestamp();

-- ================================================================
--  DONNÉES INITIALES
-- ================================================================

-- Filières par défaut
INSERT INTO filieres (code, libelle, niveau) VALUES
    ('INFO-L1', 'Informatique Fondamentale',       'LICENCE'),
    ('INFO-L2', 'Génie Logiciel',                  'LICENCE'),
    ('INFO-L3', 'Sécurité Informatique',           'LICENCE'),
    ('MATH-L',  'Mathématiques Pures',             'LICENCE'),
    ('PHYS-L',  'Physique Fondamentale',           'LICENCE'),
    ('CHIM-L',  'Chimie',                          'LICENCE'),
    ('BIO-L',   'Biologie et Sciences de la Vie',  'LICENCE'),
    ('ECO-L',   'Sciences Économiques',            'LICENCE'),
    ('DROIT-L', 'Droit Public',                    'LICENCE'),
    ('INFO-M',  'Informatique – Systèmes Réseaux', 'MASTER'),
    ('MATH-M',  'Mathématiques Appliquées',        'MASTER'),
    ('PHYS-M',  'Physique Quantique',              'MASTER'),
    ('ECO-M',   'Économie Internationale',         'MASTER')
ON CONFLICT (code) DO NOTHING;

-- Semestres courants
INSERT INTO semestres (annee, numero, actif) VALUES
    ('2024-2025', 1, TRUE),
    ('2024-2025', 2, FALSE),
    ('2023-2024', 1, FALSE),
    ('2023-2024', 2, FALSE)
ON CONFLICT (annee, numero) DO NOTHING;

-- Compte administrateur par défaut (mot de passe : admin123 — hash à remplacer au 1er lancement)
INSERT INTO utilisateurs (nom_utilisateur, mot_de_passe, role, nom_complet, email)
VALUES (
    'admin',
    '$2a$12$PLACEHOLDER_HASH_TO_REPLACE_AT_FIRST_LAUNCH',
    'ADMIN',
    'Administrateur Système',
    'admin@uy1.cm'
)
ON CONFLICT (nom_utilisateur) DO NOTHING;

-- Matières par défaut (affectation dynamique selon les IDs des semestres et filières)
DO $$
DECLARE
    s1 INT; s2 INT;
    f_info1 INT; f_info2 INT; f_math INT; f_phys INT; f_chim INT; f_bio INT;
BEGIN
    SELECT id INTO s1 FROM semestres WHERE annee = '2024-2025' AND numero = 1;
    SELECT id INTO s2 FROM semestres WHERE annee = '2024-2025' AND numero = 2;

    SELECT id INTO f_info1 FROM filieres WHERE code = 'INFO-L1';
    SELECT id INTO f_info2 FROM filieres WHERE code = 'INFO-L2';
    SELECT id INTO f_math  FROM filieres WHERE code = 'MATH-L';
    SELECT id INTO f_phys  FROM filieres WHERE code = 'PHYS-L';
    SELECT id INTO f_chim  FROM filieres WHERE code = 'CHIM-L';
    SELECT id INTO f_bio   FROM filieres WHERE code = 'BIO-L';

    INSERT INTO matieres (code, intitule, credits, coefficient, filiere_id, semestre_id) VALUES
        ('INF101', 'Algorithmique et Programmation I', 6, 2.0, f_info1, s1),
        ('INF102', 'Architecture des Ordinateurs', 4, 1.5, f_info1, s1),
        ('MAT101', 'Algèbre Linéaire I', 5, 2.0, f_info1, s1),
        ('MAT102', 'Analyse Mathématique I', 5, 2.0, f_info1, s1),
        
        ('INF111', 'Algorithmique et Programmation II', 6, 2.0, f_info1, s2),
        ('INF112', 'Systèmes d''Exploitation', 4, 1.5, f_info1, s2),
        
        ('INF201', 'Génie Logiciel Orienté Objet', 6, 2.0, f_info2, s1),
        ('INF202', 'Bases de Données Relationnelles', 6, 2.0, f_info2, s1),
        ('INF203', 'Réseaux Informatiques', 4, 1.5, f_info2, s1),
        
        ('MAT301', 'Probabilités et Statistiques', 5, 2.0, f_math, s1),
        ('MAT302', 'Calcul Différentiel', 5, 2.0, f_math, s1),

        ('PHY101', 'Mécanique Point Matériel', 6, 2.0, f_phys, s1),
        ('PHY102', 'Thermodynamique', 4, 1.5, f_phys, s1),

        ('CHI101', 'Chimie Générale', 5, 1.5, f_chim, s1),
        ('CHI102', 'Chimie Organique', 5, 1.5, f_chim, s1),

        ('BIO101', 'Biologie Cellulaire', 5, 1.5, f_bio, s1),
        ('BIO102', 'Génétique', 5, 1.5, f_bio, s1)
    ON CONFLICT (code) DO NOTHING;

    -- Ajout d'étudiants fictifs pour test
    INSERT INTO etudiants (matricule, nom, prenom, date_naissance, lieu_naissance, sexe, email, telephone, filiere_id, annee_etude) VALUES
        ('UY1-24001', 'KAMGA', 'Jean', '2000-05-14', 'Yaoundé', 'M', 'jean.kamga@uy1.cm', '+237699000001', f_info1, 1),
        ('UY1-24002', 'NGA', 'Sophie', '2001-08-22', 'Douala', 'F', 'sophie.nga@uy1.cm', '+237699000002', f_info1, 1),
        ('UY1-24003', 'MENGUE', 'Pauline', '1999-11-03', 'Ebolowa', 'F', 'pauline.mengue@uy1.cm', '+237699000003', f_info2, 2),
        ('UY1-24004', 'AWONO', 'Marc', '2000-01-30', 'Bafoussam', 'M', 'marc.awono@uy1.cm', '+237699000004', f_info2, 2),
        ('UY1-24005', 'FOUDA', 'Lucie', '2001-04-12', 'Yaoundé', 'F', 'lucie.fouda@uy1.cm', '+237699000005', f_math, 1),
        ('UY1-24006', 'ONANA', 'Pierre', '1998-07-25', 'Bertoua', 'M', 'pierre.onana@uy1.cm', '+237699000006', f_math, 1),
        ('UY1-24007', 'BIYA', 'Cyrille', '1999-09-18', 'Garoua', 'M', 'cyrille.biya@uy1.cm', '+237699000007', f_phys, 1),
        ('UY1-24008', 'EDOA', 'Marie', '2002-12-05', 'Ngaoundéré', 'F', 'marie.edoa@uy1.cm', '+237699000008', f_phys, 1)
    ON CONFLICT (matricule) DO NOTHING;
END $$;
