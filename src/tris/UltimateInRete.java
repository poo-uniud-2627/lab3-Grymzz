// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
package tris;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * L'Ultimate Tris in due, ognuno sul suo computer, nella rete del laboratorio.
 *
 * Questa classe è del docente: non va cambiata, e non serve leggerla per fare la consegna.
 * Usa solo i metodi pubblici di UltimateTris, come UltimateDaTerminale. Ognuno dei due computer
 * fa girare la propria UltimateTris: in rete passano solo le mosse (quattro numeri).
 * Se le due UltimateTris non sono d'accordo su una mossa, la partita si ferma e lo dice:
 * almeno una delle due non rispetta le regole.
 *
 * Come si usa: «Run» sopra main. Si scrive il proprio nome; compare l'elenco di chi è pronto
 * nella stessa rete; si sceglie l'avversario con il suo numero. Chi invita gioca con X.
 *
 * Come funziona, in tre fasi:
 *  1. Scoperta: ogni 2 secondi un messaggio a tutta la rete locale (UDP, porta 47123):
 *     «ULTIMATE1|id|nome|porta». Si ascoltano quelli degli altri.
 *  2. Stretta di mano, su una connessione TCP: «CIAO|nome» → «OK|nome» oppure «NO».
 *  3. Partita: «MOSSA|rg|cg|r|c» per ogni mossa; «RIFIUTO|rg|cg|r|c» se la mossa che arriva
 *     non è valida per la propria UltimateTris; alla fine «FINE|X», «FINE|O» o «FINE|PARI».
 */
public class UltimateInRete {
    private static final int PORTA_SCOPERTA = 47123;
    private static final String VERSIONE = "ULTIMATE1";

    private final String nome;
    private final String id = Integer.toHexString(new Random().nextInt(1 << 24));
    private final BlockingQueue<String> tastiera = new LinkedBlockingQueue<>();
    private final BlockingQueue<Socket> inviti = new LinkedBlockingQueue<>();
    /** Chi è pronto: id → «nome|indirizzo|porta|ultima volta visto». */
    private final Map<String, String[]> pronti = Collections.synchronizedMap(new LinkedHashMap<>());
    private ServerSocket server;
    private volatile boolean occupato = false;

    private UltimateInRete(String nome) {
        this.nome = nome.replace('|', ' ').trim();
    }

    public static void main(String[] args) throws Exception {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        System.out.print("Il vostro nome: ");
        String nome = in.readLine();
        if (nome == null || nome.isBlank()) nome = "senza nome";
        new UltimateInRete(nome).avvia(in);
    }

    // ------------------------------------------------------------------ avvio e scoperta

    private void avvia(BufferedReader in) throws Exception {
        Thread lettore = new Thread(() -> {
            try {
                String riga;
                while ((riga = in.readLine()) != null) tastiera.put(riga.trim());
            } catch (IOException | InterruptedException e) {
                // la tastiera si è chiusa: il programma finisce da solo
            }
        });
        lettore.setDaemon(true);
        lettore.start();

        server = new ServerSocket(0);
        sfondo(this::accettaInviti);
        sfondo(this::annuncia);
        sfondo(this::ascoltaAnnunci);

        System.out.println("Il vostro indirizzo: " + indirizziLocali() + ", porta " + server.getLocalPort() + ".");
        System.out.println("Cerco chi è pronto nella rete...");
        while (true) {
            Socket invito = menu();
            if (invito == null) return;
        }
    }

    private static void sfondo(Runnable r) {
        Thread t = new Thread(r);
        t.setDaemon(true);
        t.start();
    }

    /** Ogni 2 secondi dice a tutta la rete locale «sono pronto», finché non si gioca. */
    private void annuncia() {
        try (DatagramSocket s = new DatagramSocket()) {
            s.setBroadcast(true);
            while (true) {
                if (!occupato) {
                    byte[] dati = (VERSIONE + "|" + id + "|" + nome + "|" + server.getLocalPort())
                            .getBytes(StandardCharsets.UTF_8);
                    for (InetAddress a : indirizziDiBroadcast()) {
                        try {
                            s.send(new DatagramPacket(dati, dati.length, a, PORTA_SCOPERTA));
                        } catch (IOException e) {
                            // quella rete non accetta il messaggio: si prova con le altre
                        }
                    }
                }
                Thread.sleep(2000);
            }
        } catch (Exception e) {
            System.out.println("La scoperta non parte (" + e.getMessage() + "): scrivete a mano l'indirizzo dell'avversario, con i.");
        }
    }

