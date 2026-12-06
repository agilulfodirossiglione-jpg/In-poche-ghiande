package com.example.domain

object CurriculumCatalog {

  val ranks: List<WoodlandRank> =
    listOf(
      WoodlandRank("Scoiattolo Curioso", 0, 250),
      WoodlandRank("Raccoglitore Accorto", 250, 550),
      WoodlandRank("Esploratore del Bosco", 550, 900),
      WoodlandRank("Maestro delle Cedole", 900, 1300),
      WoodlandRank("Custode della Quercia", 1300, null),
    )

  fun rankForXp(xp: Int): WoodlandRank =
    ranks.lastOrNull { xp >= it.minXp } ?: ranks.first()

  val avatars: List<CharacterAvatar> =
    listOf(
      CharacterAvatar(
        id = 1,
        title = "Scoiattolo Curioso",
        subtitle = "La tua prima ghianda sul sentiero",
        requiredXp = 0,
      ),
      CharacterAvatar(
        id = 2,
        title = "Studioso del Bosco",
        subtitle = "Impara i fondamenti di PIL e scale",
        requiredXp = 150,
      ),
      CharacterAvatar(
        id = 3,
        title = "Analista con Lente",
        subtitle = "Osserva inflazione e dati reali",
        requiredXp = 350,
      ),
      CharacterAvatar(
        id = 4,
        title = "Mercante Viaggiatore",
        subtitle = "Domina tassi, cambi e CAGR",
        requiredXp = 600,
      ),
      CharacterAvatar(
        id = 5,
        title = "Maestro delle Ghiande",
        subtitle = "Dispensa piena con BTP ed ETF",
        requiredXp = 900,
      ),
      CharacterAvatar(
        id = 6,
        title = "Custode della Quercia",
        subtitle = "Diploma supremo del bosco",
        requiredXp = 1200,
      ),
    )

  val storeAvatars: List<CharacterAvatar> =
    listOf(
      CharacterAvatar(
        id = 7,
        title = "Scoiattolo Banchiere",
        subtitle = "Occhiali d'ottone e ghianda d'oro",
        requiredXp = 0,
        priceCoins = 40,
        isStoreExclusive = true,
      ),
      CharacterAvatar(
        id = 8,
        title = "Esploratore Alpino",
        subtitle = "Bussola e mappa di quercia",
        requiredXp = 0,
        priceCoins = 60,
        isStoreExclusive = true,
      ),
      CharacterAvatar(
        id = 9,
        title = "Custode Reale",
        subtitle = "Corona di foglie e scettro d'oro",
        requiredXp = 0,
        priceCoins = 80,
        isStoreExclusive = true,
      ),
    )

  val allAvatars: List<CharacterAvatar> = avatars + storeAvatars

  fun isAvatarUnlocked(
    avatar: CharacterAvatar,
    totalXp: Int,
    ownedStoreAvatarIds: Set<Int>,
  ): Boolean = if (avatar.isStoreExclusive) avatar.id in ownedStoreAvatarIds else totalXp >= avatar.requiredXp

  fun highestUnlockedAvatar(xp: Int): CharacterAvatar =
    avatars.lastOrNull { xp >= it.requiredXp } ?: avatars.first()

  fun nextLockedAvatar(xp: Int): CharacterAvatar? =
    avatars.firstOrNull { xp < it.requiredXp }

  fun avatarById(id: Int): CharacterAvatar =
    allAvatars.firstOrNull { it.id == id } ?: avatars.first()

