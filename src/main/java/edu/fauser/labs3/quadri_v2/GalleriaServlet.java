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

@WebServlet(name = "galleriaServlet", value = "/galleria")
public class GalleriaServlet extends HttpServlet {
    // ===== Costanti per la gestione dell'archivio =====
    private static final String ELENCO_QUADRI_CSV = "elenco_quadri.csv";
    private static final int NUM_CAMPI_RECORD = 14;

    // ===== Costanti per le parti statiche di codice HTML =====
    private String HEADER = "<header>" +
        "<h1>Galleria d'arte</h1>" +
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

        out.println(HTML_START);

        out.println("<div class='grid-quadri'>");
        for(Quadro quadro : Quadri){
            out.println(quadro.toHTMLPreview());
        }
        out.println("</div>");

        out.println(HTML_END);
    }

    @Override
    public void destroy() {
        super.destroy();
    }
}
