package com.example.domain

import com.example.R

internal val unit4Lessons: List<LessonModule> =
  listOf(
    LessonModule(
      id = 8,
      number = 8,
      unitNumber = 4,
      unitTitle = "Valute, Incertezza & Grandi Gestori",
      shortTitle = "Tasso di Cambio",
      fullTitle = "Tasso di Cambio e Bilancia Commerciale",
      subtitle = "Due foreste, tasso di cambio, arbitraggio, riserve valutarie e impatto su bollette ed export",
      badgeName = "Mercante dei Confini",
      xpReward = 100,
      podcastAudioResId = R.raw.mod_8,
      squirrelStory =
        "Le ghiande sono i soldi, ma non tutte le ghiande sono uguali. Quelle di quercia vengono dalla Foresta Alta, quelle di faggio dalla Bassa. Due foreste, due monete, un ponte di corde in mezzo. Il valore di una moneta non dipende da quanto è buona la ghianda, ma da quanto è richiesta e da quanto ci si fida di chi la emette.\n\n" +
          "**Due foreste, due monete**\n" +
          "Nella Foresta Alta si paga in ghiande di quercia. Nella Foresta Bassa si paga in ghiande di faggio. Un ponte di corde collega le due rive e ogni giorno lo attraversano scoiattoli con le sacche piene.\n\n" +
          "**Il prezzo del ponte**\n" +
          "Per avere una ghianda di faggio servono tre ghiande di quercia. Quel tre è il tasso di cambio: quante ghiande mie servono per una tua. Non è un numero stabile, è un prezzo che si forma ogni giorno. Nella Foresta Bassa una noce costa una ghianda di faggio, quindi per uno scoiattolo dell'Alta costa tre ghiande di quercia.\n\n" +
          "**L'inverno rigido**\n" +
          "Arriva un inverno durissimo nella Foresta Alta e le noci della Bassa, più resistenti, diventano ambite. Per comprarle serve il faggio, quindi tutti offrono ghiande di quercia in cambio di ghiande di faggio. La quercia si indebolisce: per ogni ghianda di faggio ne servono quattro invece di tre.\n\n" +
          "**Chi ci guadagna e chi ci perde**\n" +
          "Chi importa noci dalla Bassa nell'Alta paga il 33% in più, senza che il prezzo in ghiande di faggio sia cambiato di un grammo. Ci perde anche chi vende dalla Bassa verso l'Alta: viste da lassù le sue noci costano il 33% in più, e se ne comprano meno. Ci guadagna chi vende dall'Alta verso la Bassa: le sue merci, pagate in faggio, ora costano meno ai compratori della Bassa, che ne comprano di più.\n\n" +
          "**L'arbitraggio**\n" +
          "Lungo il fiume ci sono due ponti. Al primo una ghianda di faggio costa tre di quercia, al secondo due e mezzo. Qualcuno compra faggio dove costa meno e lo rivende dove costa più, finché la differenza sparisce. È così che funzionano i mercati valutari: migliaia di operatori che chiudono ogni scarto in frazioni di secondo.\n\n" +
          "**Le riserve**\n" +
          "La Grande Quercia tiene sacchi di ghiande di entrambe le foreste. Quando il prezzo del ponte impazzisce, vende o compra per attenuarne le oscillazioni. Sono le riserve valutarie: la scorta che serve a non subire passivamente il capriccio del mercato.",
      realMechanisms =
        "**Il cambio è un prezzo, non un decreto**\n" +
          "Si muove con tre forze continue: il **commercio** (chi compra all'estero deve procurarsi valuta estera), i **flussi di capitale** (chi investe sposta capitali dove i tassi e i rendimenti attesi sono più alti) e le **aspettative**. Un tasso di interesse più alto tende ad attrarre capitali e a rafforzare la moneta: nel 2022 la Fed ha alzato i tassi molto prima della BCE e il dollaro è salito ai massimi da vent'anni.\n\n" +
          "**La legge del prezzo unico e la PPA**\n" +
          "Se la stessa noce costa tre ghiande in una foresta e cinque nell'altra, qualcuno la compra dove costa meno: per i beni commerciabili, nel lungo periodo i prezzi tendono ad allinearsi, anche se lentamente e in modo parziale. È lo stesso principio alla base della Parità dei Poteri d'Acquisto (PPA).",
      evidenceAndFoundations =
        "**I numeri che contano**\n" +
          "Nel luglio 2022 l'euro è sceso sotto un dollaro per la prima volta in vent'anni, fino a 0,995. Nel luglio 2008 valeva 1,60. In quattordici anni l'euro ha perso circa il 38% sul dollaro, che a sua volta si è apprezzato di circa il 60% sull'euro: nessuna azienda che esporta o importa può ignorarlo.\n\n" +
          "**Le crisi valutarie sono crisi di fiducia**\n" +
          "Quando un Paese non riesce a difendere il proprio cambio, la moneta crolla: nel 1997 il baht thailandese perse circa metà del valore in pochi mesi e trascinò mezza Asia. Le riserve valutarie servono proprio a non arrivare a quel punto, ma non sempre bastano quando gli squilibri sono profondi: la Thailandia aveva speso gran parte delle sue per difendere il cambio.",
      concreteImpact =
        "**Benzina, export e turismo**\n" +
          "Il petrolio si paga in dollari (il gas europeo è quotato in euro, ma il GNL e molti contratti seguono il dollaro e il petrolio). Se l'euro perde il 10% sul dollaro, il petrolio importato costa circa l'11% in più in euro: alla pompa se ne accorgi in pochi giorni, in bolletta con qualche mese di ritardo. Al contrario, un euro debole aiuta la Bilancia Commerciale (NX) sul lato delle vendite estere: moda, meccanica e agroalimentare diventano più competitive, e viaggiare in Italia costa meno ai turisti stranieri. Anche nelle vacanze o negli acquisti online l'effetto è diretto: mille euro valgono 1.050 dollari con il cambio a 1,05 e 1.200 con il cambio a 1,20.",
      goldenRule =
        "Il tasso di cambio è determinato da commercio, flussi di capitali e tassi d'interesse; una valuta più debole favorisce export e turismo ma rende più care le importazioni energetiche.",
      visualDescription =
        "Bilancia tra moneta Euro dorata e Dollaro ramato che inclina prezzi di importazione ed esportazione.",
      miniGameTitle = "Bilancia delle Valute del Bosco",
      miniGameHint =
        "Fai salire o scendere la forza della Ghianda contro le Nocciole per osservare subito il costo dei beni esteri e la competitività dell'export.",
      miniGameType = MiniGameType.EXCHANGE_BALANCE_SCALE,
      checkpoint =
        CheckpointQuestion(
          question =
            "Se l'euro si indebolisce rispetto al dollaro (passando ad esempio da 1,20 a 1,05), qual è l'effetto immediato sull'economia italiana?",
          options =
            listOf(
              "Scende subito il prezzo della benzina e gli stranieri pagano di più per venire in vacanza in Italia",
              "Aumenta in euro il costo del petrolio pagato in dollari, mentre export e turismo diventano più competitivi",
              "Le banche centrali azzerano per legge i tassi di interesse per compensare la perdita di valore",
            ),
          correctIndex = 1,
          feedbackCorrect =
            "Esatto: una valuta più debole rende più caro il petrolio fatturato in dollari ma dà ossigeno a esportazioni e turismo.",
          feedbackIncorrect =
            "Pensa ai due piatti della bilancia: con un euro più debole compriamo meno dollari (energia più cara), mentre i nostri prodotti costano meno all'estero.",
        ),
    ),
    LessonModule(
      id = 9,
      number = 9,
      unitNumber = 4,
      unitTitle = "Valute, Incertezza & Grandi Gestori",
      shortTitle = "Previsione & Cono",
      fullTitle = "Previsione: Intervalli, Cono e Regimi",
      subtitle = "Perché le previsioni economiche non sono certezze: margini d'errore, cambio di regime e overfitting",
      badgeName = "Meteorologo del Bosco",
      xpReward = 100,
      podcastAudioResId = R.raw.mod_9,
      squirrelStory =
        "Le ghiande sono i soldi. Prevedere quante ne serviranno a gennaio è la decisione economica più importante che uno scoiattolo prende, e la più incerta.\n\n" +
          "**Il quaderno degli inverni**\n" +
          "Uno scoiattolo anziano annota da vent'anni tre cose: quanti giorni di gelo, quante ghiande raccolte, quante foglie sono cadute a settembre. Non sa bene cosa farsene, finché un inverno non gli manca il cibo.\n\n" +
          "**La regolarità**\n" +
          "Rileggendo il quaderno vede un legame: più foglie cadute presto, più freddo a gennaio. Non è una legge di natura, è una regolarità statistica: succede spesso, non sempre.\n\n" +
          "**La previsione, con il suo margine**\n" +
          "Con i dati di quest'anno stima che serviranno ottocento ghiande. Ma non dice ottocento: dice tra settecento e novecentocinquanta, con il 90% di probabilità. Un numero senza intervallo è una bugia elegante.\n\n" +
          "**Il cono**\n" +
          "A novembre prevedere il freddo di dicembre è facile: il cono è stretto, sai quasi tutto. Prevedere quello di marzo è molto più difficile: il cono è larghissimo, può succedere di tutto. Più ti allontani, più l'incertezza cresce, e non è un difetto del metodo: è la struttura del futuro.\n\n" +
          "**L'inverno che nessuno aveva visto**\n" +
          "Arriva un gelo mai registrato in vent'anni e il modello sbaglia di trecento ghiande. Non perché il quaderno fosse scritto male, ma perché il mondo è cambiato. Il passato non garantisce il futuro: è il limite strutturale della previsione.\n\n" +
          "**A cosa serve prevedere**\n" +
          "Lo scoiattolo non prevede per sport: decide quante ghiande conservare, se costruire una seconda tana, se vendere il surplus. La previsione serve a decidere meglio, non a indovinare. Chi la tratta come una scommessa la usa male.",
      realMechanisms =
        "**Una previsione è un intervallo, non un numero**\n" +
          "La BCE pubblica stime di inflazione e crescita con margini espliciti, e la Bank of England disegna il celebre *fan chart* (il grafico a ventaglio) dal 1996. Chi comunica solo la cifra centrale sta vendendo una certezza che non ha.\n\n" +
          "**I modelli si rompono quando cambia il regime**\n" +
          "Un modello stimato su vent'anni di prezzi stabili sbaglia di molto quando arriva un'inflazione a due cifre. Non è statistica fatta male: è che le relazioni strutturali cambiano. Per questo si verifica sempre come un modello si comporta fuori dal campione (*out-of-sample*).\n\n" +
          "**L'overfitting è il nemico**\n" +
          "Un modello con troppi parametri descrive perfettamente il passato e sbaglia il futuro, perché ha imparato anche il rumore casuale dei dati storici. La regola è semplice: meno parametri, più dati e sempre una prova su dati mai visti.",
      evidenceAndFoundations =
        "**Gli errori sono la prova del metodo**\n" +
          "Nell'ottobre 2007 il Fondo Monetario Internazionale prevedeva per il 2008 una crescita mondiale del 4,8%: arrivò la crisi finanziaria e le stime furono riviste più volte in pochi mesi. Nel gennaio 2020 nei modelli macroeconomici in uso non c'era posto per una pandemia globale.",
      concreteImpact =
        "**Come usi le previsioni nella vita reale**\n" +
          "La banca centrale decide guardando le previsioni di inflazione: se le stime salgono, i tassi tendono a salire, e con loro la rata di un mutuo variabile. Un'azienda che prevede domanda in calo rimanda assunzioni e scorte mesi prima che la crisi appaia nei giornali. Sui mercati finanziari, infine, il prezzo di un'azione incorpora già una previsione collettiva: comprare significa avere un'aspettativa diversa da quella del mercato, e aver ragione prima degli altri.",
      goldenRule =
        "Le previsioni economiche sono intervalli di probabilità che si allargano con l'orizzonte temporale; servono a gestire il rischio delle decisioni, non a indovinare un numero esatto.",
      visualDescription =
        "Serie storica che si apre nel cono tratteggiato di probabilità davanti allo scoiattolo con l'ombrello.",
      miniGameTitle = "Cono di Incertezza & Meteo Economico",
      miniGameHint =
        "Allunga l'orizzonte in anni o attiva lo shock esterno (temporale) per osservare come si dilata l'intervallo di confidenza.",
      miniGameType = MiniGameType.FORECAST_CONFIDENCE_CONE,
      checkpoint =
        CheckpointQuestion(
          question =
            "Perché un modello economico con moltissimi parametri che spiega al 99% i dati passati rischia di fallire nel futuro?",
          options =
            listOf(
              "Per overfitting: ha memorizzato anche il rumore casuale del passato, non solo le relazioni di fondo",
              "Perché i modelli economici diventano affidabili soltanto quando contengono almeno cento variabili",
              "Perché il cono di incertezza si restringe man mano che si guarda più lontano nel futuro",
            ),
          correctIndex = 0,
          feedbackCorrect =
            "Esatto: l'overfitting scambia il rumore statistico passato per regola strutturale, fallendo fuori dal campione.",
          feedbackIncorrect =
            "Meno parametri e verifica out-of-sample evitano che il modello impari a memoria il rumore casuale del passato.",
        ),
    ),
    LessonModule(
      id = 10,
      number = 10,
      unitNumber = 4,
      unitTitle = "Valute, Incertezza & Grandi Gestori",
      shortTitle = "BlackRock & ETF",
      fullTitle = "Grandi Gestori & Investimenti Passivi (Caso BlackRock)",
      subtitle = "Scala, gestione passiva vs attiva, ETF, voto nelle assemblee e rischio sistemico",
      badgeName = "Architetto della Rete",
      xpReward = 100,
      podcastAudioResId = R.raw.mod_10,
      squirrelStory =
        "Le ghiande sono i soldi. Ma qui il protagonista non possiede ghiande: tiene il registro di quelle di tutti gli altri, e lo fa per milioni di scoiattoli contemporaneamente.\n\n" +
          "**Il problema della dispensa**\n" +
          "Nella foresta grande nessuno scoiattolo sa dove mettere al sicuro le ghiande. Sotterrarle vicino alla tana è rischioso: le querce si ammalano, le noci vanno a male, il clima cambia. Serve qualcuno che sappia dove metterle e quando spostarle.\n\n" +
          "**Il guardiano**\n" +
          "Arriva un'organizzazione che propone: affidateci le ghiande, le conserviamo, le facciamo fruttare, ci teniamo una piccola parte come compenso. Nessuno è obbligato: chi non si fida continua a tenerle sotto terra.\n\n" +
          "**Non è il padrone**\n" +
          "Le ghiande restano di chi le ha affidate. Il guardiano decide dove metterle e come farle crescere, non di chi sono. Se un cliente ritira, il guardiano vende la sua parte: è un amministratore, non un proprietario.\n\n" +
          "**La forza dei numeri**\n" +
          "Con le ghiande di diecimila scoiattoli il guardiano compra intere querce. Il singolo non potrebbe mai, gli servirebbe una fortuna. Insieme possono. Il fondo di investimento è esattamente questo: la scala che il singolo non ha.\n\n" +
          "**La mappa**\n" +
          "Il guardiano costruisce una mappa enorme di tutte le tane della foresta, aggiornata in tempo reale: dove il rischio è alto, dove le ghiande si conservano meglio, cosa succede se piove troppo. Nessun singolo scoiattolo ha uno strumento simile, ed è un vantaggio che si somma a quello delle ghiande custodite.\n\n" +
          "**Il voto**\n" +
          "Chi possiede ghiande di una quercia vota su come gestirla. Il guardiano vota per conto di milioni di scoiattoli, spesso senza possedere una singola ghianda. Non è il padrone della foresta, ma è la voce che si sente di più nelle assemblee.",
      realMechanisms =
        "**Il passivo ha superato l'attivo**\n" +
          "Negli azionari americani i fondi indicizzati hanno superato quelli a gestione attiva già nel 2019; sull'insieme dei fondi americani (fondi comuni ed ETF) il sorpasso è arrivato tra la fine del 2023 e l'inizio del 2024. In Europa i fondi attivi restano ancora largamente maggioritari. Sempre più risparmio compra tutto il mercato invece di scegliere singoli titoli: cambia chi decide i prezzi.\n\n" +
          "**Il conflitto è strutturale**\n" +
          "Chi gestisce fondi che votano nelle assemblee di una società, e magari ne gestisce anche i fondi pensione o le vende servizi tecnologici di analisi del rischio, ha un doppio cappello. Le autorità di vigilanza (la SEC negli Stati Uniti, la Consob in Italia) impongono obblighi stringenti di trasparenza sui conflitti di interesse.",
      evidenceAndFoundations =
        "**La scala è la vera notizia**\n" +
          "A fine settembre 2026 BlackRock gestiva circa 15.500 miliardi di dollari, più del PIL di qualsiasi Paese tranne Stati Uniti e Cina. Non è ricchezza sua: è denaro di milioni di risparmiatori e fondi pensione, gestito su mandato.\n\n" +
          "**Tre nomi, un quinto del mercato**\n" +
          "BlackRock, Vanguard e State Street insieme detengono circa un quinto delle grandi società americane. Non è un monopolio, ma è una concentrazione di voti con pochi precedenti nella storia del capitalismo.",
      concreteImpact =
        "**Costi e rischio sistemico**\n" +
          "Un ETF costa tra lo 0,05% e lo 0,30% all'anno, un fondo attivo tra l'1% e il 2%: come abbiamo visto con l'interesse composto, un punto percentuale di costi in più su trent'anni si mangia circa un quarto del capitale finale. Sul fronte dei mercati, quando molti risparmiatori comprano lo stesso paniere, i prezzi tendono a muoversi insieme: nel marzo 2020 la corsa al contante fece cadere quasi tutto, anche titoli solidi, perché un indice replica il mercato com'è, con i suoi crolli.",
      goldenRule =
        "I grandi gestori non possiedono i capitali che amministrano, ma la scala dei fondi indicizzati riduce drasticamente i costi per il risparmiatore concentrando però un enorme potere di voto nelle assemblee societarie.",
      visualDescription =
        "Grande albero connesso alla rete digitale Aladdin con piccoli scoiattoli collegati alle radici comuni.",
      miniGameTitle = "Allocatore ETF & Rete Aladdin",
      miniGameHint =
        "Bilancia le quote tra Tecnologia, Energia e Titoli di Stato per osservare come Aladdin valuta il livello di concentrazione o diversificazione.",
      miniGameType = MiniGameType.BLACKROCK_ETF_ALLOCATOR,
      checkpoint =
        CheckpointQuestion(
          question =
            "Cosa significa che BlackRock gestisce circa 15.500 miliardi di dollari di patrimoni (AUM)?",
          options =
            listOf(
              "Che quel denaro è di proprietà del gestore, che può spenderlo o investirlo come preferisce",
              "Che è denaro dei clienti, amministrato su mandato, anche se il gestore può votare nelle assemblee",
              "Che sono depositi garantiti dalla banca centrale, con un rendimento fisso stabilito per legge",
            ),
          correctIndex = 1,
          feedbackCorrect =
            "Esatto: i 15.500 miliardi di dollari in gestione restano di proprietà dei risparmiatori e dei fondi pensione, amministrati su mandato fiduciario.",
          feedbackIncorrect =
            "Un gestore di fondi è un amministratore fiduciario, non il proprietario dei capitali dei clienti.",
        ),
    ),
  )
