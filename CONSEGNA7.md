# Consegna 7 — L'Ultimate Tris sulla griglia di un altro studente (laboratorio 3)

**Scadenza: domenica 6 dicembre 2026, alle 23:59.** Si lavora nel vostro repository `lab3-…`, quello con la griglia comprata o sorteggiata. Nel repository c'è già tutto quello che serve: la griglia, lo scheletro di `UltimateTris`, il gioco da terminale, i test e questo file. Il `README.md` è quello della consegna 6 dell'altro studente: le istruzioni di oggi sono queste. Conta com'è il repository a quell'ora: se i test automatici sono verdi **e** resta almeno metà delle righe del codice di partenza, prendete un gettone. Le regole di «Cosa dovete fare», qui sotto, le controlla anche il docente, a campione, leggendo il codice e la storia dei commit: chi non le rispetta non prende il gettone, anche con i test verdi.

Le regole del gioco sono nel foglio `REGOLE-ULTIMATE-TRIS.md` (su Teams); sono ripetute qui sotto, in «Le regole», e nel commento in cima a `UltimateTris.java`.

## Cosa dovete fare

La classe `UltimateTris`: una partita di Ultimate Tris, con le regole scritte qui sotto, costruita sopra la griglia comprata.

1. **Aprite `src/tris/UltimateTris.java`**: è già nel vostro `lab3-…`. Ci sono le regole e il contratto di ogni metodo; mancano i campi e i corpi. Scriveteli. Potete aggiungere campi e metodi `private`; non cambiate le intestazioni dei metodi `public` (nome, parametri, tipo restituito) né quella della classe.
2. **Le caselle stanno nella griglia comprata**: un tris piccolo è una `Griglia<Segno>`, il tris grande una `Griglia<Griglia<Segno>>`. Non un array, non una griglia vostra. Un test controlla che `UltimateTris` abbia un campo di tipo `Griglia` (guarda i campi della classe con la riflessione, uno strumento di Java che non serve conoscere).
3. **Aggiungete il `for` alla griglia comprata** (lezione 15): `for (T x : griglia)` deve dare i valori delle caselle piene. È l'unica cosa che si aggiunge alla griglia; come si fa lo dice la parte «Il `for` della griglia», più sotto. Finché la griglia non ha il `for`, il progetto non compila: `test/griglia/GrigliaForTest.java` usa il `for` alla riga 26.
4. **Per il resto, le classi che ci sono non si toccano**: né `Griglia`, né `Segno`, né `TrisDaTerminale`. Se la griglia comprata ha un difetto che vi blocca, si può correggere: lo dice la parte «Se la griglia ha un difetto», più sotto.

## Le regole

