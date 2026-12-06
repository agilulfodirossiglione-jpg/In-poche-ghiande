package com.example.domain

import com.example.R

internal val unit1Lessons: List<LessonModule> =
  listOf(
    LessonModule(
      id = 1,
      number = 1,
      unitNumber = 1,
      unitTitle = "Le Fondamenta del Bosco",
      shortTitle = "PIL & Formula Y",
      fullTitle = "PIL & Formula Y",
      subtitle = "Cosa produce davvero l'economia: Y = C + I + G + NX, PIL nominale vs reale, crescita estensiva vs intensiva",
      badgeName = "Contabile della Quercia",
      xpReward = 100,
      podcastAudioResId = R.raw.mod_1,
      squirrelStory =
        "Le ghiande sono i soldi, ma prima di contarle bisogna capire cosa produce davvero la comunità.\n\n" +
          "**Il raccolto d'autunno**\n" +
          "Immagina il Grande Bosco alla fine dell'autunno. Durante l'anno alcuni scoiattoli hanno raccolto ghiande fresche, altri hanno impastato torte di nocciole, altri hanno costruito ponticelli sui ruscelli e altri ancora hanno riparato le tane dei vicini. Il Consiglio del Bosco vuole capire quanto ha lavorato e prodotto l'intera comunità negli ultimi dodici mesi.\n\n" +
          "**Le tre regole per non contare due volte**\n" +
          "Per non falsare il conto, il contabile della quercia segue tre regole precise. Prima: esclude le ghiande già messe da parte l'anno scorso nella dispensa, perché erano già state contate allora. Seconda: non somma la farina di ghiande venduta al fornaio e poi anche la torta intera fatta con quella farina, altrimenti conterebbe la farina due volte; registra solo il prodotto finale venduto al tavolo. Terza: raggruppa tutto in quattro voci: le torte mangiate dalle famiglie (C), i nuovi forni e ponticelli costruiti per produrre di più in futuro (I), i sentieri pubblici riparati dal Consiglio (G) e la differenza tra le torte vendute ai boschi confinanti e quelle comprate da fuori (NX).\n\n" +
          "**La grandinata e l'illusione del prezzo**\n" +
          "L'anno dopo una grandinata rende il raccolto più scarso: ogni torta non costa più 10 ghiande, ma 12. Anche se i fornai sfornano esattamente lo stesso numero di torte dell'anno precedente, il registro dei prezzi segna una cifra più alta. Se gli scoiattoli si fidassero solo del valore scritto sul cartellino, crederebbero di essere diventati più ricchi, quando in realtà sulla tavola c'è la stessa identica quantità di cibo.",
      realMechanisms =
        "**La formula della domanda aggregata**\n" +
          "Nella realtà economica il bosco è l'economia nazionale, i beni e servizi finali sono tutto ciò che arriva all'utilizzatore ultimo (cibo, automobili, cure mediche, software, visite guidate) e l'identità fondamentale misura la domanda aggregata:\n" +
          "Y = C + I + G + NX\n" +
          "dove C sono i consumi delle famiglie, I gli investimenti delle imprese in macchinari, software e immobili, G la spesa pubblica per servizi e infrastrutture ed NX = Export − Import le esportazioni nette.\n\n" +
          "**Nominale vs Reale**\n" +
          "Gli istituti di statistica (come ISTAT ed Eurostat) calcolano due versioni di Y. Il **PIL nominale** moltiplica le quantità prodotte quest'anno per i prezzi correnti di quest'anno: cresce sia quando si produce di più, sia quando aumentano i prezzi. Il **PIL reale** fissa invece i prezzi a un anno base (prezzi concatenati o costanti), isolando la variazione fisica dei volumi prodotti.",
      evidenceAndFoundations =
        "**I numeri che contano**\n" +
          "Il modello di contabilità nazionale nasce negli anni '30 e '40 con Simon Kuznets e Richard Stone per misurare la capacità produttiva di un Paese. La distinzione tra nominale e reale è decisiva nelle fasi inflattive: tra il 2021 e il 2023, ad esempio, il PIL nominale italiano ed europeo è cresciuto a tassi vicini al 6–8% annuo, ma gran parte di quell'aumento rifletteva il rincaro di energia e alimentari; in termini reali, cioè a parità di prezzi, la crescita effettiva era molto più contenuta.\n\n" +
          "**Crescita estensiva vs crescita intensiva**\n" +
          "Sul lungo periodo contano due motori diversi: la **crescita estensiva** (aumentare ore lavorate, forza lavoro o numero di macchinari) e la **crescita intensiva** (aumentare la produttività per ora lavorata grazie a tecnologia, istruzione e migliore organizzazione). È la seconda che alza davvero il tenore di vita nel tempo.",
      concreteImpact =
        "**Come leggere i giornali e i conti pubblici**\n" +
          "Quando leggi che l'economia è cresciuta dell'1%, controlla sempre se si tratta di crescita reale o nominale. Se il PIL nominale sale del 5% ma l'inflazione è al 6%, il Paese in termini reali si sta contraendo: le entrate fiscali dello Stato possono sembrare alte in euro correnti, ma il potere d'acquisto di stipendi e bilanci pubblici si riduce. Inoltre, un taglio agli investimenti (I) frena il potenziale futuro anche se i consumi immediati (C) tengono per qualche trimestre.",
      goldenRule =
        "Il PIL reale misura la produzione fisica effettiva depurata dai prezzi; la crescita duratura del tenore di vita nasce dalla crescita intensiva (produttività), non dal solo gonfiamento dei prezzi.",
      visualDescription =
        "La grande quercia e il sacchetto delle ghiande: lavoro, risorse e produzione annuale del bosco.",
      miniGameTitle = "Cesto del PIL: Nominale vs Reale",
      miniGameHint =
        "Varia le torte prodotte (quantità reale) e attiva il rincaro dei prezzi (+20%) per osservare la separazione tra PIL Nominale e PIL Reale.",
      miniGameType = MiniGameType.GDP_BASKET,
      checkpoint =
        CheckpointQuestion(
          question =
            "Se in un anno i prezzi salgono del 20% ma la quantità fisica di beni e servizi prodotti resta identica, cosa succede?",
          options =
            listOf(
              "Salgono entrambi i PIL nella stessa percentuale, perché i prezzi entrano in tutti e due i calcoli",
              "Il PIL nominale sale del 20%, mentre il PIL reale resta fermo",
              "Scende il PIL reale, perché l'aumento dei costi delle materie prime riduce la produzione",
            ),
          correctIndex = 1,
          feedbackCorrect =
            "Esatto: il PIL nominale riflette i prezzi correnti (+20%), mentre il PIL reale isola la sola quantità prodotta.",
          feedbackIncorrect =
            "Attenzione: il PIL reale mantiene costanti i prezzi dell'anno base proprio per misurare soltanto le quantità prodotte.",
        ),
    ),
    LessonModule(
      id = 2,
      number = 2,
      unitNumber = 1,
      unitTitle = "Le Fondamenta del Bosco",
      shortTitle = "PIL PPA & Pro Capite",
      fullTitle = "PIL PPA & Pro Capite",
      subtitle = "Quanto compra davvero ciascuno: costo della vita locale, demografia e limiti del PIL",
      badgeName = "Misuratore del Benessere",
      xpReward = 100,
      podcastAudioResId = R.raw.mod_2,
      squirrelStory =
        "Le ghiande sono i soldi, ma due sacchi identici non comprano la stessa vita in due boschi diversi.\n\n" +
          "**Il confronto ingannevole**\n" +
          "Immagina due boschi confinanti separati da un fiume: la Grande Quercia e la Valle dei Noccioli. Alla fine dell'anno entrambi i boschi hanno prodotto beni per un valore complessivo di 10.000 ghiande. A prima vista sembrano ricchi allo stesso modo. Poi però arriva un osservatore attento e scopre due fatti decisivi.\n\n" +
          "**Quante bocche e quanto costa vivere**\n" +
          "Il primo fatto è il numero di abitanti: nella Grande Quercia vivono 100 scoiattoli, quindi in media ciascuno dispone di 100 ghiande l'anno; nella Valle dei Noccioli vivono 500 scoiattoli, quindi la media per singolo abitante scende a 20 ghiande. Il secondo fatto è il prezzo delle cose dentro ciascun bosco: alla Grande Quercia una zuppa calda e una tana in affitto costano 20 ghiande; nella Valle dei Noccioli la stessa identica zuppa e la stessa tana costano solo 5 ghiande, perché manodopera e affitti locali costano molto meno.\n\n" +
          "**Il vero tenore di vita**\n" +
          "Se convertissimo tutto usando solo il cambio sul ponte del fiume, sottostimeremmo quanto riesce davvero a comprare uno scoiattolo nella Valle dei Noccioli. Per fare un confronto onesto sul benessere materiale, bisogna chiedersi quante zuppe, tane e servizi reali ciascuno acquista nel proprio bosco.",
      realMechanisms =
        "**Le due correzioni indispensabili**\n" +
          "Nel mondo reale per confrontare i Paesi servono due passaggi. Primo: il **PIL pro capite**, che divide il PIL complessivo per il numero di abitanti correggendo per la dimensione demografica. Secondo: il **PIL a Parità di Potere d'Acquisto (PPA o PPP)**, che invece di usare il tasso di cambio finanziario del giorno applica un tasso teorico calcolato su un paniere comune di beni e servizi (affitti, cibo, trasporti, tagli di capelli) per eguagliare il costo della vita.\n\n" +
          "**Perché i servizi locali costano meno nei Paesi emergenti**\n" +
          "I beni scambiati sui mercati globali (petrolio, smartphone, materie prime) tendono ad avere prezzi simili ovunque, mentre i servizi locali non commerciabili (barbiere, ristorazione, edilizia) costano molto meno nei Paesi a salari più bassi: in economia è noto come **effetto Balassa-Samuelson**.",
      evidenceAndFoundations =
        "**I numeri che contano**\n" +
          "I dati di Banca Mondiale, FMI ed Eurostat mostrano lo scarto enorme tra PIL nominale e PIL PPA: in dollari correnti gli Stati Uniti restano la prima economia mondiale, ma a Parità di Potere d'Acquisto la Cina ha superato gli USA già da diversi anni perché un dollaro convertito in yuan compra più beni e servizi locali in Cina rispetto agli Stati Uniti. Allo stesso modo, Paesi molto popolosi come India o Indonesia hanno un PIL aggregato enorme ma un PIL pro capite molto più basso rispetto a piccole economie ad alta produttività come Svizzera o Irlanda.\n\n" +
          "**Cosa il PIL non vede**\n" +
          "Restano però limiti strutturali riconosciuti da Kuznets stesso e dalla Commissione Stiglitz-Sen-Fitoussi (2009): il PIL è una media matematica e non mostra se la ricchezza è concentrata in poche mani o ben distribuita; inoltre non contabilizza il lavoro domestico e di cura non retribuito, la qualità dell'aria o l'esaurimento delle risorse naturali.",
      concreteImpact =
        "**Stipendi e trasferimenti all'estero**\n" +
          "Questo meccanismo spiega perché uno stipendio di 2.000 euro netti permette stili di vita molto diversi a seconda di dove vivi: a Milano o Zurigo gran parte del reddito viene assorbito da affitti e servizi locali, mentre in una città con costi più bassi lo stesso importo reale garantisce un potere d'acquisto superiore. Confrontare stipendi internazionali senza correggere per il costo della vita porta spesso a valutazioni sbagliate.",
      goldenRule =
        "Per confrontare la produzione economica per abitante usa il PIL PPA pro capite; per valutare la qualità della vita integra sempre il dato con distribuzione dei redditi, salute, tempo libero e sostenibilità.",
      visualDescription =
        "Confronto tra PIL aggregato, dimensione della popolazione e panieri di potere d'acquisto equivalente.",
      miniGameTitle = "Esploratore PPA & Pro Capite",
      miniGameHint =
        "Modifica la popolazione del bosco e il costo della vita locale per osservare lo scarto tra reddito nominale e potere d'acquisto PPA.",
      miniGameType = MiniGameType.GDP_PPA_PER_CAPITA,
      checkpoint =
        CheckpointQuestion(
          question =
            "Perché il PIL PPA pro capite è più adatto del PIL nominale al cambio di mercato per confrontare il potere d'acquisto medio tra due Paesi?",
          options =
            listOf(
              "Perché esclude dal calcolo le imposte e la spesa pubblica, che distorcono il confronto",
              "Perché considera soltanto le esportazioni industriali nette di ciascun Paese",
              "Perché tiene conto sia del numero di abitanti sia del diverso costo della vita locale",
            ),
          correctIndex = 2,
          feedbackCorrect =
            "Corretto: dividere per la popolazione e applicare la Parità di Potere d'Acquisto neutralizza sia l'effetto demografico sia il diverso livello dei prezzi locali.",
          feedbackIncorrect =
            "Ricorda i due passaggi: 'pro capite' divide per la popolazione, mentre 'PPA' eguaglia il costo dei beni e servizi locali.",
        ),
    ),
    LessonModule(
      id = 3,
      number = 3,
      unitNumber = 1,
      unitTitle = "Le Fondamenta del Bosco",
      shortTitle = "Scala Logaritmica",
      fullTitle = "Scala Lineare vs Scala Logaritmica",
      subtitle = "Leggere le proporzioni nel tempo: crescita additiva vs moltiplicativa, ln vs log₁₀ e illusioni ottiche",
      badgeName = "Cartografo delle Scale",
      xpReward = 100,
      podcastAudioResId = R.raw.mod_3,
      squirrelStory =
        "Le ghiande sono i soldi, ma il modo in cui le disegni su un grafico può farti credere l'opposto della realtà.\n\n" +
          "**La gara dei vent'anni**\n" +
          "Due scoiattoli disegnano sulla corteccia la crescita delle loro riserve per vent'anni. Il primo parte con 10 ghiande e ogni anno raddoppia la scorta (+100%): 10, 20, 40, 80, 160... fino a superare le diecimila ghiande al decimo anno e i dieci milioni al ventesimo. Il secondo parte con 10.000 ghiande, ma il suo bosco è maturo e cresce di un costante +3% l'anno.\n\n" +
          "**L'inganno del righello classico**\n" +
          "Se il cartografo usa un righello classico (scala lineare), in cui ogni tacca aggiunge sempre la stessa quantità (+1.000 ghiande), accade un doppio inganno visivo. Primo: nei primi dieci anni la scorta del primo scoiattolo appare piatta sul fondo come se non crescesse affatto, anche se sta raddoppiando ogni anno; poi improvvisamente impenna quasi in verticale. Secondo: una variazione da 10 a 20 ghiande occupa un millimetro invisibile, mentre da 10.000 a 10.010 sembra minuscola esattamente come l'altra, nascondendo che +10 su 10 è un raddoppio (+100%) mentre +10 su 10.000 è appena lo 0,1%.\n\n" +
          "**Il righello moltiplicativo**\n" +
          "Cambiando righello e adottando una scala dove ogni tacca moltiplica per dieci (1, 10, 100, 1.000, 10.000), la magia si rivela: chi cresce a una percentuale costante disegna una linea perfettamente dritta, e chi cresce al 7% l'anno ha una retta più inclinata di chi cresce al 3%, indipendentemente dal punto di partenza.",
      realMechanisms =
        "**Addizione vs Moltiplicazione**\n" +
          "Nella **scala lineare** l'asse verticale avanza per addizione: spazi uguali rappresentano la stessa variazione assoluta (ad esempio +100 unità). Nella **scala logaritmica** (*log-scale*) l'asse avanza per moltiplicazione: spazi uguali rappresentano lo stesso fattore moltiplicativo, cioè la stessa variazione percentuale.\n\n" +
          "**Perché una crescita costante diventa una retta**\n" +
          "Quando una grandezza cresce a un tasso composto costante r, il suo logaritmo cresce in modo lineare nel tempo:\n" +
          "log(V_t) = log(V_0) + t · log(1 + r)\n" +
          "Quindi l'inclinazione della curva sul grafico logaritmico è proporzionale al tasso percentuale di crescita. Usare il logaritmo naturale (ln) o il logaritmo in base 10 (log₁₀) cambia soltanto i numeri stampati sull'asse (poiché ln(x) = log₁₀(x) · 2,3026), mai la forma relativa o il parallelismo delle curve.",
      evidenceAndFoundations =
        "**I numeri che contano**\n" +
          "In finanza e macroeconomia la scala lineare su serie pluri-decennali crea l'illusione ottica della \"bolla recente\": guardando l'indice azionario S&P 500 dal 1950 a oggi su scala lineare, il crollo del 1987 (-20,5% in un solo giorno) o quello del 1973–74 (circa -48% da massimo a minimo) sembrano increspature insignificanti rispetto alle oscillazioni dopo il 2020. Su scala logaritmica, invece, quelle crisi recuperano la loro reale proporzione percentuale e mostrano un canale di crescita storica sorprendentemente regolare.\n\n" +
          "**Il limite matematico**\n" +
          "Il logaritmo è definito solo per numeri strettamente positivi (x > 0). La scala logaritmica non può rappresentare lo zero né valori negativi (come il saldo della bilancia commerciale, i tassi negativi o un deficit), per i quali si deve usare la scala lineare.",
      concreteImpact =
        "**Come difendersi dai grafici ingannevoli**\n" +
          "Saper leggere la scala di un grafico ti protegge da manipolazioni comunicative frequenti nei media e nel marketing finanziario. Un fondo o un titolo mostrato su 30 anni in scala lineare può far sembrare straordinari gli ultimi 3 anni semplicemente perché la base di partenza è diventata più grande in termini assoluti; passando alla scala logaritmica vedi subito se il tasso percentuale di crescita è accelerato, rimasto costante o addirittura rallentato.",
      goldenRule =
        "Usa la scala logaritmica per confrontare tassi di crescita percentuali su molti ordini di grandezza (PIL storici, borse, inflazione cumulata); ricorda che non accetta zero né numeri negativi.",
      visualDescription =
        "Due economie di dimensioni molto diverse confrontate sullo stesso orizzonte con asse lineare o logaritmico.",
      miniGameTitle = "Confronto Lineare vs Logaritmico",
      miniGameHint =
        "Alterna scala Lineare e Logaritmica e varia i tassi percentuali per vedere come la pendenza delle rette rivela la vera velocità di crescita.",
      miniGameType = MiniGameType.LOG_SCALE_EXPLORER,
      checkpoint =
        CheckpointQuestion(
          question =
            "Perché su un grafico di lungo periodo (es. 50 anni di borsa o PIL) una crescita percentuale annua costante appare come una retta in scala logaritmica?",
          options =
            listOf(
              "Perché su quella scala distanze verticali uguali corrispondono alla stessa variazione percentuale",
              "Perché la scala logaritmica trasforma automaticamente i valori negativi in valori positivi",
              "Perché la scala logaritmica elimina l'effetto dell'inflazione dai prezzi azionari",
            ),
          correctIndex = 0,
          feedbackCorrect =
            "Esatto: moltiplicare per lo stesso fattore ogni anno equivale ad aggiungere una quantità fissa sul logaritmo, producendo una linea retta.",
          feedbackIncorrect =
            "Ricorda che il logaritmo trasforma le moltiplicazioni percentuali in somme costanti, ma non ammette né lo zero né numeri negativi.",
        ),
    ),
  )
