package com.example.game

import com.example.cloud.ShopType

data class RetailQuote(
    val id: String,
    val shop: ShopType,
    val isBoss: Boolean,
    val customerRoleIt: String,
    val customerRoleEn: String,
    val questionIt: String,
    val questionEn: String,
    val diplomaticIt: String,
    val diplomaticEn: String,
    val sarcasticIt: String,
    val sarcasticEn: String,
    val diplomaticReactionIt: String,
    val diplomaticReactionEn: String,
    val sarcasticReactionIt: String,
    val sarcasticReactionEn: String
) {
    fun role(lang: AppLanguage) = if (lang == AppLanguage.IT) customerRoleIt else customerRoleEn
    fun question(lang: AppLanguage) = if (lang == AppLanguage.IT) questionIt else questionEn
    fun diplomatic(lang: AppLanguage) = if (lang == AppLanguage.IT) diplomaticIt else diplomaticEn
    fun sarcastic(lang: AppLanguage) = if (lang == AppLanguage.IT) sarcasticIt else sarcasticEn
    fun diplomaticReaction(lang: AppLanguage) = if (lang == AppLanguage.IT) diplomaticReactionIt else diplomaticReactionEn
    fun sarcasticReaction(lang: AppLanguage) = if (lang == AppLanguage.IT) sarcasticReactionIt else sarcasticReactionEn
}

object RetailQuoteCatalog {

