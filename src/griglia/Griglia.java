// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
// Consegna 6: la Griglia<T>. Scadenza: domenica 29 novembre 2026. Il pezzo mancante: i campi e i corpi dei metodi.
package griglia;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Una griglia di righe × colonne caselle, per qualunque tipo di valore T. Ogni casella è vuota o
 * contiene un valore (mai null). Le righe e le colonne si contano da 0, dall'alto e da sinistra.
 *
 * IL PEZZO MANCANTE: i campi e i corpi dei metodi segnati «scrivete qui». I contratti sono nei commenti.
 * Non cambiate le intestazioni dei metodi (nome, parametri, tipo restituito) né quella della classe.
 */
public class Griglia<T> implements Iterable<T> {
    // scrivete qui i campi che vi servono
    private int righe;
    private int colonne;
    private List<List<T>> caselle;


    /**
     * Una griglia con tutte le caselle vuote. Se righe < 1 o colonne < 1 lancia IllegalArgumentException.
     */
    public Griglia(int righe, int colonne) {
        // scrivete qui
        if (righe < 1 || colonne < 1) {
            throw new IllegalArgumentException("Righe e colonne devono essere almeno 1");
        }

        this.righe = righe;
        this.colonne = colonne;
        this.caselle = new ArrayList<>();
        for (int r = 0; r < righe; r++) {
            List<T> riga = new ArrayList<>();
            for (int c = 0; c < colonne; c++) {
                riga.add(null);
            }
            caselle.add(riga);
        }
    }

    /** Quante righe ha la griglia. */
    public int getRighe() {
        return righe;
    }

    /** Quante colonne ha la griglia. */
    public int getColonne() {
        return colonne;
    }

    /** Vero se la casella (riga, colonna) è dentro la griglia. */
    public boolean isDentro(int riga, int colonna) {
        return riga >= 0 && riga < righe && colonna >= 0 && colonna < colonne;
    }

    /** Il valore nella casella, null se è vuota. Se la casella è fuori lancia IllegalArgumentException. */
    public T get(int riga, int colonna) {
        if(isDentro(riga, colonna)){
            return caselle.get(riga).get(colonna);
        }else{
            throw new IllegalArgumentException("Casella nn amessa o inesistente");
        }
         // scrivete qui
        
    }

    /**
     * Mette valore nella casella, al posto di quello che c'era. Se la casella è fuori, o valore è null,
     * lancia IllegalArgumentException e non cambia niente.
     */
    public void metti(int riga, int colonna, T valore) {
        // scrivete qui
        if(isDentro(riga, colonna) && valore != null){

            caselle.get(riga).set(colonna, valore);

        }else{
            throw new IllegalArgumentException("Error");
        }
    }

    /** Svuota la casella (se era già vuota non cambia niente). Se è fuori lancia IllegalArgumentException. */
    public void svuota(int riga, int colonna) {
        // scrivete qui
        if (isDentro(riga, colonna)) {
            caselle.get(riga).set(colonna, null);
        } else {
            throw new IllegalArgumentException("Casella nn amessa o inesistente");
        }

    }

    /** Vero se la casella è vuota. Se è fuori lancia IllegalArgumentException. */
    public boolean isVuota(int riga, int colonna) {
        if (isDentro(riga, colonna)) {
            return caselle.get(riga).get(colonna) == null;
        } else {
            throw new IllegalArgumentException("Casella nn amessa o inesistente");
        } // scrivete qui
    }

    /** Vero se nessuna casella è vuota. */
    public boolean isPiena() {
         // scrivete qui
        boolean b = true;
        for (int r = 0; r < righe; r++) {
            for (int c = 0; c < colonne; c++) {
                if (caselle.get(r).get(c) == null){
                    return false;
                }
            }
        }
        return b;
    }

