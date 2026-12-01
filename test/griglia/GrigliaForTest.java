// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
// Consegna 7: i test del for della Griglia (la parte spostata dalla consegna 6). Per farli compilare, la Griglia
// comprata deve dire «implements Iterable<T>» e avere il metodo iterator() (CONSEGNA7.md, «Il for della griglia»).
package griglia;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class GrigliaForTest {

    /** Una griglia 3 × 4 con le lettere da «a» a «l», riga per riga; la casella (1, 1) è vuota. */
    static Griglia<String> lettere() {
        Griglia<String> g = new Griglia<>(3, 4);
        String[] s = {"a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l"};
        for (int i = 0; i < 12; i++) g.metti(i / 4, i % 4, s[i]);
        g.svuota(1, 1);
        return g;
    }

    /** I valori che il for dà, uno dopo l'altro, in una lista. */
    static List<String> visti(Griglia<String> g) {
        List<String> visti = new ArrayList<>();
        for (String s : g) visti.add(s);
        return visti;
    }

    @Test
    void ilForScorreLeCasellePieneRigaPerRiga() {
        assertEquals(List.of("a", "b", "c", "d", "e", "g", "h", "i", "j", "k", "l"), visti(lettere()));
    }

    @Test
    void ilForSuUnaGrigliaVuotaNonEntraMai() {
        assertEquals(List.of(), visti(new Griglia<String>(2, 2)));
    }

    @Test
    void ilForSiPuòRifare() {
        // ogni for chiama iterator() e deve ricevere un iteratore nuovo, che riparte dalla prima casella piena
        Griglia<String> g = lettere();
        List<String> primaVolta = visti(g);
        assertEquals(primaVolta, visti(g), "il secondo for deve dare gli stessi valori del primo");
    }
}