    /** Ascolta i messaggi «sono pronto» degli altri. Più programmi sullo stesso computer possono ascoltare insieme. */
    private void ascoltaAnnunci() {
        try (DatagramSocket s = new DatagramSocket(null)) {
            s.setReuseAddress(true);
            s.setBroadcast(true);
            s.bind(new InetSocketAddress(PORTA_SCOPERTA));
            byte[] buffer = new byte[512];
            while (true) {
                DatagramPacket p = new DatagramPacket(buffer, buffer.length);
                s.receive(p);
                String[] parti = new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8).split("\\|");
                if (parti.length != 4 || !parti[0].equals(VERSIONE) || parti[1].equals(id)) continue;
                pronti.put(parti[1], new String[] {parti[2], p.getAddress().getHostAddress(), parti[3],
                        Long.toString(System.currentTimeMillis())});
            }
        } catch (IOException e) {
            System.out.println("Non riesco ad ascoltare la rete (" + e.getMessage() + "): scrivete a mano l'indirizzo dell'avversario, con i.");
        }
    }

    /** Le connessioni che arrivano: un invito a giocare. */
    private void accettaInviti() {
        while (true) {
            try {
                Socket s = server.accept();
                if (occupato) {
                    new PrintWriter(s.getOutputStream(), true, StandardCharsets.UTF_8).println("NO|sta già giocando");
                    s.close();
                } else {
                    inviti.put(s);
                }
            } catch (IOException | InterruptedException e) {
                return;
            }
        }
    }

    // ------------------------------------------------------------------ menu e stretta di mano

    /** L'elenco di chi è pronto, e la scelta: un numero per invitare, i per un indirizzo a mano. */
    private Socket menu() throws Exception {
        List<String[]> elenco = new ArrayList<>();
        long ultimoElenco = 0;
        while (true) {
            Socket invito = inviti.poll();
            if (invito != null) {
                rispondiInvito(invito);
                ultimoElenco = 0;
                continue;
            }
            List<String[]> ora = elencoPronti();
            if (System.currentTimeMillis() - ultimoElenco > 6000 || !uguali(ora, elenco)) {
                elenco = ora;
                stampaElenco(elenco);
                ultimoElenco = System.currentTimeMillis();
            }
            String comando = tastiera.poll(300, TimeUnit.MILLISECONDS);
            if (comando == null || comando.isEmpty()) continue;
            if (comando.equals("i")) {
                System.out.print("Indirizzo e porta dell'avversario, per esempio 10.0.28.12 51234: ");
                String[] parti = tastiera.take().split("[ :]+");
                if (parti.length == 2) invita(parti[0], Integer.parseInt(parti[1]), "?");
                ultimoElenco = 0;
            } else if (comando.matches("\\d+")) {
                int n = Integer.parseInt(comando);
                if (n >= 1 && n <= elenco.size()) {
                    String[] g = elenco.get(n - 1);
                    invita(g[1], Integer.parseInt(g[2]), g[0]);
                    ultimoElenco = 0;
                } else {
                    System.out.println("Nessun giocatore con il numero " + n + ".");
                }
            } else if (comando.equals("esci")) {
                return null;
            }
        }
    }

    private List<String[]> elencoPronti() {
        long adesso = System.currentTimeMillis();
        List<String[]> l = new ArrayList<>();
        synchronized (pronti) {
            pronti.values().removeIf(g -> adesso - Long.parseLong(g[3]) > 7000);
            l.addAll(pronti.values());
        }
        return l;
    }

    private static boolean uguali(List<String[]> a, List<String[]> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            if (!a.get(i)[1].equals(b.get(i)[1]) || !a.get(i)[2].equals(b.get(i)[2])) return false;
        }
        return true;
    }

    private void stampaElenco(List<String[]> elenco) {
        System.out.println();
        if (elenco.isEmpty()) {
            System.out.println("Ancora nessuno pronto nella rete. Aspettate, oppure scrivete i per un indirizzo a mano.");
        } else {
            System.out.println("Pronti a giocare:");
            for (int i = 0; i < elenco.size(); i++) {
                String[] g = elenco.get(i);
                System.out.println("  " + (i + 1) + " · " + g[0] + " (" + g[1] + ")");
            }
            System.out.println("Scrivete il numero dell'avversario e premete Invio (i: indirizzo a mano; esci: per finire).");
        }
    }

    /** Chi invita gioca con X. */
    private void invita(String indirizzo, int porta, String suoNome) {
        System.out.println("Invito " + suoNome + "...");
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(indirizzo, porta), 5000);
            BufferedReader da = lettore(s);
            PrintWriter a = scrittore(s);
            a.println("CIAO|" + nome);
            s.setSoTimeout(60000);
            String risposta = da.readLine();
            s.setSoTimeout(0);
            if (risposta == null || !risposta.startsWith("OK|")) {
                System.out.println(suoNome + " non accetta" + (risposta != null && risposta.startsWith("NO|")
                        ? " (" + risposta.substring(3) + ")." : "."));
                return;
            }
            gioca(da, a, Segno.X, risposta.substring(3));
        } catch (SocketTimeoutException e) {
            System.out.println("Nessuna risposta: l'invito è scaduto.");
        } catch (IOException e) {
            System.out.println("Non riesco a raggiungere " + suoNome + " (" + e.getMessage() + ").");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void rispondiInvito(Socket s) throws InterruptedException {
        try (s) {
            BufferedReader da = lettore(s);
            PrintWriter a = scrittore(s);
            s.setSoTimeout(5000);
            String ciao = da.readLine();
            s.setSoTimeout(0);
            if (ciao == null || !ciao.startsWith("CIAO|")) return;
            String suoNome = ciao.substring(5);
            System.out.println();
            System.out.print(suoNome + " vi invita a giocare (voi con O). Accettate? s/n: ");
            String si = tastiera.poll(55, TimeUnit.SECONDS);
            if (si == null || !si.equalsIgnoreCase("s")) {
                a.println("NO|non ha accettato");
                System.out.println("Invito rifiutato.");
                return;
            }
            a.println("OK|" + nome);
            gioca(da, a, Segno.O, suoNome);
        } catch (IOException e) {
            System.out.println("La connessione con l'avversario si è interrotta (" + e.getMessage() + ").");
        }
    }

    // ------------------------------------------------------------------ la partita

    private void gioca(BufferedReader da, PrintWriter a, Segno mio, String suoNome)
            throws IOException, InterruptedException {
        occupato = true;
        try {
            UltimateTris partita = new UltimateTris();
            System.out.println();
            System.out.println("Partita con " + suoNome + ". Voi giocate con " + mio + ".");
            while (!partita.isFinita()) {
                stampa(partita);
                if (partita.getTurno() == mio) {
                    int[] m = leggiMossa(partita);
                    partita.gioca(m[0], m[1], m[2], m[3]);
                    a.println("MOSSA|" + m[0] + "|" + m[1] + "|" + m[2] + "|" + m[3]);
                } else {
                    System.out.println("Tocca a " + suoNome + " (" + mio.altro() + "): aspetto la sua mossa...");
                    String msg = da.readLine();
                    if (msg == null) {
                        System.out.println(suoNome + " ha chiuso la partita.");
                        return;
                    }
                    String[] p = msg.split("\\|");
                    if (p[0].equals("RIFIUTO") || p[0].equals("FINE")) {
                        disaccordo(p, suoNome, partita);
                        return;
                    }
                    int[] m = numeri(p);
                    if (!partita.isValida(m[0], m[1], m[2], m[3])) {
                        a.println("RIFIUTO|" + m[0] + "|" + m[1] + "|" + m[2] + "|" + m[3]);
                        stampa(partita);
                        System.out.println();
                        System.out.println("*** Le due UltimateTris non sono d'accordo. ***");
                        System.out.println("Per " + suoNome + " la mossa " + m[0] + " " + m[1] + " " + m[2] + " " + m[3]
                                + " è valida; per la vostra UltimateTris no.");
                        System.out.println("Almeno una delle due non rispetta le regole. Quale? Guardate la figura e le regole.");
                        return;
                    }
                    partita.gioca(m[0], m[1], m[2], m[3]);
                }
            }
            stampa(partita);
            Segno v = partita.getVincitore();
            String mia = v == null ? "PARI" : v.toString();
            a.println("FINE|" + mia);
            String sua = attendiFine(da);
            System.out.println(v == null ? "Pari." : "Ha vinto " + v + (v == mio ? ": voi!" : ": " + suoNome + "."));
            if (sua != null && !sua.equals(mia)) {
                System.out.println("*** Attenzione: per l'UltimateTris di " + suoNome + " il risultato è " + sua
                        + ". Le due UltimateTris non sono d'accordo sulla fine. ***");
            }
        } finally {
            occupato = false;
        }
    }

    private static String attendiFine(BufferedReader da) throws IOException {
        String msg;
        while ((msg = da.readLine()) != null) {
            if (msg.startsWith("FINE|")) return msg.substring(5);
        }
        return null;
    }

    private void disaccordo(String[] p, String suoNome, UltimateTris partita) {
        stampa(partita);
        System.out.println();
        System.out.println("*** Le due UltimateTris non sono d'accordo. ***");
        if (p[0].equals("RIFIUTO")) {
            System.out.println("Per la vostra UltimateTris la mossa " + p[1] + " " + p[2] + " " + p[3] + " " + p[4]
                    + " è valida; per quella di " + suoNome + " no.");
        } else {
            System.out.println("Per l'UltimateTris di " + suoNome + " la partita è finita (" + p[1]
                    + "); per la vostra no.");
        }
        System.out.println("Almeno una delle due non rispetta le regole. Quale? Guardate la figura e le regole.");
    }

    private int[] leggiMossa(UltimateTris partita) throws InterruptedException {
        while (true) {
            System.out.print("Tocca a voi: tris piccolo (riga e colonna) e casella (riga e colonna), da 0 a 2, per esempio 1 1 0 2: ");
            String riga = tastiera.take();
            String[] p = riga.split("\\s+");
            try {
                if (p.length != 4) throw new NumberFormatException();
                int[] m = new int[4];
                for (int i = 0; i < 4; i++) m[i] = Integer.parseInt(p[i]);
                if (partita.isValida(m[0], m[1], m[2], m[3])) return m;
                System.out.println("Mossa non valida: di nuovo. Si può giocare solo nelle caselle con il trattino.");
            } catch (NumberFormatException e) {
                System.out.println("Servono quattro numeri da 0 a 2, separati da spazi.");
            }
        }
    }

    private static int[] numeri(String[] p) throws IOException {
        if (p.length != 5 || !p[0].equals("MOSSA")) throw new IOException("messaggio non previsto: " + String.join("|", p));
        int[] m = new int[4];
        for (int i = 0; i < 4; i++) m[i] = Integer.parseInt(p[i + 1]);
        return m;
    }

    /** Il tris grande, come in UltimateDaTerminale: un punto per le caselle vuote, un trattino dove si può giocare adesso. */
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

    // ------------------------------------------------------------------ rete: piccole utilità

    private static BufferedReader lettore(Socket s) throws IOException {
        return new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
    }

    private static PrintWriter scrittore(Socket s) throws IOException {
        return new PrintWriter(s.getOutputStream(), true, StandardCharsets.UTF_8);
    }

    /** Dove mandare il messaggio «sono pronto»: il broadcast di ogni rete del computer, e il computer stesso (per provare in due sullo stesso). */
    private static List<InetAddress> indirizziDiBroadcast() throws SocketException {
        List<InetAddress> l = new ArrayList<>();
        for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            if (!ni.isUp()) continue;
            for (InterfaceAddress ia : ni.getInterfaceAddresses()) {
                if (ia.getBroadcast() != null) l.add(ia.getBroadcast());
            }
        }
        try {
            l.add(InetAddress.getByName("255.255.255.255"));
            l.add(InetAddress.getByName("127.255.255.255"));
        } catch (IOException e) {
            // non succede: sono indirizzi scritti come numeri
        }
        return l;
    }

    private static String indirizziLocali() throws SocketException {
        List<String> l = new ArrayList<>();
        for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            if (!ni.isUp() || ni.isLoopback()) continue;
            for (InetAddress a : Collections.list(ni.getInetAddresses())) {
                if (a instanceof Inet4Address) l.add(a.getHostAddress());
            }
        }
        return l.isEmpty() ? "127.0.0.1" : String.join(", ", l);
    }
}