    /**
     * I valori della riga, da sinistra a destra, con null per le caselle vuote. È una lista nuova: se poi
     * cambia la griglia, la lista non cambia; e se la lista si lascia cambiare, cambiarla non cambia la
     * griglia. Se la riga è fuori lancia IllegalArgumentException.
     */
    public List<T> riga(int riga) {
        if(!isDentro(riga, 0)){
            throw new IllegalArgumentException("valore riga nn valido");
        }
        List<T> rig = new ArrayList<>();
        for (int c = 0; c < colonne; c++) {
            rig.add(caselle.get(riga).get(c));
        }
        return rig; // scrivete qui
    }

    /**
     * I valori della colonna, dall'alto in basso, con null per le caselle vuote. È una lista nuova, come
     * per riga. Se la colonna è fuori lancia IllegalArgumentException.
     */
    public List<T> colonna(int colonna) {
        if (!isDentro(0, colonna)) {
            throw new IllegalArgumentException("valore riga nn valido");
        }
        
        List<T> col = new ArrayList<>();
    
        for (int r = 0; r < righe; r++) {
            col.add(caselle.get(r).get(colonna));
        }
        return col; // scrivete qui
    }

    /**
     * Tutte le linee della griglia, ognuna una lista nuova come per riga (con null per le caselle vuote):
     * prima le righe (dalla 0), poi le colonne (dalla 0); se la griglia è quadrata, poi la diagonale da (0, 0) a
     * (righe - 1, colonne - 1) e quella da (0, colonne - 1) a (righe - 1, 0).
     */
    public List<List<T>> linee() {
        List<List<T>> tutte = new ArrayList<>();
        for (int r = 0; r < righe; r++) {
            tutte.add(riga(r));
        }
        for (int c = 0; c < colonne; c++) {
            tutte.add(colonna(c));
        }
        if (righe == colonne) {
            List<T> diagonalePrincipale = new ArrayList<>();
            List<T> diagonaleSecondaria = new ArrayList<>();
            for (int i = 0; i < righe; i++) {
                diagonalePrincipale.add(caselle.get(i).get(i));
                diagonaleSecondaria.add(caselle.get(i).get(colonne - 1 - i));
            }
            tutte.add(diagonalePrincipale);
            tutte.add(diagonaleSecondaria);
        }
        return tutte;
    }

    /**
     * Il tris: guarda le linee nell'ordine di linee() e restituisce il valore della prima linea piena di valori
     * uguali (equals): ogni casella della linea è piena, e il suo valore è uguale a quello della prima casella.
     * Se nessuna linea è così, restituisce null.
     * Promette: non cambia la griglia.
     * Esempio: in una Griglia<Segno>, tris() è il segno che ha fatto tris, o null se nessuno l'ha fatto.
     */
    public T tris() {
        for (List<T> linea : linee()) {
            T primo = linea.get(0);
            if (primo == null) {
                continue;
            }
            boolean tuttaUguale = true;
            for (int i = 1; i < linea.size(); i++) {
                T valore = linea.get(i);
                if (valore == null || !primo.equals(valore)) {
                    tuttaUguale = false;
                    break;
                }
            }
            if (tuttaUguale) {
                return primo;
            }
        }
        return null;
    }

    /** I valori delle caselle piene, riga per riga, da sinistra a destra (per il for). Ogni chiamata dà
     * un iteratore nuovo, che parte dalla prima casella piena. */
    @Override
    public Iterator<T> iterator() {
        List<T> valori = new ArrayList<>();
        for (int r = 0; r < righe; r++) {
            for (int c = 0; c < colonne; c++) {
                T valore = caselle.get(r).get(c);
                if (valore != null) {
                    valori.add(valore);
                }
            }
        }
        return valori.iterator();
    }


    /** La griglia riga per riga, con un punto per le caselle vuote e i valori scritti con il loro toString. */
    @Override
    public String toString() {
        StringBuilder s = new StringBuilder();
        for (int r = 0; r < getRighe(); r++) {
            for (int c = 0; c < getColonne(); c++) {
                T x = get(r, c);
                s.append(c == 0 ? "" : " ").append(x == null ? "." : x.toString());
            }
            s.append("\n");
        }
        return s.toString();
    }
}
