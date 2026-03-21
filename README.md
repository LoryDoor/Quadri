# Applicazione "Mostra di quadri"
Applicazione web Java per la gestione e visualizzazione di una collezione di quadri famosi, con pagine di dettaglio dinamiche e layout adattivo.

## Funzionalità
- **Homepage**: griglia responsive con anteprima di tutti i quadri.
- **Dettaglio opera**: scheda completa con immagine, informazioni tecniche e descrizioni.
- **Layout dinamico**: la disposizione della pagina di dettaglio si adatta all'orientamento del quadro (verticale/orizzontale).

## Tecnologie utilizzate
Il progetto è stato realizzato con l'IDE IntelliJ IDEA Ultimate utilizzando:
- **Oracle Open JDK 11** (Java 11)
- **Applicazione JavaEE 8**
- **Java Servlet**
- **Apache Tomcat** (container servlet)
- **File CSV per la memoriazzazione dei dati**

## Funzionamento

### Inizializzazione
All'avvio dell'applicazione, le servlet leggono il file CSV secondo il seguente tracciato:
```
ID;Titolo;Artista;Data di realizzazione;Tecnica utilizzata;Materiale;Larghezza;Altezza;Spessore;Ubicazione;Descrizione oggetiva;Descrizione soggettiva;Nome file immagine;Fonte immagine
```
e costruiscono una lista di oggetti `Quadro`.

### Pagina principale (`/galleria`)
La `GalleriaServlet` genera una griglia di card. Ogni card contiene:
- un'immagine cliccabile che rimanda alla fonte originale;
- titolo e artista dell'opera;
- un pulsante per accedere alla pagina di dettaglio.

### Pagina di dettaglio (`/quadro`)
La `QuadroServlet`:
1. riceve il parametro `id` dalla query string;
2. verifica la validità dell'identificativo;
3. sceglie il layout in base all'orientamento del quadro;
4. mostra l'immagine in dimensioni originali;
5. presenta una tabella con tutte le informazioni dell'opera.

## Requisiti
- JDK 11
- Apache Tomcat 9

## Autore
**Lorenzo Porta**  
Classe 5FIN, Anno scolastico 2025/2026  
ITT "G. Fauser" – Novara, Italia
