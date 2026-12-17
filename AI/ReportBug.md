### Bug verificati

#### 3. Gli shift di CircularVectorBase all'indice zero corrompono i dati
- **Classe + Metodo/i:** `apsd/classes/containers/sequences/abstractbases/CircularVectorBase.java` — `ShiftLeft` e `ShiftRight`, righe 82-113.
- **Motivazione:** `ShiftLeft(0, 1)` limita la lunghezza spostata a zero, ma avanza comunque `start`: `[1, 2, 3]` diventa `[2, 3, 1]` invece di `[2, 3, null]`. `ShiftRight(0, 1)` porta `start` alla nuova posizione e poi chiama lo shift lineare con un intervallo che può includere l'indice `Size()`, fuori limite. Il caso impedisce anche l'inserimento iniziale in una `VList` vuota.
- **Possibile soluzione:** gestire separatamente la posizione zero, assicurando che lo shift mantenga l'ordine logico e azzeri la cella liberata, senza passare al metodo lineare un indice non valido.
- **Test:** `AI/src/Main.java` — `circularShiftLeft`, `circularShiftRight` e `emptyVListInsert`.

#### 12. Predecessor e Successor scelgono candidati non relativi alla chiave
- **Classe + Metodo/i:** `Predecessor` e `Successor` in `apsd/interfaces/containers/base/ordered/OrderedTraversableContainer.java`; le stesse implementazioni sono presenti anche in `apsd/interfaces/containers/collections/ordered/OrderedCollection.java`, `OrderedChain.java`, `apsd/interfaces/containers/sequences/ordered/OrderedRemovableAtSequence.java`, `SortedRemovableAtSequence.java` e `apsd/interfaces/containers/collections/ordered/SortedChain.java`.
- **Motivazione:** i confronti con la chiave sono invertiti: `Predecessor` seleziona valori maggiori della chiave, mentre `Successor` seleziona valori minori; inoltre, il primo elemento viene accettato senza verificarne la relazione con la chiave. Su `[1, 3, 5]`, `Predecessor(0)` restituisce `5` e `Successor(4)` restituisce `1`.
- **Possibile soluzione:** per il predecessore considerare solo valori strettamente minori della chiave e scegliere il massimo; per il successore considerare solo valori strettamente maggiori e scegliere il minimo. Inizializzare l'accumulatore solo con un candidato che soddisfa la condizione.
- **Test:** `AI/src/Main.java` — `orderedNeighbors`.

