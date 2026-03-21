package edu.fauser.labs3.quadri_v2;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.LinkedList;

@WebServlet(name = "quadroServlet", value = "/quadro")
public class QuadroServlet extends HttpServlet {
    // ===== Costanti per la gestione dell'archivio =====
    private static final String ELENCO_QUADRI_CSV = "elenco_quadri.csv";
    private static final int NUM_CAMPI_RECORD = 14;

    // ===== Costanti per le parti statiche di codice HTML =====
    private String HEADER = "<header>" +
        "<h1>Galleria d'arte</h1>" +
        "<a href='./galleria'>Torna alla galleria</a>" +
        "</header>";

    private static final String FOOTER =
        "<footer>" +
        "Sito realizzato a scopo didattico." +
        "<br>Tutte le funzioni sono a solo scopo dimostrativo." +
        "<br><br>" +
        "Autore: Lorenzo Porta, Classe 5FIN, AS: 2025/2026" +
        "<br>ITT \"G. Fauser\" Via G. B. Ricci, 14, 28100, Novara, Italia." +
        "</footer>";

    private final String HTML_START =
        "<!DOCTYPE html>" +
        "<html lang='it'>" +
        "<head>" +
        "<title>Descrizione quadri</title>" +
        "<meta charset='UTF-8'>" +
        "<link rel='stylesheet' href='css/style.css'>" +
        "</head>" +
        "<body>" +
        HEADER +
        "<main>";

    private final String HTML_END =
        "</main>" +
        "</body>" +
        FOOTER +
        "</html>";

    // ===== Variabili globali =====
    // Lista delle istanze della classe quadro create dal file CSV
    private final LinkedList<Quadro> Quadri = new LinkedList<>();

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        String path = getServletContext().getRealPath("WEB-INF/" + ELENCO_QUADRI_CSV);
        try(BufferedReader file = new BufferedReader(
            new InputStreamReader(
                new FileInputStream(path), StandardCharsets.UTF_8)
            )
        ) {
            String line;
            while((line = file.readLine()) != null){
                String[] data =  line.split(";");

                if(data.length != NUM_CAMPI_RECORD){
                    Quadri.clear();
                    throw new IllegalArgumentException(
                        "Il numero dei parametri in linea non corrisponde: "
                        + data.length + " invece di " + NUM_CAMPI_RECORD
                    );
                }

                Quadro quadro = Quadro.parseQuadroFromCSV(data); // Metodo statico per la conversione
                Quadri.add(quadro);
            }
        }
        catch (IllegalArgumentException e){
            System.out.println("Errore durante la conversione del CSV: " + e.getMessage());
        }
        catch (FileNotFoundException e) {
            System.out.println("File insesistente: " + e.getMessage());
        }
        catch (IOException e) {
            System.out.println("Errore durante la lettura dell'archivio: " + e.getMessage());
        }
    }

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        if(Quadri.isEmpty()){
            // Qualora la lista dei quadri fosse vuota siamo in presenza di un errore interno del server
            System.out.println("La richiesta non è andata a buon fine a causa di un errore interno del server: " +
                    "non è stato possibile caricare la lista dei quadri dall'archivio.");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }

        Quadro quadro = null;

        // Validazione del parametro passato tramite query string
        String paramIdStr = request.getParameter("id");
        if(paramIdStr == null){
            // Qualora non fosse presente il parametro id nella query string siamo in presenza di un errore di
            // formattazione della richiesta da parte del client
            System.out.println("Errore nei parametri della query string: parametro \"id\" mancante.");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        else{
            // Al fine di evitare IndexOutOfBoundException consideriamo errore di formattazione della richiesta da
            // parte del client anche quando l'id richiesto si riferisce a un quadro inesistente
            int id =  Integer.parseInt(paramIdStr);
            if(id < 1 || id > Quadri.size()){
                System.out.println("Errore nei parametri della query string: non esiste alcun quadro con ID " + id);
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            else{
                // L'id passato nella query string corrisponde all'indice della lista +1
                quadro = Quadri.get(id-1);
            }
        }

        // Se la validazione va buon fine produco l'output HTML
        out.println(HTML_START);
        if(quadro.getDimensione().getAltezza() >= quadro.getDimensione().getLarghezza()){
            // Layout della pagina "a colonne" - Ottimale per quadri orientati in verticale
            out.println("<div class='container quadro-verticale'>");
        }
        else {
            // Layout della pagina "a righe" - Ottimale per quadri orientati in orizzontale
            out.println("<div class='container quadro-orizzontale'>");
        }

        // Immagine del quadro
        out.println("<div class='img-container'>");
        String imagePath = "img/" + quadro.getImageFileName();
        out.println("<img alt='Immagine del quadro \"" + escapeHTML(quadro.getTitolo()) + "\"' src='" + imagePath + "'>");
        out.println("</div>");

        // Tabella con i dati del quadro
        out.println("<div class='table-container'>");
        out.println("<table>");

        out.println("<tr>");
        out.println("<th class='titolo'>Titolo</th>");
        out.println("<td class='titolo'><h1>" + escapeHTML(quadro.getTitolo()) +"</h1></td>");
        out.println("</tr>");

        out.println("<tr>");
        out.println("<th class='autore'>Artista</th>");
        out.println("<td class='artista'><h3>" + escapeHTML(quadro.getArtista()) +"</h3></td>");
        out.println("</tr>");

        out.println("<tr>");
        out.println("<th>Data di realizzazione</th>");
        out.println("<td>" + escapeHTML(quadro.getDataRealizazione()) + "</td>");
        out.println("</tr>");

        out.println("<tr>");
        out.println("<th>Tecnica</th>");
        out.println("<td>" + escapeHTML(quadro.getTecnica()) + "</td>");
        out.println("</tr>");

        out.println("<tr>");
        out.println("<th>Materiale</th>");
        out.println("<td>" + escapeHTML(quadro.getMateriale()) + "</td>");
        out.println("</tr>");

        out.println("<tr>");
        out.println("<th>Dimensione</th>");
        out.println("<td>" + escapeHTML(quadro.getDimensione().toString()) + "</td>");
        out.println("</tr>");

        out.println("<tr>");
        out.println("<th>Ubicazione</th>");
        out.println("<td>" + escapeHTML(quadro.getUbicazione()) + "</td>");
        out.println("</tr>");

        out.println("<tr>");
        out.println("<th>Descrizione oggettiva</th>");
        out.println("<td>" + escapeHTML(quadro.getDescrizioneOggettiva()) + "</td>");
        out.println("</tr>");

        out.println("<tr>");
        out.println("<th>Descrizione soggettiva</th>");
        out.println("<td>" + escapeHTML(quadro.getDescrizioneSoggettiva()) + "</td>");
        out.println("</tr>");

        out.println("</table>");
        out.println("</div>");

        out.println("</div>");

        out.println(HTML_END);
    }

    @Override
    public void destroy() {
        super.destroy();
    }

    // Funzione di escape dei caratteri non ASCII standard per la sintassi HTML
    private static String escapeHTML(String str) {
        StringBuilder sb = new StringBuilder(str.length());

        for (int i = 0; i < str.length(); i++) {
            char ch = str.charAt(i);

            if (ch == '&' || ch == '"' || ch == '<' || ch == '>' || ch > 127) {
                sb.append(String.format("&#%d;", (int) ch));
            }
            else {
                sb.append(ch);
            }
        }

        return sb.toString();
    }
}