  val economicIndicators: List<EconomicIndicator> =
    listOf(
      EconomicIndicator(
        name = "PIL (Prodotto Interno Lordo)",
        shortCode = "PIL",
        description =
          "Misura il valore totale dei beni e servizi finali prodotti in un Paese (nelle varianti nominale, reale o PPA).",
      ),
      EconomicIndicator(
        name = "Produzione Industriale",
        shortCode = "IND",
        description =
          "Rileva la variazione nel tempo del volume fisico della produzione effettuata dall'industria manifatturiera, estrattiva ed energetica.",
      ),
      EconomicIndicator(
        name = "Indice dei Prezzi al Consumo",
        shortCode = "IPC",
        description =
          "Misura la variazione nel tempo dei prezzi di un paniere rappresentativo di beni e servizi acquistati dalle famiglie: è il principale termometro dell'inflazione.",
      ),
      EconomicIndicator(
        name = "Indice dei Prezzi alla Produzione",
        shortCode = "IPP",
        description =
          "Monitora l'andamento dei prezzi dei beni venduti dalle imprese all'ingrosso, prima che arrivino al consumatore finale.",
      ),
      EconomicIndicator(
        name = "Tasso di Disoccupazione",
        shortCode = "DIS",
        description =
          "Indica la percentuale della forza lavoro che è senza impiego ma lo cerca attivamente.",
      ),
      EconomicIndicator(
        name = "Tasso di Occupazione",
        shortCode = "OCC",
        description =
          "Misura la quota di persone occupate rispetto alla popolazione totale in età lavorativa (solitamente 15–64 anni).",
      ),
      EconomicIndicator(
        name = "Rapporto Deficit / PIL",
        shortCode = "DEF",
        description =
          "Indica lo sbilancio annuale tra le spese e le entrate dello Stato rispetto alla ricchezza prodotta nel medesimo anno.",
      ),
      EconomicIndicator(
        name = "Rapporto Debito / PIL",
        shortCode = "DEB",
        description =
          "Misura l'ammontare complessivo del debito pubblico accumulato da uno Stato in proporzione al suo PIL.",
      ),
      EconomicIndicator(
        name = "Bilancia Commerciale",
        shortCode = "BC",
        description =
          "Registra la differenza tra il valore delle esportazioni e quello delle importazioni di beni di un Paese.",
      ),
      EconomicIndicator(
        name = "Purchasing Managers' Index",
        shortCode = "PMI",
        description =
          "Indice basato su sondaggi ai responsabili degli acquisti aziendali: valori sopra 50 indicano espansione, sotto 50 contrazione.",
      ),
      EconomicIndicator(
        name = "Indice di Fiducia dei Consumatori",
        shortCode = "FID",
        description =
          "Rileva il grado di ottimismo o pessimismo delle famiglie riguardo alla propria situazione economica e ai consumi futuri.",
      ),
    )

  val scaleComparisonRows: List<ScaleComparisonRow> =
    listOf(
      ScaleComparisonRow(
        feature = "Logica di avanzamento",
        linearDesc = "Additiva (es. 10, 20, 30, 40: aggiunge sempre +10).",
        logDesc = "Moltiplicativa (es. 1, 10, 100, 1.000: moltiplica sempre ×10).",
      ),
      ScaleComparisonRow(
        feature = "Distanza visiva",
        linearDesc = "Spazi uguali = stessa quantità assoluta.",
        logDesc = "Spazi uguali = stessa variazione percentuale.",
      ),
      ScaleComparisonRow(
        feature = "Zero e numeri negativi",
        linearDesc = "Può rappresentare sia lo 0 sia i numeri negativi.",
        logDesc = "Non può rappresentare lo 0 né i negativi (log non definito).",
      ),
      ScaleComparisonRow(
        feature = "Crescita esponenziale",
        linearDesc = "Appare come una curva che si impenna verso l'alto.",
        logDesc = "Diventa una linea retta: leggi subito la velocità di crescita.",
      ),
      ScaleComparisonRow(
        feature = "Utilizzo principale",
        linearDesc = "Variazioni contenute (temperature, prezzi a breve termine).",
        logDesc = "Molti ordini di grandezza (terremoti, finanza e PIL di lungo periodo).",
      ),
    )

  val lessons: List<LessonModule> =
    unit1Lessons + unit2Lessons + unit3Lessons + unit4Lessons + unit5Lessons

