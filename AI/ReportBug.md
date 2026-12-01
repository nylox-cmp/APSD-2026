### Bug verificati

I casi seguenti sono riproducibili eseguendo `AI/src/Main.java`. Ogni test stampa il comportamento attuale; i casi che lanciano eccezioni le riportano senza interrompere gli altri test. Nel workspace corrente la compilazione mirata richiede uno stub temporaneo per l'import non risolto `org.hamcrest.core.Is` in `apsd/interfaces/containers/sequences/Vector.java`; lo stub è stato rimosso dopo la verifica. Gli snippet indicano una possibile correzione (non sono applicati al package `apsd`).

#### 1. `Next(Natural)` non termina correttamente **X** 
- **Severità:** Alta
- **File / righe:** `apsd/interfaces/containers/iterators/ForwardIterator.java:17-24`
- **Bug:** `Natural` è immutabile e il valore prodotto da `num.Decrement()` viene scartato. Il contatore non diminuisce e l'iteratore avanza fino a uscire dai limiti, generando `IllegalStateException` invece di avanzare del numero richiesto.
- **Verifica:** `Next(Natural.ONE)` su un vettore non vuoto termina con `IllegalStateException`.
- **Confidenza:** 10/10
- **Correzione suggerita:** riassegnare il decremento al parametro locale immutabile:
  ```java
  while (num.IsNotZero()) {
    DataNNext();
    num = num.Decrement();
  }
  ```

#### 2. `Next(long)` non avanza per valori positivi **X** 
- **Severità:** Alta
- **File / righe:** `apsd/interfaces/containers/iterators/ForwardIterator.java:26-33`
- **Bug:** la guardia `if (num > 0) return` esclude proprio i valori per cui il ciclo dovrebbe avanzare.
- **Verifica:** `Next(1L)` lascia il cursore sul primo elemento.
- **Confidenza:** 10/10
- **Correzione suggerita:** correggere il controllo del segno:
  ```java
  if (num < 0) return;
  while (num > 0) {
    DataNNext();
    num--;
  }
  ```

#### 3. `Prev(Natural)` non termina correttamente **X** 
- **Severità:** Alta
- **File / righe:** `apsd/interfaces/containers/iterators/BackwardIterator.java:19-26`
- **Bug:** come in `ForwardIterator`, il risultato di `num.Decrement()` viene scartato; il contatore non cambia e l'iteratore continua fino a diventare invalido.
- **Confidenza:** 10/10
- **Correzione suggerita:** aggiornare `num` usando il valore restituito da `Decrement()`:
  ```java
  while (num.IsNotZero()) {
    DataNPrev();
    num = num.Decrement();
  }
  ```

#### 4. `Search` restituisce sempre l'indice zero quando trova un elemento **X** 
- **Severità:** Media
- **File / righe:** `apsd/interfaces/containers/sequences/Sequence.java:18-31`
- **Bug:** `count.Get().Increment()` non aggiorna il valore immutabile conservato nel `Box`. Ogni ricerca riuscita restituisce `Natural.ZERO`, anche se l'elemento si trova più avanti nella sequenza.
- **Verifica:** cercando il terzo elemento di una sequenza, il risultato è `0`.
- **Confidenza:** 10/10
- **Correzione suggerita:** aggiornare la scatola dopo ogni incremento:
  ```java
  count.Set(count.Get().Increment());
  ```

#### 5. `Sequence.IsEqual` lancia eccezione su sequenze non vuote **X**
- **Severità:** Alta
- **File / righe:** `apsd/interfaces/containers/sequences/Sequence.java:33-43`
- **Bug:** il ciclo parte dall'indice `Size()`, che è fuori limite, e chiama subito `GetAt(idx)`. Il confronto di una sequenza non vuota con sé stessa lancia `IndexOutOfBoundsException`; due sequenze vuote uguali restituiscono invece `false`.
- **Verifica:** `IsEqual` sulla stessa sequenza non vuota lancia `IndexOutOfBoundsException`.
- **Confidenza:** 10/10
- **Correzione suggerita:** scorrere gli indici validi e restituire `true` solo dopo aver confrontato tutti gli elementi:
  ```java
  if (sequence == null || Size().ToLong() != sequence.Size().ToLong()) return false;
  for (long i = 0; i < Size().ToLong(); i++) {
    Data left = GetAt(Natural.Of(i));
    Data right = sequence.GetAt(Natural.Of(i));
    if (left == null ? right != null : !left.equals(right)) return false;
  }
  return true;
  ```

