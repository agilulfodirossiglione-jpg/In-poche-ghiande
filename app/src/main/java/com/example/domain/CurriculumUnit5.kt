package com.example.domain

import com.example.R

internal val unit5Lessons: List<LessonModule> =
  listOf(
    LessonModule(
      id = 11,
      number = 11,
      unitNumber = 5,
      unitTitle = "Il Bosco dei Rischi",
      shortTitle = "Azioni & P/E",
      fullTitle = "Azioni e Prezzo del Rischio",
      subtitle = "Quota di proprietà, dividendi, P/E, capitalizzazione, volatilità e premio azionario storico",
      badgeName = "Cavaliere della Quercia",
      xpReward = 120,
      podcastAudioResId = R.raw.mod_11,
      squirrelStory =
        "Le ghiande sono i soldi, ma finora abbiamo visto solo prestiti: ora compare un patto di tipo diverso, quello di chi possiede.\n\n" +
          "**Prestare o possedere**\n" +
          "Nel Modulo 4 uno scoiattolo prestava ghiande al capo comunità in cambio di una ricevuta: una promessa con data e prezzo. Ora un vicino descrive un patto diverso: «Non ti prometto niente. Ti vendo una fetta della mia quercia. Se quest'anno la quercia produce tanto, avrai la tua parte; se produce poco, avrai poco».\n\n" +
          "**Chi viene pagato per primo**\n" +
          "Quando la quercia produce, le ghiande si dividono in fila. Prima si paga chi ha lavorato, poi si pagano le ricevute dei prestatori, e solo quello che avanza va ai proprietari delle fette. Nei buoni anni avanza molto; nei cattivi può non avanzare niente, e se la quercia muore la fetta può non valere più nulla. Chi possiede la fetta può ottenere di più o di meno di chi ha la ricevuta, e nel caso peggiore perde tutto.\n\n" +
          "**Quanti anni di raccolto sono incorporati nel prezzo?**\n" +
          "Una fetta costa 20 ghiande e ogni anno la quercia ne attribuisce a quella fetta una di utile: nel prezzo ci sono venti annate di raccolto. Se un'altra fetta costa 10 ghiande per la stessa ghianda l'anno, ne incorpora solo dieci. Questo non dice quale delle due sia 'migliore': forse la seconda quercia è malata, forse la prima crescerà molto. Il numero descrive il prezzo, non il futuro.\n\n" +
          "**L'altalena**\n" +
          "Il prezzo della fetta non resta fermo: sale quando molti si aspettano raccolti ricchi, scende quando arriva il timore di una gelata. Un inverno la fetta passa da 20 a 10 ghiande: chi la possiede non ha perso nessuna ghianda dalla dispensa, ma il valore scritto sulla sua fetta si è dimezzato. Per tornare a 20 deve raddoppiare, e nulla stabilisce se e quando accadrà.",
      realMechanisms =
        "**Cos'è un'azione**\n" +
          "Un'azione è una quota di proprietà del capitale di una società. L'azionista è l'ultimo ad essere pagato (dopo dipendenti, fornitori e creditori, obbligazionisti compresi), e per questo partecipa agli utili ma anche alle perdite, fino alla perdita totale in caso di fallimento. Gli utili possono essere distribuiti come **dividendo** (denaro pagato per azione), oppure essere trattenuti dalla società per investire o usati per riacquistare azioni proprie (*buyback*). Il giorno in cui il dividendo viene staccato, il prezzo dell'azione tende a scendere di un importo simile a quello pagato.\n\n" +
          "**Le tre misure principali**\n" +
          "• **Capitalizzazione** = prezzo per azione × numero di azioni. È quanto il mercato valuta l'intera società.\n" +
          "• **P/E (Price/Earnings):** P/E = prezzo / utile per azione. Indica quanti anni di utili attuali sono incorporati nel prezzo. Il suo inverso, E/P, è il rendimento da utili.\n" +
          "• **Rendimento da dividendo** = dividendo annuo / prezzo.",
      evidenceAndFoundations =
        "**Dati storici e premio per il rischio**\n" +
          "Dal 1926 le grandi azioni americane hanno reso circa il 10% annuo nominale (rendimento totale, dividendi inclusi) contro circa il 3% dei titoli di Stato a brevissima scadenza: la differenza di 6-7 punti percentuali è chiamata **premio per il rischio azionario** ed è una statistica relativa a un mercato e a un periodo, non una promessa né una previsione (*survivorship bias*). Sui mercati globali il premio storico stimato è più basso (3-5 punti) e alcuni mercati hanno avuto decenni deludenti: il Nikkei giapponese toccò il massimo nel dicembre 1989 e lo riprese solo nel 2024, dopo circa 34 anni.",
      concreteImpact =
        "**Volatilità e drawdown**\n" +
          "La volatilità misura quanto i rendimenti oscillano attorno alla media (spesso 15-20% l'anno per grandi indici azionari); il drawdown misura la perdita da un massimo a un minimo successivo. Tra il 2007 e il 2009 l'S&P 500 perse circa il 57% e recuperò solo nel 2013. Dopo un -50% serve un +100% per tornare in pari.",
      goldenRule =
        "Un'azione è una quota di proprietà pagata dopo tutti gli altri creditori; in alcuni mercati le azioni hanno reso in media più dei titoli di Stato a breve, ma con oscillazioni e perdite anche molto profonde. Il passato non anticipa il futuro.",
      visualDescription =
        "Una fetta di quercia dorata che oscilla su un'altalena accanto al grafico del premio per il rischio azionario.",
      miniGameTitle = "Altalena del Prezzo & P/E",
      miniGameHint =
        "Regola gli utili e le attese degli scoiattoli per vedere come variano il P/E e le oscillazioni della fetta di quercia.",
      miniGameType = MiniGameType.CAGR_ROLLER_COASTER,
      checkpoint =
        CheckpointQuestion(
          question = "Cosa significa che il premio per il rischio azionario è una media storica e non una promessa?",
          options = listOf(
            "Che è stato osservato in certi mercati e periodi, insieme a perdite anche forti, e non ha alcuna garanzia di ripetersi",
            "Che per legge le società quotate devono pagare agli azionisti un dividendo superiore ai titoli di Stato",
            "Che le azioni hanno reso più dei titoli di Stato in ogni periodo e in ogni Paese del mondo",
          ),
          correctIndex = 0,
          feedbackCorrect = "Corretto: il premio azionario storico è una statistica passata e non costituisce alcuna garanzia per il futuro.",
          feedbackIncorrect = "Il premio azionario è una media osservata in passato, non una promessa contrattuale né una regola universale.",
        ),
    ),
    LessonModule(
      id = 12,
      number = 12,
      unitNumber = 5,
      unitTitle = "Il Bosco dei Rischi",
      shortTitle = "Diversificazione",
      fullTitle = "Diversificazione, Correlazione e Ribilanciamento",
      subtitle = "Rischio specifico vs sistematico, matrice di correlazione di Markowitz e strategie di portafoglio",
      badgeName = "Tessitore di Sentieri",
      xpReward = 120,
      podcastAudioResId = R.raw.mod_12,
      squirrelStory =
        "Le ghiande sono i soldi, e un solo posto dove sono nascoste è un solo posto dove possono sparire.\n\n" +
          "**Tutte in una quercia**\n" +
          "Uno scoiattolo ha messo tutte le sue ghiande in una sola quercia, la più bella del bosco. Un anno un fungo la colpisce e in poche settimane le provviste marciscono. La sua sorte dipendeva da un solo evento. Un altro scoiattolo, con la stessa quercia, ha avuto un'ottima annata: la concentrazione amplifica i risultati in entrambe le direzioni.\n\n" +
          "**Le due bancarelle**\n" +
          "Sul sentiero c'è un castoro che vende ombrelli di foglie e un altro che vende ventagli. Quando piove, il primo guadagna molto e il secondo quasi niente; quando fa caldo, accade il contrario. Chi possedesse metà di ciascuna bancarella vedrebbe il proprio guadagno oscillare molto meno di quello di ciascun castoro: la pioggia lo danneggia da una parte e lo aiuta dall'altra. Ma anche nella stagione migliore guadagnerebbe meno di chi possedesse solo la bancarella favorita da quel tempo.\n\n" +
          "**Cosa si può ridurre e cosa no**\n" +
          "Il fungo sulla quercia, il castoro che fallisce, la bancarella che brucia: sono rischi che riguardano un solo albero e che si riducono spargendo le ghiande. Ma la grande gelata che colpisce tutto il bosco non la evita nessuno, nemmeno chi ha mille querce.\n\n" +
          "**Quando le querce si abbracciano**\n" +
          "Nelle gelate peggiori succede la cosa più scomoda: anche querce che di solito vanno per conto loro perdono valore insieme, perché molti vendono tutto nello stesso momento. La diversificazione attenua le oscillazioni soprattutto nei giorni normali, meno nel panico.",
      realMechanisms =
        "**Correlazione e Markowitz**\n" +
          "La correlazione (ρ) misura quanto due investimenti si muovono insieme, da -1 a +1. Harry Markowitz (1952) dimostrò che la volatilità di un portafoglio dipende da quanto i titoli si muovono insieme: se ρ < 1, la volatilità complessiva è inferiore alla media ponderata dei singoli rischi. Tuttavia, il rischio di mercato sistematico resta.\n\n" +
          "**Ribilanciamento**\n" +
          "Riportare i pesi di un portafoglio ai valori iniziali (es. 60/40) vendendo parte di ciò che è salito e comprando ciò che è sceso. Ha costi e conseguenze fiscali che dipendono dal caso.",
      evidenceAndFoundations =
        "**Quando la diversificazione delude**\n" +
          "Nel 2008 e nel marzo 2020 le correlazioni tra molte attività sono salite verso +1 perché tutti vendevano insieme. Nel 2022, con inflazione e rialzo dei tassi, azioni e obbligazioni governative sono scese nello stesso anno, smentendo l'idea che le obbligazioni facciano da assicurazione perfetta in ogni regime.",
      concreteImpact =
        "Concentrazioni fuori dal portafoglio (stipendio, casa e azioni della propria azienda) spesso dipendono dalla stessa economia locale.",
      goldenRule =
        "La diversificazione riduce il rischio specifico ma non quello di mercato; nei momenti di panico le correlazioni tendono a salire verso +1, e il ribilanciamento serve a mantenere coerente il profilo di rischio.",
      visualDescription =
        "Due bancarelle affiancate (ombrelli e ventagli) con il grafico della correlazione e linee che convergono nel panico.",
      miniGameTitle = "Bancarelle & Correlazione",
      miniGameHint =
        "Mescola ombrelli e ventagli per trovare il mix ottimale che riduce l'oscillazione complessiva del guadagno sul sentiero.",
      miniGameType = MiniGameType.EXCHANGE_BALANCE_SCALE,
      checkpoint =
        CheckpointQuestion(
          question = "Se due investimenti hanno correlazione inferiore a +1, cosa accade alla volatilità di un portafoglio composto da entrambi?",
          options = listOf(
            "È inferiore alla media ponderata delle loro volatilità, perché le oscillazioni si compensano in parte, ma il rischio non sparisce",
            "Si azzera completamente, perché la diversificazione elimina del tutto ogni possibilità di perdita",
            "È sempre uguale alla somma esatta delle due volatilità, perché i rischi dei singoli titoli si sommano sempre",
          ),
          correctIndex = 0,
          feedbackCorrect = "Esatto: se ρ < 1 la volatilità del portafoglio scende sotto la media ponderata, ma il rischio di perdita non si azzera.",
          feedbackIncorrect = "La diversificazione riduce le oscillazioni compensandole parzialmente, ma non azzera mai il rischio complessivo.",
        ),
    ),
    LessonModule(
      id = 13,
      number = 13,
      unitNumber = 5,
      unitTitle = "Il Bosco dei Rischi",
      shortTitle = "Psicologia & Bolle",
      fullTitle = "Psicologia dell'Investitore e Bolle speculative",
      subtitle = "Avversione alle perdite, effetto gregge, FOMO, ciclo di Minsky e grandi crisi storiche",
      badgeName = "Osservatore di Tempeste",
      xpReward = 120,
      podcastAudioResId = R.raw.mod_13,
      squirrelStory =
        "Le ghiande sono i soldi, ma gli scoiattoli non sono calcolatrici: hanno paura, fame e vicini rumorosi.\n\n" +
          "**Il giorno della perdita**\n" +
          "Uno scoiattolo vince 10 ghiande e prova una piccola gioia. Il giorno dopo ne perde 10 e prova un dolore molto più forte. Stessa quantità, sensazione diversa: nella testa, perdere pesa circa il doppio di guadagnare. Per questo, quando la fetta di quercia perde un terzo del valore, molti scoiattoli corrono a venderla: vendere fa smettere di guardare il dolore, ma trasforma una perdita sulla carta in una perdita realizzata.\n\n" +
          "**Se lo fanno tutti**\n" +
          "Un mattino un gruppo di scoiattoli corre verso una quercia lontana. Nessuno sa perché, ma tutti pensano \"se corrono, lo sanno\". Il primo ha sentito una voce, il decimo ha visto correre il nono, il centesimo non ha controllato niente. Più sono, più sembra sensato seguirli. Intanto il prezzo di quella quercia sale perché sono tutti a comprare, il che sembra confermare che avevano ragione.\n\n" +
          "**La paura di restare fuori**\n" +
          "Chi non ha comprato guarda i vicini che si vantano di aver raddoppiato le ghiande. Il timore di restare fuori dalla festa (*FOMO*) può pesare più dell'analisi, e può portare a comprare quando il prezzo è già alto.\n\n" +
          "**Quando la festa finisce**\n" +
          "Un giorno qualcuno vende. Il prezzo scende, i compratori a debito devono vendere a loro volta, e il crollo si autoalimenta. Alcuni vendono in fondo, per paura; altri aspettano.",
      realMechanisms =
        "**La teoria del prospetto e i bias**\n" +
          "Daniel Kahneman e Amos Tversky (1979) mostrarono l'avversione alle perdite e l'effetto disposizione (vendere presto i guadagni e tenere troppo i titoli in perdita). Altri errori includono eccesso di fiducia, effetto gregge, FOMO e ancoraggio. Il *behavior gap* di Morningstar stima che i risparmiatori rendano meno dei fondi stessi perché inseguono i rialzi e fuggono nei ribassi.\n\n" +
          "**Il ciclo di una bolla**\n" +
          "Hyman Minsky e Charles Kindleberger descrivono lo schema: shock/novità, boom con credito facile, euforia e panico finale.",
      evidenceAndFoundations =
        "**Episodi storici**\n" +
          "Dalla mania dei tulipani (1637) al Mare del Sud (1720, con Newton), il crollo dell'89% nel 1929, il Nikkei dal 1989 al 2024, la bolla dot-com del 2000, i subprime del 2008 e il ciclo cripto 2021-2022. Riconoscere una bolla in tempo reale è estremamente difficile.",
      concreteImpact =
        "Gli strumenti con leva (CFD) amplificano le perdite: le informative indicano che il 70-90% dei conti al dettaglio perde denaro. Fare speculazione di breve è ben diverso dall'investimento di lungo termine.",
      goldenRule =
        "Gli errori degli investitori sono sistematici: l'avversione alle perdite e l'effetto gregge spingono a comprare in alto e vendere in basso, alimentando le bolle i cui recuperi possono richiedere decenni o non avvenire mai.",
      visualDescription =
        "Gruppo di scoiattoli che corrono in cerchio dietro a una bolla dorata che scoppia sopra il bosco.",
      miniGameTitle = "Ciclo della Bolla & Panico",
      miniGameHint =
        "Osserva le fasi di euforia e panico sul grafico dei prezzi per capire quando l'effetto gregge spinge fuori controllo le valutazioni.",
      miniGameType = MiniGameType.BLACKROCK_ETF_ALLOCATOR,
      checkpoint =
        CheckpointQuestion(
          question = "Cosa descrive correttamente l'avversione alle perdite nella teoria del prospetto?",
          options = listOf(
            "Il fatto che una perdita viene percepita psicologicamente come più pesante di un guadagno della stessa entità",
            "L'obbligo normativo per i fondi di vendere qualsiasi titolo che perda più del 20% in un mese",
            "Il divieto assoluto di comprare azioni dopo che il mercato ha registrato una seduta negativa",
          ),
          correctIndex = 0,
          feedbackCorrect = "Esatto: perdere pesa circa il doppio di guadagnare, guidando errori come l'effetto disposizione.",
          feedbackIncorrect = "L'avversione alle perdite è un bias psicologico comportamentale, non una regola o un obbligo di Borsa.",
        ),
    ),
    LessonModule(
      id = 14,
      number = 14,
      unitNumber = 5,
      unitTitle = "Il Bosco dei Rischi",
      shortTitle = "Pianificazione & PAC",
      fullTitle = "Pianificazione, PAC, Costi e Tasse",
      subtitle = "Debito, liquidità, orizzonte, funzionamento del PAC, impatto dei costi e tassazione in Italia",
      badgeName = "Architetto della Dispensa",
      xpReward = 120,
      podcastAudioResId = R.raw.mod_14,
      squirrelStory =
        "Le ghiande sono i soldi, e nel bosco ogni scoiattolo le usa in modo diverso.\n\n" +
          "**Le scorte**\n" +
          "Alcuni scoiattoli tengono da parte una scorta per i mesi in cui la quercia non produce e arriva un imprevisto. Quella scorta non produce quasi nulla, ma è subito disponibile. Altri scoiattoli non ne tengono, e in un inverno difficile devono vendere le fette al prezzo del momento.\n\n" +
          "**Un po' a ogni stagione**\n" +
          "Alcuni scoiattoli piantano la stessa quantità di ghiande a intervalli regolari. Con tre acquisti da 100 ghiande a prezzi di 10, 5 e 10, ottengono 10 + 20 + 10 = 40 fette: ne hanno comprate di più quando costavano meno. Se invece i prezzi scendono e restano bassi, il valore finale può comunque essere inferiore al totale versato.\n\n" +
          "**I custodi della dispensa**\n" +
          "Chi custodisce le ghiande si fa pagare ogni anno un piccolo pedaggio. Un punto percentuale in più di costi annui, in trent'anni, riduce il risultato di circa un quarto rispetto a quello senza costi aggiuntivi.",
      realMechanisms =
        "**Pilastri della pianificazione e PAC**\n" +
          "• **Costo del debito:** un debito al consumo al 18-22% di TAEG ha un costo certo che equivale a un rendimento certo se evitato.\n" +
          "• **Liquidità:** 3-6 mesi di spese in strumenti sicuri.\n" +
          "• **PAC:** versare una quota fissa a intervalli regolari acquista più quote quando i prezzi sono bassi (*dollar cost averaging*), ma non protegge dalle perdite se il mercato resta depresso.\n" +
          "• **Costi e Tasse:** i costi correnti (es. TER degli ETF tra 0,05% e 0,30%) sono certi. In Italia l'aliquota è del 26% su azioni ed ETF e del 12,5% sui titoli di Stato; i proventi di ETF armonizzati rientrano tra i redditi di capitale e non compensano le minusvalenze.",
      evidenceAndFoundations =
        "Versare 200 euro al mese per 25 anni (60.000 euro) al 5% annuo nominale porta a circa 119.000 euro (metà per interesse composto). Con inflazione al 2%, il valore reale è circa 72.000 euro di oggi.",
      concreteImpact =
        "Conoscere orizzonte, capacità e tolleranza al rischio permette di evitare vendite dettate dal panico e di scegliere strumenti coerenti con i propri obiettivi.",
      goldenRule =
        "Debito, liquidità, orizzonte, costi e tasse incidono in modo determinante sui risultati finanziari; il PAC è una comoda modalità di versamento ma non una garanzia di guadagno.",
      visualDescription =
        "Il salvadanaio di Nocciolina con il piano di accumulo stagionale e il calcolatore di interessi composti e tasse.",
      miniGameTitle = "Calcolatrice di Nocciolina & PAC",
      miniGameHint =
        "Simula un PAC mensile e l'impatto dei costi correnti o del TAEG sul montante finale a 20-30 anni.",
      miniGameType = MiniGameType.INTEREST_ACORN_SIMULATOR,
      checkpoint =
        CheckpointQuestion(
          question = "Cosa descrive correttamente il funzionamento di un Piano di Accumulo del Capitale (PAC) a importo fisso?",
          options = listOf(
            "Con lo stesso importo si comprano più quote quando il prezzo è basso e meno quando è alto, ma il valore finale può comunque essere inferiore al totale versato",
            "Garantisce sempre un rendimento positivo superiore ai titoli di Stato, azzerando qualsiasi rischio di perdita sul capitale",
            "Acquista automaticamente ogni mese le quote al prezzo minimo assoluto registrato in tutto l'anno solare",
          ),
          correctIndex = 0,
          feedbackCorrect = "Corretto: il PAC acquista più quote a prezzi bassi ma non costituisce alcuna protezione né garanzia contro le perdite.",
          feedbackIncorrect = "Il PAC è una modalità di versamento periodico e non offre alcuna garanzia di profitto o protezione dal ribasso.",
        ),
    ),
  )
