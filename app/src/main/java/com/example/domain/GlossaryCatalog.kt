package com.example.domain

/**
 * Glossario didattico unificato dei termini economici e finanziari usati nelle Unità 1–5.
 * Scopo esclusivamente educativo e divulgativo (aggiornamento: 6 dicembre 2026).
 *
 * Scelta editoriale: i meccanismi intuitivi affiancano alla definizione formale una breve metafora
 * "In poche ghiande", mentre concetti puramente fiscali, matematici o normativi restano asciutti e precisi.
 */
object GlossaryCatalog {

  val terms: List<GlossaryTerm> =
    listOf(
      GlossaryTerm(
        id = "arbitraggio",
        term = "Arbitraggio",
        shortTag = "MERCATO",
        unitNumber = 4,
        definition =
          "Operazione che consiste nell'acquistare uno stesso bene o strumento su un mercato dove costa meno e rivenderlo contemporaneamente su un altro dove costa di più, riducendo rapidamente gli scarti di prezzo.",
        squirrelAnalogy =
          "Sul ponte nord una ghianda di faggio costa 2,5 di quercia e sul ponte sud ne costa 3: gli scoiattoli più veloci comprano sul primo ponte e rivendono sul secondo finché i prezzi non si allineano.",
      ),
      GlossaryTerm(
        id = "aum",
        term = "AUM (Assets Under Management)",
        shortTag = "GESTIONE",
        unitNumber = 4,
        definition =
          "Valore complessivo del patrimonio gestito su mandato da un intermediario o fondo per conto di risparmiatori e istituzioni. Non è ricchezza di proprietà del gestore.",
        squirrelAnalogy =
          "È il totale delle ghiande che migliaia di scoiattoli affidano al guardiano della grande dispensa comune: lui le amministra e tiene il registro, ma restano degli scoiattoli.",
      ),
      GlossaryTerm(
        id = "avversione_perdite",
        term = "Avversione alle perdite",
        shortTag = "PSICOLOGIA",
        unitNumber = 5,
        definition =
          "Tendenza documentata dalla teoria del prospetto (Kahneman e Tversky) per cui il dolore psicologico di una perdita pesa circa il doppio rispetto alla gioia di un guadagno della stessa entità.",
        squirrelAnalogy =
          "Perdere 10 ghiande dalla dispensa fa molto più male di quanto rallegri trovarne 10 nuove lungo il sentiero.",
      ),
      GlossaryTerm(
        id = "azione",
        term = "Azione",
        shortTag = "CAPITALE",
        unitNumber = 5,
        definition =
          "Quota di proprietà del capitale di una società. L'azionista partecipa agli utili e alle perdite ed è l'ultimo a essere pagato dopo dipendenti, fornitori e creditori (obbligazionisti compresi).",
        squirrelAnalogy =
          "Invece di ricevere una ricevuta di prestito con promessa fissa, compri una fetta della quercia: se il raccolto è ricco avanza tanto, se la quercia secca puoi perdere tutto.",
      ),
      GlossaryTerm(
        id = "behavior_gap",
        term = "Behavior Gap",
        shortTag = "PSICOLOGIA",
        unitNumber = 5,
        definition =
          "Differenza tra il rendimento pubblicato da un fondo o indice e il rendimento effettivamente ottenuto in media dai risparmiatori, spesso inferiore perché versamenti e ritiri tendono a seguire rialzi e ribassi.",
      ),
      GlossaryTerm(
        id = "bilancia_commerciale",
        term = "Bilancia Commerciale",
        shortTag = "MACRO",
        unitNumber = 4,
        definition =
          "Differenza tra il valore delle esportazioni e quello delle importazioni di beni di un Paese in un dato periodo (componente principale delle esportazioni nette NX).",
        example = "Se un Paese esporta beni per 620 miliardi ed importa per 570 miliardi, il saldo commerciale è +50 miliardi.",
      ),
      GlossaryTerm(
        id = "bolla",
        term = "Bolla speculativa",
        shortTag = "CICLI",
        unitNumber = 5,
        definition =
          "Fase in cui il prezzo di un'attività sale molto oltre i fondamentali economici, sostenuto soprattutto dal credito facile, dall'euforia e dall'aspettativa di rivendere a qualcuno disposto a pagare di più.",
        squirrelAnalogy =
          "Tutti comprano foglie secche a prezzi folli solo perché stamattina il vicino le ha pagate di più, finché non manca l'ultimo compratore.",
      ),
      GlossaryTerm(
        id = "btp_obbligazione",
        term = "Obbligazione e BTP",
        shortTag = "DEBITO",
        unitNumber = 2,
        definition =
          "Titolo di debito con cui chi presta denaro riceve una promessa contrattuale di rimborso a scadenza ed eventuali interessi periodici (cedole). Il BTP è il Buono del Tesoro Poliennale emesso dallo Stato italiano.",
        squirrelAnalogy =
          "È la ricevuta firmata dalla comunità per costruire la diga sul torrente: oggi presti ghiande, in cambio ricevi un interesse fisso e la restituzione a scadenza.",
      ),
      GlossaryTerm(
        id = "buyback",
        term = "Buyback (riacquisto di azioni proprie)",
        shortTag = "AZIONI",
        unitNumber = 5,
        definition =
          "Operazione con cui una società utilizza parte degli utili o della cassa per riacquistare proprie azioni sul mercato, riducendo il numero di azioni in circolazione.",
        squirrelAnalogy =
          "La società ricompra e ritira alcune fette della quercia: le fette rimaste diventano ciascuna una porzione più grande dello stesso albero.",
      ),
      GlossaryTerm(
        id = "cagr",
        term = "CAGR (Tasso Annuo Composto)",
        shortTag = "MATEMATICA",
        unitNumber = 2,
        definition =
          "Tasso di crescita medio annuo equivalente che porta un valore iniziale a quello finale nell'arco di più anni, ipotizzando una crescita regolare composta.",
        example = "Passare da 100 a 121 in 2 anni corrisponde a un CAGR del +10% annuo.",
      ),
      GlossaryTerm(
        id = "capitalizzazione",
        term = "Capitalizzazione di mercato",
        shortTag = "AZIONI",
        unitNumber = 5,
        definition =
          "Valore complessivo attribuito dal mercato a una società quotata, calcolato moltiplicando il prezzo di una singola azione per il numero totale di azioni esistenti.",
        squirrelAnalogy =
          "Se una quercia è divisa in 1.000 fette e ogni fetta oggi si scambia a 20 ghiande, il mercato valuta l'intera quercia 20.000 ghiande.",
      ),
      GlossaryTerm(
        id = "cfd_leva",
        term = "CFD e Leva finanziaria",
        shortTag = "DERIVATI",
        unitNumber = 5,
        definition =
          "Strumenti derivati o contratti per differenza che amplificano sia i guadagni sia le perdite rispetto al capitale iniziale versato, con il rischio di perdere rapidamente l'intero importo o più del margine.",
        example = "Le informative obbligatorie mostrano che la maggior parte dei conti al dettaglio in CFD (spesso 70–90%) chiude in perdita.",
      ),
      GlossaryTerm(
        id = "correlazione",
        term = "Correlazione (ρ)",
        shortTag = "PORTAFOGLIO",
        unitNumber = 5,
        definition =
          "Misura statistica compresa tra −1 (movimenti opposti) e +1 (movimenti identici) che indica quanto due attività tendono a muoversi insieme. Nelle crisi forti le correlazioni possono salire verso +1.",
        squirrelAnalogy =
          "La bancarella degli ombrelli e quella dei ventagli hanno correlazione negativa: quando piove una incassa e l'altra no, ma sotto una grandinata che chiude il sentiero perdono entrambe.",
      ),
      GlossaryTerm(
        id = "debito_deficit",
        term = "Deficit vs Debito pubblico",
        shortTag = "FINANZA PUBBLICA",
        unitNumber = 2,
        definition =
          "Il deficit è lo sbilancio di un singolo anno tra spese ed entrate dello Stato; il debito è lo stock complessivo accumulato sommando i deficit degli anni precedenti al netto di eventuali avanzi.",
      ),
      GlossaryTerm(
        id = "dfr_bce",
        term = "DFR (Tasso sui depositi BCE)",
        shortTag = "BANCHE CENTRALI",
        unitNumber = 3,
        definition =
          "Tasso che la Banca Centrale Europea riconosce alle banche sui depositi overnight presso l'Eurosistema; funge da riferimento principale per la politica monetaria dell'area euro.",
        squirrelAnalogy =
          "È la tariffa base che la Quercia Centrale riconosce alle banche del bosco quando lasciano ghiande in custodia da lei per una notte.",
      ),
      GlossaryTerm(
        id = "dividendo",
        term = "Dividendo e Dividend Yield",
        shortTag = "AZIONI",
        unitNumber = 5,
        definition =
          "Quota di utile che una società decide di distribuire agli azionisti. Il rendimento da dividendo si calcola dividendo il dividendo annuo per il prezzo corrente dell'azione; allo stacco il prezzo tende a scendere di un importo simile.",
        example = "Dividendo di 0,50 € su un'azione che quota 20 € equivale a un dividend yield del 2,5%.",
      ),
      GlossaryTerm(
        id = "drawdown",
        term = "Drawdown",
        shortTag = "RISCHIO",
        unitNumber = 5,
        definition =
          "Perdita percentuale massima subita da un valore rispetto a un picco precedente prima che venga raggiunto un nuovo massimo.",
        squirrelAnalogy =
          "È la profondità della buca tra il momento in cui la tua dispensa toccava il record e il punto più basso dell'inverno.",
        example = "Un calo del −50% richiede un successivo +100% per tornare al valore iniziale.",
      ),
      GlossaryTerm(
        id = "duration",
        term = "Duration",
        shortTag = "OBBLIGAZIONI",
        unitNumber = 2,
        definition =
          "Misura approssimativa della sensibilità del prezzo di un'obbligazione a tasso fisso alle variazioni dei tassi di interesse: più lunga è la scadenza residua, più il prezzo oscilla quando cambiano i tassi.",
        squirrelAnalogy =
          "Una ricevuta che scade tra 20 anni oscilla molto di più di una che scade tra 2 anni quando cambiano i tassi nel bosco.",
      ),
      GlossaryTerm(
        id = "effetto_disposizione",
        term = "Effetto disposizione",
        shortTag = "PSICOLOGIA",
        unitNumber = 5,
        definition =
          "Tendenza comportamentale a vendere troppo presto le posizioni in guadagno per incassare subito e a trattenere troppo a lungo quelle in perdita per evitare di renderle definitive.",
      ),
      GlossaryTerm(
        id = "etf",
        term = "ETF (Exchange-Traded Fund)",
        shortTag = "STRUMENTI",
        unitNumber = 4,
        definition =
          "Fondo negoziato in borsa che replica in modo trasparente l'andamento di un indice (azionario, obbligazionario o di materie prime), generalmente con costi correnti molto contenuti.",
        squirrelAnalogy =
          "È un paniere già pronto con centinaia di piccole fette di querce diverse: con una sola quota non dipendi da un unico albero.",
      ),
      GlossaryTerm(
        id = "euribor_eurirs",
        term = "Euribor ed Eurirs",
        shortTag = "TASSI",
        unitNumber = 3,
        definition =
          "Tassi interbancari europei usati come parametro nei mutui: l'Euribor riflette il costo del denaro a breve termine (mutui variabili), mentre l'Eurirs (IRS) è il riferimento delle scadenze lunghe (mutui a tasso fisso).",
      ),
      GlossaryTerm(
        id = "fan_chart",
        term = "Fan Chart (Cono di incertezza)",
        shortTag = "PREVISIONE",
        unitNumber = 4,
        definition =
          "Grafico a ventaglio usato dalle banche centrali per mostrare che ogni previsione è un intervallo di probabilità che si allarga man mano che ci si sposta in avanti nel tempo.",
        squirrelAnalogy =
          "Indovinare quante ghiande serviranno domani è quasi preciso; prevedere quelle del prossimo inverno apre un ventaglio molto largo.",
      ),
      GlossaryTerm(
        id = "fomo_gregge",
        term = "FOMO ed Effetto gregge",
        shortTag = "PSICOLOGIA",
        unitNumber = 5,
        definition =
          "FOMO (Fear Of Missing Out) è il timore di restare esclusi da un rialzo già avvenuto; l'effetto gregge è la spinta a imitare le scelte della maggioranza senza verificare i fondamentali.",
        squirrelAnalogy =
          "Cento scoiattoli corrono verso una quercia lontana solo perché il nono ha visto correre l'ottavo, e il ritardatario arriva quando le ghiande costano già carissime.",
      ),
      GlossaryTerm(
        id = "imposta_bollo",
        term = "Imposta di bollo e IVAFE",
        shortTag = "FISCO IT",
        unitNumber = 5,
        definition =
          "Imposta patrimoniale annua applicata in Italia su molti strumenti e depositi titoli (di norma 0,2% sul valore di fine periodo; per attività finanziarie detenute all'estero si applica l'IVAFE).",
      ),
      GlossaryTerm(
        id = "inflazione_ipc",
        term = "Inflazione e Deflazione (IPC)",
        shortTag = "PREZZI",
        unitNumber = 3,
        definition =
          "L'inflazione è l'aumento generalizzato e persistente dei prezzi che riduce il potere d'acquisto della moneta; la deflazione è la diminuzione prolungata dei prezzi. Si misura soprattutto tramite l'Indice dei Prezzi al Consumo (IPC).",
        squirrelAnalogy =
          "Hai sempre le stesse 100 ghiande nella dispensa, ma con l'inflazione prima ci compravi 20 noci e ora solo 12: la dispensa è intatta, ma compra meno.",
      ),
      GlossaryTerm(
        id = "interesse_composto",
        term = "Interesse composto",
        shortTag = "MATEMATICA",
        unitNumber = 2,
        definition =
          "Meccanismo per cui gli interessi maturati in un periodo si sommano al capitale e producono a loro volta nuovi interessi nei periodi successivi, creando una crescita esponenziale nel tempo.",
        squirrelAnalogy =
          "Se non mangi subito le ghiande prodotte quest'anno ma le ripianti accanto alle prime, l'anno prossimo anche i nuovi frutti genereranno altre ghiande.",
      ),
      GlossaryTerm(
        id = "liquidita",
        term = "Liquidità",
        shortTag = "PIANIFICAZIONE",
        unitNumber = 5,
        definition =
          "Capacità di trasformare rapidamente una somma o uno strumento in denaro spendibile senza costi elevati né forti perdite di valore sul capitale.",
        squirrelAnalogy =
          "Sono le ghiande tenute nella tasca vicino all'ingresso della tana: non producono frutti, ma sono pronte subito se arriva un imprevisto.",
      ),
      GlossaryTerm(
        id = "orizzonte_temporale",
        term = "Orizzonte temporale",
        shortTag = "PIANIFICAZIONE",
        unitNumber = 5,
        definition =
          "Tempo mancante al momento in cui una somma dovrà essere utilizzata. Un orizzonte breve lascia meno tempo per assorbire eventuali ribassi; uno lungo offre più tempo ma non garantisce recuperi.",
        squirrelAnalogy =
          "Le ghiande che ti servono tra sei mesi per riparare il tetto non possono restare esposte al maltempo come quelle che userai tra trent'anni.",
      ),
      GlossaryTerm(
        id = "overfitting",
        term = "Overfitting",
        shortTag = "MODELLI",
        unitNumber = 4,
        definition =
          "Difetto di un modello statistico con troppi parametri che si adatta perfettamente ai dati passati, memorizzandone però anche il rumore casuale e perdendo affidabilità sui dati futuri.",
      ),
      GlossaryTerm(
        id = "pac",
        term = "PAC (Piano di Accumulo del Capitale)",
        shortTag = "MECCANISMI",
        unitNumber = 5,
        definition =
          "Modalità di versamento periodico di un importo fisso a intervalli regolari. Con importo costante si acquistano più quote quando il prezzo è basso e meno quando è alto, ma non protegge da eventuali perdite.",
        squirrelAnalogy =
          "Pianti 100 ghiande ogni stagione a prescindere dal meteo: quando le fette costano metà ne prendi il doppio, ma se il bosco continua a scendere il totale può comunque valere meno del versato.",
      ),
      GlossaryTerm(
        id = "pe_ratio",
        term = "P/E (Price / Earnings)",
        shortTag = "AZIONI",
        unitNumber = 5,
        definition =
          "Rapporto tra il prezzo di un'azione e l'utile per azione attuale: indica quanti anni di utili correnti sono incorporati nel prezzo. Il suo inverso (E/P) è il rendimento da utili, non un rendimento garantito.",
        example = "Fetta da 20 ghiande con utile di 1 ghianda l'anno: P/E = 20 (E/P = 5%).",
      ),
      GlossaryTerm(
        id = "pil_nominale_reale",
        term = "PIL Nominale vs PIL Reale",
        shortTag = "MACRO",
        unitNumber = 1,
        definition =
          "Il PIL nominale valuta beni e servizi finali ai prezzi correnti dell'anno in corso; il PIL reale fissa i prezzi a un anno base per misurare solo la variazione effettiva dei volumi prodotti.",
        squirrelAnalogy =
          "Se i fornai sfornano le stesse identiche torte ma il prezzo sale da 10 a 12 ghiande per una grandinata, il registro nominale cresce ma sulla tavola c'è lo stesso cibo.",
      ),
      GlossaryTerm(
        id = "ppa",
        term = "PPA (Parità dei Poteri d'Acquisto)",
        shortTag = "CONFRONTI",
        unitNumber = 1,
        definition =
          "Criterio di conversione che corregge il tasso di cambio tenendo conto del diverso livello locale dei prezzi, per confrontare meglio quanto beni e servizi si possono davvero acquistare nei diversi Paesi.",
        squirrelAnalogy =
          "Con 20 ghiande nella Valle dei Noccioli compri quattro zuppe invece di una alla Grande Quercia: conta quante zuppe compri nel tuo bosco.",
      ),
      GlossaryTerm(
        id = "premio_rischio",
        term = "Premio per il rischio azionario",
        shortTag = "STORIA",
        unitNumber = 5,
        definition =
          "Differenza storicamente osservata in certi mercati tra il rendimento totale delle azioni e quello dei titoli di Stato a brevissima scadenza. È una statistica storica e non una garanzia per il futuro.",
      ),
      GlossaryTerm(
        id = "punto_base",
        term = "Punto base (bps)",
        shortTag = "MISURE",
        unitNumber = 2,
        definition =
          "Unità di misura pari a un centesimo di punto percentuale (0,01%). Si usa per tassi di interesse e spread.",
        example = "Uno spread di 100 punti base equivale esattamente all'1,00% di differenza.",
      ),
      GlossaryTerm(
        id = "qe",
        term = "Quantitative Easing (QE)",
        shortTag = "BANCHE CENTRALI",
        unitNumber = 3,
        definition =
          "Strumento non convenzionale con cui una banca centrale acquista titoli sul mercato secondario creando riserve bancarie per immettere liquidità e contenere i rendimenti a lungo termine.",
      ),
      GlossaryTerm(
        id = "redditi_capitale_diversi",
        term = "Redditi di capitale e Redditi diversi",
        shortTag = "FISCO IT",
        unitNumber = 5,
        definition =
          "Due categorie fiscali italiane (normativa a dicembre 2026): dividendi e proventi positivi di ETF armonizzati rientrano di norma tra i redditi di capitale e non compensano le minusvalenze, che ricadono tra i redditi diversi.",
      ),
      GlossaryTerm(
        id = "rendimento_reale",
        term = "Rendimento reale",
        shortTag = "PREZZI",
        unitNumber = 3,
        definition =
          "Variazione effettiva del potere d'acquisto di un capitale dopo aver sottratto l'inflazione dal rendimento nominale.",
        example = "Un rendimento nominale del 5% con inflazione al 2% genera un potere d'acquisto reale di circa +2,9% annuo.",
      ),
      GlossaryTerm(
        id = "ribilanciamento",
        term = "Ribilanciamento",
        shortTag = "PORTAFOGLIO",
        unitNumber = 5,
        definition =
          "Procedura che riporta i pesi delle componenti di un portafoglio ai valori iniziali vendendo parte di ciò che è salito in proporzione e comprando ciò che è sceso, sostenendo eventuali costi e imposte.",
      ),
      GlossaryTerm(
        id = "rischio_specifico_mercato",
        term = "Rischio specifico vs Rischio di mercato",
        shortTag = "RISCHIO",
        unitNumber = 5,
        definition =
          "Il rischio specifico riguarda una singola impresa o settore e può essere ridotto diversificando; il rischio di mercato (sistematico) coinvolge l'intero sistema economico e non si elimina con la diversificazione.",
        squirrelAnalogy =
          "Il fungo su una sola quercia lo eviti spargendo le ghiande su più alberi; la grande gelata di tutto il bosco colpisce comunque tutte le querce.",
      ),
      GlossaryTerm(
        id = "scala_logaritmica",
        term = "Scala logaritmica",
        shortTag = "GRAFICI",
        unitNumber = 1,
        definition =
          "Scala in cui distanze visive uguali rappresentano variazioni percentuali uguali (per esempio raddoppi o +10%), utile per leggere crescite pluriennali senza distorsioni.",
      ),
      GlossaryTerm(
        id = "spread",
        term = "Spread",
        shortTag = "OBBLIGAZIONI",
        unitNumber = 2,
        definition =
          "Differenziale di rendimento richiesto dal mercato per prestare denaro a un emittente rispetto a un altro considerato riferimento più solido sulla stessa scadenza (es. BTP vs Bund a 10 anni).",
        squirrelAnalogy =
          "Se due scoiattoli chiedono ghiande in prestito ma uno è ritenuto meno affidabile, per fargli credito gli altri chiedono un interesse extra.",
      ),
      GlossaryTerm(
        id = "survivorship_bias",
        term = "Survivorship bias",
        shortTag = "STATISTICA",
        unitNumber = 5,
        definition =
          "Distorsione nell'analisi storica che si verifica osservando quasi soltanto i mercati, i fondi o le società che hanno avuto successo e sono sopravvissuti, trascurando quelli falliti o stagnanti.",
      ),
      GlossaryTerm(
        id = "taeg",
        term = "TAEG (Tasso Annuo Effettivo Globale)",
        shortTag = "CREDITO",
        unitNumber = 2,
        definition =
          "Indicatore sintetico del costo complessivo annuo di un finanziamento o prestito, comprensivo di interessi nominali, spese di istruttoria e commissioni obbligatorie.",
        example = "Su 2.000 € dovuti per un anno al 20% di TAEG, il costo annuo indicativo è 400 €.",
      ),
      GlossaryTerm(
        id = "ter",
        term = "TER (Spese correnti)",
        shortTag = "COSTI",
        unitNumber = 4,
        definition =
          "Percentuale annua complessiva prelevata da un fondo o ETF per gestione, amministrazione e custodia. A differenza dei rendimenti incerti, i costi incidono in modo certo sul risultato.",
        example = "Un punto percentuale in più di costi annui riduce il risultato dopo 30 anni di circa un quarto a parità di rendimento lordo.",
      ),
      GlossaryTerm(
        id = "volatilita",
        term = "Volatilità",
        shortTag = "RISCHIO",
        unitNumber = 5,
        definition =
          "Misura statistica (deviazione standard annualizzata) di quanto i rendimenti di uno strumento si disperdono attorno alla propria media nel tempo.",
        squirrelAnalogy =
          "È quanto sballonzola l'altalena dei prezzi della quercia tra un mese di sole e uno di gelata.",
      ),
    ).sortedBy { it.term.lowercase() }
}