#### 6. `TraversableContainer.IsEqual` può dichiarare uguali contenitori diversi **X**
- **Severità:** Alta
- **File / righe:** `apsd/interfaces/containers/base/TraversableContainer.java:48-54`
- **Bug:** il predicato di `TraverseForward` restituisce `true` quando trova una molteplicità uguale; `true` interrompe la traversata, quindi non vengono verificati gli elementi successivi.
- **Verifica:** `[1, 2]` e `[1, 3]`, confrontati tramite `TraversableContainer.IsEqual`, risultano uguali.
- **Confidenza:** 10/10
- **Correzione suggerita:** accumulare il risultato e non interrompere la traversata:
  ```java
  Box<Boolean> equal = new Box<>(true);
  TraverseForward(value -> {
    if (Multiplicity(value).ToLong() != cont.Multiplicity(value).ToLong()) equal.Set(false);
    return false;
  });
  return equal.Get();
  ```

#### 7. `DynVector.InsertAt` sostituisce un elemento invece di inserirlo **X** 
- **Severità:** Alta
- **File / righe:** `apsd/interfaces/containers/sequences/DynVector.java:17-20`
- **Spiegazione semplice:** inserire un elemento non significa scriverlo sopra quello che occupa già quell'indice. Bisogna prima fare spazio: spostare a destra gli elementi dall'ultimo fino alla posizione di inserimento, poi scrivere il nuovo valore. Il codice attuale chiama `SetAt(data, idx)`, che sostituisce il valore in quella posizione. Se `idx` è uguale a `Size()`, il codice aumenta la dimensione per aggiungere in fondo; se invece l'indice è interno, non sposta gli elementi e ne sovrascrive uno.
- **Esempio:** con `[10, 20, 30]`, `InsertAt(99, 1)` dovrebbe produrre `[10, 99, 20, 30]` e portare la dimensione da 3 a 4. Il metodo attuale produce `[10, 99, 30]`: `20` viene perso e la dimensione resta 3.
- **Come leggere il ciclo proposto:** con `oldSize = 3` e `index = 1`, il ciclo `for (i = oldSize; i > index; i--)` procede all'indietro:
  1. `i = 3`: copia l'elemento all'indice `2` (`30`) all'indice `3`.
  2. `i = 2`: copia l'elemento all'indice `1` (`20`) all'indice `2`.
  3. Il ciclo finisce quando `i` arriva a `1`; a quel punto l'indice `1` è libero e si può scrivere `99` lì.
  Si sposta da destra verso sinistra per non sovrascrivere i valori che devono ancora essere copiati. Infine il nuovo elemento viene scritto all'indice richiesto.
- **Verifica:** `testInsertAt` in `AI/src/Main.java` mostra dimensione e contenuto dopo l'inserimento.
- **Confidenza:** 10/10
- **Correzione suggerita:** controllare che l'indice sia tra `0` e `Size()` inclusi, aumentare la dimensione, spostare gli elementi da destra a sinistra e infine inserire il dato:
  ```java
  long oldSize = Size().ToLong();
  if (idx == null) throw new NullPointerException("Natural cant be null");
  long index = idx.ToLong();
  if (index > oldSize) throw new IndexOutOfBoundsException("Insert index out of bounds");
  Expand(Natural.ONE);
  for (long i = oldSize; i > index; i--)
    SetAt(GetAt(Natural.Of(i - 1)), Natural.Of(i));
  SetAt(data, Natural.Of(index));
  ```
  Se `index == oldSize`, il ciclo non fa iterazioni: l'elemento viene scritto direttamente in fondo. `Expand` deve rendere disponibile lo spazio prima delle scritture; questa correzione presuppone che la capacità e gli indici siano gestiti correttamente dal vettore dinamico.

