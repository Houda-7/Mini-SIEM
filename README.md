# Mini-SIEM (Java)

Application modulaire en Java d'analyse de journaux de securite (logs), de detection d'anomalies et de journalisation d'alertes.

## Architecture du projet
- `src/model` : `Severity`, `LogEvent`, `Alert`
- `src/parser` : `LogParser` (lecture et parsing des evenements depuis `data/sample.log`)
- `src/engine` : `DetectionEngine` (detection des anomalies `BRUTE_FORCE`, `SENSITIVE_ACCOUNT_ATTACK` et `OFF_HOURS_LOGIN`)
- `src/storage` : `AlertStorage` (generation du rapport et sauvegarde vers `data/alerts.log`)

## Regles de detection
- **BRUTE_FORCE** (`HIGH`) : a partir de 3 echecs de connexion associes a une meme adresse IP.
- **SENSITIVE_ACCOUNT_ATTACK** (`HIGH`) : a partir de 3 echecs de connexion ciblant un compte sensible (`root` ou `admin`).
- **OFF_HOURS_LOGIN** (`MEDIUM`) : connexion reussie entre `00:00` et `05:59`.

## Compilation et execution
```bash
javac -d out src/model/*.java src/parser/*.java src/engine/*.java src/storage/*.java src/App.java
java -cp out App
