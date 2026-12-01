### Bug verificati

I casi seguenti sono riproducibili eseguendo `AI/src/Main.java`. Ogni test stampa il comportamento attuale; i casi che lanciano eccezioni le riportano senza interrompere gli altri test. Nel workspace corrente la compilazione mirata richiede uno stub temporaneo per l'import non risolto `org.hamcrest.core.Is` in `apsd/interfaces/containers/sequences/Vector.java`; lo stub è stato rimosso dopo la verifica. Gli snippet indicano una possibile correzione (non sono applicati al package `apsd`).

#### 1. `Next(Natural)` non termina correttamente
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

#### 2. `Next(long)` non avanza per valori positivi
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

#### 3. `Prev(Natural)` non termina correttamente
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

#### 4. `Search` restituisce sempre l'indice zero quando trova un elemento
- **Severità:** Media
- **File / righe:** `apsd/interfaces/containers/sequences/Sequence.java:18-31`
- **Bug:** `count.Get().Increment()` non aggiorna il valore immutabile conservato nel `Box`. Ogni ricerca riuscita restituisce `Natural.ZERO`, anche se l'elemento si trova più avanti nella sequenza.
- **Verifica:** cercando il terzo elemento di una sequenza, il risultato è `0`.
- **Confidenza:** 10/10
- **Correzione suggerita:** aggiornare la scatola dopo ogni incremento:
  ```java
  count.Set(count.Get().Increment());
  ```

#### 5. `Sequence.IsEqual` lancia eccezione su sequenze non vuote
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

#### 6. `TraversableContainer.IsEqual` può dichiarare uguali contenitori diversi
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

#### 7. `DynVector.InsertAt` sostituisce un elemento invece di inserirlo
- **Severità:** Alta
- **File / righe:** `apsd/interfaces/containers/sequences/DynVector.java:17-20`
- **Bug:** il metodo chiama solo `SetAt`; non sposta gli elementi né aumenta la dimensione.
- **Verifica:** inserire `99` all'indice 1 in `[10, 20, 30]` lascia dimensione 3 e sostituisce `20` con `99`.
- **Confidenza:** 10/10
- **Correzione suggerita:** validare l'indice, aumentare la dimensione e spostare gli elementi in ordine decrescente usando indici logici:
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
  L'indice uguale alla dimensione è ammesso per l'inserimento in coda; lo spostamento tramite `GetAt`/`SetAt` conserva la semantica degli indici logici anche per vettori circolari.

#### 8. `InsertLast` usa un indice errato e rifiuta sequenze vuote
- **Severità:** Alta
- **File / righe:** `apsd/interfaces/containers/sequences/InsertableAtSequence.java:19-22`
- **Bug:** su una sequenza vuota l'operazione lancia `IndexOutOfBoundsException`; su una sequenza non vuota passa `Size() - 1` a `InsertAt`, cioè la posizione dell'ultimo elemento anziché quella successiva alla fine.
- **Verifica:** `InsertLast` su un `DynVector` vuoto lancia `IndexOutOfBoundsException`.
- **Confidenza:** 10/10
- **Correzione suggerita:** l'indice di inserimento in coda è la dimensione corrente; l'operazione deve supportare anche la sequenza vuota:
  ```java
  default public void InsertLast(Data data) {
    InsertAt(data, Size());
  }
  ```

#### 9. `Vector.ShiftLeft` salta la copia verso l'indice zero
- **Severità:** Alta
- **File / righe:** `apsd/interfaces/containers/sequences/Vector.java:21-32`
- **Bug:** la condizione `wr > 0` impedisce di scrivere quando la destinazione è zero. Lo spostamento a sinistra lascia quindi il primo elemento al suo posto e corrompe il contenuto.
- **Verifica:** su `[10, 20, 30]`, `ShiftLeft(0, 1)` produce `[10, 30, null]` invece di `[20, 30, null]`.
- **Confidenza:** 10/10
- **Correzione suggerita:** consentire la destinazione zero:
  ```java
  if (wr >= 0) SetAt(GetAt(Natural.Of(rd)), Natural.Of(wr));
  ```

#### 10. Il costruttore `VectorBase(TraversableContainer)` sovrascrive sempre il primo elemento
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

#### 11. Lo shrink di un vettore dinamico può eliminare elementi ancora presenti
- **Severità:** Alta
- **File / righe:** `apsd/interfaces/containers/base/ReallocableContainer.java:28-30` e `apsd/interfaces/containers/base/ResizableContainer.java:44-46`
- **Bug:** quando la capacità è almeno quattro volte la dimensione, lo shrink rialloca a `Size() / 2`, una capacità inferiore alla dimensione logica. La riallocazione tronca quindi il vettore e aggiorna la dimensione al nuovo valore ridotto.
- **Verifica:** un vettore dinamico con capacità 8 e 2 elementi, dopo una riduzione, diventa vuoto invece di conservare l'elemento rimanente.
- **Confidenza:** 10/10
- **Correzione suggerita:** non ridurre mai la capacità sotto la dimensione logica:
  ```java
  long newCapacity = Math.max(Size().ToLong(), Capacity().ToLong() / 2);
  Realloc(Natural.Of(newCapacity));
  ```

#### 12. `CircularVectorBase.Realloc` indicizza il vecchio array con la nuova capacità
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

#### 13. Gli shift di `CircularVectorBase` non gestiscono gli indici circolari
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

#### 14. `DynCircularVectorBase.Reduce` divide per zero quando il vettore diventa vuoto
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

#### 15. `LastNRemove` tenta di rimuovere l'indice fuori limite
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

#### 16. `AllRemoved` e `SomeRemoved` interrompono la traversata dopo il primo elemento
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

#### 17. `Queue.Clear` non svuota una coda non vuota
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