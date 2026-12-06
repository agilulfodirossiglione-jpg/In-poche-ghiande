package com.example.domain

import com.example.R

internal val unit3Lessons: List<LessonModule> =
  listOf(
    LessonModule(
      id = 6,
      number = 6,
      unitNumber = 3,
      unitTitle = "Moneta, Inflazione & Tassi BCE",
      shortTitle = "Inflazione & IPC",
      fullTitle = "Inflazione, IPC e Deflatore del PIL",
      subtitle = "Potere d'acquisto, panieri dei prezzi, spinte monetarie e di offerta e ridistribuzione della ricchezza",
      badgeName = "Guardiano della Dispensa",
      xpReward = 100,
      podcastAudioResId = R.raw.mod_6,
      squirrelStory =
        "Le ghiande sono i soldi. Se un autunno la quercia ne produce il doppio, nessuno è diventato più ricco: è cambiato solo quante ghiande servono per comprare una noce. Se succede una volta, è un salto dei prezzi; se continua anno dopo anno, è inflazione: prezzi che salgono in modo diffuso e persistente.\n\n" +
          "**L'autunno abbondante**\n" +
          "Piove al momento giusto e la quercia produce diecimila ghiande invece di cinquemila. Le dispense si riempiono. All'inizio sembra una fortuna collettiva: tutti hanno più ghiande di prima, e nessuno si chiede a cosa servano.\n\n" +
          "**Il prezzo della noce**\n" +
          "Il castoro che vende noci osserva la stessa scena. Sa che gli scoiattoli hanno dispense piene e che le noci sono sempre quelle. Alza il prezzo da cinque a otto ghiande. Non è cattiveria: ci sono più ghiande che noci, e il prezzo misura la scarsità relativa, non la quantità di denaro.\n\n" +
          "**Chi perde senza accorgersene**\n" +
          "Lo scoiattolo che aveva cento ghiande da parte prima comprava venti noci, ora ne compra dodici. Nessuno gli ha rubato niente, la dispensa è intatta. Ha perso potere d'acquisto: la stessa quantità di denaro compra meno. È una tassa silenziosa che nessuno ha votato.\n\n" +
          "**Perché non zero**\n" +
          "La Grande Quercia non punta a zero, punta al 2%. Un filo di inflazione permette ai salari reali di aggiustarsi senza tagliare quelli nominali, che nessuno accetta di vedersi ridurre, spinge a comprare oggi invece di rimandare e lascia spazio per abbassare i tassi quando arriva una crisi. Con la deflazione tutti aspettano, i prezzi scendono ancora, e l'economia si blocca.",
      realMechanisms =
        "**Le due spinte dell'inflazione**\n" +
          "Da un lato c'è la **spinta monetaria e di domanda**: se circola più denaro o troppa domanda rispetto ai beni disponibili, i prezzi salgono. Dall'altro c'è la **spinta da offerta**: se scarseggiano energia, gas o materie prime, i prezzi salgono anche senza nuova moneta, come nel 2022 con il gas europeo arrivato a oltre dieci volte i livelli abituali.\n\n" +
          "**I tre termometri dei prezzi**\n" +
          "• **IPC (Indice dei Prezzi al Consumo):** segue un paniere fisso rappresentativo degli acquisti delle famiglie, inclusi beni importati come carburanti ed energia.\n" +
          "• **IPP (Indice dei Prezzi alla Produzione):** rileva i listini all'ingrosso all'uscita delle fabbriche, anticipando spesso le tensioni al dettaglio.\n" +
          "• **Deflatore del PIL:** calcolato come (PIL Nominale / PIL Reale) × 100, misura i prezzi di tutta la produzione interna finale ed esclude le importazioni.",
      evidenceAndFoundations =
        "**I numeri, non le sensazioni**\n" +
          "Nell'ottobre 2022 l'inflazione dell'eurozona toccò il 10,6%, il massimo dalla nascita dell'euro. Tra il 2024 e il 2025 rientrò intorno al 2%, ma nel 2026 è risalita (stima preliminare di novembre: 3,7% nell'eurozona dopo il 4,0% di ottobre; 5,5% in Italia) spinta dai prezzi dell'energia legati al conflitto in Medio Oriente. La storia ricorda quanto siano pericolosi gli estremi: nel 1923 l'iperinflazione tedesca cancellò i risparmi monetari della classe media in meno di due anni; tra il 1979 e il 1981 la Fed di Paul Volcker portò i tassi vicino al 20% per fermare un'inflazione al 14,8%, pagando il prezzo di due recessioni ravvicinate.",
      concreteImpact =
        "**Chi guadagna e chi perde: la ridistribuzione silenziosa**\n" +
          "• **Stipendi:** conta il salario reale, non quello nominale. Se l'inflazione corre all'8% e l'aumento contrattuale è del 3%, perdi circa il 4,6% di potere d'acquisto anche con una busta paga più alta.\n" +
          "• **Mutui:** con un tasso variabile la rata può salire ad esempio da 500 a 700 euro in un anno; con un tasso fisso la rata nominale resta identica mentre i prezzi salgono, riducendone il peso reale.\n" +
          "• **Risparmio:** un conto allo 0,5% con inflazione all'8% perde circa il 7% l'anno in termini reali — tenere i soldi fermi non è mai davvero neutro.",
      goldenRule =
        "L'inflazione erode silenziosamente risparmi e stipendi fissi mentre alleggerisce il peso reale dei debiti a tasso fisso; per misurarla occorre distinguere tra paniere delle famiglie (IPC) e produzione interna (Deflatore del PIL).",
      visualDescription =
        "Il barattolo delle ghiande accanto al termostato e al topolino che rosicchia il potere d'acquisto.",
      miniGameTitle = "Termostato contro il Topolino",
      miniGameHint =
        "Regola la pressione dei prezzi (inflazione) e la risposta del termostato monetario per osservare il potere d'acquisto reale su 10–20 anni.",
      miniGameType = MiniGameType.INFLATION_THERMOSTAT,
      checkpoint =
        CheckpointQuestion(
          question =
            "Qual è una differenza fondamentale tra IPC e Deflatore del PIL?",
          options =
            listOf(
              "L'IPC segue un paniere di consumi delle famiglie (compresi i beni importati), il Deflatore i prezzi di tutta la produzione interna",
              "L'IPC rileva solo i prezzi all'ingrosso all'uscita delle fabbriche, il Deflatore solo quelli al dettaglio nei negozi",
              "Il Deflatore esclude sempre gli investimenti delle imprese, mentre l'IPC li comprende nel suo paniere di beni",
            ),
          correctIndex = 0,
          feedbackCorrect =
            "Corretto: l'IPC riflette il costo della vita delle famiglie, inclusi beni importati come l'energia estera; il Deflatore copre invece tutta la produzione realizzata all'interno del Paese.",
          feedbackIncorrect =
            "Ricorda la formula del Deflatore (PIL nominale / PIL reale): riguarda tutta la produzione interna, mentre l'IPC guarda il paniere di spesa delle famiglie.",
        ),
    ),
    LessonModule(
      id = 7,
      number = 7,
      unitNumber = 3,
      unitTitle = "Moneta, Inflazione & Tassi BCE",
      shortTitle = "Tassi BCE",
      fullTitle = "I Tassi BCE e la Trasmissione all'Economia",
      subtitle = "Target 2%, i tre tassi di Francoforte, ciclo 2022–2026, Euribor/Eurirs e ritardo di trasmissione",
      badgeName = "Regista di Francoforte",
      xpReward = 100,
      podcastAudioResId = R.raw.mod_7,
      squirrelStory =
        "Le ghiande sono i soldi, e qualcuno deve regolare la temperatura del bosco prima che i prezzi brucino tutto o che il freddo congeli gli scambi.\n\n" +
          "**La banca delle banche**\n" +
          "Nel Grande Bosco c'è una Quercia Centrale che custodisce le ghiande comuni e le presta alle banche locali. Non presta ghiande direttamente agli scoiattoli singoli, ma fissa tre tariffe ufficiali per tutte le banche del bosco: quanto riconosce a chi lascia ghiande depositate da lei per una notte, quanto chiede per prestiti settimanali e quanto fa pagare i prestiti d'emergenza.\n\n" +
          "**Come si propaga la stretta**\n" +
          "Quando troppe ghiande inseguono poche noci e i prezzi salgono in fretta, la Quercia Centrale alza il costo del denaro. Ogni banca locale fa un calcolo immediato: se la Quercia Centrale paga il 2,5% o il 4% sicuro sui depositi, non può più prestare ghiande a una famiglia per costruire la tana al 2%. Così le banche alzano subito gli interessi sui prestiti tra loro e poi sui mutui.\n\n" +
          "**L'effetto collaterale e il ritardo**\n" +
          "Chi ha un mutuo variabile paga di più ogni mese e chi voleva ingrandire la tana rimanda i lavori. La domanda rallenta e, dopo un ritardo fisiologico lungo le tubature del credito, anche la corsa dei prezzi frena. Il termostato raffredda i prezzi ma stringe le tasche: non esiste un tasso che sistemi tutto, esiste un compromesso.",
      realMechanisms =
        "**Il mandato e i tre tassi ufficiali**\n" +
          "La Banca Centrale Europea (BCE) ha il mandato della stabilità dei prezzi, definito come un'inflazione simmetrica attorno al 2% nel medio termine sull'Area Euro. Governa il costo della moneta attraverso tre tassi ufficiali:\n" +
          "1. **Tasso sui depositi (DFR – Deposit Facility Rate):** ciò che la BCE paga alle banche per la liquidità depositata *overnight*; in presenza di liquidità abbondante è il vero pavimento dei tassi di mercato monetario.\n" +
          "2. **Tasso sulle operazioni di rifinanziamento principali (MRO):** il costo del credito settimanale per le banche.\n" +
          "3. **Tasso sulle operazioni di rifinanziamento marginale (MLF):** il tetto per la liquidità d'emergenza.\n\n" +
          "**Euribor ed Eurirs: i due canali verso le famiglie**\n" +
          "Da Francoforte l'impulso si trasmette attraverso due riferimenti di mercato:\n" +
          "• **Euribor (breve termine):** segue quasi in tempo reale i tassi BCE e le attese sulle prossime riunioni, guidando i mutui a tasso variabile.\n" +
          "• **Eurirs / Interest Rate Swap (10–30 anni):** incorpora le aspettative pluriennali su tassi e inflazione e serve da riferimento per i mutui a tasso fisso.",
      evidenceAndFoundations =
        "**I numeri del ciclo 2022–2026**\n" +
          "Dopo gli anni dei tassi negativi (DFR al -0,50% fino a metà 2022), davanti all'inflazione al 10,6% dell'ottobre 2022 la BCE effettuò la stretta più rapida della sua storia: dieci rialzi in quattordici mesi fino al 4,00% sul tasso sui depositi. Rientrata l'inflazione verso il 2% nel 2024–2025, la BCE tagliò i tassi; quando però nel 2026 una nuova spinta energetica legata al conflitto in Medio Oriente ha riportato i prezzi al 3,7%–4,0% nell'eurozona (5,5% in Italia a novembre), Francoforte è tornata ad alzare i tassi a giugno e settembre 2026 fino al 2,50% sui depositi. Il 29 ottobre li ha lasciati invariati; la prossima riunione è il 17 dicembre 2026. Un tasso più alto non abbassa il prezzo del petrolio, ma evita che i rincari si trasmettano a salari e listini.",
      concreteImpact =
        "**Il ritardo di trasmissione e l'impatto sulla rata**\n" +
          "Secondo la ricerca empirica di BCE e Banca d'Italia, i mercati finanziari reagiscono in pochi giorni, i nuovi mutui in pochi mesi, mentre l'effetto pieno sui prezzi al consumo arriva con un **ritardo di trasmissione di circa 12–18 mesi**. Sul bilancio familiare, quando il tasso di riferimento sale di 1 punto percentuale, la rata di un mutuo a 25 anni cresce di circa l'11–12% (ad esempio da 600 a circa 670 euro al mese). Sui variabili l'effetto scatta ai ricalcoli periodici; sui fissi già stipulati la rata resta invariata.",
      goldenRule =
        "I tassi BCE fissano il pavimento del costo del denaro nell'Eurozona: si riflettono rapidamente su Euribor, Eurirs e mutui, ma frenano l'inflazione con un ritardo di 12–18 mesi.",
      visualDescription =
        "La Quercia Centrale che regola la valvola monetaria da cui scendono Euribor, mutui e rendimenti bancari.",
      miniGameTitle = "Trasmissione Tassi BCE → Mutuo & Risparmi",
      miniGameHint =
        "Sposta il tasso sui depositi BCE (DFR) da 0% a 4,5% per calcolare l'impatto su Euribor, rata di un mutuo da 150.000€ (25 anni) e rendimento dei depositi.",
      miniGameType = MiniGameType.ECB_RATES_TRANSMISSION,
      checkpoint =
        CheckpointQuestion(
          question =
            "Quando la BCE alza rapidamente il tasso sui depositi per riportare l'inflazione verso il 2%, quale catena di effetti si attiva?",
          options =
            listOf(
              "I mutui variabili scendono subito, mentre i negozi raddoppiano automaticamente i propri prezzi",
              "Le banche smettono di pagare interessi sui titoli di Stato e il credito ne trae vantaggio",
              "Salgono Euribor e tassi sui prestiti, si raffreddano consumi e credito, l'inflazione rallenta dopo 12–18 mesi",
            ),
          correctIndex = 2,
          feedbackCorrect =
            "Esatto: i tassi ufficiali guidano l'Euribor e il costo del credito bancario, frenando la domanda e i prezzi nell'arco di 12–18 mesi.",
          feedbackIncorrect =
            "Alzare i tassi rende più caro il denaro preso in prestito e più conveniente depositare liquidità, raffreddando domanda e inflazione.",
        ),
    ),
  )
