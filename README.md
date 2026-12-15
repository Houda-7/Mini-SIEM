# Mini-SIEM (Java)

Projet modulaire en Java d'analyse de logs et de detection d'anomalies de securite.

## Architecture
- src/model : Severity, LogEvent, Alert
- src/parser : LogParser (lecture et parsing de data/sample.log)
- src/engine : DetectionEngine (detection BRUTE_FORCE et OFF_HOURS_LOGIN)
- src/storage : AlertStorage (sauvegarde des alertes vers data/alerts.log)

## Execution
javac -d out src/model/*.java src/parser/*.java src/engine/*.java src/storage/*.java src/App.java
java -cp out App
