# Gruppekontrakt – Fog Carport

## Gruppe og formål

**Medlemmer:** Louise, Besima, Daud og Feyzullah

**Projekt:** Fog Carport, en webshop i Java, Javalin, Thymeleaf og PostgreSQL (2. semester, EK Lyngby).

Vi er en ny gruppe, der består af to par. Vi har før arbejdet i grupper, hvor kommunikationen ikke var god nok, og det fyldte meget for os. Derfor skriver vi ned, hvordan vi vil arbejde sammen, så alle ved, hvad de kan forvente af hinanden.

**Vores mål:**

- Vi afleverer et projekt, der virker og opfylder alle vores must have-stories.
- Alle i gruppen kan forklare hele løsningen til eksamen, også det, det andet par har lavet.
- Vi holder det simpelt: først en løsning, der virker, derefter design.
- Vi har det godt sammen og hjælper hinanden.

## Møder og kommunikation

- **Morgenmøde kl. 9:** hvad laver vi i dag, og venter vi på noget?
- **Statusmøde kl. 13:** hvad er merget, og hvad mangler?
- På hjemmearbejdsdage holder vi møderne på Discord.
- **Vi siger det med det samme, hvis noget ikke giver mening, eller hvis vi ikke er enige.** Det er bedre at sige det tidligt end at gå med det alene.
- Vi skriver i gruppechatten, hvis vi er forsinkede eller sidder fast. Vi svarer inden for et par timer på hverdage.
- Vi siger til med det samme, hvis vi ikke kan nå vores opgave, så andre kan hjælpe.
- Vi lytter til hinanden, og alle meninger er lige meget værd.
- Vi skriver logbog hver dag og forbereder spørgsmål til det ugentlige møde med vejlederen (Tine).

## Arbejdsfordeling

- Vi arbejder i **to faste par**: Par A = Besima og Louise, Par B = Daud og Feyzullah.
- Vi har delt systemet op: **Par A laver kundedelen** (bestilling, tegning, log ind, mine ordrer, tilbud og betaling), og **Par B laver admindelen** (sælgerens sider, stykliste og pris).
- Hvert par tager en hel user story og laver den færdig. Hvem der har hvilken story, står på kanban-boardet.
- **Hvert par arbejder på sin egen måde.** Til gengæld følger begge par vores kodestandard, Definition of Done og de fælles navne på sider og ruter.
- To par arbejder ikke i den samme side på samme tid, så vi undgår merge-konflikter.
- Opgaverne står på **kanban-boardet** (GitHub Projects), og vi flytter selv vores kort.
- Sidder man fast i mere end 30 minutter, spørger man sin makker eller gruppen.

## Roller

Vi har én fra hvert par i rollerne som Scrum Master og Product Owner, så begge par altid er med.

| Rolle | Hvem |
| --- | --- |
| Scrum Master | Besima og Feyzullah |
| Product Owner | Louise og Daud |
| Tech Lead | Alle fire |

**Scrum Master** sørger for, at processen kører, og at vi arbejder godt sammen:

- Leder morgenmødet og statusmødet ud fra kanban-boardet.
- Sørger for, at gruppekontrakten bliver overholdt, og indkalder til møde, hvis noget ikke fungerer.
- Sørger for, at alle bliver hørt, når vi diskuterer løsninger.
- Sørger for, at vi er forberedt til vejledning.
- Når nogen er syge, finder Scrum Master sammen med de andre ud af, hvem der tager det, den syge skulle have lavet.

**Product Owner** er kundens forlængede arm:

- Agerer kunde (Martin), når vi er i tvivl om kravene.
- Prioriterer user stories på kanban-boardet.
- Tager beslutninger på kundens vegne og skriver dem i logbogen, så de kommer med i rapporten.

**Tech Lead** er alle fire:

- Vi godkender pull requests efter vores kodestandard og Definition of Done.
- Det andet par reviewer altid, så begge par kender hele koden.
- Er vi uenige om kodedesign, tager vi det op i hele gruppen.

## Git og kode

- Hver user story får sin egen branch, fx `feature/us-1-order-form`.
- Ingen committer direkte på `main`. Alt kommer ind via en **pull request** med "Closes #nr".
- Hver pull request bliver **reviewet af det andet par**, før den merges. Vi reviewer så hurtigt som muligt i arbejdstiden.
- Vi bruger **squash and merge**. Efter en merge laver vi den næste branch fra en frisk `main`.
- Vi **puller main hver morgen**, så vi undgår store konflikter.
- Commit-beskeder skrives i bydeform og forklarer kort, hvad der er gjort (fx "Add OrderMapper.createOrder").
- Database, Java-kode og kodekommentarer er på **engelsk**. Teksten på siderne, domænemodellen, user stories og rapporten er på **dansk**.

## Deadlines

| Dato | Hvad |
| --- | --- |
| 11/12 | Feature freeze: koden er færdig |
| 18/12 | Rapporten er færdig (vores egen deadline) |
| 21/12 kl. 10 | Aflevering af rapporten |
| 11.–12. januar | Mundtlig eksamen |

Kan en opgave ikke nås til tiden, siger vi det på morgenmødet, så vi kan flytte rundt på opgaverne.

## Fravær og uenighed

- **Fravær og aftaler** (læge, arbejde og lignende) siges til i god tid.
- Er man syg eller forsinket, skriver man til **hele gruppen** i gruppechatten **før kl. 9**.
- Scrum Master finder sammen med de andre ud af, hvem der tager det, den syge skulle have lavet.
- Den, der har været væk, sætter sig selv ind i, hvad der er lavet, ved at læse logbogen, chatten og kanban-boardet.
- **Uenigheder** tages op hurtigt og direkte, men venligt, og ikke bag om ryggen på nogen.
- Er vi uenige, hører vi alle fire. Kan vi ikke blive enige, stemmer vi. Står det 2–2, spørger vi vejlederen. Beslutningen skrives i logbogen, og så følger alle den.
- Hvis en person eller et par gentagne gange ikke laver sine opgaver eller ikke dukker op:
  1. Vi tager en snak i gruppen.
  2. Hjælper det ikke, skriver vi det ned og aftaler en ny plan.
  3. Hjælper det stadig ikke, kontakter vi vejlederen.

## Underskrift

Vi har læst kontrakten og er enige i den.

| Navn | Dato |
| --- | --- |
| Louise | |
| Besima | |
| Daud | |
| Feyzullah | |