  val finalQuizQuestions: List<QuizQuestion> =
    listOf(
      QuizQuestion(
        id = 1,
        topicLabel = "PIL PPA & Scala Logaritmica",
        question =
          "Perché per confrontare il tenore di vita e il ritmo di crescita tra un Paese ricchissimo e uno emergente conviene combinare PIL PPA e scala logaritmica?",
        options =
          listOf(
            "Il PIL PPA elimina le distorsioni di cambio/prezzi locali e la scala log mostra le vere velocità percentuali",
            "Perché la scala logaritmica trasforma automaticamente i valori negativi in positivi",
            "Perché il PIL nominale non include mai i consumi delle famiglie",
          ),
        correctIndex = 0,
        explanation =
          "Il PIL PPA pareggia il costo della vita locale, mentre la scala logaritmica evita di schiacciare le economie più piccole e confronta i tassi percentuali.",
      ),
      QuizQuestion(
        id = 2,
        topicLabel = "Debito, BTP & Spread",
        question =
          "Hai comprato un BTP a 10 anni al 4% a prezzo 100. Se i nuovi titoli di Stato offrono il 5,5%, cosa succede al prezzo del tuo BTP se lo vendi oggi?",
        options =
          listOf(
            "Il prezzo scende sotto 100 per allineare il rendimento effettivo a quello di mercato",
            "Il prezzo sale sopra 100 insieme ai rendimenti",
            "Resta fisso a 100 perché la cedola scritta sul titolo non cambia",
          ),
        correctIndex = 0,
        explanation =
          "Prezzo e rendimento di un'obbligazione si muovono sempre in direzioni opposte: per offrire un rendimento competitivo al 5,5%, il prezzo scende sotto la pari.",
      ),
      QuizQuestion(
        id = 3,
        topicLabel = "Interesse Composto, CAGR & Crisi",
        question =
          "Un capitale fa +50% nel primo anno e -50% nel secondo anno. Cosa rivela il CAGR rispetto alla media aritmetica (0%), e cosa definisce tecnicamente una recessione?",
        options =
          listOf(
            "Il CAGR è negativo (-13,4% annuo) perché i rendimenti si moltiplicano; la recessione è data da due trimestri consecutivi di PIL reale negativo",
            "Il CAGR è +25% annuo e la recessione scatta dopo un solo giorno di Borsa negativa",
            "Il CAGR coincide con la media aritmetica e la recessione dipende solo dall'IPC",
          ),
        correctIndex = 0,
        explanation =
          "Da 100 si passa a 150 e poi a 75 (-13,4% annuo composto). Sul ciclo economico, almeno due trimestri consecutivi di calo del PIL reale definiscono una recessione.",
      ),
      QuizQuestion(
        id = 4,
        topicLabel = "Inflazione & Tassi BCE",
        question =
          "Quando la BCE alza il tasso sui depositi (DFR) per riportare l'inflazione verso il 2%, qual è la catena di effetti nell'economia reale?",
        options =
          listOf(
            "Salgono Euribor e interessi sui prestiti, si raffreddano consumi e credito e l'inflazione frena dopo 12–18 mesi",
            "I mutui variabili scendono subito mentre il Deflatore del PIL raddoppia",
            "Le banche smettono di pagare interessi sui titoli di Stato",
          ),
        correctIndex = 0,
        explanation =
          "I tassi BCE fissano il pavimento monetario: si riflettono subito su Euribor e mutui, ma frenano l'inflazione con un ritardo di 12–18 mesi.",
      ),
      QuizQuestion(
        id = 5,
        topicLabel = "Cambi, Previsioni & BlackRock",
        question =
          "Perché un modello economico con troppi parametri fallisce sul futuro, e qual è la vera natura dei patrimoni gestiti da grandi fondi come BlackRock?",
        options =
          listOf(
            "Per overfitting impara il rumore passato anziché i regimi reali; gli AUM appartengono ai clienti e sono gestiti su mandato",
            "I modelli hanno sempre bisogno di più variabili e i fondi diventano proprietari legali dei risparmi",
            "Il cono di incertezza si restringe col tempo e gli ETF garantiscono rendimenti privi di rischio",
          ),
        correctIndex = 0,
        explanation =
          "L'overfitting distrugge la capacità predittiva fuori campione; i grandi gestori amministrano su mandato capitali altrui (AUM), pur concentrando un forte potere di voto.",
      ),
    )

  fun buildBadges(completedLessonIds: Set<Int>, exploredMiniGamesCount: Int, bestQuizScore: Int): List<WoodlandBadge> =
    listOf(
      WoodlandBadge(
        id = "first_step",
        title = "Prima Ghianda",
        subtitle = "Completa l'Unità 1 su PIL, PPA e scale logaritmiche",
        requiredCondition = "${completedLessonIds.count { it in 1..3 }}/3 moduli Unità 1",
        isUnlocked = (1..3).all { it in completedLessonIds },
      ),
      WoodlandBadge(
        id = "inflation_tamer",
        title = "Regista di Francoforte",
        subtitle = "Completa le Unità 2 e 3 su Debito, Composto, Inflazione e Tassi BCE",
        requiredCondition = "${completedLessonIds.count { it in 4..7 }}/4 moduli Unità 2–3",
        isUnlocked = (4..7).all { it in completedLessonIds },
      ),
      WoodlandBadge(
        id = "lab_explorer",
        title = "Scienziato del Bosco",
        subtitle = "Sperimenta almeno 6 laboratori interattivi lungo il percorso",
        requiredCondition = "${exploredMiniGamesCount.coerceAtMost(6)}/6 laboratori esplorati",
        isUnlocked = exploredMiniGamesCount >= 6,
      ),
      WoodlandBadge(
        id = "trail_finisher",
        title = "Sentiero Completo",
        subtitle = "Completa tutte e ${lessons.size} le tappe del percorso",
        requiredCondition = "${completedLessonIds.size}/${lessons.size} tappe completate",
        isUnlocked = completedLessonIds.size >= lessons.size,
      ),
      WoodlandBadge(
        id = "master_squirrel",
        title = "Scoiattolo Maestro",
        subtitle = "Ottieni almeno 4/5 nella Sfida Finale",
        requiredCondition = "Miglior punteggio: $bestQuizScore/5",
        isUnlocked = bestQuizScore >= 4,
      ),
    )
}
