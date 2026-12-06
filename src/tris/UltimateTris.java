// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
package tris;

import griglia.Griglia;   // vi servirà

/**
 * Una partita di Ultimate Tris: nove tris piccoli dentro un tris grande, 3 × 3.
 * Una casella si indica con quattro numeri da 0 a 2: rigaGrande e colonnaGrande dicono il tris
 * piccolo, riga e colonna la casella dentro il tris piccolo (dall'alto e da sinistra).
 *
 * Le regole:
 * 1. Comincia X; poi si gioca a turno. Si gioca in una casella vuota.
 * 2. La casella in cui si gioca manda l'altro nel tris piccolo nella stessa posizione: chi gioca
 *    nella casella (riga, colonna) di un tris piccolo manda l'avversario nel tris piccolo
 *    (riga, colonna) del tris grande. Alla prima mossa si gioca dove si vuole.
 * 3. Un tris piccolo lo vince chi ci fa tris per primo; da quel momento lì non si gioca più.
 *    Un tris piccolo pieno senza tris non lo vince nessuno.
 * 4. Se il tris piccolo dove si è mandati è già vinto o pieno, si gioca in qualunque tris piccolo
 *    non vinto e non pieno.
 * 5. Vince la partita chi vince tre tris piccoli in fila (riga, colonna o diagonale del tris grande):
 *    lì la partita finisce, e non si gioca più.
 *    Se non resta nessuna mossa possibile e nessuno ha vinto, la partita finisce pari.
 */
public class UltimateTris {
    private Griglia<Griglia<Segno>> grande;
    private Segno turno;
    // -1 indica che la prossima mossa può essere giocata in qualunque tris piccolo aperto.
    private int rigaDestinazione;
    private int colonnaDestinazione;

    /** Una partita nuova: tutte le caselle vuote, tocca a X, si gioca dove si vuole. */
    public UltimateTris() {
        grande = new Griglia<>(3, 3);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                grande.metti(r, c, new Griglia<>(3, 3));
            }
        }
        turno = Segno.X;
        rigaDestinazione = -1;
        colonnaDestinazione = -1;
    }

    /** Chi deve giocare adesso: X o O. */
    public Segno getTurno() {
        return turno;
    }

    /** Il segno nella casella, o null se è vuota. Se uno dei numeri non è fra 0 e 2 lancia IllegalArgumentException. */
    public Segno get(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (!grande.isDentro(rigaGrande, colonnaGrande)) {
            throw new IllegalArgumentException("Tris piccolo fuori dalla griglia");
        }
        Griglia<Segno> piccolo = grande.get(rigaGrande, colonnaGrande);
        if (!piccolo.isDentro(riga, colonna)) {
            throw new IllegalArgumentException("Casella fuori dalla griglia");
        }
        return piccolo.get(riga, colonna);
    }

    /** Chi ha vinto il tris piccolo (rigaGrande, colonnaGrande), o null se non l'ha vinto nessuno. Se fuori, IllegalArgumentException. */
    public Segno getVincitore(int rigaGrande, int colonnaGrande) {
        if (!grande.isDentro(rigaGrande, colonnaGrande)) {
            throw new IllegalArgumentException("Tris piccolo fuori dalla griglia");
        }
        return grande.get(rigaGrande, colonnaGrande).tris();
    }

    /** Chi ha vinto la partita, o null se non l'ha vinta nessuno (ancora, o perché è finita pari). */
    public Segno getVincitore() {
        for (int r = 0; r < 3; r++) {
            Segno primo = getVincitore(r, 0);
            if (primo != null && primo == getVincitore(r, 1) && primo == getVincitore(r, 2)) {
                return primo;
            }
        }
        for (int c = 0; c < 3; c++) {
            Segno primo = getVincitore(0, c);
            if (primo != null && primo == getVincitore(1, c) && primo == getVincitore(2, c)) {
                return primo;
            }
        }
        Segno centro = getVincitore(1, 1);
        if (centro != null) {
            Segno prima = getVincitore(0, 0);
            Segno seconda = getVincitore(2, 2);
            if (centro == prima && centro == seconda) {
                return centro;
            }
            prima = getVincitore(0, 2);
            seconda = getVincitore(2, 0);
            if (centro == prima && centro == seconda) {
                return centro;
            }
        }
        return null;
    }

    /** Vero se la partita è finita: qualcuno l'ha vinta, o non resta nessuna mossa possibile. */
    public boolean isFinita() {
        if (getVincitore() != null) {
            return true;
        }
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (piccoloAperto(r, c)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Vero se chi ha il turno può giocare in quella casella, secondo le regole: i numeri fra 0 e 2,
     * la partita non finita, la casella vuota, il tris piccolo non vinto, e quello dove si è mandati
     * (o uno qualunque non vinto e non pieno, se quello dove si è mandati è vinto o pieno).
     */
    public boolean isValida(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (!grande.isDentro(rigaGrande, colonnaGrande)
                || !grande.get(rigaGrande, colonnaGrande).isDentro(riga, colonna)) {
            return false;
        }
        if (isFinita() || !piccoloAperto(rigaGrande, colonnaGrande)) {
            return false;
        }
        if (!grande.get(rigaGrande, colonnaGrande).isVuota(riga, colonna)) {
            return false;
        }
        if (rigaDestinazione >= 0) {
            if (rigaGrande != rigaDestinazione || colonnaGrande != colonnaDestinazione) {
                return false;
            }
        }
        return true;
    }

    /**
     * Mette il segno di chi ha il turno nella casella, e passa il turno all'altro.
     * Se la mossa non è valida (isValida è falso) lancia IllegalArgumentException, e la partita non cambia.
     */
    public void gioca(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (!grande.isDentro(rigaGrande, colonnaGrande)
                || !grande.get(rigaGrande, colonnaGrande).isDentro(riga, colonna)) {
            throw new IllegalArgumentException("Numeri fuori da 0 a 2");
        }
        if (!isValida(rigaGrande, colonnaGrande, riga, colonna)) {
            throw new IllegalArgumentException("Mossa non valida");
        }

        grande.get(rigaGrande, colonnaGrande).metti(riga, colonna, turno);
        turno = turno.altro();

        rigaDestinazione = riga;
        colonnaDestinazione = colonna;
        if (!piccoloAperto(rigaDestinazione, colonnaDestinazione)) {
            rigaDestinazione = -1;
            colonnaDestinazione = -1;
        }
    }

    private boolean piccoloAperto(int rigaGrande, int colonnaGrande) {
        if (grande.get(rigaGrande, colonnaGrande).tris() != null) {
            return false;
        }
        return !grande.get(rigaGrande, colonnaGrande).isPiena();
    }
}
