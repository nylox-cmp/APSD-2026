1. Non modificare i file al di fuori della cartella AI al di fuori di questo package potrai vedere il tutto in modalita solo lettura, senza una autorizzazione esplicita della modifica al file da parte dell'utente
2. sono vietate l'operazioni git (come ad esempio quella di creare un nuovo commit) se non richieste esplicitamente nel promth
3. ogni bug o errore logico trovato all'interno del proggetto nel package apsd, dovra essere reportato all'interno del file ReportBug una volta

il tuo obbiettivo è quello di fare una code-review reportando i bug trovati all'interno del package 'apsd' nelle seguenti cartelle : 

1) apsd 

non effettuare modifiche al di fuori del package 'AI' nel qualle avrai le Regole che dovrai seguire per effetturare il report dei bug @file:Regole.md , il file .md in cui dovrai Reportare tutti i Bug @file:ReportBug.md  seguendo le regole e il formato indicato è avrai un @file:Main.java   dove potrai veriifcare i bug evitando di segnalarmi dei falsi positivi all'interno del file

Formato del Report dei Bug:

    Classe + Metodo/i dove si verifica il bug 
    Motivazione di perchè sia un bug spiegando il tutto in maniera semplice e completa indicando anche le righe di codice che causino l'errore 
    Possibile Soluzione al bug + codice che lo potrebbe risolvere
    è test che verifichi il bug 