#### 8. `InsertLast` usa un indice errato e rifiuta sequenze vuote **X** 
- **Severità:** Alta
- **File / righe:** `apsd/interfaces/containers/sequences/InsertableAtSequence.java:19-22`
- **Spiegazione semplice:** per una sequenza di 3 elementi gli indici sono `0`, `1`, `2`, mentre la posizione in cui aggiungere un elemento dopo la fine è `3` (cioè `Size()`). Il metodo invece passa `Size() - 1`, quindi `2`: sta chiedendo di inserire nella posizione dell'ultimo elemento. Inoltre, se la sequenza è vuota, il controllo `IsEmpty()` lancia subito un'eccezione invece di consentire l'inserimento del primo elemento.
- **Esempio:** con `[10, 20, 30]`, `InsertLast(40)` dovrebbe produrre `[10, 20, 30, 40]`. Il codice attuale passa l'indice `2`; nell'implementazione attuale di `DynVector.InsertAt`, questo sostituisce `30` con `40`, lasciando `[10, 20, 40]` e dimensione `3`. Su una sequenza vuota, `InsertLast(40)` lancia `IndexOutOfBoundsException` e la sequenza resta vuota.
- **Verifica:** entrambi i casi sono riproducibili eseguendo `testInsertLast` in `AI/src/Main.java` dopo aver esteso il test al caso non vuoto; il test attuale copre l'eccezione sul vettore vuoto.
- **Confidenza:** 10/10
- **Correzione suggerita:** `InsertLast` deve delegare all'indice `Size()` e non rifiutare la sequenza vuota:
  ```java
  default public void InsertLast(Data data) {
    InsertAt(data, Size());
  }
  ```
  Questo presuppone che `InsertAt` accetti l'indice uguale a `Size()` e aumenti la dimensione. Va quindi corretto anche `DynVector.InsertAt` (bug 7): il suo codice attuale fa solo `SetAt`, che sostituisce elementi e non permette l'indice `Size()`.

#### 9. `Vector.ShiftLeft` salta la copia verso l'indice zero **X** 
- **Severità:** Alta
- **File / righe:** `apsd/interfaces/containers/sequences/Vector.java:21-32`
- **Bug:** la condizione `wr > 0` impedisce di scrivere quando la destinazione è zero. Lo spostamento a sinistra lascia quindi il primo elemento al suo posto e corrompe il contenuto.
- **Verifica:** su `[10, 20, 30]`, `ShiftLeft(0, 1)` produce `[10, 30, null]` invece di `[20, 30, null]`.
- **Confidenza:** 10/10
- **Correzione suggerita:** consentire la destinazione zero:
  ```java
  if (wr >= 0) SetAt(GetAt(Natural.Of(rd)), Natural.Of(wr));
  ```

#### 10. Il costruttore `VectorBase(TraversableContainer)` sovrascrive sempre il primo elemento **X**
- **Severità:** Alta
- **File / righe:** `apsd/classes/containers/sequences/abstractbases/VectorBase.java:28-38`
- **Bug:** `count` è un `Natural` immutabile e il risultato di `count.Increment()` viene scartato. Ogni elemento visitato viene scritto in `arr[0]`, lasciando gli altri slot nulli.
- **Verifica:** copiando `[1, 2, 3]` si ottiene `[3, null, null]`.
- **Confidenza:** 10/10
- **Correzione suggerita:** usare un contatore mutabile locale:
  ```java
  long[] count = {0};
  con.TraverseForward(value -> {
    arr[(int) count[0]++] = value;
    return false;
  });
  ```

