# 🎓 UNY-Notes – Système de Gestion Académique

Système complet de gestion des notes, étudiants et filières conçu pour l'Université de Yaoundé I (UY1). Développé en JavaFX avec PostgreSQL.

---

## 🛠 1. Installation des Outils de Développement
Sur Windows, vous pouvez installer tous les outils nécessaires rapidement via le terminal (PowerShell ou CMD) en utilisant **Winget**.

### A. Installer le JDK (Java Development Kit)
L'application nécessite au minimum **Java 21**.
```powershell
winget install Oracle.JDK.21
```

### B. Installer Apache Maven
Outil de gestion de projet et de compilation.
```powershell
winget install Apache.Maven
```

### C. Installer PostgreSQL
Moteur de base de données relationnelle.
```powershell
winget install PostgreSQL.PostgreSQL
```

---

## ⚙️ 2. Configuration et Lancement

### Étape 1 : Initialisation de la Base de Données
1. Lancez **pgAdmin 4** ou utilisez la console `psql`.
2. Créez une base de données nommée `uny_notes`.
3. Assurez-vous que le mot de passe de l'utilisateur `postgres` correspond à celui configuré dans `src/main/java/cm/uny/notes/util/GestionnaireDB.java` (par défaut : `ninhovvs1`).

### Étape 2 : Compilation du Projet
Ouvrez votre terminal dans le dossier du projet et exécutez :
```powershell
mvn clean compile
```

### Étape 3 : Exécution de l'Application
Lancez l'interface graphique avec :
```powershell
mvn javafx:run
```

---

## 🏗 3. Déploiement (Packaging)

Pour préparer l'application à être distribuée ou déployée sur un autre poste sans nécessiter l'environnement de développement complet, vous pouvez générer un fichier exécutable :

### Création du JAR exécutable (Fat JAR)
Exécutez la commande suivante :
```powershell
mvn package
```
Le fichier généré se trouvera dans le dossier `target/` sous le nom `UNY-Notes-1.0-SNAPSHOT.jar`.

---

## 🔑 4. Identifiants de Connexion par Défaut

Lors de la première exécution, un compte administrateur est automatiquement créé :
- **Identifiant** : `admin`
- **Mot de passe** : `admin123`

---

## 🌟 5. Fonctionnalités Principales

- **Espace Administrateur** : Gestion des étudiants, enseignants, filières et attribution des matières.
- **Espace Enseignant** : Saisie des notes (CC, TP, Exam, Rattrapage) et génération de PV de notes en PDF.
- **Espace Étudiant** : Consultation des notes personnelles et téléchargement du relevé.
- **Sécurité** : Hachage des mots de passe avec BCrypt et gestion des permissions par rôle.

---

*Développé avec ❤️ pour l'excellence académique à l'UY1.*
