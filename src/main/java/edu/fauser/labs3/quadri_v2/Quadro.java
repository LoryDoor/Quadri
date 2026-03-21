package edu.fauser.labs3.quadri_v2;

public class Quadro {
    private final int id;
    private final String titolo;
    private final String artista;
    private final String dataRealizazione;
    private final String tecnica;
    private final String materiale;
    private final Dimensione dimensione;
    private final String ubicazione;
    private final String descrizioneOggettiva;
    private final String descrizioneSoggettiva;
    private final String imageFileName;
    private final String imageAttributionHref;

    // Costruttore con tutti i campi
    public Quadro(
        int id, String titolo, String artista, String dataRealizazione, String tecnica, String materiale,
        Dimensione dimensione, String ubicazione, String descrizioneOggettiva, String descrizioneSoggettiva,
        String imageFileName, String imageAttributionHref
    ){
        this.id = id;
        this.titolo = titolo;
        this.artista = artista;
        this.dataRealizazione = dataRealizazione;
        this.tecnica = tecnica;
        this.materiale = materiale;
        this.dimensione = dimensione;
        this.ubicazione = ubicazione;
        this.descrizioneOggettiva = descrizioneOggettiva;
        this.descrizioneSoggettiva = descrizioneSoggettiva;
        this.imageFileName = imageFileName;
        this.imageAttributionHref = imageAttributionHref;
    }

    // Metodi getter
    public int getId() {
        return id;
    }

    public String getTitolo() {
        return titolo;
    }

    public String getArtista() {
        return artista;
    }

    public String getDataRealizazione() {
        return dataRealizazione;
    }

    public String getTecnica() {
        return tecnica;
    }

    public String getMateriale() {
        return materiale;
    }

    public Dimensione getDimensione() {
        return dimensione;
    }

    public String getUbicazione() {
        return ubicazione;
    }

    public String getDescrizioneOggettiva() {
        return descrizioneOggettiva;
    }

    public String getDescrizioneSoggettiva() {
        return descrizioneSoggettiva;
    }

    public String getImageFileName() {
        return imageFileName;
    }

    public  String getImageAttributionHref() {
        return imageAttributionHref;
    }

    // Funzione di conversione a stringa HTML sul formato della card presente in index
    public String toHTMLPreview(){
        return String.format(
                "<div class='quadro'>\n" +
                "<a title='Miniatura del quadro &quot%s&quot' href='%s'>\n" +               // 1 - titolo; 2 - imageAttributionHref
                "<img class='miniatura' alt='&quot%s&quot' src='img/%s'>\n" +               // 3 - titolo; 4 - imageFileName
                "</a>\n" +
                "<h3>%s</h3>\n" +                                                           // 4 - titolo
                "<h5>di %s</h5>\n" +                                                        // 5 - artista
                "<a href='quadro?id=%d' class='primary'>Mostra dettagli</a>\n" +        // 6 - id
                "</div>",
                escapeHTML(titolo), imageAttributionHref, escapeHTML(titolo), imageFileName, escapeHTML(titolo),
                escapeHTML(artista), id
        );
    }

    // Trasforma la stringa CSV estratta dall'archivio in un oggetto di classe Quadro
    public static Quadro parseQuadroFromCSV(String[] data) {
        int id = Integer.parseInt(data[0]);
        String titolo = data[1];
        String artista = data[2];
        String dataRealizzazione = data[3];
        String tecnica = data[4];
        String materiale = data[5];
        int altezza = Integer.parseInt(data[6]);
        int larghezza = Integer.parseInt(data[7]);
        double spessore = Double.parseDouble(data[8]);
        String ubicazione = data[9];
        String descrizioneOggettiva = data[10];
        String descrizioneSoggettiva = data[11];
        String imageFileName = data[12];
        String imageAttributionHref = data[13];

        // Crea l'oggetto Quadro e aggiungilo alla lista
        return new Quadro(
                id, titolo, artista, dataRealizzazione, tecnica, materiale, new Dimensione(altezza, larghezza, spessore),
                ubicazione, descrizioneOggettiva, descrizioneSoggettiva, imageFileName, imageAttributionHref
        );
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
