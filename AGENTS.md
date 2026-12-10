# Cope · Panthera

Cliente Cope. Usa la skill `standard-panthera` per i meccanismi comuni Panthera/THIP e consulta i suoi riferimenti in base al lavoro richiesto. Per un nuovo sviluppo, chiedi il numero di fix se manca. Ricava le regole aziendali dai requisiti e dalle evidenze di Cope. Evita di importare personalizzazioni o regole di altri clienti.

## Struttura locale

- `5.1/src` è la radice Java configurata in Eclipse. Usa `5.1/sql` per gli script SQL e i replacement, `5.1/websrc` per i sorgenti web e `5.1/tddml` per i file TDDML.
- `5.1/fix`, `5.1/doc`, `5.1/jars`, `5.1/lib` e `5.1/rpt` sono directory di supporto locali. `conf` contiene le configurazioni applicative e SQL Server. `WebContent` contiene le risorse web e `tools` gli strumenti locali.
- Il progetto usa il builder Java di Eclipse (`.project`) e scrive l'output in `lib` secondo `.classpath`. Usa il build Eclipse con le dipendenze del workspace risolte. Se manca una dipendenza, riporta separatamente i controlli statici, la compilazione e le prove a runtime.

## Versione Panthera

- Il riferimento per sviluppo e compilazione è **Panthera 5.2.0**. Il `.classpath` attivo dipende da `/PTH_5.2.0`, presente come progetto affiancato. `K:/ThipRil/FIXWEB/Cope/ContextInfo.txt` riporta `VRM: 5.2.0` e `Versione WebApp: 3.3.2` per l'istanza documentata.
- Mantieni `5.1` come percorso della struttura locale e di ThipPers. `.classpath_` contiene la configurazione precedente con `/PTH_5.1.0` e `/MOD_PTH`. `.classpath_mod` è un modello parametrico. Usa `.classpath` per risolvere la configurazione corrente.

## Namespace e replacement

- Per nuove classi specifiche di Cope segui `it.cope.thip.<area>` e il prefisso `Y` osservato nei replacement. Verifica package, nome qualificato e mapping per l'area interessata.
- Il progetto usa anche classi `it.softre.thip.*`. Mantieni il package stabilito per i componenti esistenti e verifica le dipendenze fra package. `it.thera.thip.*` identifica le classi di base Panthera nei replacement. In ThipPers Cope esistono anche sorgenti in quel namespace, da verificare puntualmente se coinvolti.
- Usa `K:/ThipRil/FIXWEB/Cope/ContextInfo.txt` come riscontro dei replacement pubblicati. Ad esempio, `it.thera.thip.vendite.ordineVE.OrdineVenditaRigaPrm` e il relativo Table Manager sono mappati a `it.cope.thip.vendite.ordineVE.YOrdineVenditaRigaPrm` e `YOrdineVenditaRigaPrmTM`. I sorgenti corrispondenti sono in `T:/ThipPers/Cope/5.1/src`.
- Se intervieni su `DocumentoAcqRigaPrm`, verifica il replacement richiesto dalla fix. Il catalogo consultato indica la classe in `it.cope.thip.acquisti.documentoAC`, mentre il `YDocumentoAcqRigaPrmTM` locale usa `it.softre.thip.acquisti.documentoAC.YDocumentoAcqRigaPrm` come `CLASS_NAME`. Verifica insieme classe applicativa, Table Manager e descrittore prima di aggiornare il mapping.

## Table Manager e tabelle di estensione

- Nei nuovi TM derivati usa `private static final String CLASS_NAME` con il nome qualificato del business object personalizzato e passalo a `setObjClassName(CLASS_NAME)`. Usa una stringa letterale quando il TM standard segue questa forma per evitare cicli di caricamento, come `OrdineAcquistoRigaPrmTM` in Panthera 5.2.0.
- Quando aggiungi solo un campo a un TM esistente, conserva `CLASS_NAME` e la chiamata a `setObjClassName(...)` nella forma già presente.
- Inizializza esplicitamente i nuovi attributi booleani Java alla dichiarazione, per esempio `private boolean iPrezzoSpeciale = false;`. Per gli attributi persistenti, usa il default richiesto dal dominio e mantienilo coerente con il default della colonna e del dizionario.
- Per le nuove tabelle di estensione Cope ometti il suffisso di versione anche quando è presente nella tabella standard. La fix 72801 usa `YORDACQ_RIG_PRM` per estendere `ORDACQ_RIG_PRM_V01`.
- Nei file `FILL_DATA` scrivi ciascun `INSERT ... SELECT` su una sola riga. Quando lo script deve poter essere rieseguito, usa `NOT EXISTS` sulla chiave completa della tabella di estensione per inserire solo le righe mancanti e conservare i valori già impostati.

## Dipendenze Eclipse

| Voce attiva | Origine |
| --- | --- |
| `/PTH_5.2.0` | Progetto Panthera del workspace. Il suo `.classpath` esporta `LibThip` per le classi standard e `LibThermFw` per il framework Thera Therm (`com.thera.thermfw.*`). |
| `LibFixWeb`, `RptFixWeb` | `K:/ThipRil/FIXWEB/Cope/lib` e `K:/ThipRil/FIXWEB/Cope/rpt`, raggiungibili durante la verifica. Il classpath associa `K:/ThipRil/FIXWEB/Cope/src` a `LibFixWeb`. |
| `LibThipPers` | `T:/ThipPers/Cope/5.1/lib`, raggiungibile. Il classpath associa `T:/ThipPers/Cope/5.1/src` a questa voce. |
| Librerie utente e JRE | `DevPortalTools`, `Tomcat9.0_8086`, `SQLServer` e il container JRE di Eclipse. `conf/db/SQLServer/JavaVMVersion.txt` registra `25.211-b12` (Java 8). Verifica la JRE effettivamente selezionata in Eclipse. |
| Risorse locali | `conf/db/SQLServer`, `conf/commons`, `WebContent/dtd`, `WebContent/WEB-INF/classes`, `5.1/lib` e `5.1/rpt`. |

`.project` dichiara anche `RptThipPers`, assente dal `.classpath` attivo. Il relativo percorso `T:/ThipPers/Cope/5.1/rpt` non è disponibile nella verifica locale. La configurazione è stata verificata staticamente. Il contenuto delle librerie utente, il build Eclipse e il runtime restano da verificare quando richiesti dal lavoro.

## Javadoc e revisioni Java

Per la prima stesura di una classe usa la Javadoc iniziale senza descrizione della classe, seguita dal blocco `Revisions` con la dicitura `Prima stesura`. Sostituisci `72XXX` con il numero della fix e usa la data effettiva in formato `gg/mm/aaaa` in entrambi i blocchi. I marcatori delle modifiche si usano sulle classi esistenti.

```java
/**
 * <p></p>
 *
 * <p>
 * Company: Softre Solutions<br>
 * Author: Daniele Signoroni<br>
 * Date: gg/mm/aaaa
 * </p>
 */
/*
 * Revisions:
 * Number   Date        Owner    Description
 * 72XXX    gg/mm/aaaa  DSSOF3   Prima stesura
 */
```

Per una fix su una classe esistente conserva la Javadoc, l'autore originale e lo storico. Aggiungi al blocco `Revisions` numero assegnato, data, `DSSOF3` e una breve descrizione.

Per marcare le modifiche a una classe esistente usa il numero effettivo della fix al posto di `72XXX`.

- Per una singola riga aggiunta o modificata, anche un import, aggiungi `//72XXX` in coda.
- Per più righe consecutive, metti `//72XXX <` sulla riga prima del blocco e `//72XXX >` sulla riga dopo.
