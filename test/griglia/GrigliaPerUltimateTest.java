// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
// Consegna 7: due test in più sulla Griglia, per l'Ultimate Tris. Nell'Ultimate Tris la griglia dei vincitori
// dei tris piccoli ha spesso caselle vuote all'inizio di una linea (un tris piccolo che nessuno ha ancora vinto).
// Provano una promessa del contratto di tris che i test della consegna 6 provano poco: una linea è un tris solo se
// tutte le sue caselle sono piene, anche la prima; una linea che comincia con una casella vuota non è un tris,
// e la ricerca va avanti alle linee dopo.
package griglia;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import tris.Segno;

class GrigliaPerUltimateTest {

    @Test
    void unaLineaCheCominciaConUnaCasellaVuotaNonÈUnTris() {
        // come la griglia dei vincitori: il tris piccolo in alto a sinistra non l'ha vinto nessuno,
        // gli altri due della riga in alto li ha vinti O. Non è un tris.
        Griglia<Segno> vincitori = new Griglia<>(3, 3);
        vincitori.metti(0, 1, Segno.O);
        vincitori.metti(0, 2, Segno.O);
        assertNull(vincitori.tris());
    }

    @Test
    void dopoUnaLineaCheCominciaVuotaLaRicercaVaAvanti() {
        // riga in alto: vuota, O, O; riga in basso: X, X, X. Ha vinto X.
        Griglia<Segno> vincitori = new Griglia<>(3, 3);
        vincitori.metti(0, 1, Segno.O);
        vincitori.metti(0, 2, Segno.O);
        for (int c = 0; c < 3; c++) vincitori.metti(2, c, Segno.X);
        assertEquals(Segno.X, vincitori.tris());
    }
}
