// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
package tris;

import java.util.Scanner;

/**
 * L'Ultimate Tris per due persone, nel terminale. Funziona quando UltimateTris è scritto: usa solo
 * i suoi metodi pubblici. Le caselle dove si può giocare sono segnate con un trattino.
 */
public class UltimateDaTerminale {
    public static void main(String[] args) {
        UltimateTris partita = new UltimateTris();
        Scanner tastiera = new Scanner(System.in);
        while (!partita.isFinita()) {
            stampa(partita);
            System.out.print("Tocca a " + partita.getTurno()
                    + ": tris piccolo (riga e colonna) e casella (riga e colonna), da 0 a 2, per esempio 1 1 0 2: ");
            int rigaGrande = tastiera.nextInt(), colonnaGrande = tastiera.nextInt();
            int riga = tastiera.nextInt(), colonna = tastiera.nextInt();
            if (!partita.isValida(rigaGrande, colonnaGrande, riga, colonna)) {
                System.out.println("Mossa non valida: di nuovo. Si può giocare solo nelle caselle con il trattino.");
                continue;
            }
            partita.gioca(rigaGrande, colonnaGrande, riga, colonna);
        }
        stampa(partita);
        Segno vincitore = partita.getVincitore();
        System.out.println(vincitore == null ? "Pari." : "Ha vinto " + vincitore + ".");
    }

    /** Il tris grande: un punto per le caselle vuote, un trattino dove si può giocare adesso. */
    private static void stampa(UltimateTris partita) {
        System.out.println();
        for (int rigaGrande = 0; rigaGrande < 3; rigaGrande++) {
            for (int riga = 0; riga < 3; riga++) {
                StringBuilder s = new StringBuilder();
                for (int colonnaGrande = 0; colonnaGrande < 3; colonnaGrande++) {
                    for (int colonna = 0; colonna < 3; colonna++) {
                        Segno x = partita.get(rigaGrande, colonnaGrande, riga, colonna);
                        if (x != null) s.append(x);
                        else if (partita.isValida(rigaGrande, colonnaGrande, riga, colonna)) s.append('-');
                        else s.append('.');
                        s.append(' ');
                    }
                    if (colonnaGrande < 2) s.append("| ");
                }
                System.out.println(s.toString().stripTrailing());
            }
            if (rigaGrande < 2) System.out.println("------+-------+------");
        }
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                Segno v = partita.getVincitore(r, c);
                if (v != null) System.out.println("Il tris piccolo " + r + " " + c + " l'ha vinto " + v + ".");
            }
        }
    }
}