Una casella si indica con quattro numeri da 0 a 2: `rigaGrande` e `colonnaGrande` dicono il tris piccolo, `riga` e `colonna` la casella dentro il tris piccolo (dall'alto e da sinistra).

1. Comincia X; poi si gioca a turno. Si gioca in una casella vuota.
2. La casella in cui si gioca manda l'altro nel tris piccolo nella stessa posizione: chi gioca nella casella (`riga`, `colonna`) di un tris piccolo manda l'avversario nel tris piccolo (`riga`, `colonna`) del tris grande. Alla prima mossa si gioca dove si vuole.
3. Un tris piccolo lo vince chi ci fa tris per primo; da quel momento lì non si gioca più. Un tris piccolo pieno senza tris non lo vince nessuno.
4. Se il tris piccolo dove si è mandati è già vinto o pieno, si gioca in qualunque tris piccolo non vinto e non pieno.
5. Vince la partita chi vince tre tris piccoli in fila (riga, colonna o diagonale del tris grande): lì la partita finisce, e non si gioca più. Se non resta nessuna mossa possibile e nessuno ha vinto, la partita finisce pari.

Le stesse regole sono nel foglio `REGOLE-ULTIMATE-TRIS.md` e nel commento in cima a `UltimateTris.java`.

## Il `for` della griglia

Nella consegna 6 la griglia non aveva il `for`: la consegna scadeva prima della lezione 15, che lo spiega. Oggi lo aggiungete voi, nella griglia comprata, in tre punti:

1. in alto, accanto agli altri `import`: `import java.util.Iterator;`
2. nell'intestazione della classe: `public class Griglia<T> implements Iterable<T> {` (prima era `public class Griglia<T> {`). `Iterable<T>` è l'interfaccia che permette di scrivere `for (T x : griglia)`;
3. un metodo nuovo, con il suo contratto:

```java
    /** I valori delle caselle piene, riga per riga, da sinistra a destra (per il for). Ogni chiamata dà un iteratore
     *  nuovo, che parte dalla prima casella piena. */
    @Override
    public Iterator<T> iterator() {
        // scrivete qui
    }
```

`iterator()` restituisce un `Iterator<T>`, l'oggetto che il `for` usa per avere un valore dopo l'altro (lezione 15). Il modo più corto: anche una `List` ha il suo `iterator()`, quindi potete costruire una lista nuova con i valori delle caselle piene, nell'ordine giusto, e restituire il suo `iterator()`. Se la griglia comprata ha già un `iterator()`, tenetelo: i test vi dicono se va bene.

Con il `for`, nell'Ultimate Tris si possono guardare i nove tris piccoli uno dopo l'altro: `for (Griglia<Segno> piccola : grande)`.

## Come scriverla

Quello che vi serve, e a cosa fare attenzione:

- **Il tris grande parte con nove tris piccoli vuoti.** `new Griglia<Griglia<Segno>>(3, 3)`, o `new Griglia<>(3, 3)` con il tipo dichiarato nel campo, è una griglia di nove caselle **vuote**: le griglie piccole vanno create e messe, nel costruttore, una per casella (due `for`; in ciascuna casella `grande.metti(r, c, new Griglia<>(3, 3))`: il tipo fra le parentesi angolari lo ricava Java da quello che `metti` si aspetta). Altrimenti `grande.get(r, c)` è `null`, e la prima chiamata su quel `null` lancia `NullPointerException`.
- **Una casella**: `grande.get(rigaGrande, colonnaGrande)` è il tris piccolo, e `.get(riga, colonna)` la casella dentro. Con numeri fuori da 0-2 la griglia lancia già `IllegalArgumentException`: è quello che promettono `get` e `getVincitore`.
- **Chi ha vinto**: un tris piccolo, `piccola.tris()` (il README della consegna 6). La partita è un problema diverso: `grande.tris()` non basta. `grande.tris()` confronta con `equals` i tris piccoli, cioè le griglie piccole, e due griglie piccole diverse non sono uguali, anche se le ha vinte tutte e due X. Esempio: X ha vinto i tre tris piccoli della riga in alto; `grande.tris()` dà `null`. Quello che conta è chi ha vinto ogni tris piccolo. La regola 3 serve anche a questo: se in un tris piccolo vinto si continuasse a giocare, potrebbe avere una fila di X e una di O, e `tris` darebbe la prima nell'ordine delle linee, non la prima fatta.
- **Dove si è mandati**: dopo ogni mossa, il tris piccolo dove deve giocare l'altro. Vi servono dei campi per ricordarlo, e un modo per dire «dove si vuole» (all'inizio): per esempio due `int`, riga e colonna del tris piccolo, con -1 per «dove si vuole». Lo decidete voi; scrivetelo in un commento accanto ai campi.
- **`isValida` non lancia mai**: con numeri fuori da 0-2 risponde `false`. Quindi i numeri vanno controllati **prima** di chiedere qualcosa alla griglia (`isDentro`, sulla grande per il tris piccolo e anche per la casella), perché `get` e `isVuota` della griglia con una casella fuori lanciano. In un `&&` l'ordine conta: Java si ferma alla prima condizione falsa, e quelle dopo non le calcola.
- **Un metodo `private` di aiuto**: «in questo tris piccolo si può ancora giocare» (non vinto e non pieno) serve a `isValida` (regola 4) e a `isFinita` (la partita pari).

