// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
package tris;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * I test ufficiali della consegna 7: le regole dell'Ultimate Tris, scritte nel commento di UltimateTris.
 * Una mossa si scrive con quattro numeri: {rigaGrande, colonnaGrande, riga, colonna}.
 * Le partite lunghe (una vittoria, una pari, un tris piccolo pieno) sono state trovate giocando a caso:
 * ogni mossa è valida secondo le regole.
 */
class UltimateTrisTest {

    /** Gioca le mosse, una dopo l'altra (ognuna deve essere valida). */
    private static UltimateTris gioca(int[][] mosse) {
        UltimateTris p = new UltimateTris();
        for (int[] m : mosse) {
            assertTrue(p.isValida(m[0], m[1], m[2], m[3]), "la mossa " + m[0] + " " + m[1] + " " + m[2] + " " + m[3] + " deve essere valida");
            p.gioca(m[0], m[1], m[2], m[3]);
        }
        return p;
    }

    /** Vero se nel tris piccolo si può ancora giocare: nessuno l'ha vinto e ha una casella vuota. */
    private static boolean aperto(UltimateTris p, int rg, int cg) {
        if (p.getVincitore(rg, cg) != null) return false;
        for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) if (p.get(rg, cg, r, c) == null) return true;
        return false;
    }

    /** Quante mosse sono valide adesso. */
    private static int valide(UltimateTris p) {
        int n = 0;
        for (int a = 0; a < 3; a++) for (int b = 0; b < 3; b++) for (int c = 0; c < 3; c++) for (int d = 0; d < 3; d++)
            if (p.isValida(a, b, c, d)) n++;
        return n;
    }

    // X fa tris nella riga in alto del tris piccolo al centro; O gioca nel centro dei tris piccoli dove è mandato.
    private static final int[][] X_VINCE_IL_CENTRO = {
            {1, 1, 0, 0}, {0, 0, 1, 1}, {1, 1, 0, 1}, {0, 1, 1, 1}, {1, 1, 0, 2}};

    private static final int[][] X_VINCE_LA_PARTITA = {
            {0, 1, 0, 0}, {0, 0, 1, 0}, {1, 0, 2, 2}, {2, 2, 0, 2}, {0, 2, 1, 0}, {1, 0, 2, 0}, {2, 0, 1, 0},
            {1, 0, 2, 1}, {2, 1, 0, 2}, {0, 2, 0, 2}, {0, 2, 0, 1}, {0, 1, 2, 1}, {2, 1, 1, 1}, {1, 1, 0, 2},
            {0, 2, 0, 0}, {0, 0, 1, 1}, {1, 1, 2, 1}, {2, 1, 1, 0}, {1, 0, 1, 2}, {1, 2, 1, 0}, {1, 0, 0, 2},
            {0, 2, 1, 2}, {1, 2, 0, 0}, {0, 0, 1, 2}, {1, 2, 2, 0}, {2, 0, 1, 1}, {1, 1, 2, 2}, {2, 2, 2, 0},
            {2, 0, 2, 1}, {2, 1, 1, 2}, {1, 2, 2, 2}, {2, 2, 1, 1}, {1, 1, 2, 0}, {2, 0, 0, 0}, {2, 1, 2, 2},
            {0, 1, 1, 2}, {1, 2, 0, 2}, {0, 2, 2, 2}, {1, 2, 1, 2}};

    private static final int[][] PARI = {
            {1, 0, 0, 1}, {0, 1, 1, 2}, {1, 2, 2, 0}, {2, 0, 0, 2}, {0, 2, 1, 1}, {1, 1, 1, 2}, {1, 2, 0, 1},
            {0, 1, 0, 2}, {0, 2, 2, 0}, {2, 0, 1, 1}, {1, 1, 2, 0}, {2, 0, 1, 2}, {1, 2, 1, 1}, {1, 1, 2, 2},
            {2, 2, 0, 1}, {0, 1, 1, 1}, {1, 1, 0, 1}, {0, 1, 0, 0}, {0, 0, 2, 0}, {2, 0, 1, 0}, {1, 0, 2, 2},
            {2, 2, 1, 0}, {1, 0, 1, 1}, {1, 1, 0, 0}, {0, 0, 2, 1}, {2, 1, 1, 2}, {1, 2, 0, 2}, {0, 2, 1, 2},
            {0, 0, 1, 1}, {1, 1, 1, 0}, {1, 0, 2, 1}, {2, 1, 2, 2}, {2, 2, 1, 2}, {0, 0, 0, 1}, {0, 1, 1, 0},
            {0, 1, 0, 1}, {0, 0, 2, 2}, {2, 2, 2, 1}, {2, 1, 2, 1}, {2, 1, 2, 0}, {2, 1, 1, 1}, {1, 1, 0, 2},
            {0, 2, 2, 1}, {2, 1, 0, 0}, {2, 2, 2, 0}, {0, 2, 0, 0}, {2, 1, 0, 1}, {2, 2, 0, 2}, {0, 2, 0, 2},
            {2, 2, 0, 0}, {2, 2, 1, 1}, {2, 2, 2, 2}};

    // Dopo l'ultima mossa (1, 1, 1, 1) il tris piccolo al centro è pieno, e nessuno l'ha vinto: O ci è mandato.
    private static final int[][] MANDATI_IN_UN_TRIS_PIENO = {
            {1, 0, 0, 1}, {0, 1, 0, 1}, {0, 1, 2, 0}, {2, 0, 0, 1}, {0, 1, 1, 1}, {1, 1, 2, 0}, {2, 0, 0, 2},
            {0, 2, 1, 0}, {1, 0, 1, 0}, {1, 0, 0, 2}, {0, 2, 0, 2}, {0, 2, 2, 0}, {2, 0, 1, 0}, {1, 0, 1, 2},
            {1, 2, 1, 0}, {1, 0, 0, 0}, {0, 0, 1, 0}, {1, 0, 2, 1}, {2, 1, 1, 0}, {1, 0, 2, 2}, {2, 2, 2, 1},
            {2, 1, 2, 1}, {2, 1, 1, 2}, {1, 2, 0, 1}, {0, 1, 2, 1}, {2, 1, 0, 1}, {0, 1, 0, 2}, {0, 2, 0, 0},
            {0, 0, 0, 0}, {0, 0, 0, 1}, {0, 0, 2, 2}, {2, 2, 2, 2}, {2, 2, 0, 0}, {0, 0, 2, 1}, {2, 1, 0, 2},
            {2, 2, 0, 1}, {2, 1, 2, 2}, {2, 2, 0, 2}, {1, 2, 2, 2}, {2, 2, 2, 0}, {2, 0, 0, 0}, {0, 0, 2, 0},
            {2, 0, 2, 2}, {2, 2, 1, 2}, {1, 2, 2, 1}, {1, 1, 1, 2}, {1, 2, 0, 0}, {0, 0, 1, 1}, {1, 1, 0, 2},
            {1, 2, 1, 1}, {1, 1, 1, 0}, {2, 0, 1, 2}, {1, 2, 1, 2}, {1, 2, 2, 0}, {2, 0, 2, 1}, {1, 1, 0, 1},
            {2, 0, 2, 0}, {1, 1, 2, 2}, {1, 1, 2, 1}, {1, 1, 0, 0}, {1, 1, 1, 1}};

    @Test
    void unaPartitaNuovaÈVuotaEToccaAX() {
        UltimateTris p = new UltimateTris();
        assertEquals(Segno.X, p.getTurno());
        assertNull(p.getVincitore());
        assertFalse(p.isFinita());
        for (int a = 0; a < 3; a++) for (int b = 0; b < 3; b++) {
            assertNull(p.getVincitore(a, b));
            for (int c = 0; c < 3; c++) for (int d = 0; d < 3; d++) assertNull(p.get(a, b, c, d));
        }
    }

    @Test
    void allaPrimaMossaSiGiocaDoveSiVuole() {
        assertEquals(81, valide(new UltimateTris()));
    }

    @Test
    void laMossaMetteIlSegnoEPassaIlTurno() {
        UltimateTris p = new UltimateTris();
        p.gioca(1, 1, 0, 2);
        assertEquals(Segno.X, p.get(1, 1, 0, 2));
        assertEquals(Segno.O, p.getTurno());
        p.gioca(0, 2, 2, 2);
        assertEquals(Segno.O, p.get(0, 2, 2, 2));
        assertEquals(Segno.X, p.getTurno());
    }

    @Test
    void laCasellaMandaLAvversarioNelTrisPiccoloNellaStessaPosizione() {
        UltimateTris p = new UltimateTris();
        p.gioca(1, 1, 0, 2);          // casella in alto a destra: O va nel tris piccolo in alto a destra
        for (int a = 0; a < 3; a++) for (int b = 0; b < 3; b++) for (int c = 0; c < 3; c++) for (int d = 0; d < 3; d++)
            assertEquals(a == 0 && b == 2, p.isValida(a, b, c, d), "mossa " + a + " " + b + " " + c + " " + d);
    }

    @Test
    void unaMossaNonValidaLanciaENonCambiaNiente() {
        UltimateTris p = new UltimateTris();
        p.gioca(1, 1, 0, 2);
        assertThrows(IllegalArgumentException.class, () -> p.gioca(1, 1, 1, 1));   // O deve giocare in (0, 2)
        assertNull(p.get(1, 1, 1, 1));
        assertEquals(Segno.O, p.getTurno());
        assertEquals(9, valide(p));
    }

    @Test
    void unaCasellaPienaNonSiRigioca() {
        UltimateTris p = new UltimateTris();
        p.gioca(1, 1, 1, 1);          // O è mandato nel tris piccolo al centro, dove c'è già la X
        assertFalse(p.isValida(1, 1, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> p.gioca(1, 1, 1, 1));
        assertEquals(Segno.X, p.get(1, 1, 1, 1));
        assertEquals(8, valide(p));
    }

    @Test
    void numeriFuoriDa0A2NonSonoValidi() {
        UltimateTris p = new UltimateTris();
        assertFalse(p.isValida(-1, 0, 0, 0));
        assertFalse(p.isValida(0, 3, 0, 0));
        assertFalse(p.isValida(0, 0, 3, 0));
        assertFalse(p.isValida(0, 0, 0, -1));
        assertThrows(IllegalArgumentException.class, () -> p.gioca(0, 0, 0, 3));
        assertThrows(IllegalArgumentException.class, () -> p.get(3, 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> p.getVincitore(0, -1));
        assertEquals(Segno.X, p.getTurno());
    }

    @Test
    void chiFaTrisInUnTrisPiccoloLoVince() {
        UltimateTris p = gioca(X_VINCE_IL_CENTRO);
        assertEquals(Segno.X, p.getVincitore(1, 1));
        assertNull(p.getVincitore(0, 0));
        assertNull(p.getVincitore());
        assertFalse(p.isFinita());
    }

    @Test
    void mandatiInUnTrisPiccoloVintoSiGiocaInQualunqueTrisAperto() {
        UltimateTris p = gioca(X_VINCE_IL_CENTRO);
        p.gioca(0, 2, 1, 1);          // O manda X nel tris al centro, che X ha già vinto
        for (int a = 0; a < 3; a++) for (int b = 0; b < 3; b++) for (int c = 0; c < 3; c++) for (int d = 0; d < 3; d++)
            assertEquals(aperto(p, a, b) && p.get(a, b, c, d) == null, p.isValida(a, b, c, d), "mossa " + a + " " + b + " " + c + " " + d);
        assertFalse(p.isValida(1, 1, 2, 2));   // nel tris piccolo vinto non si gioca più, anche se la casella è vuota
    }

    @Test
    void mandatiInUnTrisPiccoloPienoSiGiocaInQualunqueTrisAperto() {
        UltimateTris p = gioca(MANDATI_IN_UN_TRIS_PIENO);
        assertNull(p.getVincitore(1, 1));      // pieno, e nessuno l'ha vinto
        int aperte = 0;
        for (int a = 0; a < 3; a++) for (int b = 0; b < 3; b++) for (int c = 0; c < 3; c++) for (int d = 0; d < 3; d++) {
            boolean attesa = aperto(p, a, b) && p.get(a, b, c, d) == null;
            assertEquals(attesa, p.isValida(a, b, c, d), "mossa " + a + " " + b + " " + c + " " + d);
            if (attesa) aperte++;
        }
        assertTrue(aperte > 0);
    }

    @Test
    void chiVinceTreTrisPiccoliInFilaVinceLaPartita() {
        UltimateTris p = gioca(X_VINCE_LA_PARTITA);
        assertEquals(Segno.X, p.getVincitore());
        assertTrue(p.isFinita());
        assertEquals(0, valide(p));
        assertThrows(IllegalArgumentException.class, () -> p.gioca(2, 2, 0, 1));
    }

    @Test
    void senzaMossePossibiliESenzaVincitoreLaPartitaÈPari() {
        UltimateTris p = gioca(PARI);
        assertNull(p.getVincitore());
        assertTrue(p.isFinita());
        assertEquals(0, valide(p));
    }

    @Test
    void finchéNonÈFinitaCèSempreUnaMossaValida() {
        UltimateTris p = gioca(MANDATI_IN_UN_TRIS_PIENO);
        assertFalse(p.isFinita());
        assertTrue(valide(p) > 0);
    }

    @Test
    void centoPartiteACasoRispettanoLeRegole() {
        Random caso = new Random(17);
        for (int partita = 0; partita < 100; partita++) {
            UltimateTris p = new UltimateTris();
            Segno ultimo = null;
            int mosse = 0;
            while (!p.isFinita()) {
                List<int[]> v = new ArrayList<>();
                for (int a = 0; a < 3; a++) for (int b = 0; b < 3; b++) for (int c = 0; c < 3; c++) for (int d = 0; d < 3; d++)
                    if (p.isValida(a, b, c, d)) v.add(new int[]{a, b, c, d});
                assertFalse(v.isEmpty(), "la partita non è finita, ma non c'è nessuna mossa valida");
                int[] m = v.get(caso.nextInt(v.size()));
                ultimo = p.getTurno();
                p.gioca(m[0], m[1], m[2], m[3]);
                assertEquals(ultimo, p.get(m[0], m[1], m[2], m[3]));
                assertEquals(ultimo.altro(), p.getTurno());
                mosse++;
                assertTrue(mosse <= 81);
            }
            assertEquals(0, valide(p));
            if (p.getVincitore() != null) assertEquals(ultimo, p.getVincitore());   // vince chi ha fatto l'ultima mossa
        }
    }

    @Test
    void laPartitaUsaLaGriglia() {
        boolean trovata = false;
        for (Field f : UltimateTris.class.getDeclaredFields()) {
            if (f.getType().getName().equals("griglia.Griglia")) trovata = true;
        }
        assertTrue(trovata, "UltimateTris deve tenere le caselle in una Griglia (un campo di tipo Griglia)");
    }
}