#### 11. Lo shrink di un vettore dinamico può eliminare elementi ancora presenti **X** 
- **Severità:** Alta
- **File / righe:** `apsd/interfaces/containers/base/ReallocableContainer.java:28-30` e `apsd/interfaces/containers/base/ResizableContainer.java:44-46`
- **Bug originale:** `Shrink()` riallocava a `Size() / 2`, che può essere minore della dimensione logica; `Realloc` avrebbe quindi eliminato elementi. **Nota sul sorgente attuale:** il metodo ora applica `Math.max(Size(), new_cap)`, quindi questo specifico caso di perdita non si verifica più: con `Size() = 1`, il risultato non può scendere sotto 1.
- **Perché `Math.max` non annulla lo shrink (se il secondo argomento è metà della capacità):** `ResizableContainer.Shrink()` chiama lo shrink solo quando `Capacity >= 4 * Size`. Per esempio, con capacità 8 e dimensione 1, `Capacity / 2` vale 4 e `Math.max(1, 4)` restituisce 4. La capacità scende quindi da 8 a 4, ma resta abbastanza grande da contenere l'elemento. Il massimo impone solo una capacità minima pari alla dimensione, non mantiene sempre la capacità originale.
- **Attenzione alla formula:** nel file attuale `new_cap` è calcolato come `Size() / 2`, non come `Capacity() / 2`. Quindi `Math.max(Size(), new_cap)` restituisce `Size()` per ogni dimensione positiva: non annulla lo shrink, ma riduce direttamente la capacità fino alla dimensione logica, in modo più aggressivo della formula proposta qui sotto.
- **Verifica del bug originale:** con capacità 8 e dimensione 2, riducendo di un elemento la dimensione diventa 1. Senza il limite minimo, `Size() / 2` diventerebbe 0 e si perderebbe l'elemento rimasto; con il guard attuale la capacità non scende sotto 1.
- **Confidenza:** 10/10
- **Correzione suggerita:** se si vuole dimezzare la capacità mantenendo tutti gli elementi, usare la capacità corrente come base e non scendere sotto la dimensione:
  ```java
  long newCapacity = Math.max(Size().ToLong(), Capacity().ToLong() / 2);
  Realloc(Natural.Of(newCapacity));
  ```

#### 12. `CircularVectorBase.Realloc` indicizza il vecchio array con la nuova capacità **X** 
- **Severità:** Alta
- **File / righe:** `apsd/classes/containers/sequences/abstractbases/CircularVectorBase.java:40-50`
- **Bug:** durante la copia usa `% Capacity()` dopo aver allocato il nuovo array. Se il vettore circolare è ruotato (`start` diverso da zero) e viene ridotto, gli indici fisici del vecchio array vengono calcolati con il modulo errato, alterando l'ordine dei dati.
- **Verifica:** con array/capacità 5, `start = 2` e valori `[0,1,2,3,4]`, riallocare a 3 produce `[2,0,1]` invece dei primi elementi logici `[2,3,4]`.
- **Confidenza:** 8/10
- **Correzione suggerita:** salvare la capacità precedente prima di allocare il nuovo array e usarla per tradurre gli indici del vecchio buffer:
  ```java
  long oldCapacity = Capacity().ToLong();
  // salvare old_arr e old_start, quindi allocare il nuovo buffer
  for (long i = 0; i < min_size; i++)
    arr[(int) i] = old_arr[(int) ((old_start + i) % oldCapacity)];
  ```

#### 13. Gli shift di `CircularVectorBase` non gestiscono gli indici circolari **X**
- **Severità:** Alta
- **File / righe:** `apsd/classes/containers/sequences/abstractbases/CircularVectorBase.java:74-83`
- **Bug:** `ShiftLeft` e `ShiftRight` trasformano gli estremi in indici fisici, poi li passano all'implementazione lineare che li interpreta nuovamente come indici logici. Un intervallo valido che attraversa il wrap può così diventare invertito e fallire.
- **Verifica:** con `start = 2` e capacità 5, uno shift sinistro valido da indice 0 genera `IndexOutOfBoundsException`.
- **Confidenza:** 8/10
- **Correzione suggerita:** eseguire lo shift sui logical index tramite `GetAt`/`SetAt`, senza convertire gli estremi in indici fisici. Per lo shift a sinistra:
  ```java
  long lastSource = end.ToLong() - num.ToLong();
  for (long i = begin.ToLong(); i <= lastSource; i++)
    SetAt(GetAt(Natural.Of(i + num.ToLong())), Natural.Of(i));
  for (long i = Math.max(begin.ToLong(), lastSource + 1); i <= end.ToLong(); i++)
    SetAt(null, Natural.Of(i));
  ```
  Per lo shift a destra, iterare all'indietro per non sovrascrivere le sorgenti.