## I test

I test automatici sono **67**: i 47 della consegna 6, sulla griglia comprata (devono restare verdi); 2 nuovi sulla griglia, in `GrigliaPerUltimateTest` (una promessa del contratto di `tris` che i 47 provano poco, e che all'Ultimate Tris serve: una linea è un tris solo se tutte le sue caselle sono piene, anche la prima; una linea come «vuota», O, O non è un tris, e la ricerca va avanti alle linee dopo); 3 sul `for` della griglia, in `GrigliaForTest` (il `for` dà i valori delle caselle piene, riga per riga; su una griglia vuota non entra mai; un secondo `for` dà gli stessi valori del primo); e i 15 di `UltimateTrisTest`:

| Gruppo | Cosa controllano |
| --- | --- |
| La partita nuova | tutte le caselle vuote, tocca a X, nessun vincitore; alla prima mossa 81 caselle valide |
| La mossa | mette il segno e passa il turno; una casella piena non si rigioca; una mossa non valida lancia `IllegalArgumentException` e non cambia niente; numeri fuori da 0-2: `isValida` falso; `gioca`, `get` e `getVincitore` lanciano `IllegalArgumentException` |
| Le regole 2-4 | la casella manda l'altro nel tris piccolo nella stessa posizione; chi fa tris in un tris piccolo lo vince; mandati in un tris piccolo vinto, o pieno, si gioca in qualunque tris piccolo aperto, e mai in quello vinto |
| La fine | chi vince tre tris piccoli in fila vince la partita, e dopo non si gioca più; una partita pari; finché la partita non è finita c'è sempre una mossa valida |
| Cento partite a caso | ogni mossa scelta a caso fra quelle valide: il segno va dove deve, il turno passa, la partita finisce, e vince chi ha fatto l'ultima mossa |
| La griglia | `UltimateTris` ha un campo di tipo `Griglia` |

Le partite lunghe dei test (una vittoria, una pari, un tris piccolo pieno) sono sequenze di mosse trovate giocando a caso: nel file del test sono scritte per intero, e ogni mossa è controllata (`la mossa … deve essere valida`). Se un test si ferma su una mossa che per voi non è valida, la regola che sbagliate è lì.

**Dove sono**: i test sono già nel vostro `lab3-…`, in `test/griglia` e in `test/tris`. In VS Code e su GitHub sono gli stessi 67; su GitHub i test ufficiali vengono rimessi a ogni prova. Finché la griglia non ha il `for`, il progetto non compila e nessun test parte. Con il `for`: 52 verdi e 15 rossi, tutti in `UltimateTrisTest`. **Se uno dei 2 di `GrigliaPerUltimateTest` è rosso**, la griglia comprata ha un difetto nel suo `tris`, e l'Ultimate Tris ne soffrirà (la partita può dare il vincitore sbagliato): leggete «Se la griglia ha un difetto», più sotto.

**Per giocare**: aprite `src/tris/UltimateDaTerminale.java` e premete «Run» sopra `main`. Usa solo i metodi pubblici di `UltimateTris`: le caselle dove si può giocare sono segnate con un trattino. Si gioca scrivendo quattro numeri (per esempio `1 1 0 2` e Invio).

## Un ordine possibile

Prima di tutto il `for` della griglia (la parte «Il `for` della griglia»): senza, il progetto non compila. Con il `for`, i 3 test di `GrigliaForTest` sono verdi: 52 test verdi su 67.

Poi `UltimateTris`. I numeri sono i test verdi di `UltimateTrisTest`, su 15 (provati con una soluzione scritta a tappe):

1. I campi e il costruttore (con le nove griglie piccole), `getTurno`, `get`, `getVincitore(rigaGrande, colonnaGrande)` (quello di un tris piccolo): **2 verdi**, `unaPartitaNuovaÈVuotaEToccaAX` e `laPartitaUsaLaGriglia`.
2. `isValida` con i numeri e la casella vuota (per ora senza le regole 2-4), e `gioca`: **7**. Due sono verdi anche senza regole (`chiFaTrisInUnTrisPiccoloLoVince` e `finchéNonÈFinitaCèSempreUnaMossaValida`).
3. La regola 2, dove si è mandati: **9**. `finchéNonÈFinita…` torna rosso: lo sistema la regola 4.
4. Le regole 3 e 4, il tris piccolo vinto o pieno: **12**.
5. `getVincitore()` (quello della partita) e `isFinita`, con la partita pari: **15**. Poi una partita con `UltimateDaTerminale`, e poi in rete (qui sotto).

## In rete, con un altro studente

Quando i 15 test sono verdi, potete giocare contro un altro studente, ognuno dal suo computer del laboratorio. Aprite `src/tris/UltimateInRete.java` e premete «Run» sopra `main`. Scrivete il vostro nome: compare l'elenco di chi è pronto nella stessa rete. Scrivete il numero dell'avversario e premete Invio: chi invita gioca con X, l'altro accetta con `s`. Se l'elenco resta vuoto, scrivete `i`, poi l'indirizzo e la porta che l'avversario vede in cima al suo terminale.

`UltimateInRete` è del docente: non va cambiata, e non serve leggerla. Usa solo i metodi pubblici di `UltimateTris`, come `UltimateDaTerminale`. Ognuno fa girare la propria `UltimateTris`, e in rete passano solo le mosse. Se le due `UltimateTris` non sono d'accordo su una mossa, la partita si ferma e lo dice: almeno una delle due non rispetta le regole. Quale? Guardate le regole, poi scrivete un test con quella mossa.

## Come si consegna

Con git, come sempre: in VS Code, **Source Control** mostra i file cambiati e quelli nuovi. Prima del commit guardate l'elenco: devono esserci `UltimateTris.java`, le vostre classi in più (se ne avete aggiunte) e `Griglia.java`, con il `for` (e, se avete corretto un suo difetto, scritto nel messaggio del commit). Poi messaggio, Commit, Sync Changes. Se git non funziona, dalla pagina web del repository: «Add file» → «Create new file».

## Se la griglia ha un difetto

All'asta va solo codice verde, ma un difetto che i 47 test non vedono può esserci. Il caso già noto è quello di `GrigliaPerUltimateTest`: un `tris` che non guarda la prima casella di una linea, e dà per vinta da O una linea come «vuota», O, O. Il contratto della consegna 6 dice che una linea è un tris solo se tutte le sue caselle sono piene. Nell'Ultimate Tris il caso capita spesso: una fila di tris piccoli in cui il primo non l'ha ancora vinto nessuno.

**Un test della partita resta rosso e siete sicuri delle regole?** In laboratorio alzate la mano. Dopo il laboratorio scrivete al docente su Teams, con il nome del test.

- **Se il difetto vi impedisce di lavorare** (un test è rosso per colpa della griglia, come `GrigliaPerUltimateTest`), correggetelo nella griglia comprata, il meno possibile, e scrivetelo nel messaggio del commit: in quel caso si può toccare anche il resto della griglia, non solo il `for`.
- **La segnalazione** all'altro studente, sul suo repository `griglia-…`, è facoltativa (come ai laboratori 1 e 2).

## La regola della metà, e la griglia comprata

Deve restare almeno metà delle righe del codice di partenza: non riscrivete la griglia comprata. Aggiungere `UltimateTris`, il `for` della griglia (e `UltimateDaTerminale`) la rispetta sempre. Sostituire la griglia comprata con un'altra (la vostra, quella del docente) non è permesso anche se resta più di metà delle righe: il docente lo controlla nella storia dei commit, confrontando la `Griglia` con quella del venditore.
