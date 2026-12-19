### Bug verificati

1. **`WSetBase.Intersection` — `apsd/classes/containers/collections/abstractcollections/bases/WSetBase.java:86-89`**
   - **Bug:** il metodo delega l’intersezione alla `Chain` interna. In questo modo viene usata l’implementazione generica di `Collection.Intersection`, non quella per insiemi, e gli elementi non presenti nell’altro insieme possono restare. I test `VSetITest` e `LLSetITest` falliscono dopo `TestIntersection(newcon)`.
   - **Correzione possibile:**
     ```java
     if (collection != null) Filter(data -> collection.Exists(data));
     ```
   - **Test:** usare `{4,0,3,1,2,-1}` e intersecarlo con `{3,1,5}`; il risultato deve contenere solo `1` e `3`.


3. **`LLSortedChain.PredFind` / `Insert` — `apsd/classes/containers/collections/concretecollections/LLSortedChain.java:36-59, 122-131`** **X** 
   - **Bug:** la ricerca aggiorna `pred` al nodo iniziale della finestra (`cur_nod.Get()`) invece che al nodo confrontato e avanza il cursore di un solo nodo anche quando `mid` è maggiore di zero. Gli inserimenti successivi finiscono quindi in posizioni errate e la catena perde l’ordinamento. Inserendo `1,2,3,4,5` la traversata osservata è `1,3,5,4,2`; il test `LLSortedChainITest` fallisce anche su `GetLast` (atteso `9`, ottenuto `4`).
   - **Correzione possibile:** per una lista concatenata usare una scansione lineare:
     ```java
     LLNode<Data> prev = null, cur = headref.Get();
     while (cur != null && cur.Get().compareTo(data) < 0) {
       prev = cur;
       cur = cur.GetNext().Get();
     }
     return prev;
     ```
   - **Test:** inserire in ordine crescente `1..5` e verificare che la traversata rimanga `1,2,3,4,5` e che `GetLast()` restituisca `5`.

4. **`LLSortedChain.Search` — `apsd/classes/containers/collections/concretecollections/LLSortedChain.java:161-185`**
   - **Bug:** viene calcolato il nodo `next` all’indice `mid`, ma non viene usato; il confronto avviene sempre con `cur_nod` e, in caso di uguaglianza, viene restituito `pos + mid`. Anche su una catena ordinata `[1,2,3,4,5]`, `Search(1)` restituisce l’indice `2` anziché `0`.
   - **Correzione possibile:** cercare il valore e la sua posizione sullo stesso nodo (per una lista concatenata è sufficiente una scansione lineare che incrementi l’indice).
   - **Test:** su `[1,2,3,4,5]`, verificare `Search(1) == 0` e `Search(3) == 2`.

5. **`LLSortedChain.SearchPredecessor` — `apsd/classes/containers/collections/concretecollections/LLSortedChain.java:192-217`**
   - **Bug:** `GetNodeAt(mid)` usa un indice assoluto, mentre `mid` è trattato come relativo alla porzione corrente; inoltre il candidato è salvato come `pos + mid`. Su `[1,2,3,4,5]`, `SearchPredecessor(5)` restituisce `4` invece dell’indice `3`.
   - **Correzione possibile:** eseguire una scansione lineare e salvare l’indice dell’ultimo elemento strettamente minore di `data`.
   - **Test:** su `[1,2,3,4,5]`, verificare `SearchPredecessor(5) == 3` e `SearchPredecessor(1) == null`.

6. **`LLSortedChain.SearchSuccessor` — `apsd/classes/containers/collections/concretecollections/LLSortedChain.java:220-247`**
   - **Bug:** il metodo calcola il nodo `next`, ma confronta `cur_nod` (il nodo corrente) e non aggiorna correttamente il candidato. Su `[1,2,3,4,5]`, `SearchSuccessor(0)` restituisce `null` invece dell’indice `0`.
   - **Correzione possibile:** scandire i nodi in ordine e restituire l’indice del primo valore strettamente maggiore di `data`.
   - **Test:** su `[1,2,3,4,5]`, verificare `SearchSuccessor(0) == 0` e `SearchSuccessor(5) == null`.

7. **`LLSortedChain.PredecessorNRemove` — `apsd/classes/containers/collections/concretecollections/LLSortedChain.java:264-276`**
   - **Bug:** la condizione `node.Get().compareTo(data) < 0` restituisce `null` proprio quando il nodo è il predecessore da rimuovere. Su `[1,2]`, `PredecessorNRemove(2)` restituisce `null` e lascia invariata la catena.
   - **Correzione possibile:** rifiutare il nodo quando è nullo o non è strettamente minore di `data`, poi scollegare il predecessore e aggiornare dimensione e riferimenti.
   - **Test:** su `[1,2]`, verificare che `PredecessorNRemove(2)` restituisca `1` e lasci `[2]`.

8. **`LLSortedChain.Successor` — `apsd/classes/containers/collections/concretecollections/LLSortedChain.java:284-290`**
   - **Bug:** se non esiste un successore, `cur_nod.Get()` è `null` e la seconda `Get()` genera `NullPointerException`. La ricerca del successore del massimo deve invece restituire `null`.
   - **Correzione possibile:**
     ```java
     LLNode<Data> node = cur_nod.Get();
     return node == null ? null : node.Get();
     ```
   - **Test:** su `[1,2,3]`, verificare che `Successor(3)` restituisca `null` senza eccezioni.