#### 14. `DynCircularVectorBase.Reduce` divide per zero quando il vettore diventa vuoto **X**
- **Severità:** Alta
- **File / righe:** `apsd/classes/containers/sequences/abstractbases/DynCircularVectorBase.java:84-91`
- **Bug:** riducendo la dimensione a zero, `Shrink()` può portare la capacità a zero; subito dopo `start = start % Capacity()` esegue il modulo per zero.
- **Verifica:** ridurre a zero un `DynCircularVector` lancia `ArithmeticException`.
- **Confidenza:** 10/10
- **Correzione suggerita:** evitare il modulo se la capacità è zero:
  ```java
  long capacity = Capacity().ToLong();
  start = capacity == 0 ? 0 : start % capacity;
  ```

#### 15. `LastNRemove` tenta di rimuovere l'indice fuori limite **X** 
- **Severità:** Media
- **File / righe:** `apsd/interfaces/containers/sequences/RemovableAtSequence.java:33-35`
- **Bug:** usa `Size()` come indice dell'ultimo elemento, ma gli indici validi terminano a `Size() - 1`.
- **Verifica:** `LastNRemove` su un `DynVector` non vuoto lancia `IndexOutOfBoundsException`.
- **Confidenza:** 10/10
- **Correzione suggerita:** usare l'ultimo indice valido e gestire esplicitamente la sequenza vuota:
  ```java
  if (IsEmpty()) throw new IndexOutOfBoundsException("Sequence is empty");
  return AtNRemove(Natural.Of(Size().ToLong() - 1));
  ```

#### 16. `AllRemoved` e `SomeRemoved` interrompono la traversata dopo il primo elemento **X** 
- **Severità:** Media
- **File / righe:** `apsd/interfaces/containers/base/RemovableContainer.java:16-35`
- **Bug:** entrambi i predicati restituiscono sempre `true`, interrompendo `TraverseForward` dopo il primo tentativo. Il risultato ignora quindi gli elementi restanti. Inoltre, `SomeRemoved(null)` restituisce `true`.
- **Verifica:** con input `[1, 2]` e una destinazione che rimuove solo `2`, `SomeRemoved` restituisce `false` senza tentare la rimozione di `2`.
- **Confidenza:** 10/10
- **Correzione suggerita:** continuare la visita e aggiornare l'esito; un input nullo non rappresenta una rimozione riuscita:
  ```java
  if (cont == null) return false;
  Box<Boolean> allRemoved = new Box<>(true);
  cont.TraverseForward(value -> {
    if (!Remove(value)) allRemoved.Set(false);
    return false;
  });
  return allRemoved.Get();
  ```
  In `SomeRemoved`, usare lo stesso schema con accumulatore inizializzato a `false`, impostarlo a `true` quando `Remove` riesce e restituire sempre `false` dal predicato; per `cont == null` restituire `false`.

#### 17. `Queue.Clear` non svuota una coda non vuota **X** 
- **Severità:** Alta
- **File / righe:** `apsd/interfaces/containers/deqs/Queue.java:29-33`
- **Bug:** il ciclo usa `Size() == 0` invece della condizione di coda non vuota; su una coda con elementi non esegue alcuna dequeue.
- **Verifica:** `Clear()` su una coda di dimensione 1 lascia dimensione 1.
- **Confidenza:** 10/10
- **Correzione suggerita:** dequeue finché la coda non è vuota:
  ```java
  while (!IsEmpty()) Dequeue();
  ```

### Bug da verificare

Nessuno.