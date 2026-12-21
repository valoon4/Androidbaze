# Omninaut Association · EK 2.0
Start: 21.12.2026 · Arbeitstitel · Prototyp 0.0.1

**Eine Entdeckergilde, keine Datingapp mit nachträglichen Communityfeatures.** Menschen finden einander über Neugier, gemeinsame Forschung und freiwillige Mitgestaltung. Aktive externe Suche und organische Begegnungen in der eigenen Community ergänzen sich.

## Bestätigte Produktidee

- Eine überraschende, spielerische Einladung im Hunter-Exam-Stil weckt Neugier; Teilnahme ist freiwillig.
- Die Prüfung erkundet Omninautentum und Oiwinismus, nicht die Freundschaft mit dem Gründer. Mitglieder können untereinander eigene Mitstreiter finden.
- Keine offene Registrierung für die Community: Zugang nur mit persönlicher Omninautenlizenz nach Aufnahme. Die Lizenz ist die sichtbare Mitgliedsidentität, nicht ein öffentliches Passwort.
- Mitglieder können Researchprojekte starten, Wissen austauschen und Vorträge halten (z. B. Anime- oder Automobilgeschichte).
- Platonische, romantische und erotische Resonanz dürfen sich freiwillig ergeben; keine Bedingung für die Aufnahme oder den Zugang. Allgemeine Aufnahme und persönliche Passung zum Gründer sind getrennt.

## Roadmap

| Meilenstein | Umfang | Stand |
|---|---|---|
| M0 | Klickbarer lokaler Exam-/Lizenz-/Gilden-Prototyp | Quelltext vorgesehen in src/index.html |
| M1 | Einladung, Prüfungsaufgaben und Reviewprozess definieren | offen |
| M2 | Eigenständige Android-App und APK-Build | offen |
| M3 | Backend: Einladungen, Aufnahme, Lizenz, sichere Anmeldung, Widerruf, Recovery | offen |
| M4 | Mitgliederprofile, Expeditionen, Vorträge, Nachrichten | offen |
| M5 | Kleiner freiwilliger moderierter Pilot | offen |

## M0 – Designannahmen (noch nicht beschlossen)

Drei offene Beispielaufgaben: Neugier, Perspektivwechsel und gemeinsames Erkunden. Keine richtige Weltanschauung als Musterantwort, kein automatisch behaupteter Persönlichkeitsscore. Ein lokaler Demo-Review simuliert die Aufnahme; die daraus erzeugte Demo-Lizenz gewährt nur Zugang zu fiktiven Beispielansichten. Keine echten Mitglieder, keine Speicherung/Übertragung von Antworten, keine produktive Authentifizierung.

Das alte MITSTREITER-Konzept ist eine konzeptionelle Grundlage. Ein vorhandener Datingapp-Quellcode wurde noch nicht lokalisiert; Wiederverwendung ist zu prüfen, nicht als erledigt zu behaupten. Androidbaze-Root und andere Projekte bleiben unverändert.

## Vor echtem Betrieb

Serverseitige Zugriffskontrolle für jedes geschützte Objekt, kurzlebige einmalige Einladungen, sichere Zugangsdaten (z. B. Passkeys oder zufällige Aktivierungstokens getrennt von sichtbarer Lizenz-ID), Sperrung, Recovery und Kontolöschung. Prüfungsantworten datensparsam, transparente Aufnahmekriterien, keine versteckten persönlichen Rankings; Moderation, Melden/Blockieren und klare Zustimmungsregeln. Adminrechte sind nicht an persönliche oder intime Erwartungen geknüpft. Persönliche Kontakte erfolgen freiwillig und unabhängig von Aufnahmeentscheidungen. Ein möglicher späterer Dating-/Erotikbereich braucht gesonderte Alters-, Datenschutz- und Einwilligungsgates; nicht Teil von M0.

Einladungen gezielt an interessierte Menschen bzw. in passenden Communities mit Erlaubnis verteilen, keine automatisierten Massen-DMs.

## Starten

`src/index.html` lokal im Browser öffnen. M0 ist eine interaktive UI-Demo, kein APK und keine echte Mitgliederplattform. Keine Serverinstallation nötig.