    val allQuotes: List<RetailQuote> = listOf(
        // ==================== ELECTRONICS ====================
        RetailQuote(
            id = "elec_01", shop = ShopType.ELECTRONICS, isBoss = false,
            customerRoleIt = "Esperto di Virus", customerRoleEn = "Virus Expert",
            questionIt = "Ho staccato la spina e ora lo schermo è nero! Mi avete venduto un PC pieno di virus!",
            questionEn = "I unplugged the PC and now the screen is black! You sold me a virus!",
            diplomaticIt = "Proviamo a riattaccare la presa insieme, vedrà che riparte subito.",
            diplomaticEn = "Let's plug it back in together—it'll wake right up!",
            sarcasticIt = "Incredibile, i computer moderni funzionano ancora a elettricità!",
            sarcasticEn = "Wild how modern computers still require electricity!",
            diplomaticReactionIt = "Ah, ecco... comunque tenete d'occhio i virus!", diplomaticReactionEn = "Oh right... still watch out for viruses!",
            sarcasticReactionIt = "Non fare lo spiritoso, vado online!", sarcasticReactionEn = "Don't get smart with me!"
        ),
        RetailQuote(
            id = "elec_02", shop = ShopType.ELECTRONICS, isBoss = false,
            customerRoleIt = "Cacciatore di Sconti", customerRoleEn = "Display Bargainer",
            questionIt = "Questa TV in vetrina è accesa da 3 giorni, ormai è usata: mi fa lo sconto del 60%?",
            questionEn = "This display TV has been on for 3 days, so it's used—give me 60% off!",
            diplomaticIt = "Abbiamo il modello nuovo sigillato in magazzino allo stesso prezzo di listino.",
            diplomaticEn = "We have a brand-new sealed box in stock at standard price.",
            sarcasticIt = "Certo, se ci porta anche lo scontrino del 1998 gliela regalo!",
            sarcasticEn = "Sure, bring a receipt from 1998 and it's practically free!",
            diplomaticReactionIt = "Peccato, ci ho provato...", diplomaticReactionEn = "Worth a try...",
            sarcasticReactionIt = "Maleducato! Lascio una recensione!", sarcasticReactionEn = "Rude! One-star review incoming!"
        ),
        RetailQuote(
            id = "elec_03", shop = ShopType.ELECTRONICS, isBoss = false,
            customerRoleIt = "Ingegnere dello Spazio", customerRoleEn = "Physics Defier",
            questionIt = "Voglio un frigo doppia anta classe A++++ largo 35 cm a massimo 120 euro. Controlla dietro!",
            questionEn = "I want a double-door fridge only 35cm wide for under €120. Check the back!",
            diplomaticIt = "Le misure standard partono da 55 cm, le mostro le opzioni compatte migliori.",
            diplomaticEn = "Standard models start at 55cm, let me show our best compact ones.",
            sarcasticIt = "Certo, vado a cercare il frigo tascabile nel magazzino di Narnia!",
            sarcasticEn = "Right away, checking our Narnia backroom for pocket fridges!",
            diplomaticReactionIt = "Uff, non avete mai voglia di cercare...", diplomaticReactionEn = "Ugh, nobody wants to check the back...",
            sarcasticReactionIt = "Incompetenti! Lo compro su internet!", sarcasticReactionEn = "Useless! I'll buy it online!"
        ),
        RetailQuote(
            id = "elec_04", shop = ShopType.ELECTRONICS, isBoss = true,
            customerRoleIt = "BOSS: Conosco il Titolare", customerRoleEn = "BOSS: Knows the Owner",
            questionIt = "Si è scaricata la pila del telecomando comprato 4 anni fa: rimborso integrale SUBITO o chiamo il capo!",
            questionEn = "My 4-year-old TV remote battery died: FULL refund NOW or I'm calling the owner!",
            diplomaticIt = "Le sostituisco volentieri le pile al banco assistenza in un attimo.",
            diplomaticEn = "I can gladly swap the batteries at our desk in one second.",
            sarcasticIt = "Lo chiami pure, così gli chiedo anch'io un aumento per sopportarla!",
            sarcasticEn = "Go ahead and call them—I'll ask for a hazard-pay raise too!",
            diplomaticReactionIt = "Ecco, così si fa!", diplomaticReactionEn = "Now that's service!",
            sarcasticReactionIt = "SENTIRAI PARLARE DEL MIO AVVOCATO!", sarcasticReactionEn = "YOU'LL HEAR FROM MY LAWYER!"
        ),

        // ==================== CLOTHING ====================
        RetailQuote(
            id = "cloth_01", shop = ShopType.CLOTHING, isBoss = false,
            customerRoleIt = "Matematico dei Saldi", customerRoleEn = "Sale Math Genius",
            questionIt = "C'è il 50% di sconto più un altro 50% alla cassa: quindi è gratis, giusto?",
            questionEn = "It's 50% off plus another 50% at checkout—so it's 100% free, right?",
            diplomaticIt = "Il secondo 50% si applica sul prezzo già scontato, quindi paga solo un quarto!",
            diplomaticEn = "The second 50% applies to the reduced price, so it's 75% off total!",
            sarcasticIt = "Sì, e se prende tre maglie le diamo anche le chiavi del negozio!",
            sarcasticEn = "Yep, buy three shirts and we hand over the store keys too!",
            diplomaticReactionIt = "Che fregatura la matematica...", diplomaticReactionEn = "Math is such a scam...",
            sarcasticReactionIt = "Pubblicità ingannevole! Chiamo i vigili!", sarcasticReactionEn = "False advertising!"
        ),
        RetailQuote(
            id = "cloth_02", shop = ShopType.CLOTHING, isBoss = false,
            customerRoleIt = "Cacciatore di Manichini", customerRoleEn = "Mannequin Hunter",
            questionIt = "Non voglio la mia taglia piegata lì: voglio PROPRIO il cappotto addosso al manichino in vetrina!",
            questionEn = "I don't want the folded one—undress the window mannequin for me right now!",
            diplomaticIt = "È identico a quello sullo stand, ma se preferisce controllo subito se è l'ultimo.",
            diplomaticEn = "It's identical to the rack one, let me check if it's the last piece.",
            sarcasticIt = "Povero manichino, ha già freddo così: vuole anche le sue scarpe?",
            sarcasticEn = "Poor mannequin's freezing already—want its plastic shoes too?",
            diplomaticReactionIt = "Va bene, prendo quello piegato…", diplomaticReactionEn = "Fine, I'll take the folded one…",
            sarcasticReactionIt = "Che arroganza! Non compro più nulla!", sarcasticReactionEn = "So rude! I'm leaving!"
        ),
        RetailQuote(
            id = "cloth_03", shop = ShopType.CLOTHING, isBoss = false,
            customerRoleIt = "Tornado delle Pile", customerRoleEn = "Pile Destroyer",
            questionIt = "Ho appena disfatto 18 maglie piegate per trovare la M, ma alla fine non la voglio. Lavori qui?",
            questionEn = "I just wrecked 18 folded sweaters looking for M, never mind. Do you work here?",
            diplomaticIt = "Nessun problema, sistemo tutto io appena finisce di dare un'occhiata.",
            diplomaticEn = "No worries at all, I'll refold them as soon as you're done.",
            sarcasticIt = "No, indosso badge e divisa per hobby mentre piango in silenzio!",
            sarcasticEn = "Nope, I just wear this uniform and badge for cardio!",
            diplomaticReactionIt = "Bravo, tienilo ordinato!", diplomaticReactionEn = "Good, keep it tidy!",
            sarcasticReactionIt = "Ma come ti permetti?!", sarcasticReactionEn = "How dare you?!"
        ),
        RetailQuote(
            id = "cloth_04", shop = ShopType.CLOTHING, isBoss = true,
            customerRoleIt = "BOSS: Chiusura -1 Minuto", customerRoleEn = "BOSS: 1-Minute-Before-Close",
            questionIt = "Sono le 20:59 e state abbassando la serranda! Provo solo 14 jeans veloci, tanto non avete fretta!",
            questionEn = "It's 8:59 PM and you're locking up! I'll just try on 14 pairs of jeans real quick!",
            diplomaticIt = "Le casse chiudono tra 60 secondi, possiamo mettere da parte un capo per domani.",
            diplomaticEn = "Registers close in 60 seconds, I can hold an item for tomorrow.",
            sarcasticIt = "Certo, vuole anche un pigiama così dormiamo tutti nei camerini?",
            sarcasticEn = "Sure, want pajamas too so we can all have a sleepover here?",
            diplomaticReactionIt = "Ok ok, torno domani mattina alle 8:55!", diplomaticReactionEn = "Fine, I'll rattle the door at 8:55 AM!",
            sarcasticReactionIt = "Siete sempre stanchi! Che vergogna!", sarcasticReactionEn = "Nobody wants to work anymore!"
        ),

        // ==================== RESTAURANT ====================
        RetailQuote(
            id = "rest_01", shop = ShopType.RESTAURANT, isBoss = false,
            customerRoleIt = "Critico del Piatto Vuoto", customerRoleEn = "Clean-Plate Critic",
            questionIt = "Ho fatto la scarpetta e finito tutto, ma faceva schifo: me lo togliete dal conto?",
            questionEn = "I licked the entire plate clean, yet it was awful—take it off my bill!",
            diplomaticIt = "Mi dispiace non sia stato di suo gradimento, posso offrirle un caffè a fine pasto.",
            diplomaticEn = "Sorry it wasn't to your taste, I can offer a complimentary espresso.",
            sarcasticIt = "Vedo che ha lottato eroicamente contro il disgusto fino all'ultima briciola!",
            sarcasticEn = "I admire your heroic battle against disgust down to the last crumb!",
            diplomaticReactionIt = "Ecco, almeno il caffè gratis!", diplomaticReactionEn = "At least I got a free coffee!",
            sarcasticReactionIt = "LASCIO 1 STELLA SU TRIPADVISOR!", sarcasticReactionEn = "1-STAR REVIEW RIGHT NOW!"
        ),
        RetailQuote(
            id = "rest_02", shop = ShopType.RESTAURANT, isBoss = false,
            customerRoleIt = "Chef Creativo", customerRoleEn = "Menu Remix Chef",
            questionIt = "Vorrei la carbonara senza uovo, guanciale né pecorino, con panna e salmone. Ma ricetta originale!",
            questionEn = "Carbonara with no egg, no pork, no cheese—add cream and salmon. Authentic recipe only!",
            diplomaticIt = "Possiamo prepararle una pasta al salmone freschissima fuori menu.",
            diplomaticEn = "We can happily prepare a fresh salmon pasta off-menu for you.",
            sarcasticIt = "Certo, e per dessert le porto un tiramisù di sole carote bollite?",
            sarcasticEn = "Coming right up! Want a boiled-carrot tiramisu for dessert too?",
            diplomaticReactionIt = "Sì ma chiamatela carbonara lo stesso!", diplomaticReactionEn = "Fine, still call it carbonara!",
            sarcasticReactionIt = "Non sapete cucinare!", sarcasticReactionEn = "Terrible chef!"
        ),
        RetailQuote(
            id = "rest_03", shop = ShopType.RESTAURANT, isBoss = false,
            customerRoleIt = "Allergico a Intermittenza", customerRoleEn = "Selective Allergy",
            questionIt = "Sono allergico gravissimo ai crostacei! Però due gamberoni fritti mettimeli, quelli non mi fanno niente.",
            questionEn = "I'm deathly allergic to shellfish! Throw in two fried shrimp though, those don't count.",
            diplomaticIt = "Per la sua sicurezza in cucina evitiamo qualsiasi contaminazione con i crostacei.",
            diplomaticEn = "For your safety our kitchen strictly avoids all shellfish cross-contact.",
            sarcasticIt = "Fantastico, quindi la frittura ha la laurea in medicina e cura le allergie!",
            sarcasticEn = "Amazing, turns out deep-frying holds a medical degree!",
            diplomaticReactionIt = "Che esagerati che siete...", diplomaticReactionEn = "You're being so dramatic...",
            sarcasticReactionIt = "Non torno mai più qui!", sarcasticReactionEn = "Never coming back!"
        ),
        RetailQuote(
            id = "rest_04", shop = ShopType.RESTAURANT, isBoss = true,
            customerRoleIt = "BOSS: Tavolata 22:59", customerRoleEn = "BOSS: 10:59 PM Party of 8",
            questionIt = "La cucina chiude alle 23? Siamo in 8, prendiamo solo antipasto, primo, secondo, dolce e amaro fino all'1!",
            questionEn = "Kitchen closes at 11? We're a party of 8—just starters, mains, desserts and drinks till 1 AM!",
            diplomaticIt = "La cucina è spenta, ma possiamo servirvi un tagliere freddo al banco bar.",
            diplomaticEn = "Kitchen ovens are off, though we can serve cold platters at the bar.",
            sarcasticIt = "Perfetto, intanto preparo anche i lettini per i cuochi così restiamo tutti qui!",
            sarcasticEn = "Awesome, let me roll out bunk beds for the kitchen staff too!",
            diplomaticReactionIt = "Siete proprio rigidi con gli orari!", diplomaticReactionEn = "So strict about closing times!",
            sarcasticReactionIt = "CHIAMO IL PROPRIETARIO!", sarcasticReactionEn = "CALLING THE MANAGER!"
        ),

        // ==================== ACCESSORIES ====================
        RetailQuote(
            id = "acc_01", shop = ShopType.ACCESSORIES, isBoss = false,
            customerRoleIt = "Re dei Pacchetti", customerRoleEn = "Gift-Wrap Royalty",
            questionIt = "Prendo questo portachiavi da 1,90€: voglio scatola rigida, carta velluto e 3 fiocchi fatti a mano!",
            questionEn = "I'm buying this €1.90 keychain: I demand a velvet box and 3 hand-tied bows!",
            diplomaticIt = "Le preparo subito una bustina regalo curata inclusa nell'acquisto.",
            diplomaticEn = "I'll wrap it right away in our complimentary gift pouch.",
            sarcasticIt = "Vuole anche un quartetto d'archi che consegni il portachiavi in limousine?",
            sarcasticEn = "Should we hire a string quartet to deliver the keychain too?",
            diplomaticReactionIt = "Basta che sembri costoso!", diplomaticReactionEn = "Just make it look expensive!",
            sarcasticReactionIt = "Pessimo servizio clienti!", sarcasticReactionEn = "Awful customer service!"
        ),
        RetailQuote(
            id = "acc_02", shop = ShopType.ACCESSORIES, isBoss = false,
            customerRoleIt = "Reso Creativo", customerRoleEn = "Creative Returner",
            questionIt = "Questi orecchini li ho messi solo a un matrimonio 2 mesi fa e non ho lo scontrino: rivoglio i contanti!",
            questionEn = "I only wore these earrings to one wedding 2 months ago, no receipt—cash refund now!",
            diplomaticIt = "Per motivi igienici e senza scontrino non possiamo effettuare resi su orecchini usati.",
            diplomaticEn = "For hygiene reasons and without a receipt we cannot refund worn earrings.",
            sarcasticIt = "Certo, siamo una gioielleria, mica un noleggio cerimonie a fondo perduto!",
            sarcasticEn = "Sure, we're totally a free wedding-jewelry rental service!",
            diplomaticReactionIt = "Che fiscalità assurda...", diplomaticReactionEn = "So rigid...",
            sarcasticReactionIt = "Siete dei ladri!", sarcasticReactionEn = "Total rip-off!"
        ),
        RetailQuote(
            id = "acc_03", shop = ShopType.ACCESSORIES, isBoss = true,
            customerRoleIt = "BOSS: Influencer Visibilità", customerRoleEn = "BOSS: Exposure Influencer",
            questionIt = "Mi regali questa borsa in pelle? Ho ben 19 follower, vi taggo in una storia e diventerete ricchi!",
            questionEn = "Give me this leather bag free? I have 19 followers—my story tag will make you rich!",
            diplomaticIt = "Le collaborazioni marketing vengono gestite solo dalla nostra sede centrale via email.",
            diplomaticEn = "Brand partnerships are handled exclusively by our headquarters via email.",
            sarcasticIt = "Fantastico! Allora pago l'affitto del negozio con 3 cuoricini e una faccina!",
            sarcasticEn = "Amazing! I'll ask my landlord if they accept 3 likes for rent!",
            diplomaticReactionIt = "Non sapete cosa vi perdete!", diplomaticReactionEn = "Your loss!",
            sarcasticReactionIt = "VI BLOCCO SU TUTTI I SOCIAL!", sarcasticReactionEn = "UNFOLLOWING YOU RIGHT NOW!"
        ),

        // ==================== SUPERMARKET ====================
        RetailQuote(
            id = "sup_01", shop = ShopType.SUPERMARKET, isBoss = false,
            customerRoleIt = "Carrello Express", customerRoleEn = "Express-Lane Cheater",
            questionIt = "Lo so che è la cassa veloce 'max 10 pezzi', ma i miei 42 vasetti di yogurt contano come uno!",
            questionEn = "I know this is '10 items max', but my 42 yogurt cups all count as ONE item!",
            diplomaticIt = "Le passo subito i prodotti, la prossima volta le casse centrali sono più comode.",
            diplomaticEn = "I'll scan them quickly—next time the main lanes have more belt space.",
            sarcasticIt = "Certo, e il carrello pieno conta come bagaglio a mano sull'aereo!",
            sarcasticEn = "Sure, and that overflowing cart qualifies as carry-on luggage!",
            diplomaticReactionIt = "Visto? Che ci voleva!", diplomaticReactionEn = "See? Easy!",
            sarcasticReactionIt = "Sbrigati invece di chiacchierare!", sarcasticReactionEn = "Just scan faster!"
        ),
        RetailQuote(
            id = "sup_02", shop = ShopType.SUPERMARKET, isBoss = false,
            customerRoleIt = "Archeologo dei Prezzi", customerRoleEn = "Price Archaeologist",
            questionIt = "Questo biscotto non passa il codice a barre: allora è gratis, ahahah! Vero?!",
            questionEn = "The barcode didn't scan—guess that means it's FREE, hahaha! Right?!",
            diplomaticIt = "Ahah, inserisco subito il codice a mano così non la faccio aspettare!",
            diplomaticEn = "Haha, let me type the code manually so you don't wait!",
            sarcasticIt = "Questa battuta l'ho sentita solo 94 volte stamattina: ha vinto la tessera fedeltà!",
            sarcasticEn = "You're the 94th person to say that today—congrats on the trophy!",
            diplomaticReactionIt = "Dai, si fa per ridere!", diplomaticReactionEn = "Just joking around!",
            sarcasticReactionIt = "Che muso lungo che hai!", sarcasticReactionEn = "Lighten up!"
        ),
        RetailQuote(
            id = "sup_03", shop = ShopType.SUPERMARKET, isBoss = true,
            customerRoleIt = "BOSS: Volantino Scaduto", customerRoleEn = "BOSS: Expired Flyer",
            questionIt = "L'olio era in offerta sul volantino di ottobre scorso! Me lo passi a 3 euro o blocco tutta la fila!",
            questionEn = "Olive oil was on sale in last October's flyer! Give it to me for €3 or I block the lane!",
            diplomaticIt = "Quella promozione è terminata, ma oggi abbiamo un altro olio DOP in offerta volantino.",
            diplomaticEn = "That promo ended, though we have a fresh DOP oil deal active today.",
            sarcasticIt = "Se trova anche un volantino del 1995 le facciamo pagare in Lire!",
            sarcasticEn = "Find a 1995 flyer and we'll happily take vintage coins too!",
            diplomaticReactionIt = "Sempre a cambiare i prezzi!", diplomaticReactionEn = "Always changing prices!",
            sarcasticReactionIt = "CHIAMAMI IL DIRETTORE DI FILIALE!", sarcasticReactionEn = "GET ME THE STORE DIRECTOR!"
        ),

        // ==================== PHARMACY ====================
        RetailQuote(
            id = "phm_01", shop = ShopType.PHARMACY, isBoss = false,
            customerRoleIt = "Dottor Motore di Ricerca", customerRoleEn = "Dr. Search Engine",
            questionIt = "Mi dia l'antibiotico forte senza ricetta: ho letto su un forum che mi serve, mi fido di me!",
            questionEn = "Give me strong antibiotics without a prescription—a forum said I need them!",
            diplomaticIt = "Per legge serve la ricetta del medico, posso consigliarle un sintomatico da banco.",
            diplomaticEn = "Law requires a doctor's prescription; I can suggest safe over-the-counter relief.",
            sarcasticIt = "Perfetto, allora si faccia scrivere la ricetta direttamente dal forum!",
            sarcasticEn = "Great, ask the forum moderator to sign your prescription too!",
            diplomaticReactionIt = "Che burocrazia inutile...", diplomaticReactionEn = "Too much red tape...",
            sarcasticReactionIt = "Allora vado nella farmacia all'angolo!", sarcasticReactionEn = "I'm going to the pharmacy next door!"
        ),
        RetailQuote(
            id = "phm_02", shop = ShopType.PHARMACY, isBoss = false,
            customerRoleIt = "Indovino delle Scatole", customerRoleEn = "Box Guesser",
            questionIt = "Cerco quella pastiglia bianca piccola che prende mia cugina in una scatola con una riga blu. Qual è?",
            questionEn = "I need that tiny white pill my cousin takes in a box with a blue stripe. Which one is it?",
            diplomaticIt = "Ci sono centinaia di farmaci simili: se chiama sua cugina per il nome la aiuto subito!",
            diplomaticEn = "Hundreds of boxes look like that—text your cousin the name and I'll grab it!",
            sarcasticIt = "Aspetti che tiro fuori la sfera di cristallo dal cassetto delle aspirine!",
            sarcasticEn = "Hold on, let me grab my crystal ball from the aspirin drawer!",
            diplomaticReactionIt = "Ma scusi, il farmacista è lei!", diplomaticReactionEn = "Wait, aren't you the pharmacist?!",
            sarcasticReactionIt = "Non sai nemmeno che vendi!", sarcasticReactionEn = "You don't even know your stock!"
        ),
        RetailQuote(
            id = "phm_03", shop = ShopType.PHARMACY, isBoss = true,
            customerRoleIt = "BOSS: Emergenza Crema Solare", customerRoleEn = "BOSS: Sunscreen Emergency",
            questionIt = "Ho suonato il campanello notturno di turno alle 3 di notte: mi serve urgentemente un burrocacao alla fragola!",
            questionEn = "I rang the 3 AM emergency night bell—I urgently need strawberry lip balm!",
            diplomaticIt = "Il servizio notturno prevede il diritto di chiamata per articoli non urgenti, ecco a lei.",
            diplomaticEn = "Night duty includes an on-call fee for non-urgent items, here you go.",
            sarcasticIt = "Meno male che è arrivato in tempo, un secondo dopo e sarebbe stato codice rosso!",
            sarcasticEn = "Thank goodness you made it—one second later and it'd be Code Red!",
            diplomaticReactionIt = "Come un sovrapprezzo?!", diplomaticReactionEn = "Wait, an extra fee?!",
            sarcasticReactionIt = "SCRIVO ALL'ORDINE DEI FARMACISTI!", sarcasticReactionEn = "REPORTING YOU TO THE BOARD!"
        ),

        // ==================== TOBACCONIST ====================
        RetailQuote(
            id = "tob_01", shop = ShopType.TOBACCONIST, isBoss = false,
            customerRoleIt = "Stratega del Gratta e Vinci", customerRoleEn = "Scratch-Card Strategist",
            questionIt = "Mi dia un Gratta e Vinci VINCENTE! No quello sopra no, il quarto da sotto che porta fortuna!",
            questionEn = "Give me a WINNING scratch card! Not the top one—the fourth from bottom feels lucky!",
            diplomaticIt = "Purtroppo non sappiamo quali sono vincenti, ma le prendo subito il prossimo del blocchetto.",
            diplomaticEn = "Nobody knows which ones win, I'll hand you the next one on the roll!",
            sarcasticIt = "Se sapessi quali sono vincenti sarei alle Maldive invece che dietro questo banco!",
            sarcasticEn = "If I knew which ones won I'd be on a beach instead of behind this desk!",
            diplomaticReactionIt = "Dai, portami fortuna tu!", diplomaticReactionEn = "Come on, wish me luck!",
            sarcasticReactionIt = "Porti sfortuna! Non gratto più qui!", sarcasticReactionEn = "Bad juju! Going elsewhere!"
        ),
        RetailQuote(
            id = "tob_02", shop = ShopType.TOBACCONIST, isBoss = false,
            customerRoleIt = "Maratoneta delle Bollette", customerRoleEn = "Closing-Bell Bills",
            questionIt = "Ho solo 12 bollette della luce, 4 ricariche e 2 marche da bollo in monetine da 2 centesimi. Chiudete già?",
            questionEn = "Just 12 utility bills and 4 top-ups paid in 2-cent coins. Are you closing already?",
            diplomaticIt = "Iniziamo dalle più urgenti finché il terminale resta aperto.",
            diplomaticEn = "Let's process the most urgent ones before the terminal locks.",
            sarcasticIt = "Perfetto, così facciamo notte insieme a contare il rame!",
            sarcasticEn = "Lovely, we can spend the whole night counting copper coins!",
            diplomaticReactionIt = "Dai che ci metti due secondi!", diplomaticReactionEn = "Come on, it takes two seconds!",
            sarcasticReactionIt = "Non avete mai voglia di fare nulla!", sarcasticReactionEn = "So lazy!"
        ),
        RetailQuote(
            id = "tob_03", shop = ShopType.TOBACCONIST, isBoss = true,
            customerRoleIt = "BOSS: Banconota da 100€", customerRoleEn = "BOSS: €100 Bill Boss",
            questionIt = "Prendo una caramella da 50 centesimi e pago con questa banconota da 100 euro appena stampata. Dammi il resto!",
            questionEn = "One 50-cent mint paid with this crisp €100 bill—break it right now!",
            diplomaticIt = "Purtroppo a inizio turno non ho abbastanza resto in cassa, ha una carta o tagli minori?",
            diplomaticEn = "I don't have enough change at start of shift—do you have card or smaller bills?",
            sarcasticIt = "Sembra una banca qui? Le do 99,50€ in monetine da 5 centesimi!",
            sarcasticEn = "Do I look like a bank? Here's €99.50 in tiny coins!",
            diplomaticReactionIt = "Ma come non avete resto?!", diplomaticReactionEn = "How do you not have change?!",
            sarcasticReactionIt = "RIFIUTO DI MONETA LEGALE! CHIAMO TUTTI!", sarcasticReactionEn = "I'M CALLING THE AUTHORITIES!"
        ),

        // ==================== CAFE ====================
        RetailQuote(
            id = "cafe_01", shop = ShopType.CAFE, isBoss = false,
            customerRoleIt = "Alchimista del Caffè", customerRoleEn = "Espresso Alchemist",
            questionIt = "Un deca macchiato freddo in vetro grande con latte d'avena tiepido, zero schiuma e cacao solo a sinistra!",
            questionEn = "Decaf cold-spotted espresso in a tall glass with lukewarm oat milk, zero foam, cocoa on the left!",
            diplomaticIt = "Perfetto, glielo preparo al volo con la massima precisione!",
            diplomaticEn = "Got it, crafting your custom drink right away!",
            sarcasticIt = "Vuole anche che le canti una ninna nanna ai chicchi prima di macinarli?",
            sarcasticEn = "Should I sing a lullaby to the beans before grinding them too?",
            diplomaticReactionIt = "Mi raccomando: TIEPIDO, non caldo!", diplomaticReactionEn = "Remember: LUKEWARM, not hot!",
            sarcasticReactionIt = "Altro che barista, cambio bar!", sarcasticReactionEn = "Terrible barista!"
        ),
        RetailQuote(
            id = "cafe_02", shop = ShopType.CAFE, isBoss = false,
            customerRoleIt = "Ufficio da 1 Espresso", customerRoleEn = "1-Espresso Coworker",
            questionIt = "Ho preso un caffè da 1,20€ tre ore fa: posso collegare laptop, monitor e ciabatta e occupare il tavolo da 6?",
            questionEn = "I bought one €1.20 espresso 3 hours ago—mind if I plug in my laptop and dual monitor at the 6-top?",
            diplomaticIt = "In fascia pranzo riserviamo i tavoli grandi ai gruppi, posso spostarla al bancone comodo.",
            diplomaticEn = "We reserve large tables for lunch groups, I can seat you at our cozy counter.",
            sarcasticIt = "Certo, le porto anche la stampante laser e le intesto la bolletta della luce!",
            sarcasticEn = "Sure, want our laser printer and a share of the electric bill too?",
            diplomaticReactionIt = "Ok, finisco solo questa call di 2 ore…", diplomaticReactionEn = "Fine, just finishing this 2-hour call…",
            sarcasticReactionIt = "Poco smart-working friendly! 1 stella!", sarcasticReactionEn = "Not laptop-friendly! 1 star!"
        ),
        RetailQuote(
            id = "cafe_03", shop = ShopType.CAFE, isBoss = true,
            customerRoleIt = "BOSS: Cornetto delle 13:00", customerRoleEn = "BOSS: 1 PM Croissant Boss",
            questionIt = "È l'una del pomeriggio e sono finiti i cornetti al pistacchio?! Sfornatene uno singolo ORA per me!",
            questionEn = "It's 1 PM and you're out of pistachio croissants?! Bake a fresh batch right NOW just for me!",
            diplomaticIt = "Le brioche fresche escono la mattina, ma abbiamo sfoglie e biscotti artigianali buonissimi.",
            diplomaticEn = "Fresh croissants bake in the morning, we still have delicious artisan pastries.",
            sarcasticIt = "Subito! Accendo il forno a 200 gradi per 40 minuti per un singolo cornetto!",
            sarcasticEn = "On it! Firing up the industrial oven for 40 minutes for one croissant!",
            diplomaticReactionIt = "E che bar è senza pistacchio all'una?!", diplomaticReactionEn = "What kind of cafe runs out at 1 PM?!",
            sarcasticReactionIt = "NON METTO PIÙ PIEDE QUI!", sarcasticReactionEn = "NEVER STEPPING FOOT HERE AGAIN!"
        )
    )

    fun quotesForShop(shop: ShopType): List<RetailQuote> =
        allQuotes.filter { it.shop == shop }

    fun pickQuote(shop: ShopType, isBoss: Boolean, usedIds: Set<String>): RetailQuote {
        val pool = allQuotes.filter { it.shop == shop && it.isBoss == isBoss }
            .ifEmpty { allQuotes.filter { it.shop == shop } }
        val fresh = pool.filter { it.id !in usedIds }
        return (fresh.ifEmpty { pool }).random()
    }
}
