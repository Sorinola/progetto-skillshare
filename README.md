# SkillShare

Piattaforma peer-to-peer per lo scambio di competenze tra utenti: ogni iscritto è allo stesso tempo studente e insegnante, e le lezioni si "pagano" con altre lezioni (baratto), non con denaro.

Progetto di **Ingegneria del Software** - Corso di Laurea in Informatica per il Management – Università di Bologna - A.A. 2025/2026

## Gruppo

| Nome | GitHub |
|---|---|
| Anna Valentina Sorinola | [@Sorinola](https://github.com/Sorinola) |
| Estefania Bautista | [@Esteefania](https://github.com/Esteefania) |
| Feyasse Kenfack | [@Feyasseken](https://github.com/Feyasseken) |

## Organizzazione del lavoro (Scrum)

- **Project board:** https://github.com/users/Sorinola/projects/2
- Il lavoro è suddiviso in 3 sprint; i ruoli di Product Owner, Scrum Master e Developer ruotano a ogni sprint.
- Ogni funzionalità parte da una issue, viene sviluppata su un branch dedicato e integrata tramite pull request revisionata da un altro membro del gruppo.

## Avvio rapido con Docker

```sh
git clone https://github.com/Sorinola/progetto-skillshare.git
cd progetto-skillshare/app
docker compose up -d --build
```

Poi aprire http://localhost:8080

Istruzioni complete per lo sviluppo in locale (Java 17, Maven) e credenziali degli utenti demo: vedi il **Manuale dello sviluppatore** nella cartella [`artefatti/`](artefatti/).

## Struttura del repository

```
app/
  skillshare-client/   interfaccia grafica (GWT)
  skillshare-server/   logica e persistenza (servlet, MapDB)
  skillshare-shared/   classi e interfacce condivise tra client e server
artefatti/             casi d'uso, manuali, diario del progetto, burn down chart
```