9. **`LLSortedChain.Remove`, `PredecessorNRemove`, `SuccessorNRemove` — `apsd/classes/containers/collections/concretecollections/LLSortedChain.java:138-149, 264-275, 293-305`**
   - **Bug:** `node.equals(tailref)` confronta un `LLNode` con un `Box<LLNode>`, quindi il controllo sul nodo finale è sempre falso. Rimuovendo la coda, `tailref` resta riferito al nodo scollegato e le successive modifiche possono operare su una coda non più appartenente alla catena.
   - **Correzione possibile:** confrontare il nodo con il contenuto del box, ad esempio `node == tailref.Get()`, in tutti e tre i metodi.
   - **Test:** rimuovere l’ultimo elemento con ciascuna operazione e verificare che la coda e gli inserimenti successivi siano raggiungibili dalla testa e coerenti con `Size()`.

10. **`LLSortedChain.RemoveOccurrences` — `apsd/classes/containers/collections/concretecollections/LLSortedChain.java:334-351`**
    - **Bug:** quando la sequenza di occorrenze rimossa parte dalla testa e arriva alla fine, `prev` è `null` ma il ramo `scan == null` invoca `prev.SetNext(null)`, causando `NullPointerException`. Riproduzione: inserire due `7` e chiamare `RemoveOccurrences(7)`.
    - **Correzione possibile:** gestire separatamente il caso `prev == null`, aggiornando `headref` a `scan`; aggiornare inoltre `tailref` al nuovo ultimo nodo.
    - **Test:** chiamare `RemoveOccurrences(7)` su `[7,7]`; non deve lanciare eccezioni e la catena deve risultare vuota.

11. **`VSortedChain.RemoveOccurrences` — `apsd/classes/containers/collections/concretecollections/VSortedChain.java:58-67`** **X** 
    - **Bug:** le espressioni per `start` ed `end` dereferenziano `prev` o `next` proprio quando sono `null`. La rimozione in una catena vuota, del minimo o di un valore oltre il massimo può quindi causare `NullPointerException`; il caso vuoto e il valore sotto il minimo sono stati riprodotti. Inoltre, quando le occorrenze arrivano in coda, chiamare `ShiftLeft` con `end == Size()` passa un indice fuori limite.
    - **Correzione possibile:**
      ```java
      long start = prev == null ? 0 : prev.ToLong() + 1;
      long end = next == null ? Size().ToLong() : next.ToLong();
      long count = end - start;
      if (count == 0) return;
      if (end < Size().ToLong()) vec.ShiftLeft(Natural.Of(end), Natural.Of(count));
      vec.Reduce(Natural.Of(count));
      ```
    - **Test:** provare `RemoveOccurrences` su una catena vuota e su `[1]` con valori `0`, `1` e `2`; nessun caso deve lanciare eccezioni e la rimozione di `1` deve svuotare la catena. Ripetere su `[1,2,2]` rimuovendo `2` e verificare che resti `[1]`.

12. **`Collection.Intersection` — `apsd/interfaces/containers/collections/Collection.java:59-62`**
    - **Bug:** il predicato confronta le molteplicità totali, ma non limita il numero di copie mantenute. Per esempio, `[1,1,1] ∩ [1]` conserva tre elementi, non uno.
    - **Correzione possibile:** durante il filtraggio contare quante copie di ogni valore sono già state mantenute e conservarne al massimo tante quante ne ha `collection` (la molteplicità risultante deve essere il minimo tra i due lati).
    - **Test:** intersecare `[1,1,1]` con `[1]` e verificare dimensione `1`; intersecare `[1,1]` con `[1,1,1]` e verificare dimensione `2`.

13. **`Sequence.IsEqual` — `apsd/interfaces/containers/sequences/Sequence.java:33-39`**
    - **Bug:** gli elementi vengono confrontati con `!=`, quindi si confrontano le identità degli oggetti anziché i loro valori. Due sequenze contenenti oggetti distinti ma uguali risultano diverse; riprodotto con due `LLList<Long>` contenenti ciascuna `Long.valueOf(1000)`.
    - **Correzione possibile:** confrontare gli elementi con `Objects.equals(a, b)` per gestire anche eventuali `null`.
    - **Test:** confrontare due sequenze con elementi distinti ma uguali secondo `equals` e verificare che `IsEqual` restituisca `true`.

### Esito di make runtestsimp

Eseguito il test `zapsdtest.simpletest` compilando in una directory temporanea, per non creare artefatti fuori da `AI`: **77 test superati su 82, 5 falliti**. I fallimenti sono `VSetITest` e `LLSetITest` su `Intersection`, `VOrderedSetITest` e `LLOrderedSetITest` su `Predecessor`, e `LLSortedChainITest` sull’ordinamento (`GetLast`, atteso `9`, ottenuto `4`). Gli altri casi elencati sopra sono stati verificati con riproduzioni mirate. `Main.java` è stato controllato: il `main` crea un insieme vuoto e ne stampa la dimensione, quindi non esercita i metodi segnalati né costituisce una verifica di essi.


