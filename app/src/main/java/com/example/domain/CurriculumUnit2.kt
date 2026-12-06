package com.example.domain

import com.example.R

internal val unit2Lessons: List<LessonModule> =
  listOf(
    LessonModule(
      id = 4,
      number = 4,
      unitNumber = 2,
      unitTitle = "Tempo, Debito & Interesse Composto",
      shortTitle = "Finanza & Debito",
      fullTitle = "Finanza: il prezzo del tempo e del rischio",
      subtitle = "Dalla diga sul torrente ai titoli di Stato: rendimento, mercato secondario, spread e default",
      badgeName = "Saggio delle Cedole",
      xpReward = 100,
      podcastAudioResId = R.raw.mod_4,
      squirrelStory =
        "Le ghiande sono i soldi. D'autunno si raccolgono, d'inverno si consumano. Tutta la finanza nasce da qui: qualcuno ha le ghiande oggi, qualcun altro ne avrà bisogno tra sei mesi. Prestare ghiande significa rinunciare a qualcosa di certo per qualcosa di incerto, e l'interesse è il prezzo di quella rinuncia.\n\n" +
          "**La diga che serve prima dell'inverno**\n" +
          "La comunità di scoiattoli vive intorno a una grande quercia. Per non farsi portare via le provviste dal torrente serve una diga di rami: costa mille ghiande di lavoro. Nessuno scoiattolo, da solo, le ha. Chi ne possiede trecento non può darle tutte, perché a gennaio la dispensa deve restare piena.\n\n" +
          "**La ricevuta firmata**\n" +
          "Il capo comunità propone un patto: prestatemi cento ghiande a testa, vi firmo una ricevuta. Ogni anno vi darò due ghiande in più, e tra dieci anni vi restituirò le cento che mi avete dato. La ricevuta non è magia: è una promessa scritta, con una data e un prezzo.\n\n" +
          "**Perché conviene a entrambi**\n" +
          "Chi presta rinuncia a cento ghiande oggi e ne riceve centodue in un anno, senza rischiare la fame perché ne conserva altre duecento. Chi prende in prestito ottiene subito la diga, che gli evita di perdere tutto a novembre. L'interesse esiste perché le due parti hanno bisogni opposti nello stesso momento.\n\n" +
          "**La ricevuta passa di mano**\n" +
          "Uno scoiattolo vuole comprare una noce e non ha ghiande a portata di zampa. Offre la ricevuta: vale cento ghiande tra dieci anni, e chi la accetta sa che qualcuno pagherà. Finché tutti si fidano di chi ha firmato, la ricevuta può passare di mano quasi come se fosse denaro. Qui la fiducia è la vera valuta.\n\n" +
          "**Il mercato delle ricevute**\n" +
          "Arriva un anno difficile e qualcuno ha urgente bisogno di ghiande subito. Vende la sua ricevuta, ma nessuno paga cento: ne offrono ottantacinque. Chi compra a ottantacinque una promessa da cento guadagna di più, perché alla scadenza incassa quindici ghiande in più di quelle che ha speso. Il prezzo del titolo è sceso, il rendimento è salito: sono la stessa cosa vista da due lati.\n\n" +
          "**I due modi di perdere**\n" +
          "Se il capo comunità ha promesso più di quanto potrà restituire, le ricevute perdono valore di colpo: è il default. Se invece scarseggiano le noci, i prezzi raddoppiano e le cento ghiande restituite comprano la metà di prima, il danno è più silenzioso: hai riavuto le tue ghiande, non il loro potere d'acquisto.",
      realMechanisms =
        "**Il rendimento è il prezzo del tempo e del rischio**\n" +
          "Di norma un titolo a dieci anni rende più di uno a due, perché immobilizzi il capitale più a lungo (ogni tanto le curve si invertono, come è successo ai titoli americani e tedeschi tra il 2022 e il 2024). E l'Italia paga più della Germania sulla stessa scadenza: è lo **spread**. Nel novembre 2011 toccò punte oltre i 550 punti base; a inizio dicembre 2026 è intorno a 100. Non è un'opinione, è il prezzo che il mercato chiede per prestare a Roma invece che a Berlino.\n\n" +
          "**Lo Stato è un debitore diverso da tutti gli altri**\n" +
          "Può tassare e non chiude mai i battenti. Gli Stati con moneta propria possono anche farsela creare dalla banca centrale; l'Italia, che usa l'euro, no: non controlla la moneta in cui ha i debiti. Per questo il suo rischio è basso, non nullo: la Russia ha fatto default nel 1998, l'Argentina nel 2001, la Grecia nel 2012 ha ristrutturato il debito tagliando il valore nominale dei titoli di circa il 53%. Chi presta allo Stato non scommette sul fallimento, scommette sul prezzo.",
      evidenceAndFoundations =
        "**Debito e deficit non sono la stessa cosa**\n" +
          "Il **deficit** è il disavanzo di un singolo anno, il **debito** è lo stock accumulato nel tempo. L'Italia ha un debito di circa 3.210 miliardi di euro (settembre 2026), pari al 136,7% del PIL a fine 2025, e nel 2025 ha pagato circa 87 miliardi di soli interessi, il 3,8% del PIL: una cifra paragonabile a quanto spende per tutta l'istruzione. Ecco perché il rendimento dei titoli conta anche per chi non ne compra nemmeno uno.\n\n" +
          "**Chi tiene il debito conta quanto vale**\n" +
          "Oltre un terzo del debito italiano è in mano a investitori non residenti (36,3% ad agosto 2026 secondo Banca d'Italia; intorno al 34% scorporando alcune quote dell'Eurosistema). Se all'improvviso vogliono vendere, i prezzi scendono e i rendimenti salgono: il finanziamento dello Stato diventa più caro proprio quando l'economia è debole.",
      concreteImpact =
        "**Conti pubblici e vita quotidiana**\n" +
          "A parità di entrate, ogni miliardo in più di interessi è un miliardo in meno per scuole, ospedali o taglio delle tasse. Sul fronte privato, inoltre, ricordare che prezzo e rendimento di un'obbligazione si muovono in senso opposto spiega perché quando i tassi salgono i titoli già in portafoglio scendono di prezzo.",
      goldenRule =
        "Un titolo obbligazionario è una promessa di pagamento futura il cui prezzo e rendimento si muovono in direzioni opposte; la fiducia nella solvibilità dell'emittente determina il premio per il rischio (spread).",
      visualDescription =
        "Scoiattolo risparmiatore davanti alla grande Quercia dello Stato italiano con sacchetto di ghiande e ricevuta firmata.",
      miniGameTitle = "Altalena Prezzo–Rendimento & Spread",
      miniGameHint =
        "Sposta il rendimento richiesto dal mercato intorno alla cedola fissa del 4% per vedere oscillare il prezzo del BTP e lo Spread stimato.",
      miniGameType = MiniGameType.BTP_PRICE_YIELD_SEESAW,
      checkpoint =
        CheckpointQuestion(
          question =
            "Se sul mercato secondario il prezzo di un titolo di Stato già emesso scende da 100 a 85, cosa succede al suo rendimento a scadenza per chi lo compra oggi?",
          options =
            listOf(
              "Il rendimento scende nella stessa misura del prezzo, perché i due si muovono insieme",
              "Il rendimento resta invariato, perché la cedola scritta sul titolo non cambia",
              "Il rendimento sale, perché si paga meno oggi per incassare comunque 100 a scadenza",
            ),
          correctIndex = 2,
          feedbackCorrect =
            "Esatto: chi compra a 85 incassa comunque 100 a scadenza oltre alle cedole, quindi il rendimento effettivo aumenta.",
          feedbackIncorrect =
            "Ricorda la regola dell'altalena: prezzo e rendimento di un titolo a tasso fisso si muovono sempre in direzioni opposte.",
        ),
    ),
    LessonModule(
      id = 5,
      number = 5,
      unitNumber = 2,
      unitTitle = "Tempo, Debito & Interesse Composto",
      shortTitle = "Composto & CAGR",
      fullTitle = "Interesse Composto, CAGR e Crisi Economiche",
      subtitle = "Semplice vs composto, media geometrica, regola del 72 e differenza tra recessione e depressione",
      badgeName = "Alchimista del Tempo",
      xpReward = 100,
      podcastAudioResId = R.raw.mod_5,
      squirrelStory =
        "Le ghiande sono i soldi, e le ghiande possono piantare alberi.\n\n" +
          "**Due dispense, due scelte**\n" +
          "Due giovani scoiattoli mettono da parte 200 ghiande ciascuno in due boschi vicini che offrono entrambi un interesse del 7% all'anno. Il primo scoiattolo ogni autunno ritira le 14 ghiande di interesse e le consuma subito, lasciando sempre e solo le 200 ghiande originali a lavorare: dopo 20 anni avrà ritirato 280 ghiande di interessi più le sue 200 iniziali, cioè 480 ghiande in tutto (interesse semplice).\n\n" +
          "**La valanga silenziosa**\n" +
          "Il secondo scoiattolo non tocca nulla: lascia le 14 ghiande del primo anno dentro la dispensa fruttifera, così l'anno dopo il 7% matura su 214 ghiande; anno dopo anno le ghiande generano altre ghiande e al ventesimo anno si ritrova con circa 774 ghiande invece di 480. Cento ghiande al 7% raddoppiano in circa dieci anni: è la **regola del 72**, un calcolo a mente che funziona sorprendentemente bene.\n\n" +
          "**La media che mente**\n" +
          "Immagina ora uno scoiattolo che parte con 100 ghiande. Il primo anno guadagna il 10% e arriva a 110. Il secondo perde il 10% e scende a 99. Il terzo guadagna il 30% e chiude a circa 129. La media aritmetica dei tre tassi (+10%, -10%, +30%) è +10%, ma applicare il 10% per tre anni darebbe 133, non 129. Dopo una perdita del 10% serve un guadagno dell'11,1% solo per tornare al punto di partenza: i rendimenti si moltiplicano, non si sommano.\n\n" +
          "**La gelata che blocca il bosco**\n" +
          "E se lungo il percorso arriva una gelata improvvisa — due trimestri consecutivi senza raccolto — l'economia entra in crisi: se è limitata si chiama **recessione**; se dura anni e blocca metà del bosco diventa una **depressione**.",
      realMechanisms =
        "**Semplice vs Composto e Rendimento Reale**\n" +
          "Nel regime semplice gli interessi si calcolano solo sul capitale iniziale:\n" +
          "V_t = C · (1 + r · t)\n" +
          "Nel regime composto ogni interesse viene reinvestito producendo una crescita esponenziale (che su scala logaritmica disegna una retta):\n" +
          "V_t = C · (1 + r)^t\n" +
          "Quello che conta davvero è però il **rendimento reale** al netto dell'inflazione π:\n" +
          "r_reale = (1 + r) / (1 + π) − 1\n" +
          "Un BOT al 3% con inflazione al 4% fa perdere circa l'1% di potere d'acquisto l'anno.\n\n" +
          "**Il CAGR e la media geometrica**\n" +
          "Per misurare la velocità media costante di una crescita irregolare si usa il **CAGR** (*Compound Annual Growth Rate*):\n" +
          "CAGR = (V_finale / V_iniziale)^(1 / anni) − 1\n" +
          "Un investimento che fa +50% e poi -50% chiude a 75, non a 100: la media aritmetica dice 0%, il CAGR dice -13,4% annuo. Le grandi azioni americane (S&P 500) hanno reso circa il 10% annuo nominale dal 1926 (intorno al 6–7% reale con dividendi reinvestiti), ma quasi nessun decennio preso da solo somiglia a quella media. Inoltre il CAGR misura la velocità, non il rischio: due investimenti con lo stesso CAGR possono avere volatilità e perdite massime (*drawdown*) completamente diverse.",
      evidenceAndFoundations =
        "**Recessione vs Depressione nella storia**\n" +
          "Per convenzione pratica si parla di **recessione** dopo almeno due trimestri consecutivi di contrazione del PIL reale (le datazioni ufficiali sono però affidate al NBER negli Stati Uniti e al CEPR in Europa, che valutano più indicatori); una **depressione** è invece una caduta eccezionalmente profonda e pluriennale. Nella Grande Recessione del 2008–2009 l'economia USA arretrò per 4 trimestri e quella europea conobbe una doppia recessione nel 2008–2009 e 2011–2013; durante la Grande Depressione del 1929–1933, invece, il PIL reale statunitense crollò di circa il 26% e la disoccupazione toccò circa il 25% nel 1933, restando sopra il 20% per diversi anni.",
      concreteImpact =
        "**Fondi pensione e debiti al consumo**\n" +
          "L'interesse composto lavora a tuo favore sui piani di lungo periodo — dove anche 1 punto percentuale in più di costi (o in meno di rendimento) su 30 anni riduce il montante finale di circa un quarto — ma lavora contro di te sui debiti a tassi elevati come carte rateali al 18–22% TAEG. Quando valuti un prestito guarda sempre il **TAEG** (che include tutte le spese); quando valuti un investimento guarda il rendimento reale al netto di costi e tasse.",
      goldenRule =
        "Nel lungo periodo l'interesse composto e la media geometrica (CAGR) governano la crescita dei capitali e dei debiti; conta sempre il rendimento reale al netto dell'inflazione, mentre due trimestri consecutivi di PIL reale negativo segnano, per convenzione, una recessione.",
      visualDescription =
        "La curva spezzata dei rendimenti annuali che si trasforma nella linea composta regolare accanto alla piantina che cresce nel tempo.",
      miniGameTitle = "Simulatore Composto & CAGR (10–20 anni)",
      miniGameHint =
        "Esplora l'interesse composto al netto dell'inflazione su 10–20 anni oppure passa al tab CAGR per confrontare media aritmetica e media geometrica.",
      miniGameType = MiniGameType.INTEREST_ACORN_SIMULATOR,
      checkpoint =
        CheckpointQuestion(
          question =
            "Un capitale passa da 100 a 150 nel primo anno (+50%) e da 150 a 75 nel secondo anno (-50%). Perché la media aritmetica (0%) è fuorviante?",
          options =
            listOf(
              "Perché i rendimenti si moltiplicano tra loro: per recuperare un -50% serve un +100%, e il CAGR è -13,4% annuo",
              "Perché l'interesse semplice annulla sempre le perdite del secondo anno",
              "Perché il CAGR si calcola sommando i rendimenti annui e dividendoli per il numero di anni",
            ),
          correctIndex = 0,
          feedbackCorrect =
            "Perfetto: 100 × 1,5 × 0,5 = 75. I rendimenti si moltiplicano, non si sommano, e il CAGR rivela il -13,4% reale annuo.",
          feedbackIncorrect =
            "Ricorda che +50% e -50% non si annullano: perdere la metà di 150 lascia 75, e serve un +100% per risalire a 150.",
        ),
    ),
  )
