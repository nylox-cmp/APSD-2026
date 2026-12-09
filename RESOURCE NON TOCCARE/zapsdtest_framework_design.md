# Documento di Design — Framework di test `zapsdtest`

> **Sorgente analizzato**: cartella `zapsdtest/` dell'archivio `Template.zip` (progetto *APSD – Analysis and Design of Data Structures*).
> **Nota sul nome**: la cartella si chiama `zapsdtest` (con la «d»).
> **Metodo**: lettura integrale di tutti i 38 file di `testframework/`, dei 33 file di `simpletest/` e delle interfacce `apsd/` del template; l'utilizzo dei test è stato ricavato da un'analisi automatica di **tutte** le chiamate `Test*` presenti nel codice, poi verificata a mano. Il codice non è stato eseguito (le classi `apsd` del template sono scheletri non compilabili).

## Come leggere questo documento

| Sezione | Contenuto |
|---|---|
| 1 | Panoramica: a cosa serve il framework, struttura, build ed esecuzione |
| 2 | Architettura: livelli, convenzioni, famiglie di test concrete |
| 3 | Criteri con cui è classificato l'utilizzo (**completa / parziale / assente**) |
| 4 | Riepilogo statistico e tabella di tutti i test |
| 5 | **Catalogo dettagliato**: classe per classe, metodo per metodo (lo schema richiesto) |
| 6 | Le classi di `simpletest` che *usano* il framework (script degli scenari) |
| 7 | Anomalie e limiti riscontrati nel framework |
| 8 | Copertura mancante per famiglia e come colmarla |

## 1. Panoramica

### 1.1 Scopo del framework

`zapsdtest` è un framework di test per **verificare le implementazioni dei contenitori** della libreria `apsd` (vettori, liste, catene ordinate, insiemi, pile, code). È costruito su **JUnit 5** ma non scrive i test «a mano» per ogni classe: definisce **una libreria di verifiche riusabili** (i metodi `TestXxx`), una per ogni operazione delle interfacce del diagramma del corso, che ogni classe concreta può «ereditare» semplicemente dichiarando quali interfacce implementa.

L'idea di fondo è che **i test seguono la gerarchia delle interfacce**: `StackTest` verifica le operazioni di `Stack`, `VectorTest` quelle di `Vector`, e così via; un test su una classe concreta (es. `DynVector`) eredita automaticamente tutte le verifiche delle interfacce che essa implementa (`DynVectorTest` estende `VectorTest`, `ResizableContainerTest`, `InsertableAtSequenceTest`, `RemovableAtSequenceTest`, ...).

La cartella contiene tre parti:

| Parte | Cosa contiene | Ruolo |
|---|---|---|
| `testframework/` | 38 file: `ContainerBaseTest` + 37 interfacce `*Test` con metodi `default` | **Il framework**: le verifiche riusabili |
| `simpletest/` | 33 file: classi astratte «generiche», 16 classi concrete, `BoxTest` | **Gli utilizzatori**: scenari che chiamano i metodi del framework |
| `zjunit/` | 9 jar (JUnit Jupiter 5.10.3 e 5.13.4, platform commons/console 1.12.1, opentest4j, apiguardian) | Librerie, nessun codice da documentare |

### 1.2 Struttura delle cartelle

```text
zapsdtest/
├── zjunit/                                    (jar JUnit)
├── testframework/                             ← IL FRAMEWORK
│   └── containers/
│       ├── ContainerBaseTest.java             (classe astratta: stato, contatori, ContainerBasics)
│       ├── base/            ContainerTest, ClearableContainerTest, InsertableContainerTest,
│       │                    RemovableContainerTest, MembershipContainerTest, TraversableContainerTest,
│       │                    IterableContainerTest, MutableIterableContainerTest,
│       │                    ReallocableContainerTest, ResizableContainerTest
│       │   └── ordered/     OrderedContainerTest, OrderedTraversableContainerTest, OrderedIterableContainerTest,
│       │                    OrderedRemovableContainerTest, SortedTraversableContainerTest, SortedIterableContainerTest
│       ├── deqs/            StackTest, QueueTest
│       ├── sequences/       SequenceTest, MutableSequenceTest, InsertableAtSequenceTest,
│       │                    RemovableAtSequenceTest, VectorTest, DynVectorTest
│       │   └── ordered/     OrderedSequenceTest, OrderedRemovableAtSequenceTest,
│       │                    SortedSequenceTest, SortedRemovableAtSequenceTest
│       └── collections/     CollectionTest, SetTest, ChainTest, ListTest
│           └── ordered/     OrderedCollectionTest, OrderedSetTest, OrderedChainTest,
│                            OrderedListTest, SortedChainTest
└── simpletest/                                ← GLI UTILIZZATORI
    └── apsd/classes/
        ├── utilities/BoxTest.java             (test indipendente, NON usa il framework)
        └── containers/
            ├── deqs/            WStackTest/WQueueTest + ITest generici + VStackITest, LLStackITest, VQueueITest, LLQueueITest
            ├── sequences/       XVectorTest/XDynVectorTest + ITest generici + VectorITest, CircularVectorITest,
            │                    DynVectorITest, DynCircularVectorITest
            └── collections/     WSetTest/WOrderedSetTest, XListTest/XSortedChainTest + ITest generici + 8 classi concrete
```

### 1.3 Build ed esecuzione

Il `makefile` (e `winbuild.ps1` per Windows) compila `apsd/` + `zapsdtest/` con il classpath dei jar e lancia il *console launcher* di JUnit.

| Target | Cosa esegue |
|---|---|
| `make test` | compila tutto (fallisce finché lo studente non completa le classi `apsd`) |
| `make runtest` | scansiona **tutto** il classpath |
| `make runtestsimp` | pacchetto `zapsdtest.simpletest` |
| `make runtestseq` / `runtestdeq` / `runtestcol` | solo sequenze / pile e code / collezioni di `simpletest` |
| `make runtestfull*`, `runtestexer` | puntano a `zapsdtest.fulltest.*` e `zapsdtest.simpletest.apsd.classes.exercises`, **pacchetti che nell'archivio non esistono** (vedi §7) |

### 1.4 Dipendenze del framework dal codice `apsd`

| Dipendenza | Dove | Perché |
|---|---|---|
| `Natural` (`Of`, `ZERO`, `ONE`, `ToLong`, `IsZero`, `Increment`, `Decrement`, `compareTo`, `equals`) | quasi tutte le interfacce | dimensioni, posizioni, capacità |
| `Box<Data>` | `SortedTraversableContainerTest` | contenitore mutabile per le lambda |
| `LLList` | `CollectionTest.TestDifference` | copia di supporto del contenitore (accoppiamento a una classe concreta!) |
| `Predicate<Data>`, `Accumulator<Data,Acc>` | `TraversableContainerTest`, `CollectionTest` | funzioni passate a `Traverse*`, `Fold*`, `Filter` |
| `ReallocableContainer.GROW_FACTOR`, `SHRINK_FACTOR`, `ResizableContainer.THRESHOLD_FACTOR` | `ReallocableContainerTest`, `ResizableContainerTest` | formule sulle capacità |

## 2. Architettura

### 2.1 I livelli di un test

Ogni test eseguito da JUnit è la composizione di **quattro livelli**. Esempio per `VectorITest`:

```text
VectorITest                      (concreta)       costruisce il contenitore:  new Vector<>()
  └─ XVectorITest<Con>           (astratta, «I»)  SCENARI: NewNonEmptyContainer + @Nested Empty / NonEmpty
       └─ XVectorTest<Con,Data>  (astratta)       collega i due mondi:
            ├─ extends ContainerBaseTest<Con>     stato, contatori, @BeforeAll/@AfterAll, ContainerBasics
            └─ implements VectorTest<Data,Con>    METODI DI TEST (default) → MutableSequenceTest → SequenceTest
                                                  → IterableContainerTest → TraversableContainerTest → ...
```

| Livello | Responsabilità | Esempio |
|---|---|---|
| **Interfacce `*Test`** (`testframework`) | contengono i metodi `default TestXxx(...)`: una singola verifica con la sua asserzione | `StackTest.TestPush` |
| **`ContainerBaseTest`** (`testframework`) | tiene il contenitore (`container`), stampa l'esito, conta test eseguiti/riusciti, definisce `@BeforeAll/@BeforeEach/@AfterEach/@AfterAll` e il test `ContainerBasics` | — |
| **Classi generiche** `W…Test`/`X…Test` (`simpletest/.../generic`) | non hanno codice: legano `ContainerBaseTest` all'interfaccia di test giusta | `WStackTest` |
| **Classi generiche «I»** `W…ITest`/`X…ITest` | definiscono gli **scenari** (`NewNonEmptyContainer`, test `Empty`, `NonEmpty`) *sui dati `Long`* chiamando i metodi `TestXxx` | `WStackITest` |
| **Classi concrete** `…ITest` | scelgono l'implementazione: `NewEmptyContainer()`, `GetNewEmptyContainer()` | `LLStackITest` |

> **Conseguenza chiave.** Un metodo di test è «usato» solo se compare in una chiamata dentro uno scenario (o in `ContainerBasics`). Dichiarare un'interfaccia `*Test` **non** esegue nulla: i metodi `default` sono solo a disposizione. Per questo molti metodi del framework risultano non utilizzati.

### 2.2 Convenzioni di tutti i metodi `TestXxx`

| Convenzione | Significato |
|---|---|
| `BeginTest(nome)` … `EndTest()` | ogni test inizia con `BeginTest` (stampa `   - N Test nome: ` e incrementa il numero di tentativi) e finisce con `EndTest` (incrementa i riusciti e stampa `Ok!`). Se un'asserzione fallisce `EndTest` non viene raggiunto. |
| `ThisContainer()` | restituisce il contenitore sotto test (`container`). |
| parametro `expectedXxx` | valore atteso, confrontato con `assertEquals`. Non è un flag operativo. |
| flag `shouldWork` | `true` = l'operazione deve riuscire (ritorno `true`, size cambia); `false` = deve fallire (ritorno `false`, size invariata). |
| flag `edgeCase` | seleziona il **ramo di caso limite**. Il significato dipende dal test: in `Get*/Set*/InsertAt/RemoveAt` vuol dire «deve lanciare `IndexOutOfBoundsException`»; in `Dequeue/Pop/*N*` «il contenitore era vuoto»; in `TestSize/TestIsEmpty` «inverti il confronto»; nelle iterazioni «l'iteratore non è valido (contenitore vuoto)». |
| `NewEmptyContainer()` / `NewNonEmptyContainer()` | creano lo stato di partenza dello scenario. Il primo è implementato dalle classi concrete, il secondo dalle classi generiche «I». |

### 2.3 Contatori «Errors/Try/Tests»

`ContainerBaseTest` mantiene tre contatori **dichiarati a mano**:

| Contatore | Come cresce | Significato |
|---|---|---|
| `Tests` (`unittestnum`) | `AddTest(n)` all'inizio dello scenario | quanti test *dovrebbero* essere eseguiti |
| `Try` (`unittesttry`) | `BeginTest` | quanti sono stati iniziati |
| `ok` (`unittestpos`) | `EndTest` | quanti sono terminati senza asserzioni fallite |
| `Errors` | `Tests − ok` | errori (include anche i test non raggiunti per un'interruzione) |

Vengono stampati a fine di ogni scenario (`AfterEach`), a fine classe (`AfterAll`), come totale globale (contatori `static`) e come tabella per classe (`TreeMap` ordinata per il prefisso numerico «01 - VectorI», …). `@TestInstance(PER_CLASS)` fa sì che un'unica istanza della classe viva per tutti i test, così `container` e i contatori persistono tra i metodi.

> Poiché `AddTest(n)` è manuale, un numero sbagliato produce errori fittizi: in `XDynVectorITest.NonEmpty` è dichiarato 34 (+13 della `NewNonEmptyContainer`) ma le chiamate sono 38 (+13): il contatore mostra `-4` errori (vedi §7).

### 2.4 Famiglie e classi concrete

Le 16 classi concrete (numerate 01–16 nella stampa di JUnit) condividono 8 classi generiche «I»: i test di una famiglia sono **identici** per le due implementazioni.

| N. | Classe concreta | Famiglia (classe «I») | Contenitore creato da `NewEmptyContainer()` |
|---|---|---|---|
| 01 | `VectorITest` | `XVectorITest` | `new Vector<>()` |
| 02 | `CircularVectorITest` | `XVectorITest` | `new CircularVector<>()` |
| 03 | `DynVectorITest` | `XDynVectorITest` | `new DynVector<>()` |
| 04 | `DynCircularVectorITest` | `XDynVectorITest` | `new DynCircularVector<>()` |
| 05 | `VListITest` | `XListITest` | `new VList<>()` |
| 06 | `LLListITest` | `XListITest` | `new LLList<>()` |
| 07 | `VSortedChainITest` | `XSortedChainITest` | `new VSortedChain<>()` |
| 08 | `LLSortedChainITest` | `XSortedChainITest` | `new LLSortedChain<>()` |
| 09 | `VStackITest` | `WStackITest` | `new WStack<>()` |
| 10 | `LLStackITest` | `WStackITest` | `new WStack<>(new LLList<>())` |
| 11 | `VQueueITest` | `WQueueITest` | `new WQueue<>()` |
| 12 | `LLQueueITest` | `WQueueITest` | `new WQueue<>(new LLList<>())` |
| 13 | `VSetITest` | `WSetITest` | `new WSet<>()` |
| 14 | `LLSetITest` | `WSetITest` | `new WSet<>(new LLList<>())` |
| 15 | `VOrderedSetITest` | `WOrderedSetITest` | `new WOrderedSet<>()` |
| 16 | `LLOrderedSetITest` | `WOrderedSetITest` | `new WOrderedSet<Long>(new LLSortedChain<>())` |

Interfacce di test **incluse** (direttamente o indirettamente) da ciascuna famiglia:

- **Vector** — 10 interfacce: `VectorTest`, `MutableSequenceTest`, `SequenceTest`, `IterableContainerTest`, `TraversableContainerTest`, `MembershipContainerTest`, `ContainerTest`, `MutableIterableContainerTest`, `ReallocableContainerTest`, `ClearableContainerTest`
- **DynVector** — 16 interfacce: `DynVectorTest`, `VectorTest`, `MutableSequenceTest`, `SequenceTest`, `IterableContainerTest`, `TraversableContainerTest`, `MembershipContainerTest`, `ContainerTest`, `MutableIterableContainerTest`, `ReallocableContainerTest`, `ClearableContainerTest`, `ResizableContainerTest`, `InsertableAtSequenceTest`, `InsertableContainerTest`, `RemovableAtSequenceTest`, `RemovableContainerTest`
- **List** — 15 interfacce: `ListTest`, `ChainTest`, `CollectionTest`, `ClearableContainerTest`, `ContainerTest`, `InsertableContainerTest`, `RemovableContainerTest`, `IterableContainerTest`, `TraversableContainerTest`, `MembershipContainerTest`, `RemovableAtSequenceTest`, `SequenceTest`, `MutableSequenceTest`, `MutableIterableContainerTest`, `InsertableAtSequenceTest`
- **SortedChain** — 23 interfacce: `SortedChainTest`, `OrderedChainTest`, `ChainTest`, `CollectionTest`, `ClearableContainerTest`, `ContainerTest`, `InsertableContainerTest`, `RemovableContainerTest`, `IterableContainerTest`, `TraversableContainerTest`, `MembershipContainerTest`, `RemovableAtSequenceTest`, `SequenceTest`, `OrderedCollectionTest`, `OrderedRemovableContainerTest`, `OrderedContainerTest`, `OrderedIterableContainerTest`, `OrderedTraversableContainerTest`, `OrderedRemovableAtSequenceTest`, `OrderedSequenceTest`, `SortedSequenceTest`, `SortedIterableContainerTest`, `SortedTraversableContainerTest`
- **Set** — 9 interfacce: `SetTest`, `CollectionTest`, `ClearableContainerTest`, `ContainerTest`, `InsertableContainerTest`, `RemovableContainerTest`, `IterableContainerTest`, `TraversableContainerTest`, `MembershipContainerTest`
- **OrderedSet** — 15 interfacce: `OrderedSetTest`, `SetTest`, `CollectionTest`, `ClearableContainerTest`, `ContainerTest`, `InsertableContainerTest`, `RemovableContainerTest`, `IterableContainerTest`, `TraversableContainerTest`, `MembershipContainerTest`, `OrderedCollectionTest`, `OrderedRemovableContainerTest`, `OrderedContainerTest`, `OrderedIterableContainerTest`, `OrderedTraversableContainerTest`
- **Stack** — 4 interfacce: `StackTest`, `ClearableContainerTest`, `ContainerTest`, `InsertableContainerTest`
- **Queue** — 4 interfacce: `QueueTest`, `ClearableContainerTest`, `ContainerTest`, `InsertableContainerTest`

Interfacce di test **non incluse da nessuna famiglia**: `ContainerBaseTest`, `OrderedListTest`, `SortedRemovableAtSequenceTest`.

*(`ContainerBaseTest` è la classe base di tutte le famiglie.)*

## 3. Criteri di classificazione dell'utilizzo

Per ogni metodo di test si indica se è **utilizzato dal framework di test**, cioè se è chiamato da `ContainerBaseTest` o dagli scenari di `simpletest`. Un metodo è *applicabile* a una **famiglia** di test se l'interfaccia che lo dichiara è raggiunta dalla catena di ereditarietà di quella famiglia (vedi §2.4).

| Stato | Regola |
|---|---|
| ✅ **COMPLETA** | il metodo (o l'overload) è chiamato **in tutte le famiglie in cui è applicabile** e, per ogni parametro booleano, sono esercitati **entrambi i valori** (`true` e `false`). |
| 🟡 **PARZIALE** | il metodo è chiamato almeno una volta ma **manca almeno una famiglia applicabile** oppure **almeno un valore di un flag** non è mai usato. |
| ❌ **ASSENTE** | il metodo non è mai chiamato. |

Note di lettura:

- Gli **overload** (`TestShiftLeft` ×3, `TestShiftRight` ×3, `TestIsEqual` ×3, `TestIntersection` ×2) sono valutati **ciascuno per conto proprio**: l'uso di un overload non rende «usati» gli altri.
- «Completa» riguarda la **copertura delle chiamate**, non la qualità delle asserzioni: i limiti interni di ogni test (asserzioni deboli, casi non verificati) sono descritti nel campo *Flag e casi non coperti*.
- Un metodo `ASSENTE` non è un errore: il template è dichiaratamente incompleto e le interfacce di test mettono a disposizione più verifiche di quelle usate dai `simpletest`. Il `makefile` cita però i pacchetti `fulltest` e `exercises`, non presenti nell'archivio: è plausibile (**ipotesi**, non verificabile dal contenuto dello zip) che i metodi non usati servano a quei test.

## 4. Riepilogo dell'utilizzo

Il framework dichiara **112 metodi di test** (105 nomi distinti, perché alcuni sono in overload) in 38 file.

| Stato | Metodi | % |
|---|---|---|
| ✅ **COMPLETA** | 25 | 22% |
| 🟡 **PARZIALE** | 28 | 25% |
| ❌ **ASSENTE** | 59 | 53% |
| **Totale** | **112** | 100% |

### 4.1 Riepilogo per classe

| Classe | Metodi | ✅ | 🟡 | ❌ |
|---|---|---|---|---|
| `ContainerBaseTest` | infrastruttura | — | — | — |
| `ContainerTest` | 4 | 3 | 1 | 0 |
| `ClearableContainerTest` | 2 | 1 | 0 | 1 |
| `InsertableContainerTest` | 3 | 0 | 1 | 2 |
| `RemovableContainerTest` | 3 | 0 | 1 | 2 |
| `MembershipContainerTest` | 2 | 1 | 0 | 1 |
| `TraversableContainerTest` | 13 | 1 | 3 | 9 |
| `IterableContainerTest` | 4 | 0 | 0 | 4 |
| `MutableIterableContainerTest` | 2 | 0 | 0 | 2 |
| `ReallocableContainerTest` | 5 | 1 | 0 | 4 |
| `ResizableContainerTest` | 4 | 1 | 0 | 3 |
| `OrderedContainerTest` | 4 | 1 | 3 | 0 |
| `OrderedTraversableContainerTest` | 0 | 0 | 0 | 0 |
| `OrderedIterableContainerTest` | 0 | 0 | 0 | 0 |
| `OrderedRemovableContainerTest` | 8 | 0 | 6 | 2 |
| `SortedTraversableContainerTest` | 1 | 0 | 0 | 1 |
| `SortedIterableContainerTest` | 1 | 0 | 0 | 1 |
| `StackTest` | 6 | 4 | 0 | 2 |
| `QueueTest` | 4 | 4 | 0 | 0 |
| `SequenceTest` | 8 | 3 | 0 | 5 |
| `MutableSequenceTest` | 7 | 3 | 1 | 3 |
| `InsertableAtSequenceTest` | 3 | 0 | 3 | 0 |
| `RemovableAtSequenceTest` | 6 | 0 | 3 | 3 |
| `VectorTest` | 10 | 2 | 2 | 6 |
| `DynVectorTest` | 2 | 0 | 0 | 2 |
| `OrderedSequenceTest` | 2 | 0 | 0 | 2 |
| `OrderedRemovableAtSequenceTest` | 0 | 0 | 0 | 0 |
| `SortedSequenceTest` | 0 | 0 | 0 | 0 |
| `SortedRemovableAtSequenceTest` | 0 | 0 | 0 | 0 |
| `CollectionTest` | 6 | 0 | 4 | 2 |
| `SetTest` | 1 | 0 | 0 | 1 |
| `ChainTest` | 0 | 0 | 0 | 0 |
| `ListTest` | 0 | 0 | 0 | 0 |
| `OrderedCollectionTest` | 0 | 0 | 0 | 0 |
| `OrderedSetTest` | 0 | 0 | 0 | 0 |
| `OrderedChainTest` | 0 | 0 | 0 | 0 |
| `OrderedListTest` | 0 | 0 | 0 | 0 |
| `SortedChainTest` | 1 | 0 | 0 | 1 |

### 4.2 Tabella di tutti i test

| Classe | Metodo | Stato | Famiglie in cui è chiamato |
|---|---|---|---|
| `ContainerTest` | `TestEmpty` | ✅ completa | Vector, DynVector, List, SortedChain, Set, OrderedSet, Stack, Queue |
| `ContainerTest` | `TestSize` | ✅ completa | Stack, Queue, SortedChain, List, OrderedSet, Set, DynVector, Vector |
| `ContainerTest` | `TestIsEmpty` | 🟡 parziale | Vector, DynVector, List, SortedChain, Set, OrderedSet, Stack, Queue |
| `ContainerTest` | `TestSizeIsEmptyConsistency` | ✅ completa | Vector, DynVector, List, SortedChain, Set, OrderedSet, Stack, Queue |
| `ClearableContainerTest` | `TestClear` | ✅ completa | Stack, Queue, SortedChain, List, OrderedSet, Set, DynVector, Vector |
| `ClearableContainerTest` | `TestDoubleClear` | ❌ assente | — |
| `InsertableContainerTest` | `TestInsert` | 🟡 parziale | Stack, Queue, SortedChain, List, OrderedSet, Set |
| `InsertableContainerTest` | `TestAllInserted` | ❌ assente | — |
| `InsertableContainerTest` | `TestSomeInserted` | ❌ assente | — |
| `RemovableContainerTest` | `TestRemove` | 🟡 parziale | SortedChain, List, OrderedSet |
| `RemovableContainerTest` | `TestAllRemoved` | ❌ assente | — |
| `RemovableContainerTest` | `TestSomeRemoved` | ❌ assente | — |
| `MembershipContainerTest` | `TestExists` | ✅ completa | SortedChain, List, OrderedSet, Set, DynVector, Vector |
| `MembershipContainerTest` | `TestExistsNull` | ❌ assente | — |
| `TraversableContainerTest` | `TestTraverseForwardNullPredicate` | ❌ assente | — |
| `TraversableContainerTest` | `TestTraverseBackwardNullPredicate` | ❌ assente | — |
| `TraversableContainerTest` | `TestTraverseForward` | ❌ assente | — |
| `TraversableContainerTest` | `TestTraverseBackward` | ❌ assente | — |
| `TraversableContainerTest` | `TestFoldForwardNullAccumulator` | ❌ assente | — |
| `TraversableContainerTest` | `TestFoldBackwardNullAccumulator` | ❌ assente | — |
| `TraversableContainerTest` | `TestFoldForward` | 🟡 parziale | SortedChain, List, OrderedSet, DynVector, Vector |
| `TraversableContainerTest` | `TestFoldBackward` | 🟡 parziale | SortedChain, List, OrderedSet, DynVector, Vector |
| `TraversableContainerTest` | `TestMultiplicity` | ❌ assente | — |
| `TraversableContainerTest` | `TestIsEqualSelf` | ❌ assente | — |
| `TraversableContainerTest` | `TestIsEqual(TraversableContainer, boolean)` | ❌ assente | — |
| `TraversableContainerTest` | `TestAnyNull` | 🟡 parziale | Set |
| `TraversableContainerTest` | `TestPrintContent` | ✅ completa | SortedChain, List, OrderedSet, Set, DynVector, Vector |
| `IterableContainerTest` | `TestFIterator` | ❌ assente | — |
| `IterableContainerTest` | `TestBIterator` | ❌ assente | — |
| `IterableContainerTest` | `TestForwardIteration` | ❌ assente | — |
| `IterableContainerTest` | `TestBackwardIteration` | ❌ assente | — |
| `MutableIterableContainerTest` | `TestSetCurrentForward` | ❌ assente | — |
| `MutableIterableContainerTest` | `TestSetCurrentBackward` | ❌ assente | — |
| `ReallocableContainerTest` | `TestRealloc` | ✅ completa | DynVector, Vector |
| `ReallocableContainerTest` | `TestCapacity` | ❌ assente | — |
| `ReallocableContainerTest` | `TestGrow` | ❌ assente | — |
| `ReallocableContainerTest` | `TestGrowWithNumber` | ❌ assente | — |
| `ReallocableContainerTest` | `TestShrink` | ❌ assente | — |
| `ResizableContainerTest` | `TestExpand` | ❌ assente | — |
| `ResizableContainerTest` | `TestExpandWithNumber` | ✅ completa | DynVector |
| `ResizableContainerTest` | `TestReduce` | ❌ assente | — |
| `ResizableContainerTest` | `TestReduceWithNumber` | ❌ assente | — |
| `OrderedContainerTest` | `TestMin` | 🟡 parziale | OrderedSet |
| `OrderedContainerTest` | `TestMax` | 🟡 parziale | OrderedSet |
| `OrderedContainerTest` | `TestPredecessor` | 🟡 parziale | OrderedSet |
| `OrderedContainerTest` | `TestSuccessor` | ✅ completa | SortedChain, OrderedSet |
| `OrderedRemovableContainerTest` | `TestRemoveMin` | 🟡 parziale | OrderedSet |
| `OrderedRemovableContainerTest` | `TestRemoveMax` | 🟡 parziale | OrderedSet |
| `OrderedRemovableContainerTest` | `TestMinNRemove` | 🟡 parziale | OrderedSet |
| `OrderedRemovableContainerTest` | `TestMaxNRemove` | 🟡 parziale | OrderedSet |
| `OrderedRemovableContainerTest` | `TestRemovePredecessor` | ❌ assente | — |
| `OrderedRemovableContainerTest` | `TestRemoveSuccessor` | ❌ assente | — |
| `OrderedRemovableContainerTest` | `TestPredecessorNRemove` | 🟡 parziale | OrderedSet |
| `OrderedRemovableContainerTest` | `TestSuccessorNRemove` | 🟡 parziale | OrderedSet |
| `SortedTraversableContainerTest` | `TestSortedOrderViaTraverse` | ❌ assente | — |
| `SortedIterableContainerTest` | `TestSortedOrderViaIterator` | ❌ assente | — |
| `StackTest` | `TestTop` | ✅ completa | Stack |
| `StackTest` | `TestPop` | ✅ completa | Stack |
| `StackTest` | `TestTopNPop` | ✅ completa | Stack |
| `StackTest` | `TestSwapTop` | ❌ assente | — |
| `StackTest` | `TestTopNSwap` | ❌ assente | — |
| `StackTest` | `TestPush` | ✅ completa | Stack |
| `QueueTest` | `TestHead` | ✅ completa | Queue |
| `QueueTest` | `TestDequeue` | ✅ completa | Queue |
| `QueueTest` | `TestHeadNDequeue` | ✅ completa | Queue |
| `QueueTest` | `TestEnqueue` | ✅ completa | Queue |
| `SequenceTest` | `TestGetAt` | ✅ completa | SortedChain, List, DynVector, Vector |
| `SequenceTest` | `TestGetFirst` | ✅ completa | SortedChain, List, DynVector, Vector |
| `SequenceTest` | `TestGetLast` | ✅ completa | SortedChain, List, DynVector, Vector |
| `SequenceTest` | `TestSearch` | ❌ assente | — |
| `SequenceTest` | `TestIsInBound` | ❌ assente | — |
| `SequenceTest` | `TestExcIfOutOfBound` | ❌ assente | — |
| `SequenceTest` | `TestIsEqual(Sequence, boolean)` | ❌ assente | — |
| `SequenceTest` | `TestSubSequence` | ❌ assente | — |
| `MutableSequenceTest` | `TestSetAt` | ✅ completa | List, DynVector, Vector |
| `MutableSequenceTest` | `TestGetNSetAt` | ❌ assente | — |
| `MutableSequenceTest` | `TestSetFirst` | ✅ completa | List, DynVector, Vector |
| `MutableSequenceTest` | `TestGetNSetFirst` | ❌ assente | — |
| `MutableSequenceTest` | `TestSetLast` | ✅ completa | List, DynVector, Vector |
| `MutableSequenceTest` | `TestGetNSetLast` | ❌ assente | — |
| `MutableSequenceTest` | `TestSwap` | 🟡 parziale | DynVector, Vector |
| `InsertableAtSequenceTest` | `TestInsertAt` | 🟡 parziale | List |
| `InsertableAtSequenceTest` | `TestInsertFirst` | 🟡 parziale | List |
| `InsertableAtSequenceTest` | `TestInsertLast` | 🟡 parziale | List |
| `RemovableAtSequenceTest` | `TestRemoveAt` | ❌ assente | — |
| `RemovableAtSequenceTest` | `TestAtNRemove` | 🟡 parziale | SortedChain, List |
| `RemovableAtSequenceTest` | `TestRemoveFirst` | 🟡 parziale | SortedChain, List |
| `RemovableAtSequenceTest` | `TestFirstNRemove` | ❌ assente | — |
| `RemovableAtSequenceTest` | `TestRemoveLast` | 🟡 parziale | SortedChain, List |
| `RemovableAtSequenceTest` | `TestLastNRemove` | ❌ assente | — |
| `VectorTest` | `TestShiftLeft(Natural, Natural, Natural)` | ❌ assente | — |
| `VectorTest` | `TestShiftLeft(Natural, Natural)` | ✅ completa | DynVector, Vector |
| `VectorTest` | `TestShiftLeft(Natural)` | ❌ assente | — |
| `VectorTest` | `TestShiftFirstLeft` | ❌ assente | — |
| `VectorTest` | `TestShiftLastLeft` | ❌ assente | — |
| `VectorTest` | `TestShiftRight(Natural, Natural, Natural)` | ❌ assente | — |
| `VectorTest` | `TestShiftRight(Natural, Natural)` | ✅ completa | DynVector, Vector |
| `VectorTest` | `TestShiftRight(Natural)` | ❌ assente | — |
| `VectorTest` | `TestShiftFirstRight` | 🟡 parziale | DynVector |
| `VectorTest` | `TestShiftLastRight` | 🟡 parziale | DynVector |
| `DynVectorTest` | `TestInsertAtWithAutoExpansion` | ❌ assente | — |
| `DynVectorTest` | `TestAtNRemoveWithAutoReduction` | ❌ assente | — |
| `OrderedSequenceTest` | `TestSearchPredecessor` | ❌ assente | — |
| `OrderedSequenceTest` | `TestSearchSuccessor` | ❌ assente | — |
| `CollectionTest` | `TestInsertIfAbsent` | ❌ assente | — |
| `CollectionTest` | `TestRemoveOccurrences` | ❌ assente | — |
| `CollectionTest` | `TestFilter` | 🟡 parziale | OrderedSet, Set |
| `CollectionTest` | `TestUnion` | 🟡 parziale | OrderedSet, Set |
| `CollectionTest` | `TestDifference` | 🟡 parziale | OrderedSet, Set |
| `CollectionTest` | `TestIntersection(Collection)` | 🟡 parziale | OrderedSet, Set |
| `SetTest` | `TestIsEqual(Set, boolean)` | ❌ assente | — |
| `SortedChainTest` | `TestIntersection(SortedChain)` | ❌ assente | — |

## 5. Catalogo dettagliato delle classi di test

Per ogni classe: identificativo (package, classe, chi estende) e, per ogni metodo, lo schema: **firma**, **cosa verifica**, **modalità di utilizzo** (completa / parziale / assente, con motivazione), **come usarlo in modo completo** (opzionale) e **flag e casi non coperti**. Gli esempi di codice sono pensati per essere scritti dentro uno scenario di una classe «I» (es. `XListITest`) e assumono il contenuto prodotto dalla `NewNonEmptyContainer()` della famiglia indicata.

- [5.1 ContainerBaseTest](#51-containerbasetest)
- [5.2 ContainerTest](#52-containertest)
- [5.3 ClearableContainerTest](#53-clearablecontainertest)
- [5.4 InsertableContainerTest](#54-insertablecontainertest)
- [5.5 RemovableContainerTest](#55-removablecontainertest)
- [5.6 MembershipContainerTest](#56-membershipcontainertest)
- [5.7 TraversableContainerTest](#57-traversablecontainertest)
- [5.8 IterableContainerTest](#58-iterablecontainertest)
- [5.9 MutableIterableContainerTest](#59-mutableiterablecontainertest)
- [5.10 ReallocableContainerTest](#510-reallocablecontainertest)
- [5.11 ResizableContainerTest](#511-resizablecontainertest)
- [5.12 OrderedContainerTest](#512-orderedcontainertest)
- [5.13 OrderedTraversableContainerTest](#513-orderedtraversablecontainertest)
- [5.14 OrderedIterableContainerTest](#514-orderediterablecontainertest)
- [5.15 OrderedRemovableContainerTest](#515-orderedremovablecontainertest)
- [5.16 SortedTraversableContainerTest](#516-sortedtraversablecontainertest)
- [5.17 SortedIterableContainerTest](#517-sortediterablecontainertest)
- [5.18 StackTest](#518-stacktest)
- [5.19 QueueTest](#519-queuetest)
- [5.20 SequenceTest](#520-sequencetest)
- [5.21 MutableSequenceTest](#521-mutablesequencetest)
- [5.22 InsertableAtSequenceTest](#522-insertableatsequencetest)
- [5.23 RemovableAtSequenceTest](#523-removableatsequencetest)
- [5.24 VectorTest](#524-vectortest)
- [5.25 DynVectorTest](#525-dynvectortest)
- [5.26 OrderedSequenceTest](#526-orderedsequencetest)
- [5.27 OrderedRemovableAtSequenceTest](#527-orderedremovableatsequencetest)
- [5.28 SortedSequenceTest](#528-sortedsequencetest)
- [5.29 SortedRemovableAtSequenceTest](#529-sortedremovableatsequencetest)
- [5.30 CollectionTest](#530-collectiontest)
- [5.31 SetTest](#531-settest)
- [5.32 ChainTest](#532-chaintest)
- [5.33 ListTest](#533-listtest)
- [5.34 OrderedCollectionTest](#534-orderedcollectiontest)
- [5.35 OrderedSetTest](#535-orderedsettest)
- [5.36 OrderedChainTest](#536-orderedchaintest)
- [5.37 OrderedListTest](#537-orderedlisttest)
- [5.38 SortedChainTest](#538-sortedchaintest)

### 5.1 `ContainerBaseTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers` |
| **Classe** | `ContainerBaseTest` — classe astratta |
| **Estende** | `ContainerTest` |
| **Implementa** | `ContainerTest<Con>` |
| **Estesa/composta da** | tutte le classi `X…Test`/`W…Test` di `simpletest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.base.Container` |
| **Famiglie concrete che la includono** | tutte |

```java
abstract public class ContainerBaseTest<Con extends Container<Con>> implements ContainerTest<Con>
```

`ContainerBaseTest` **non contiene metodi `TestXxx`**: è l'infrastruttura comune che tutte le classi `X…Test`/`W…Test` ereditano. Fornisce lo stato, i contatori, il ciclo di vita JUnit e il test `ContainerBasics`. Per ogni suo elemento l'«utilizzo» indica se i `simpletest` lo sfruttano.

**Campi**: `Con container` (contenitore sotto test, `null` all'inizio), `String name` (etichetta della classe, es. `"05 - VListI"`, impostata dal costruttore delle classi concrete), `int test` (numero progressivo dello scenario), contatori `loctest*`/`unittest*` per classe e per scenario, e contatori `static` (`glbtest*`, `maptest*`) condivisi da tutte le classi.

**Annotazione di classe**: `@TestInstance(PER_CLASS)` — un'unica istanza per classe, quindi `container` e i contatori sopravvivono tra gli scenari (e consentono `@BeforeAll/@AfterAll` non statici).

#### 5.1.1 `ThisContainer()`

**Firma** — `public Con ThisContainer()` (`@Override` di `ContainerTest`)

**Cosa verifica** — Non verifica nulla: restituisce `container`, il contenitore corrente. È il «ponte» con cui tutti i metodi `default` delle interfacce `*Test` accedono all'oggetto sotto test.

**Modalità di utilizzo** — ✅ **COMPLETA**: chiamato da ogni metodo `TestXxx` eseguito e direttamente in `WSetITest` (`TestUnion(ThisContainer())`, ecc.).

**Flag e casi non coperti** — Se chiamato prima di `NewEmptyContainer()` restituisce `null` (nessuna protezione).

#### 5.1.2 `BeginTest(String str)` / `EndTest()`

**Firma** — `public void BeginTest(String str)` · `public void EndTest()`

**Cosa verifica** — Non verificano: gestiscono il resoconto. `BeginTest` incrementa `unittesttry` e stampa `   - N Test <str>: `; `EndTest` incrementa `unittestpos` e stampa `Ok!`. Se un'asserzione fallisce prima di `EndTest`, il test risulta tentato ma non riuscito.

**Modalità di utilizzo** — ✅ **COMPLETA**: sono la prima e l'ultima istruzione di ogni metodo `TestXxx`.

**Flag e casi non coperti** — Un test che lancia un'eccezione imprevista non stampa mai l'esito; l'errore compare solo nel report di JUnit.

#### 5.1.3 `NewEmptyContainer()`

**Firma** — `abstract public void NewEmptyContainer()`

**Cosa verifica** — Contratto: la classe concreta assegna a `container` un **nuovo contenitore vuoto** della propria implementazione (es. `container = new WQueue<>(new LLList<>())`).

**Modalità di utilizzo** — ✅ **COMPLETA**: implementato da tutte le 16 classi concrete e chiamato all'inizio di ogni scenario `Empty`/`NonEmpty` e in `ContainerBasics`.

**Flag e casi non coperti** — Nessuno.

#### 5.1.4 `NewNonEmptyContainer()`

**Firma** — `abstract public void NewNonEmptyContainer()`

**Cosa verifica** — Contratto: crea un contenitore **popolato**. Non lo implementano le classi concrete ma le 8 classi generiche «I», che lo costruiscono **attraverso chiamate `TestXxx`** (così ogni inserimento è anche un test) e dichiarano con `AddTest` quante verifiche contiene.

**Modalità di utilizzo** — ✅ **COMPLETA**: implementato in tutte le 8 famiglie; chiamato in `ContainerBasics.NonEmpty` e in ogni scenario `NonEmpty`.

**Flag e casi non coperti** — Il contenuto prodotto è specifico di ogni famiglia (vedi §6).

#### 5.1.5 `GetNewEmptyContainer()`

**Firma** — `abstract public Con GetNewEmptyContainer()`

**Cosa verifica** — Contratto: restituire un **altro** contenitore vuoto dello stesso tipo, usabile come argomento «altro contenitore» delle operazioni di massa. Le 16 classi concrete lo implementano come `container.Empty()`.

**Modalità di utilizzo** — 🟡 **PARZIALE**: implementato da tutte e 16 le classi concrete ma **chiamato una sola volta**, in `WSetITest.NonEmpty` (`Set<?, Long> newcon = GetNewEmptyContainer();`). Le altre 7 famiglie non lo usano.

**Come usarlo in modo completo** *(opzionale)*

```java
// qualunque scenario NonEmpty: costruire il contenitore «altro» per le operazioni di massa
Con other = GetNewEmptyContainer();
other.Insert(3L);
TestAllInserted(other, true);
```

**Flag e casi non coperti** — Richiede `container != null` (chiamare prima `NewEmptyContainer()`). Non esiste il metodo analogo `GetNewNonEmptyContainer`: le classi concrete ne definiscono uno (senza `@Override`) che nessuno chiama (§7, voce I).

#### 5.1.6 `AddTest(int num)`

**Firma** — `public void AddTest(int num)`

**Cosa verifica** — Aggiunge `num` al contatore `unittestnum`, il numero di test che lo scenario dichiara di eseguire. È un conteggio **manuale**.

**Modalità di utilizzo** — ✅ **COMPLETA**: chiamato all'inizio di ogni scenario e di ogni `NewNonEmptyContainer`.

**Flag e casi non coperti** — Nessuna verifica automatica che `num` coincida con le chiamate reali: in `XDynVectorITest.NonEmpty` è sbagliato di 4 (§7, voce H).

#### 5.1.7 Ciclo di vita JUnit: `BeforeAll`, `BeforeEach`, `AfterEach`, `AfterAll`

**Firma** — `@BeforeAll public void BeforeAll()` · `@BeforeEach public void BeforeEach()` · `@AfterEach public void AfterEach()` · `@AfterAll public void AfterAll()`

**Cosa verifica** — Non verificano: stampano e aggregano.
- `BeforeAll`: stampa l'intestazione `Begin of all test units [Classe]` e azzera `test`.
- `BeforeEach`: incrementa `test`, stampa l'inizio dello scenario, azzera `unittestnum/try/pos`.
- `AfterEach`: somma i contatori dello scenario in quelli di classe e stampa `(Errors/Try/Tests: e/t/n)` con `e = Tests − ok`.
- `AfterAll`: stampa i totali della classe, li registra nelle mappe `static` per `name`, aggiorna i totali globali e stampa la tabella di **tutte** le classi eseguite finora.

**Modalità di utilizzo** — ✅ **COMPLETA**: eseguiti automaticamente da JUnit per tutte le 16 classi concrete.

**Flag e casi non coperti** — L'ordine di stampa della tabella dipende dal prefisso numerico di `name`; `name` non impostato dà `null` come chiave `TreeMap` (eccezione).

#### 5.1.8 `@Nested ContainerBasics`: `Empty()` e `NonEmpty()`

**Firma** — `@Nested @DisplayName("Container Basics") public class ContainerBasics { @Test public void Empty(); @Test public void NonEmpty(); }`

**Cosa verifica** — Due scenari **comuni a tutte le classi** che usano i test di `ContainerTest`:
- `Empty` (`AddTest(4)`): `NewEmptyContainer()`, poi `TestEmpty()`, `TestSize(0, false)`, `TestIsEmpty(true, false)`, `TestSizeIsEmptyConsistency()`.
- `NonEmpty` (`AddTest(4)` + quelli di `NewNonEmptyContainer`): `NewNonEmptyContainer()`, `TestEmpty()`, `TestSize(0, true)` (la size **non** deve essere 0), `TestIsEmpty(false, false)`, `TestSizeIsEmptyConsistency()`.

**Modalità di utilizzo** — ✅ **COMPLETA**: i due `@Test` vengono eseguiti per ognuna delle 16 classi concrete (JUnit scopre le classi `@Nested` ereditate dalla superclasse). Sono l'**unico** punto in cui `TestEmpty`, `TestIsEmpty` e `TestSizeIsEmptyConsistency` vengono chiamati.

**Flag e casi non coperti** — Non esegue `TestIsEmpty(…, true)`; il test `NonEmpty` chiama `TestEmpty()` su un contenitore non vuoto senza ricontrollare che esso sia rimasto intatto.

### 5.2 `ContainerTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.base` |
| **Classe** | `ContainerTest` — interfaccia (metodi `default`) |
| **Estende** | — (radice) |
| **Estesa/composta da** | `ContainerBaseTest`, `RemovableContainerTest`, `InsertableContainerTest`, `ClearableContainerTest`, `MembershipContainerTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.base.Container` |
| **Famiglie concrete che la includono** | Vector, DynVector, List, SortedChain, Set, OrderedSet, Stack, Queue |
| **Metodi di test propri** | 4 (✅ 3 · 🟡 1 · ❌ 0) |

```java
public interface ContainerTest<Con extends Container<Con>>
```

Radice della gerarchia dei test. Dichiara il contratto minimo che ogni classe di test deve fornire (`ThisContainer`, `BeginTest`, `EndTest`) e le verifiche sulle proprietà comuni a **ogni** container: `Empty`, `Size`, `IsEmpty`.

**Metodi astratti (contratto verso `ContainerBaseTest`)**: `Con ThisContainer()`, `void BeginTest(String str)`, `void EndTest()`.

#### 5.2.1 `TestEmpty`

**Firma** — `default void TestEmpty()`

**Cosa verifica** — Chiama `ThisContainer().Empty()`. Per il contratto di `Container`, `Empty()` restituisce un **nuovo contenitore vuoto dello stesso tipo** di quello corrente (è una *factory*, non un `Clear()`). Sul contenitore restituito il test verifica due cose: `Size().ToLong() == 0` e `IsEmpty() == true`. Mette quindi sotto esame il metodo `Empty()`, il costruttore di default e la coerenza di `Size`/`IsEmpty` sul nuovo oggetto.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 8 famiglie** in cui è applicabile (Vector, DynVector, List, SortedChain, Set, OrderedSet, Stack, Queue). Viene eseguito dai due test `@Nested ContainerBasics` di `ContainerBaseTest` (`Empty` e `NonEmpty`), quindi gira **su tutte le 16 classi concrete**, sia partendo da un contenitore vuoto sia da uno non vuoto.

*Chiamate nei test:*

- `ContainerBaseTest.ContainerBasics` (eredita a **tutte le 16 classi concrete**): `()` ×2 (vuoto e non vuoto)

**Flag e casi non coperti**

- Non ha flag.
- **Non verifica** che il contenitore *originale* resti inalterato dopo `Empty()` (nel caso `NonEmpty` sarebbe il punto interessante).
- **Non verifica** che l'istanza restituita sia diversa da quella di partenza né che ne conservi il tipo dinamico (es. `LLList` vs `VList`).

#### 5.2.2 `TestSize`

**Firma** — `default void TestSize(long expectedSize, boolean edgeCase)`

**Cosa verifica** — Legge `ThisContainer().Size()`, controlla che non sia `null` e poi:
- con `edgeCase == false` asserisce **uguaglianza** (`size == expectedSize`);
- con `edgeCase == true` asserisce **disuguaglianza** (`size != expectedSize`), cioè è un controllo *negativo* («la dimensione NON deve valere X»).

Il parametro `expectedSize` è un `long` e viene confrontato con `Natural.ToLong()`.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 8 famiglie** in cui è applicabile (Vector, DynVector, List, SortedChain, Set, OrderedSet, Stack, Queue) e per i flag booleani sono esercitati entrambi i valori. `edgeCase=true` è usato in `ContainerBasics.NonEmpty` (`TestSize(0, true)`: un contenitore non vuoto non deve avere size 0) e in `WStackITest`/`WQueueITest` (`TestSize(4, true)`). `edgeCase=false` è usato in tutte le famiglie, anche per riscontrare la crescita/decrescita dopo gli inserimenti e le rimozioni.

*Chiamate nei test:*

- `ContainerBaseTest.ContainerBasics` (eredita a **tutte le 16 classi concrete**): `(0, false)` nel vuoto; `(0, true)` nel non vuoto
- `XVectorITest` (eseguito da `VectorITest`, `CircularVectorITest`): `NewNonEmptyContainer` ×2, `NonEmpty` ×3 — argomenti: `(5, false)`, `(4L, false)`, `(0L, false)`
- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `NewNonEmptyContainer` ×2, `NonEmpty` ×4 — argomenti: `(5, false)`, `(2L, false)`, `(0L, false)`
- `XListITest` (eseguito da `VListITest`, `LLListITest`): `NewNonEmptyContainer` ×1, `NonEmpty` ×2 — argomenti: `(9, false)`, `(6, false)`, `(0, false)`
- `XSortedChainITest` (eseguito da `VSortedChainITest`, `LLSortedChainITest`): `NewNonEmptyContainer` ×1, `NonEmpty` ×2 — argomenti: `(9, false)`, `(6, false)`, `(0, false)`
- `WSetITest` (eseguito da `VSetITest`, `LLSetITest`): `NewNonEmptyContainer` ×1, `Empty` ×1, `NonEmpty` ×6 — argomenti: `(5, false)`, `(0, false)`, `(7, false)`, `(4, false)`, `(3, false)`, `(6, false)`
- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `NewNonEmptyContainer` ×1, `Empty` ×1, `NonEmpty` ×4 — argomenti: `(5, false)`, `(0, false)`, `(4, false)`, `(6, false)`
- `WStackITest` (eseguito da `VStackITest`, `LLStackITest`): `NewNonEmptyContainer` ×1, `NonEmpty` ×1 — argomenti: `(5, false)`, `(4, true)`
- `WQueueITest` (eseguito da `VQueueITest`, `LLQueueITest`): `NewNonEmptyContainer` ×1, `NonEmpty` ×1 — argomenti: `(5, false)`, `(4, true)`

**Flag e casi non coperti**

- `edgeCase` **non** indica un caso limite dell'operazione ma l'inversione del confronto.
- Non verifica che `Size()` sia coerente con il numero di elementi realmente iterabili (lo fanno `TestForwardIteration`/`TestBackwardIteration`, mai usati).

#### 5.2.3 `TestIsEmpty`

**Firma** — `default void TestIsEmpty(boolean expectedEmpty, boolean edgeCase)`

**Cosa verifica** — Chiama `IsEmpty()` e lo confronta con `expectedEmpty`: con `edgeCase == false` asserisce `IsEmpty() == expectedEmpty`, con `edgeCase == true` asserisce `IsEmpty() != expectedEmpty` (controllo negativo).

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in tutte le famiglie applicabili (vector, dynvector, list, sortedchain, set, orderedset, stack, queue); valori di flag **mai usati**: `edgecase` = true. Chiamato solo da `ContainerBasics`: `TestIsEmpty(true, false)` sul contenitore vuoto e `TestIsEmpty(false, false)` sul non vuoto, per tutte le 16 classi. Nessuna chiamata passa mai `edgeCase = true`.

*Chiamate nei test:*

- `ContainerBaseTest.ContainerBasics` (eredita a **tutte le 16 classi concrete**): `(true, false)` nel vuoto; `(false, false)` nel non vuoto

**Come usarlo in modo completo** *(opzionale)*

```java
// in un test @Nested, dopo NewNonEmptyContainer():
TestIsEmpty(true, true);   // asserisce che IsEmpty() NON sia true
```

**Flag e casi non coperti**

- **Flag `edgeCase = true` mai usato** in tutto il framework.
- Il flag è peraltro ridondante: `TestIsEmpty(true, true)` equivale a `TestIsEmpty(false, false)`.

#### 5.2.4 `TestSizeIsEmptyConsistency`

**Firma** — `default void TestSizeIsEmptyConsistency()`

**Cosa verifica** — Verifica l'invariante `Size().IsZero() == IsEmpty()`: le due viste dello stato «vuoto» non possono mai contraddirsi. È l'unico test che mette in relazione i due metodi senza conoscere il valore atteso della size.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 8 famiglie** in cui è applicabile (Vector, DynVector, List, SortedChain, Set, OrderedSet, Stack, Queue). Chiamato da entrambi i test di `ContainerBasics` (vuoto e non vuoto) per tutte le 16 classi concrete.

*Chiamate nei test:*

- `ContainerBaseTest.ContainerBasics` (eredita a **tutte le 16 classi concrete**): `()` ×2 (vuoto e non vuoto)

**Flag e casi non coperti**

- Non ha flag.
- Viene eseguito solo all'inizio dello scenario; la coerenza dopo inserimenti/rimozioni intermedie non è ricontrollata.

### 5.3 `ClearableContainerTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.base` |
| **Classe** | `ClearableContainerTest` — interfaccia (metodi `default`) |
| **Estende** | `ContainerTest` |
| **Estesa/composta da** | `QueueTest`, `StackTest`, `ReallocableContainerTest`, `CollectionTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.base.ClearableContainer` |
| **Famiglie concrete che la includono** | Vector, DynVector, List, SortedChain, Set, OrderedSet, Stack, Queue |
| **Metodi di test propri** | 2 (✅ 1 · 🟡 0 · ❌ 1) |

```java
public interface ClearableContainerTest<Con extends ClearableContainer<Con>> extends ContainerTest<Con>
```

Verifica `Clear()`, lo svuotamento di un contenitore.

#### 5.3.1 `TestClear`

**Firma** — `default void TestClear()`

**Cosa verifica** — Chiama `Clear()` e verifica che il contenitore sia vuoto sia con `IsEmpty()` sia con `Size().IsZero()`.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 8 famiglie** in cui è applicabile (Vector, DynVector, List, SortedChain, Set, OrderedSet, Stack, Queue). Chiamato una volta nel test `NonEmpty` di tutte e 8 le famiglie (quindi per tutte le 16 classi), sempre alla fine dello scenario, su un contenitore popolato, seguito da un `TestSize(0, false)` (o da `TestHeadNDequeue`/`TestTopNPop` con `null` per code e pile).

*Chiamate nei test:*

- `XVectorITest` (eseguito da `VectorITest`, `CircularVectorITest`): `NonEmpty` ×1
- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `NonEmpty` ×1
- `XListITest` (eseguito da `VListITest`, `LLListITest`): `NonEmpty` ×1
- `XSortedChainITest` (eseguito da `VSortedChainITest`, `LLSortedChainITest`): `NonEmpty` ×1
- `WSetITest` (eseguito da `VSetITest`, `LLSetITest`): `NonEmpty` ×1
- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `NonEmpty` ×1
- `WStackITest` (eseguito da `VStackITest`, `LLStackITest`): `NonEmpty` ×1
- `WQueueITest` (eseguito da `VQueueITest`, `LLQueueITest`): `NonEmpty` ×1

**Flag e casi non coperti**

- Non ha flag.
- Non è mai invocato su un contenitore **già vuoto** né seguito da un nuovo inserimento per verificare che il contenitore sia riutilizzabile.
- Per i vettori non controlla la capacità residua dopo `Clear()`.

#### 5.3.2 `TestDoubleClear`

**Firma** — `default void TestDoubleClear()`

**Cosa verifica** — Esegue `Clear()` **due volte di fila** e dopo la seconda verifica che il contenitore sia vuoto (`IsEmpty()` e `Size().IsZero()`). Controlla l'idempotenza di `Clear()`: svuotare un contenitore già vuoto non deve lanciare eccezioni né corrompere lo stato (tipico problema con puntatori `head/tail` nelle liste concatenate).

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain, Set, OrderedSet, Stack, Queue.

**Come usarlo in modo completo** *(opzionale)*

```java
// in un @Nested, per esempio nello scenario NonEmpty:
NewNonEmptyContainer();
TestDoubleClear();     // Clear() x2 e verifica dello stato vuoto
```

**Flag e casi non coperti**

- Non ha flag.
- Mai usato: l'idempotenza di `Clear()` non è oggi verificata da nessuno `simpletest`.

### 5.4 `InsertableContainerTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.base` |
| **Classe** | `InsertableContainerTest` — interfaccia (metodi `default`) |
| **Estende** | `ContainerTest` |
| **Estesa/composta da** | `QueueTest`, `StackTest`, `CollectionTest`, `InsertableAtSequenceTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.base.InsertableContainer` |
| **Famiglie concrete che la includono** | DynVector, List, SortedChain, Set, OrderedSet, Stack, Queue |
| **Metodi di test propri** | 3 (✅ 0 · 🟡 1 · ❌ 2) |

```java
public interface InsertableContainerTest<Data, Con extends InsertableContainer<Con,Data>> extends ContainerTest<Con>
```

Verifica l'inserimento di un dato (`Insert`) e quello «di massa» da un altro contenitore (`AllInserted`, `SomeInserted`).

#### 5.4.1 `TestInsert`

**Firma** — `default void TestInsert(Data element, boolean shouldWork)`

**Cosa verifica** — Memorizza la size iniziale, chiama `Insert(element)` e controlla il valore di ritorno e la size:
- `shouldWork == true`: `Insert` deve restituire `true` e la size deve aumentare **esattamente di 1**;
- `shouldWork == false`: `Insert` deve restituire `false` e la size deve restare **invariata**.

Il ramo `false` ha senso solo per contenitori che possono rifiutare un inserimento, cioè gli insiemi (`WSet`, `WOrderedSet`) che non accettano duplicati.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 6 famiglia/e su 7 applicabili (stack, queue, sortedchain, list, orderedset, set) e **mai** in: dynvector.

*Chiamate nei test:*

- `XListITest` (eseguito da `VListITest`, `LLListITest`): `NewNonEmptyContainer` ×3 — argomenti: `(0L, true)`, `(5L, true)`
- `XSortedChainITest` (eseguito da `VSortedChainITest`, `LLSortedChainITest`): `NewNonEmptyContainer` ×9, `NonEmpty` ×1 — argomenti: `(4L, true)`, `(0L, true)`, `(5L, true)`, `(9L, true)`, `(2L, true)`, `(1L, true)`, `(3L, true)`
- `WSetITest` (eseguito da `VSetITest`, `LLSetITest`): `NewNonEmptyContainer` ×8, `NonEmpty` ×10 — argomenti: `(4L, true)`, `(0L, true)`, `(4L, false)`, `(3L, true)`, `(1L, true)`, `(3L, false)`, `(2L, true)`, `(0L, false)` … (+3)
- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `NewNonEmptyContainer` ×8, `NonEmpty` ×4 — argomenti: `(4L, true)`, `(0L, true)`, `(4L, false)`, `(3L, true)`, `(1L, true)`, `(3L, false)`, `(2L, true)`, `(0L, false)` … (+3)
- `WStackITest` (eseguito da `VStackITest`, `LLStackITest`): `NewNonEmptyContainer` ×3 — argomenti: `(4L, true)`, `(3L, true)`, `(2L, true)`
- `WQueueITest` (eseguito da `VQueueITest`, `LLQueueITest`): `NewNonEmptyContainer` ×2 — argomenti: `(0L, true)`, `(1L, true)`

**Come usarlo in modo completo** *(opzionale)*

```java
// DynVector: inserimento in coda come InsertableContainer
NewNonEmptyContainer();
TestInsert(7L, true);
```

**Flag e casi non coperti**

- `shouldWork = false` è usato solo con i set (inserimento di un duplicato). Per pile, code, liste e catene ordinate `Insert` non fallisce mai, e il ramo non è esercitato.
- Non verifica **dove** viene inserito l'elemento (in coda per le liste, ordinato per le catene, in cima per lo stack): lo si deduce solo dai test successivi (`TestTopNPop`, `TestGetAt`, ...).
- Non verifica l'inserimento di `null`.

#### 5.4.2 `TestAllInserted`

**Firma** — `default void TestAllInserted(TraversableContainer<?, Data> otherContainer, boolean shouldWork)`

**Cosa verifica** — Chiama `AllInserted(otherContainer)`, che inserisce nel contenitore corrente tutti gli elementi di `otherContainer` e restituisce `true` solo se **tutti** sono stati inseriti.
- `shouldWork == true`: il risultato deve essere `true` e la size deve essere **strettamente maggiore** di quella iniziale;
- `shouldWork == false`: il risultato deve essere `false` e la size deve essere minore di `initialSize + other.Size()` (cioè *non* tutti gli elementi sono entrati; sono ammessi inserimenti parziali).

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: DynVector, List, SortedChain, Set, OrderedSet, Stack, Queue.

**Come usarlo in modo completo** *(opzionale)*

```java
// famiglia Set: Set<?, Long> other = GetNewEmptyContainer();
Set<?, Long> other = GetNewEmptyContainer();
other.Insert(10L); other.Insert(11L);
TestAllInserted(other, true);      // tutti nuovi -> true
other.Insert(10L);                 // (gia' presente nel set)
TestAllInserted(other, false);     // almeno un duplicato -> false
```

**Flag e casi non coperti**

- Con `otherContainer` vuoto il ramo `true` **fallirebbe** (`AllInserted` è vero per vacuità ma la size non cresce).
- Il messaggio d'errore del ramo `false` dice «Size should not change», ma l'asserzione controlla `<` e non `==`: è una verifica più debole di quanto dichiarato.
- Non controlla che la size cresca esattamente di `other.Size()`.

#### 5.4.3 `TestSomeInserted`

**Firma** — `default void TestSomeInserted(TraversableContainer<?, Data> otherContainer, boolean shouldWork)`

**Cosa verifica** — Chiama `SomeInserted(otherContainer)`, che inserisce gli elementi dell'altro contenitore e restituisce `true` se **almeno uno** è stato inserito.
- `shouldWork == true`: risultato `true` e size strettamente maggiore di quella iniziale;
- `shouldWork == false`: risultato `false` e size **invariata** (nessun elemento è entrato).

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: DynVector, List, SortedChain, Set, OrderedSet, Stack, Queue.

**Come usarlo in modo completo** *(opzionale)*

```java
Set<?, Long> other = GetNewEmptyContainer();
other.Insert(1L);                  // gia' presente nel set sotto test
TestSomeInserted(other, false);    // nessun inserimento -> false, size invariata
other.Insert(99L);
TestSomeInserted(other, true);     // 99 e' nuovo -> true
```

**Flag e casi non coperti**

- Come `TestAllInserted`, fallisce con un contenitore sorgente vuoto nel ramo `true`.
- Non verifica quanti elementi siano stati effettivamente inseriti, solo che siano aumentati.

### 5.5 `RemovableContainerTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.base` |
| **Classe** | `RemovableContainerTest` — interfaccia (metodi `default`) |
| **Estende** | `ContainerTest` |
| **Estesa/composta da** | `OrderedRemovableContainerTest`, `CollectionTest`, `RemovableAtSequenceTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.base.RemovableContainer` |
| **Famiglie concrete che la includono** | DynVector, List, SortedChain, Set, OrderedSet |
| **Metodi di test propri** | 3 (✅ 0 · 🟡 1 · ❌ 2) |

```java
public interface RemovableContainerTest<Data, Con extends RemovableContainer<Con, Data>> extends ContainerTest<Con>
```

Verifica la rimozione di un dato (`Remove`) e quella «di massa» (`AllRemoved`, `SomeRemoved`).

#### 5.5.1 `TestRemove`

**Firma** — `default void TestRemove(Data element, boolean shouldWork)`

**Cosa verifica** — Chiama `Remove(element)` e controlla ritorno e size:
- `shouldWork == true`: ritorno `true` e size diminuita **di 1** (si assume che venga rimossa una sola occorrenza);
- `shouldWork == false`: ritorno `false` e size invariata (elemento assente).

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 3 famiglia/e su 5 applicabili (sortedchain, list, orderedset) e **mai** in: dynvector, set.

*Chiamate nei test:*

- `XListITest` (eseguito da `VListITest`, `LLListITest`): `Empty` ×1 — argomenti: `(0L, false)`
- `XSortedChainITest` (eseguito da `VSortedChainITest`, `LLSortedChainITest`): `Empty` ×1 — argomenti: `(0L, false)`
- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `NonEmpty` ×2 — argomenti: `(5L, false)`, `(2L, true)`

**Come usarlo in modo completo** *(opzionale)*

```java
// famiglia Set (WSetITest), scenario NonEmpty:
TestRemove(3L, true);      // 3 presente: rimosso
TestRemove(3L, false);     // 3 ormai assente: nessuna modifica
```

**Flag e casi non coperti**

- Per liste e catene ordinate esiste solo il caso `Remove(0L)` su contenitore vuoto con `shouldWork=false`: il ramo `true` (con eventuali duplicati) non è provato.
- Non è mai usato con `WSet` né con `DynVector`.

#### 5.5.2 `TestAllRemoved`

**Firma** — `default void TestAllRemoved(TraversableContainer<?, Data> otherContainer, boolean shouldWork)`

**Cosa verifica** — Chiama `AllRemoved(otherContainer)`, che rimuove dal contenitore corrente gli elementi di `otherContainer` e restituisce `true` solo se **tutti** sono stati rimossi.
- `shouldWork == true`: ritorno `true` e size strettamente minore di quella iniziale;
- `shouldWork == false`: ritorno `false` e size **identica** a quella iniziale (il test pretende quindi che un `AllRemoved` fallito non abbia rimosso nulla).

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: DynVector, List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
Set<?, Long> other = GetNewEmptyContainer();
other.Insert(1L); other.Insert(2L);        // entrambi presenti
TestAllRemoved(other, true);
other.Insert(500L);                        // assente
TestAllRemoved(other, false);
```

**Flag e casi non coperti**

- Asimmetria rispetto a `TestAllInserted`: qui una rimozione parziale con ritorno `false` **fa fallire il test** (la size deve restare invariata), nell'inserimento è ammessa.
- Ramo `true` con contenitore sorgente vuoto: fallisce (size non diminuisce).

#### 5.5.3 `TestSomeRemoved`

**Firma** — `default void TestSomeRemoved(TraversableContainer<?, Data> otherContainer, boolean shouldWork)`

**Cosa verifica** — Chiama `SomeRemoved(otherContainer)` (rimuove gli elementi dell'altro contenitore, ritorna `true` se almeno uno è stato rimosso).
- `shouldWork == true`: ritorno `true` e size strettamente minore;
- `shouldWork == false`: ritorno `false` e size invariata.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: DynVector, List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
Set<?, Long> other = GetNewEmptyContainer();
other.Insert(500L);
TestSomeRemoved(other, false);   // nessun elemento in comune
other.Insert(1L);
TestSomeRemoved(other, true);    // 1 presente: rimosso
```

**Flag e casi non coperti**

- Non verifica quanti elementi siano stati rimossi, solo che la size sia calata.

### 5.6 `MembershipContainerTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.base` |
| **Classe** | `MembershipContainerTest` — interfaccia (metodi `default`) |
| **Estende** | `ContainerTest` |
| **Estesa/composta da** | `TraversableContainerTest`, `OrderedContainerTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.base.MembershipContainer` |
| **Famiglie concrete che la includono** | Vector, DynVector, List, SortedChain, Set, OrderedSet |
| **Metodi di test propri** | 2 (✅ 1 · 🟡 0 · ❌ 1) |

```java
public interface MembershipContainerTest<Data, Con extends MembershipContainer<Con, Data>> extends ContainerTest<Con>
```

Verifica l'appartenenza di un dato al contenitore (`Exists`).

#### 5.6.1 `TestExists`

**Firma** — `default void TestExists(Data element, boolean shouldWork)`

**Cosa verifica** — Chiama `Exists(element)` e asserisce `true` (`shouldWork == true`) oppure `false` (`shouldWork == false`). È il test di appartenenza di base e viene usato come «sonda» dopo quasi ogni modifica per verificare lo stato del contenitore.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 6 famiglie** in cui è applicabile (Vector, DynVector, List, SortedChain, Set, OrderedSet) e per i flag booleani sono esercitati entrambi i valori. È il test più usato dopo `TestInsert` (32 chiamate). Entrambi i valori del flag sono esercitati in tutte e 6 le famiglie in cui l'interfaccia è applicabile (Vector, DynVector, List, SortedChain, Set, OrderedSet).

*Chiamate nei test:*

- `XVectorITest` (eseguito da `VectorITest`, `CircularVectorITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(4L, false)`, `(4L, true)`
- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(4L, false)`, `(4L, true)`
- `XListITest` (eseguito da `VListITest`, `LLListITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(0L, false)`, `(5L, true)`
- `XSortedChainITest` (eseguito da `VSortedChainITest`, `LLSortedChainITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(0L, false)`, `(4L, true)`
- `WSetITest` (eseguito da `VSetITest`, `LLSetITest`): `Empty` ×1, `NonEmpty` ×15 — argomenti: `(0L, false)`, `(1L, true)`, `(2L, true)`, `(3L, true)`, `(5L, false)`, `(5L, true)`, `(1L, false)`, `(3L, false)` … (+2)
- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `Empty` ×1, `NonEmpty` ×7 — argomenti: `(0L, false)`, `(6L, true)`, `(8L, false)`, `(-1L, true)`, `(2L, true)`, `(5L, false)`, `(2L, false)`

**Flag e casi non coperti**

- Non usa `Exists(null)` (vedi `TestExistsNull`).
- Gli elementi cercati sono sempre `Long` piccoli; nessun test su tipi con `equals` personalizzato.

#### 5.6.2 `TestExistsNull`

**Firma** — `default void TestExistsNull(boolean shouldWork)`

**Cosa verifica** — Chiama `Exists(null)` e verifica il risultato atteso. Serve a stabilire il comportamento sui valori `null`: `true` per contenitori che possono ospitare celle `null` (un `Vector` dopo `Realloc` o `Shift*`), `false` per quelli che non le contengono.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
// XVectorITest, dopo aver creato celle null con una Realloc/Shift:
TestRealloc(8L);
TestExistsNull(true);       // le nuove celle sono null
// XListITest / WSetITest:
TestExistsNull(false);
```

**Flag e casi non coperti**

- Mai usato: il comportamento di `Exists(null)` non è coperto.
- Il flag `shouldWork` non è un'operazione che «deve funzionare», ma il risultato atteso.

### 5.7 `TraversableContainerTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.base` |
| **Classe** | `TraversableContainerTest` — interfaccia (metodi `default`) |
| **Estende** | `MembershipContainerTest` |
| **Estesa/composta da** | `IterableContainerTest`, `OrderedTraversableContainerTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.base.TraversableContainer` |
| **Famiglie concrete che la includono** | Vector, DynVector, List, SortedChain, Set, OrderedSet |
| **Metodi di test propri** | 13 (✅ 1 · 🟡 3 · ❌ 9) |

```java
public interface TraversableContainerTest<Data, Con extends TraversableContainer<Con, Data>> extends MembershipContainerTest<Data, Con>
```

Verifica l'attraversamento (`TraverseForward/Backward`), l'accumulazione (`FoldForward/Backward`), `Multiplicity` e `IsEqual`, e offre `TestPrintContent` e `TestAnyNull`. Semantica del corso: `Traverse*` si ferma e restituisce `true` appena un elemento soddisfa il predicato.

#### 5.7.1 `TestTraverseForwardNullPredicate`

**Firma** — `default void TestTraverseForwardNullPredicate()`

**Cosa verifica** — Chiama `TraverseForward(null)` e asserisce che il risultato sia `false`: un predicato nullo deve essere tollerato (nessuna `NullPointerException`) e trattato come «nessun elemento soddisfa il predicato».

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestTraverseForwardNullPredicate();
```

**Flag e casi non coperti**

- Nessun flag. Mai usato.

#### 5.7.2 `TestTraverseBackwardNullPredicate`

**Firma** — `default void TestTraverseBackwardNullPredicate()`

**Cosa verifica** — Come il precedente ma su `TraverseBackward(null)`: deve restituire `false` senza eccezioni.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestTraverseBackwardNullPredicate();
```

**Flag e casi non coperti**

- Nessun flag. Mai usato.

#### 5.7.3 `TestTraverseForward`

**Firma** — `default void TestTraverseForward(Predicate<Data> predicate, boolean expected)`

**Cosa verifica** — Esegue `TraverseForward(predicate)` e confronta il risultato con `expected`. Per la semantica del corso `TraverseForward` scorre da sinistra a destra e **termina anticipatamente** restituendo `true` se trova un elemento che soddisfa il predicato; altrimenti restituisce `false`. Il test serve quindi a verificare sia l'esito della ricerca sia (indirettamente) lo short-circuit.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
// su [4,3,2,0,1] (contenuto di XVectorITest dopo NewNonEmptyContainer)
TestTraverseForward(dat -> dat == 2L, true);
TestTraverseForward(dat -> dat > 100L, false);
```

**Flag e casi non coperti**

- `expected` è il risultato atteso, non un flag operativo: entrambi i valori andrebbero provati.
- Non verifica l'**ordine** di visita né che la visita si fermi al primo elemento (servirebbe un predicato con effetti collaterali, come fa `TestPrintContent`).

#### 5.7.4 `TestTraverseBackward`

**Firma** — `default void TestTraverseBackward(Predicate<Data> predicate, boolean expected)`

**Cosa verifica** — Come `TestTraverseForward` ma chiama `TraverseBackward(predicate)`: scorre dalla fine all'inizio e restituisce `true` appena un elemento soddisfa il predicato.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
TestTraverseBackward(dat -> dat == 4L, true);
TestTraverseBackward(dat -> dat < 0L, false);
```

**Flag e casi non coperti**

- Mai usato: la visita all'indietro è verificata solo indirettamente da `TestFoldBackward`.

#### 5.7.5 `TestFoldForwardNullAccumulator`

**Firma** — `default <Acc> void TestFoldForwardNullAccumulator(Acc initial)`

**Cosa verifica** — Chiama `FoldForward(null, initial)` e verifica che il risultato sia uguale a `initial`: un accumulatore nullo deve essere ignorato e il valore iniziale restituito intatto.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestFoldForwardNullAccumulator(0L);
```

**Flag e casi non coperti**

- Il tipo `Acc` è generico (`<Acc>`): si può provare anche con tipi diversi dal dato (es. `String`). Mai usato.

#### 5.7.6 `TestFoldBackwardNullAccumulator`

**Firma** — `default <Acc> void TestFoldBackwardNullAccumulator(Acc initial)`

**Cosa verifica** — Come il precedente per `FoldBackward(null, initial)`: deve restituire `initial`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestFoldBackwardNullAccumulator(0L);
```

**Flag e casi non coperti**

- Mai usato.

#### 5.7.7 `TestFoldForward`

**Firma** — `default <Acc> void TestFoldForward(Accumulator<Data, Acc> accumulator, Acc initial, Acc expected)`

**Cosa verifica** — Calcola `FoldForward(accumulator, initial)` e lo confronta con `expected`. `FoldForward` applica l'accumulatore a tutti i dati da sinistra a destra partendo da `initial` (`acc = Apply(dat, acc)`). Il metodo è generico nel tipo `Acc`, che può differire dal tipo del dato.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 5 famiglia/e su 6 applicabili (sortedchain, list, orderedset, dynvector, vector) e **mai** in: set.

*Chiamate nei test:*

- `XVectorITest` (eseguito da `VectorITest`, `CircularVectorITest`): `NonEmpty` ×4 — argomenti: `((dat, acc) -> acc + dat, 0L, 14L)`, `((dat, acc) -> acc * dat, 1L, 0L)`, `((dat, acc) -> acc * dat, 1L, 120L)`, `((dat, acc) -> acc * dat, 1L, 15L)`
- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `NonEmpty` ×4 — argomenti: `((dat, acc) -> acc + dat, 0L, 14L)`, `((dat, acc) -> acc * dat, 1L, 0L)`, `((dat, acc) -> acc * dat, 1L, 120L)`, `((dat, acc) -> acc * dat, 1L, 15L)`
- `XListITest` (eseguito da `VListITest`, `LLListITest`): `NonEmpty` ×3 — argomenti: `((dat, acc) -> acc + dat, 0L, 32L)`, `((dat, acc) -> acc + dat, 0L, 30L)`, `((dat, acc) -> acc + dat, 0L, 24L)`
- `XSortedChainITest` (eseguito da `VSortedChainITest`, `LLSortedChainITest`): `NonEmpty` ×3 — argomenti: `((dat, acc) -> acc + dat, 0L, 27L)`, `((dat, acc) -> acc + dat, 0L, 18L)`
- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `NonEmpty` ×1 — argomenti: `((dat, acc) -> acc + dat, 0L, 2L)`

**Come usarlo in modo completo** *(opzionale)*

```java
// ordine-sensibile: su [4,3,2,0,1] forward dà 43201, backward 10234
TestFoldForward((dat, acc) -> acc * 10 + dat, 0L, 43201L);
```

**Flag e casi non coperti**

- Nelle chiamate esistenti l'accumulatore è **sempre commutativo** (somma o prodotto di `Long`): l'**ordine** di visita non è realmente verificato.
- Mai usato con `Acc` diverso dal dato né con `WSet`.

#### 5.7.8 `TestFoldBackward`

**Firma** — `default <Acc> void TestFoldBackward(Accumulator<Data, Acc> accumulator, Acc initial, Acc expected)`

**Cosa verifica** — Come `TestFoldForward` ma con `FoldBackward`: applica l'accumulatore dall'ultimo al primo elemento e confronta con `expected`.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 5 famiglia/e su 6 applicabili (sortedchain, list, orderedset, dynvector, vector) e **mai** in: set.

*Chiamate nei test:*

- `XVectorITest` (eseguito da `VectorITest`, `CircularVectorITest`): `Empty` ×1 — argomenti: `((dat, acc) -> acc + dat, 0L, 0L)`
- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `Empty` ×1 — argomenti: `((dat, acc) -> acc + dat, 0L, 0L)`
- `XListITest` (eseguito da `VListITest`, `LLListITest`): `Empty` ×1, `NonEmpty` ×4 — argomenti: `((dat, acc) -> acc + dat, 0L, 0L)`, `((dat, acc) -> acc + dat, 0L, 32L)`, `((dat, acc) -> acc + dat, 0L, 24L)`, `((dat, acc) -> acc + dat, 0L, 29L)`, `((dat, acc) -> acc + dat, 0L, 34L)`
- `XSortedChainITest` (eseguito da `VSortedChainITest`, `LLSortedChainITest`): `Empty` ×1, `NonEmpty` ×3 — argomenti: `((dat, acc) -> acc + dat, 0L, 0L)`, `((dat, acc) -> acc + dat, 0L, 27L)`, `((dat, acc) -> acc + dat, 0L, 13L)`, `((dat, acc) -> acc + dat, 0L, 16L)`
- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `NonEmpty` ×1 — argomenti: `((dat, acc) -> acc + dat, 0L, 2L)`

**Come usarlo in modo completo** *(opzionale)*

```java
// su [4,3,2,0,1]:
TestFoldBackward((dat, acc) -> acc * 10 + dat, 0L, 10234L);
```

**Flag e casi non coperti**

- Nei Vector/DynVector è invocato solo su contenitore **vuoto** (`expected = 0`).
- Accumulatori sempre commutativi (somma): l'ordine all'indietro non è provato.

#### 5.7.9 `TestMultiplicity`

**Firma** — `default void TestMultiplicity(Data element, long expected)`

**Cosa verifica** — Chiama `Multiplicity(element)`, che restituisce il numero di occorrenze del dato nel contenitore, e confronta `result.ToLong()` con `expected`. Serve a verificare sia gli elementi assenti (0) sia i duplicati nei contenitori con ripetizioni (liste, catene) sia l'unicità nei set (al più 1).

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
// XSortedChainITest, dopo NewNonEmptyContainer() (contiene 0,0,1,1,5,5 duplicati):
TestMultiplicity(5L, 2L);
TestMultiplicity(7L, 0L);
```

**Flag e casi non coperti**

- Mai usato. Quindi non è coperto neppure il comportamento con duplicati.

#### 5.7.10 `TestIsEqualSelf`

**Firma** — `default void TestIsEqualSelf()`

**Cosa verifica** — Verifica che `ThisContainer().IsEqual(ThisContainer())` sia `true`: un contenitore deve essere uguale a se stesso (riflessività). Intercetta implementazioni che, per esempio, svuotano o modificano l'altro contenitore mentre lo scorrono.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestIsEqualSelf();
```

**Flag e casi non coperti**

- Nessun flag. Mai usato.

#### 5.7.11 `TestIsEqual`

**Firma** — `default void TestIsEqual(TraversableContainer<?, Data> otherContainer, boolean shouldWork)`

**Cosa verifica** — Chiama `IsEqual(otherContainer)` con un qualunque `TraversableContainer<?, Data>`. Per la semantica del corso due contenitori sono uguali se contengono **gli stessi dati con la stessa molteplicità**. Con `shouldWork == true` asserisce `true`, altrimenti `false`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
Con other = GetNewEmptyContainer();  // stesso tipo del contenitore sotto test
// popolo 'other' con gli stessi elementi ...
TestIsEqual(other, true);
// ... ne modifico uno ...
TestIsEqual(other, false);
```

**Flag e casi non coperti**

- Non usato; neppure i due overload specializzati (`SequenceTest.TestIsEqual(Sequence, boolean)` e `SetTest.TestIsEqual(Set, boolean)`) sono mai chiamati.
- Nessun test sull'uguaglianza tra contenitori di **tipo diverso** (es. `Vector` contro `LLList`).

#### 5.7.12 `TestAnyNull`

**Firma** — `default void TestAnyNull(boolean expected)`

**Cosa verifica** — Esegue `TraverseForward(dat -> dat == null)` e verifica se il contenitore contiene almeno un `null`: `expected == true` asserisce che ne contenga, `expected == false` che non ne contenga.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 1 famiglia/e su 6 applicabili (set) e **mai** in: vector, dynvector, list, sortedchain, orderedset; valori di flag **mai usati**: `expected` = true. Chiamato una sola volta in `WSetITest.NonEmpty` con `expected = false`, per assicurarsi che dopo le operazioni insiemistiche il set non contenga `null`.

*Chiamate nei test:*

- `WSetITest` (eseguito da `VSetITest`, `LLSetITest`): `NonEmpty` ×1 — argomenti: `(false)`

**Come usarlo in modo completo** *(opzionale)*

```java
// XVectorITest, dopo una Realloc che crea celle nuove:
TestRealloc(8L);
TestAnyNull(true);    // le celle aggiunte sono null
```

**Flag e casi non coperti**

- **Valore `expected = true` mai usato.**
- Non è mai usato per Vector, DynVector, List, SortedChain e OrderedSet (dove i `null` dovrebbero essere esclusi).

#### 5.7.13 `TestPrintContent`

**Firma** — `default void TestPrintContent(String str)`

**Cosa verifica** — Stampa su `System.out` il contenuto del contenitore: scorre con `TraverseForward` e, con un predicato che stampa ogni dato seguito da uno spazio e restituisce **sempre `false`**, impone che la visita arrivi in fondo (nessun *short-circuit*) e che `TraverseForward` ritorni `false`. L'etichetta `str` compare nel nome del test stampato (`PrintContent <str>`). È un test diagnostico: serve a vedere lo stato del contenitore nell'output di JUnit, e come effetto secondario controlla che la visita completa funzioni.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 6 famiglie** in cui è applicabile (Vector, DynVector, List, SortedChain, Set, OrderedSet). Chiamato in tutte e 6 le famiglie applicabili: nelle `NewNonEmptyContainer` (con etichetta «Initial ...») e dopo molte modifiche nei test `NonEmpty`/`Empty` (32 chiamate in totale, di cui molte nei Vector).

*Chiamate nei test:*

- `XVectorITest` (eseguito da `VectorITest`, `CircularVectorITest`): `NewNonEmptyContainer` ×1, `Empty` ×1, `NonEmpty` ×7 — argomenti: `("Initial Static Vector")`, `("")`
- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `NewNonEmptyContainer` ×1, `Empty` ×1, `NonEmpty` ×9 — argomenti: `("Initial Dynamic Vector")`, `("")`
- `XListITest` (eseguito da `VListITest`, `LLListITest`): `NewNonEmptyContainer` ×1, `Empty` ×1, `NonEmpty` ×2 — argomenti: `("Initial List")`, `("")`
- `XSortedChainITest` (eseguito da `VSortedChainITest`, `LLSortedChainITest`): `NewNonEmptyContainer` ×1, `Empty` ×1, `NonEmpty` ×2 — argomenti: `("Initial Sorted Chain")`, `("")`
- `WSetITest` (eseguito da `VSetITest`, `LLSetITest`): `NewNonEmptyContainer` ×1, `NonEmpty` ×1 — argomenti: `("Initial Set")`, `("")`
- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `NewNonEmptyContainer` ×1, `NonEmpty` ×1 — argomenti: `("Initial Ordered Set")`, `("")`

**Flag e casi non coperti**

- Il parametro `str` non è un flag: è solo l'etichetta stampata.
- **Non verifica quali elementi siano stati visitati** né il loro ordine: asserisce solo `false`. Un `TraverseForward` che non visita nulla passerebbe comunque.

### 5.8 `IterableContainerTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.base` |
| **Classe** | `IterableContainerTest` — interfaccia (metodi `default`) |
| **Estende** | `TraversableContainerTest` |
| **Estesa/composta da** | `MutableIterableContainerTest`, `OrderedIterableContainerTest`, `CollectionTest`, `SequenceTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.base.IterableContainer` |
| **Famiglie concrete che la includono** | Vector, DynVector, List, SortedChain, Set, OrderedSet |
| **Metodi di test propri** | 4 (✅ 0 · 🟡 0 · ❌ 4) |

```java
public interface IterableContainerTest<Data, Con extends IterableContainer<Con, Data>> extends TraversableContainerTest<Data, Con>
```

Verifica gli iteratori (`FIterator`, `BIterator`) e l'iterazione completa in avanti e indietro.

#### 5.8.1 `TestFIterator`

**Firma** — `default void TestFIterator()`

**Cosa verifica** — Chiama `FIterator()` e verifica che l'iteratore in avanti restituito non sia `null`. È un test di sola esistenza.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestFIterator();
```

**Flag e casi non coperti**

- Nessun flag. Mai usato.

#### 5.8.2 `TestBIterator`

**Firma** — `default void TestBIterator()`

**Cosa verifica** — Chiama `BIterator()` e verifica che l'iteratore all'indietro non sia `null`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestBIterator();
```

**Flag e casi non coperti**

- Nessun flag. Mai usato.
- Nel messaggio d'errore compare per refuso «FIterator should return a non null BackwardIterator».

#### 5.8.3 `TestForwardIteration`

**Firma** — `default void TestForwardIteration(boolean canBeNull, boolean edgeCase)`

**Cosa verifica** — Percorre il contenitore con `FIterator()`.
- `edgeCase == true`: asserisce che l'iteratore **non sia valido** già all'inizio (contenitore vuoto);
- `edgeCase == false`: conta gli elementi iterando con `IsValid()`/`Next()` e, se `canBeNull == false`, verifica che nessun `GetCurrent()` sia `null`; alla fine il conteggio deve coincidere con `Size()`.

Il flag `canBeNull` indica se sono ammessi valori `null` tra gli elementi (vero per i vettori con celle vuote).

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
NewEmptyContainer();
TestForwardIteration(false, true);     // vuoto: iteratore non valido
NewNonEmptyContainer();
TestForwardIteration(false, false);    // conta e confronta con Size()
// vettore con celle null: TestForwardIteration(true, false);
```

**Flag e casi non coperti**

- Mai usato: entrambi i flag (`canBeNull`, `edgeCase`) non sono esercitati in nessun valore.
- Con `edgeCase = true` non controlla che il contenitore sia davvero vuoto (si limita a verificare l'iteratore).

#### 5.8.4 `TestBackwardIteration`

**Firma** — `default void TestBackwardIteration(boolean canBeNull, boolean edgeCase)`

**Cosa verifica** — Come `TestForwardIteration` ma usa `BIterator()` e `Prev()`: con `edgeCase == true` l'iteratore non deve essere valido; altrimenti conta gli elementi andando all'indietro (eventualmente verificando che non siano `null`) e confronta il conteggio con `Size()`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
NewEmptyContainer();
TestBackwardIteration(false, true);
NewNonEmptyContainer();
TestBackwardIteration(false, false);
```

**Flag e casi non coperti**

- Mai usato.
- Il messaggio finale dice «forwards» per refuso (la verifica è comunque all'indietro).

### 5.9 `MutableIterableContainerTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.base` |
| **Classe** | `MutableIterableContainerTest` — interfaccia (metodi `default`) |
| **Estende** | `IterableContainerTest` |
| **Estesa/composta da** | `MutableSequenceTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.base.MutableIterableContainer` |
| **Famiglie concrete che la includono** | Vector, DynVector, List |
| **Metodi di test propri** | 2 (✅ 0 · 🟡 0 · ❌ 2) |

```java
public interface MutableIterableContainerTest<Data, Con extends MutableIterableContainer<Con, Data>> extends IterableContainerTest<Data, Con>
```

Verifica la modifica dei dati tramite iteratore mutabile (`SetCurrent`).

#### 5.9.1 `TestSetCurrentForward`

**Firma** — `default void TestSetCurrentForward(long steps, Data oldElement, Data newElement, boolean edgeCase)`

**Cosa verifica** — Prende `FIterator()` (un `MutableForwardIterator`) e:
- `edgeCase == true`: asserisce che l'iteratore non sia valido (contenitore vuoto);
- `edgeCase == false`: verifica che l'iteratore sia valido, avanza di `steps` posizioni con `Next(steps)`, rilegge `GetCurrent()` (che deve valere `oldElement`), esegue `SetCurrent(newElement)` e verifica che `GetCurrent()` restituisca `newElement`.

Il test chiama `Next(long)`: l'iteratore deve esporre l'overload con `long` (nel diagramma `Next: Nat/long`).

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List.

**Come usarlo in modo completo** *(opzionale)*

```java
// XVectorITest dopo NewNonEmptyContainer(): contenuto [4,3,2,0,1]
TestSetCurrentForward(2, 2L, 9L, false);   // 3° elemento: 2 -> 9
// su contenitore vuoto:
NewEmptyContainer();
TestSetCurrentForward(0, null, null, true);
```

**Flag e casi non coperti**

- Mai usato (né `edgeCase` true né false).
- L'asserzione su `oldElement` avviene **dopo** `SetCurrent`: se fallisce, il contenitore è già stato modificato.
- Non verifica che la modifica sia visibile anche tramite `GetAt` o `FoldForward`.

#### 5.9.2 `TestSetCurrentBackward`

**Firma** — `default void TestSetCurrentBackward(long steps, Data oldElement, Data newElement, boolean edgeCase)`

**Cosa verifica** — Versione all'indietro: prende `BIterator()` (parte dall'ultimo elemento), avanza all'indietro di `steps` con `Prev(steps)`, controlla `oldElement`, esegue `SetCurrent(newElement)` e ricontrolla `GetCurrent()`. Con `edgeCase == true` verifica invece che l'iteratore non sia valido (vuoto).

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List.

**Come usarlo in modo completo** *(opzionale)*

```java
// su [4,3,2,0,1]: partendo dall'ultimo (1), Prev(1) arriva a 0
TestSetCurrentBackward(1, 0L, 7L, false);
```

**Flag e casi non coperti**

- Mai usato. Stessi limiti di `TestSetCurrentForward`.

### 5.10 `ReallocableContainerTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.base` |
| **Classe** | `ReallocableContainerTest` — interfaccia (metodi `default`) |
| **Estende** | `ClearableContainerTest` |
| **Estesa/composta da** | `ResizableContainerTest`, `VectorTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.base.ReallocableContainer` |
| **Famiglie concrete che la includono** | Vector, DynVector |
| **Metodi di test propri** | 5 (✅ 1 · 🟡 0 · ❌ 4) |

```java
public interface ReallocableContainerTest<Con extends ReallocableContainer<Con>> extends ClearableContainerTest<Con>
```

Verifica la gestione della capacità: `Realloc`, `Capacity`, `Grow`, `Shrink` (fattori `GROW_FACTOR` e `SHRINK_FACTOR`, entrambi 2.0).

#### 5.10.1 `TestRealloc`

**Firma** — `default void TestRealloc(long newSize)`

**Cosa verifica** — Chiama `Realloc(Natural.Of(newSize))` e verifica che la size sia **minore o uguale** a `newSize` (la size è coerente con la nuova dimensione richiesta). Per un `Vector` statico la size coincide con la dimensione dell'array, quindi la `Realloc` fa crescere o decrescere anche la size.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 2 famiglie** in cui è applicabile (Vector, DynVector). Chiamato in `XVectorITest` (valori 1, 5, 2, 4) e in `XDynVectorITest` (2, 4), cioè in entrambe le famiglie applicabili; viene usato sia per creare il vettore di partenza sia per rimpicciolirlo (2) e riallargarlo (4).

*Chiamate nei test:*

- `XVectorITest` (eseguito da `VectorITest`, `CircularVectorITest`): `NewNonEmptyContainer` ×2, `NonEmpty` ×2 — argomenti: `(1L)`, `(5L)`, `(2L)`, `(4L)`
- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `NonEmpty` ×2 — argomenti: `(2L)`, `(4L)`

**Flag e casi non coperti**

- Nessun flag.
- L'asserzione `size <= newSize` è debole: non controlla che gli elementi già presenti vengano **conservati** (la `TestFoldForward` successiva lo fa solo indirettamente) né che le nuove celle siano `null`.
- Mai provato `Realloc(0)`.

#### 5.10.2 `TestCapacity`

**Firma** — `default void TestCapacity()`

**Cosa verifica** — Legge `Capacity()` e verifica che non sia `null` e che sia **maggiore o uguale alla size** (non si può avere più elementi della capacità).

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestCapacity();       // famiglie Vector / DynVector
```

**Flag e casi non coperti**

- Nessun flag. Mai usato: la capacità non è mai ispezionata dai `simpletest`.

#### 5.10.3 `TestGrow`

**Firma** — `default void TestGrow()`

**Cosa verifica** — Chiama `Grow()` e verifica che la capacità diventi almeno `initialSize * GROW_FACTOR` (`GROW_FACTOR` vale 2.0 in `ReallocableContainer`). Nel diagramma `Grow()` porta la dimensione a `(size + 1) * GROW_FACTOR`: l'asserzione è quindi un limite inferiore più debole.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestGrow();
```

**Flag e casi non coperti**

- Nessun flag. Mai usato.
- Il messaggio d'errore parla di «initial size plus one» ma la formula non somma 1.
- Non verifica che la size e i dati restino invariati dopo `Grow`.

#### 5.10.4 `TestGrowWithNumber`

**Firma** — `default void TestGrowWithNumber(long number)`

**Cosa verifica** — Chiama `Grow(Natural.Of(number))` e verifica che la capacità sia almeno `(initialSize + number) * GROW_FACTOR`, che è la regola dichiarata nel diagramma del corso.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestGrowWithNumber(3L);
```

**Flag e casi non coperti**

- Mai usato. Non verifica la conservazione del contenuto.

#### 5.10.5 `TestShrink`

**Firma** — `default void TestShrink()`

**Cosa verifica** — Chiama `Shrink()` e asserisce che la capacità finale sia **minore o uguale a `initialCapacity / SHRINK_FACTOR`** (dimezzamento con il fattore 2.0). È un'asserzione incondizionata: va invocata solo quando il contenitore ha spazio libero sufficiente.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestGrow();            // creo spazio libero
TestShrink();          // la capacita' deve scendere almeno alla meta'
```

**Flag e casi non coperti**

- Nessun flag. Mai usato.
- Il messaggio parla di «should not increase» ma l'asserzione richiede un dimezzamento effettivo.

### 5.11 `ResizableContainerTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.base` |
| **Classe** | `ResizableContainerTest` — interfaccia (metodi `default`) |
| **Estende** | `ReallocableContainerTest` |
| **Estesa/composta da** | `DynVectorTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.base.ResizableContainer` |
| **Famiglie concrete che la includono** | DynVector |
| **Metodi di test propri** | 4 (✅ 1 · 🟡 0 · ❌ 3) |

```java
public interface ResizableContainerTest<Con extends ResizableContainer<Con>> extends ReallocableContainerTest<Con>
```

Verifica `Expand` e `Reduce`, che cambiano la **size** adattando la capacità (soglia `THRESHOLD_FACTOR`).

#### 5.11.1 `TestExpand`

**Firma** — `default void TestExpand()`

**Cosa verifica** — Chiama `Expand()` (aumenta la **size** di 1, ridimensionando se serve) e verifica che la size sia cresciuta di 1. Poi controlla la capacità: se `initialSize + 1 < initialCapacity` deve restare invariata, altrimenti deve **aumentare strettamente**. Di conseguenza il contenitore deve riallocarsi non solo quando sfora la capacità, ma anche quando la riempie esattamente.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: DynVector.

**Come usarlo in modo completo** *(opzionale)*

```java
// DynVector
NewNonEmptyContainer();
TestExpand();
```

**Flag e casi non coperti**

- Nessun flag. Mai usato (si usa solo la variante con numero).

#### 5.11.2 `TestExpandWithNumber`

**Firma** — `default void TestExpandWithNumber(long number)`

**Cosa verifica** — Chiama `Expand(Natural.Of(number))`: la size deve aumentare esattamente di `number`; la capacità resta invariata se `initialSize + number < initialCapacity`, altrimenti deve aumentare strettamente.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 1 famiglie** in cui è applicabile (DynVector). Chiamato due volte (con 1 e con 4) nella `NewNonEmptyContainer` di `XDynVectorITest` per costruire il vettore di 5 elementi a partire dal vuoto. Il ramo «capacità invariata» dipende dalla capacità iniziale scelta dall'implementazione e non può essere stabilito senza eseguire il codice.

*Chiamate nei test:*

- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `NewNonEmptyContainer` ×2 — argomenti: `(1L)`, `(4L)`

**Flag e casi non coperti**

- Nessun flag.
- Mai usato `Expand` con `number = 0` o con numeri molto grandi (overflow della capacità).

#### 5.11.3 `TestReduce`

**Firma** — `default void TestReduce()`

**Cosa verifica** — Chiama `Reduce()` (diminuisce la size di 1) e verifica che la size cali di 1. Per la capacità: se `THRESHOLD_FACTOR * SHRINK_FACTOR * (initialSize - 1) > initialCapacity` deve restare invariata, altrimenti deve **diminuire strettamente** (con i valori predefiniti 2.0 e 2.0, si riduce quando la size diventa al più un quarto della capacità).

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: DynVector.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestReduce();
```

**Flag e casi non coperti**

- Nessun flag. Mai usato: la riduzione automatica della capacità non è mai verificata.
- Non protegge dal caso di contenitore vuoto (la size diventerebbe negativa).

#### 5.11.4 `TestReduceWithNumber`

**Firma** — `default void TestReduceWithNumber(long number)`

**Cosa verifica** — Come `TestReduce` ma con `Reduce(Natural.Of(number))`: size ridotta esattamente di `number` e capacità che deve scendere solo se `THRESHOLD_FACTOR * SHRINK_FACTOR * (initialSize - number) <= initialCapacity`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: DynVector.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestReduceWithNumber(3L);
```

**Flag e casi non coperti**

- Mai usato. `number` non deve superare la size corrente.

### 5.12 `OrderedContainerTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.base.ordered` |
| **Classe** | `OrderedContainerTest` — interfaccia (metodi `default`) |
| **Estende** | `MembershipContainerTest` |
| **Estesa/composta da** | `OrderedTraversableContainerTest`, `OrderedRemovableContainerTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.base.ordered.OrderedContainer` |
| **Famiglie concrete che la includono** | SortedChain, OrderedSet |
| **Metodi di test propri** | 4 (✅ 1 · 🟡 3 · ❌ 0) |

```java
public interface OrderedContainerTest<Data extends Comparable<? super Data>, Con extends OrderedContainer<Con, Data>> extends MembershipContainerTest<Data, Con>
```

Verifica le operazioni di un contenitore ordinato: `Min`, `Max`, `Predecessor`, `Successor`. Richiede `Data extends Comparable`.

#### 5.12.1 `TestMin`

**Firma** — `default void TestMin(Data expectedElement)`

**Cosa verifica** — Chiama `Min()` e verifica che restituisca `expectedElement` (il minimo secondo l'ordine naturale `Comparable`). Su un contenitore vuoto i test attendono `null`, quindi `Min()` non deve lanciare eccezioni.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 1 famiglia/e su 2 applicabili (orderedset) e **mai** in: sortedchain. Usato in `WOrderedSetITest` (vuoto: `null`; non vuoto: `0L` e dopo le modifiche `-1L`). **Mai usato nella catena ordinata** (`XSortedChainITest`), che pure implementa `OrderedContainer`.

*Chiamate nei test:*

- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `Empty` ×1, `NonEmpty` ×2 — argomenti: `(null)`, `(0L)`, `(-1L)`

**Come usarlo in modo completo** *(opzionale)*

```java
// XSortedChainITest, scenario NonEmpty (dopo NewNonEmptyContainer):
TestMin(0L);
// scenario Empty:
TestMin(null);
```

**Flag e casi non coperti**

- Nessun flag.
- Con duplicati (catene) non si verifica quale occorrenza venga considerata.

#### 5.12.2 `TestMax`

**Firma** — `default void TestMax(Data expectedElement)`

**Cosa verifica** — Chiama `Max()` e verifica che restituisca `expectedElement` (massimo; `null` se vuoto).

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 1 famiglia/e su 2 applicabili (orderedset) e **mai** in: sortedchain. Usato in `WOrderedSetITest` (`null` sul vuoto, `4L`, `6L`). Non usato in `XSortedChainITest`.

*Chiamate nei test:*

- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `Empty` ×1, `NonEmpty` ×2 — argomenti: `(null)`, `(4L)`, `(6L)`

**Come usarlo in modo completo** *(opzionale)*

```java
TestMax(9L);      // XSortedChainITest dopo NewNonEmptyContainer()
TestMax(null);    // dopo Clear()
```

**Flag e casi non coperti**

- Nessun flag.

#### 5.12.3 `TestPredecessor`

**Firma** — `default void TestPredecessor(Data element, Data expectedElement)`

**Cosa verifica** — Chiama `Predecessor(element)` e verifica che restituisca `expectedElement`: il **massimo elemento strettamente minore** di `element`. Il dato cercato non deve necessariamente appartenere al contenitore (i test lo chiamano con `5L` quando 5 è assente).

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 1 famiglia/e su 2 applicabili (orderedset) e **mai** in: sortedchain. Usato in `WOrderedSetITest` (`Predecessor(4)=3`, `Predecessor(5)=3`). Non usato nella catena ordinata.

*Chiamate nei test:*

- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `NonEmpty` ×2 — argomenti: `(4L, 3L)`, `(5L, 3L)`

**Come usarlo in modo completo** *(opzionale)*

```java
// XSortedChainITest, contenuto [0,0,1,1,2,4,5,5,9]
TestPredecessor(4L, 2L);
TestPredecessor(0L, null);    // nessun predecessore
```

**Flag e casi non coperti**

- Non è mai provato il caso senza predecessore (`null`).

#### 5.12.4 `TestSuccessor`

**Firma** — `default void TestSuccessor(Data element, Data expectedElement)`

**Cosa verifica** — Chiama `Successor(element)` e verifica che restituisca `expectedElement`: il **minimo elemento strettamente maggiore** di `element` (o `null` se non esiste).

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 2 famiglie** in cui è applicabile (SortedChain, OrderedSet). Usato in entrambe le famiglie applicabili: `WOrderedSetITest` (`Successor(2)=3`, `Successor(4)=6`) e `XSortedChainITest` (`Successor(6)` atteso `null`, cioè il caso «nessun successore»).

*Chiamate nei test:*

- `XSortedChainITest` (eseguito da `VSortedChainITest`, `LLSortedChainITest`): `NonEmpty` ×1 — argomenti: `(6L, null)`
- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `NonEmpty` ×2 — argomenti: `(2L, 3L)`, `(4L, 6L)`

**Flag e casi non coperti**

- Nessun flag.
- Nella catena ordinata è provato solo il caso `null`; nel set solo casi con successore.

### 5.13 `OrderedTraversableContainerTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.base.ordered` |
| **Classe** | `OrderedTraversableContainerTest` — interfaccia (metodi `default`) |
| **Estende** | `OrderedContainerTest`, `TraversableContainerTest` |
| **Estesa/composta da** | `SortedTraversableContainerTest`, `OrderedIterableContainerTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.base.ordered.OrderedTraversableContainer` |
| **Famiglie concrete che la includono** | SortedChain, OrderedSet |
| **Metodi di test propri** | 0 (✅ 0 · 🟡 0 · ❌ 0) |

```java
public interface OrderedTraversableContainerTest<Data extends Comparable<? super Data>, Con extends OrderedTraversableContainer<Con, Data>> extends OrderedContainerTest<Data, Con>, TraversableContainerTest<Data, Con>
```

Interfaccia di **sola composizione**: unisce `OrderedContainerTest` e `TraversableContainerTest`. Nessun metodo proprio.

*Nessun metodo di test proprio.* Eredita da: `OrderedContainerTest`, `MembershipContainerTest`, `ContainerTest`, `TraversableContainerTest`.

### 5.14 `OrderedIterableContainerTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.base.ordered` |
| **Classe** | `OrderedIterableContainerTest` — interfaccia (metodi `default`) |
| **Estende** | `OrderedTraversableContainerTest`, `IterableContainerTest` |
| **Estesa/composta da** | `SortedIterableContainerTest`, `OrderedCollectionTest`, `OrderedSequenceTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.base.ordered.OrderedIterableContainer` |
| **Famiglie concrete che la includono** | SortedChain, OrderedSet |
| **Metodi di test propri** | 0 (✅ 0 · 🟡 0 · ❌ 0) |

```java
public interface OrderedIterableContainerTest<Data extends Comparable<? super Data>, Con extends OrderedIterableContainer<Con, Data>> extends OrderedTraversableContainerTest<Data, Con>, IterableContainerTest<Data, Con>
```

Interfaccia di **sola composizione**: unisce `OrderedTraversableContainerTest` e `IterableContainerTest`. Nessun metodo proprio.

*Nessun metodo di test proprio.* Eredita da: `OrderedContainerTest`, `MembershipContainerTest`, `ContainerTest`, `TraversableContainerTest`, `IterableContainerTest`.

### 5.15 `OrderedRemovableContainerTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.base.ordered` |
| **Classe** | `OrderedRemovableContainerTest` — interfaccia (metodi `default`) |
| **Estende** | `OrderedContainerTest`, `RemovableContainerTest` |
| **Estesa/composta da** | `OrderedCollectionTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.base.ordered.OrderedRemovableContainer` |
| **Famiglie concrete che la includono** | SortedChain, OrderedSet |
| **Metodi di test propri** | 8 (✅ 0 · 🟡 6 · ❌ 2) |

```java
public interface OrderedRemovableContainerTest<Data extends Comparable<? super Data>, Con extends OrderedRemovableContainer<Con, Data>> extends OrderedContainerTest<Data, Con>, RemovableContainerTest<Data, Con>
```

Verifica le rimozioni «ordinate»: `RemoveMin/Max`, `Min/MaxNRemove`, `RemovePredecessor/Successor`, `Predecessor/SuccessorNRemove`. Molte verifiche controllano solo il valore restituito o sono *smoke test* senza asserzioni.

#### 5.15.1 `TestRemoveMin`

**Firma** — `default void TestRemoveMin()`

**Cosa verifica** — Chiama `RemoveMin()`. **Non contiene asserzioni**: è uno *smoke test* che passa se il metodo non lancia eccezioni. L'effetto va verificato con altri test (`TestMin`, `TestSize`).

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 1 famiglia/e su 2 applicabili (orderedset) e **mai** in: sortedchain. Chiamato una volta in `WOrderedSetITest.NonEmpty`, seguito da `TestMinNRemove(1L)` che ne controlla indirettamente l'effetto. Non chiamato in `XSortedChainITest`.

*Chiamate nei test:*

- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `NonEmpty` ×1

**Come usarlo in modo completo** *(opzionale)*

```java
// XSortedChainITest, dopo NewNonEmptyContainer()
TestRemoveMin();
TestMin(0L);       // ricontrollo: i due 0 erano duplicati
TestSize(8, false);
```

**Flag e casi non coperti**

- Nessuna verifica diretta di size o contenuto.

#### 5.15.2 `TestRemoveMax`

**Firma** — `default void TestRemoveMax()`

**Cosa verifica** — Chiama `RemoveMax()` senza asserzioni (smoke test).

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 1 famiglia/e su 2 applicabili (orderedset) e **mai** in: sortedchain. Chiamato una volta in `WOrderedSetITest.NonEmpty`. Non in `XSortedChainITest`.

*Chiamate nei test:*

- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `NonEmpty` ×1

**Come usarlo in modo completo** *(opzionale)*

```java
TestRemoveMax();
TestMax(5L);       // dopo aver rimosso 9 dalla catena
TestSize(8, false);
```

**Flag e casi non coperti**

- Nessuna verifica diretta.

#### 5.15.3 `TestMinNRemove`

**Firma** — `default void TestMinNRemove(Data expectedElement)`

**Cosa verifica** — Chiama `MinNRemove()` e verifica che il valore restituito sia `expectedElement` (minimo che viene rimosso e restituito). **Non controlla la size** né che l'elemento sia davvero sparito.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 1 famiglia/e su 2 applicabili (orderedset) e **mai** in: sortedchain. Usato una volta in `WOrderedSetITest.NonEmpty` (atteso `1L`). Non in `XSortedChainITest`.

*Chiamate nei test:*

- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `NonEmpty` ×1 — argomenti: `(1L)`

**Come usarlo in modo completo** *(opzionale)*

```java
TestMinNRemove(0L);     // catena: primo 0
TestExists(0L, true);   // resta un secondo 0 (duplicato)
```

**Flag e casi non coperti**

- Nessun flag. Mai provato `MinNRemove` su contenitore vuoto.

#### 5.15.4 `TestMaxNRemove`

**Firma** — `default void TestMaxNRemove(Data expectedElement)`

**Cosa verifica** — Chiama `MaxNRemove()` e verifica il valore restituito (`expectedElement`). Nessun controllo su size o stato.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 1 famiglia/e su 2 applicabili (orderedset) e **mai** in: sortedchain. Usato una volta in `WOrderedSetITest.NonEmpty` (atteso `4L`). Non in `XSortedChainITest`.

*Chiamate nei test:*

- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `NonEmpty` ×1 — argomenti: `(4L)`

**Come usarlo in modo completo** *(opzionale)*

```java
TestMaxNRemove(9L);
```

**Flag e casi non coperti**

- Nessun flag.

#### 5.15.5 `TestRemovePredecessor`

**Firma** — `default void TestRemovePredecessor(Data element)`

**Cosa verifica** — Chiama `RemovePredecessor(element)` (rimuove il predecessore di `element`). Senza asserzioni: smoke test.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: SortedChain, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
TestRemovePredecessor(4L);
TestExists(3L, false);
```

**Flag e casi non coperti**

- Mai usato, e senza controlli propri.

#### 5.15.6 `TestRemoveSuccessor`

**Firma** — `default void TestRemoveSuccessor(Data element)`

**Cosa verifica** — Chiama `RemoveSuccessor(element)`. Senza asserzioni: smoke test.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: SortedChain, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
TestRemoveSuccessor(2L);
TestExists(3L, false);
```

**Flag e casi non coperti**

- Mai usato, e senza controlli propri.

#### 5.15.7 `TestPredecessorNRemove`

**Firma** — `default void TestPredecessorNRemove(Data element, Data expectedElement)`

**Cosa verifica** — Chiama `PredecessorNRemove(element)` e verifica che restituisca `expectedElement` (il predecessore, che viene anche rimosso). Controlla solo il valore di ritorno.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 1 famiglia/e su 2 applicabili (orderedset) e **mai** in: sortedchain. Usato una volta in `WOrderedSetITest.NonEmpty`: `TestPredecessorNRemove(7L, 6L)`. Non nella catena ordinata.

*Chiamate nei test:*

- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `NonEmpty` ×1 — argomenti: `(7L, 6L)`

**Come usarlo in modo completo** *(opzionale)*

```java
TestPredecessorNRemove(5L, 4L);     // XSortedChainITest
```

**Flag e casi non coperti**

- Nessun flag.

#### 5.15.8 `TestSuccessorNRemove`

**Firma** — `default void TestSuccessorNRemove(Data element, Data expectedElement)`

**Cosa verifica** — Chiama `SuccessorNRemove(element)` e verifica il valore restituito (`expectedElement`: successore rimosso).

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 1 famiglia/e su 2 applicabili (orderedset) e **mai** in: sortedchain. Usato una volta in `WOrderedSetITest.NonEmpty`: `TestSuccessorNRemove(0L, 1L)`.

*Chiamate nei test:*

- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `NonEmpty` ×1 — argomenti: `(0L, 1L)`

**Come usarlo in modo completo** *(opzionale)*

```java
TestSuccessorNRemove(1L, 2L);
```

**Flag e casi non coperti**

- Nessun flag.

### 5.16 `SortedTraversableContainerTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.base.ordered` |
| **Classe** | `SortedTraversableContainerTest` — interfaccia (metodi `default`) |
| **Estende** | `OrderedTraversableContainerTest` |
| **Estesa/composta da** | `SortedIterableContainerTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.base.ordered.SortedTraversableContainer` |
| **Famiglie concrete che la includono** | SortedChain |
| **Metodi di test propri** | 1 (✅ 0 · 🟡 0 · ❌ 1) |

```java
public interface SortedTraversableContainerTest<Data extends Comparable<? super Data>, Con extends SortedTraversableContainer<Con, Data>> extends OrderedTraversableContainerTest<Data, Con>
```

Verifica che un contenitore con struttura ordinata (*sorted*) sia ordinato, usando `TraverseForward`.

#### 5.16.1 `TestSortedOrderViaTraverse`

**Firma** — `default void TestSortedOrderViaTraverse()`

**Cosa verifica** — Vuole verificare l'ordinamento del contenitore usando `TraverseForward` e due `Box`: ad ogni dato confronta con il precedente; se `previous > current` registra il dato in `current` e restituisce `true`. **Attenzione alla logica**: l'asserzione finale è `assertTrue(TraverseForward(...))`, ma `TraverseForward` restituisce `true` proprio quando trova un elemento che soddisfa il predicato, cioè quando trova un'**inversione**. Su una struttura correttamente ordinata il predicato non è mai `true`, `TraverseForward` ritorna `false` e l'asserzione fallisce.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: SortedChain.

**Come usarlo in modo completo** *(opzionale)*

```java
// ATTENZIONE: va prima corretto il test (assertTrue -> assertFalse).
NewNonEmptyContainer();
TestSortedOrderViaTraverse();
```

**Flag e casi non coperti**

- **Probabile errore logico nel framework**: incoerente con l'uso di `TraverseForward` in `TestAnyNull` e `TestPrintContent`. Resta latente perché il metodo non è mai chiamato.
- Nessun flag. Il messaggio sulle `Box` viene calcolato prima dell'attraversamento (non mostra mai i valori reali).

### 5.17 `SortedIterableContainerTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.base.ordered` |
| **Classe** | `SortedIterableContainerTest` — interfaccia (metodi `default`) |
| **Estende** | `SortedTraversableContainerTest`, `OrderedIterableContainerTest` |
| **Estesa/composta da** | `SortedSequenceTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.base.ordered.SortedIterableContainer` |
| **Famiglie concrete che la includono** | SortedChain |
| **Metodi di test propri** | 1 (✅ 0 · 🟡 0 · ❌ 1) |

```java
public interface SortedIterableContainerTest<Data extends Comparable<? super Data>, Con extends SortedIterableContainer<Con, Data>> extends SortedTraversableContainerTest<Data, Con>, OrderedIterableContainerTest<Data, Con>
```

Verifica l'ordinamento usando l'iteratore. Estende anche `OrderedIterableContainerTest`.

#### 5.17.1 `TestSortedOrderViaIterator`

**Firma** — `default void TestSortedOrderViaIterator()`

**Cosa verifica** — Scorre il contenitore con `FIterator()` e, per ogni coppia di elementi consecutivi non `null`, asserisce `previous.compareTo(current) <= 0`. Verifica quindi che i dati siano visitati in ordine non decrescente (duplicati ammessi).

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: SortedChain.

**Come usarlo in modo completo** *(opzionale)*

```java
// XSortedChainITest, dopo NewNonEmptyContainer() e dopo ogni Insert
TestSortedOrderViaIterator();
```

**Flag e casi non coperti**

- Nessun flag. Mai usato: nessun test verifica direttamente l'ordine di una `SortedChain` (solo `TestGetFirst/Last/At` su posizioni singole).
- Salta i `null`; non asserisce nulla se il contenitore è vuoto.

### 5.18 `StackTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.deqs` |
| **Classe** | `StackTest` — interfaccia (metodi `default`) |
| **Estende** | `ClearableContainerTest`, `InsertableContainerTest` |
| **Estesa/composta da** | — (nessuna) |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.deqs.Stack` |
| **Famiglie concrete che la includono** | Stack |
| **Metodi di test propri** | 6 (✅ 4 · 🟡 0 · ❌ 2) |

```java
public interface StackTest<Data, Con extends Stack<Con, Data>> extends ClearableContainerTest<Con>, InsertableContainerTest<Data, Con>
```

Verifica la pila (`Stack`): `Top`, `Pop`, `TopNPop`, `SwapTop`, `TopNSwap`, `Push`. Estende `ClearableContainerTest` e `InsertableContainerTest` (in `Stack`, `Insert` equivale a `Push`).

#### 5.18.1 `TestTop`

**Firma** — `default void TestTop(Data expectedElement)`

**Cosa verifica** — Chiama `Top()` e verifica che l'elemento in cima sia `expectedElement`. Sullo stack vuoto i test attendono `null`.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 1 famiglie** in cui è applicabile (Stack). Usato in `WStackITest` (`null` su vuoto; `1L` ×2 e `6L` sul non vuoto).

*Chiamate nei test:*

- `WStackITest` (eseguito da `VStackITest`, `LLStackITest`): `Empty` ×1, `NonEmpty` ×3 — argomenti: `(null)`, `(1L)`, `(6L)`

**Flag e casi non coperti**

- Nessun flag.

#### 5.18.2 `TestPop`

**Firma** — `default void TestPop(boolean edgeCase)`

**Cosa verifica** — Chiama `Pop()` e controlla la size: `edgeCase == false` → deve calare di 1; `edgeCase == true` → lo stack doveva essere vuoto e la size resta 0.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 1 famiglie** in cui è applicabile (Stack) e per i flag booleani sono esercitati entrambi i valori. Entrambi i valori usati in `WStackITest` (`true` sul vuoto, `false` sul non vuoto).

*Chiamate nei test:*

- `WStackITest` (eseguito da `VStackITest`, `LLStackITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(true)`, `(false)`

**Flag e casi non coperti**

- Come per la coda, `edgeCase` equivale all'asserzione «lo stack è vuoto».

#### 5.18.3 `TestTopNPop`

**Firma** — `default void TestTopNPop(Data expectedElement, boolean edgeCase)`

**Cosa verifica** — Chiama `TopNPop()` (restituisce e rimuove l'elemento in cima), confronta il valore con `expectedElement` e controlla la size (−1 se `edgeCase == false`; invariata a 0 se `true`).

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 1 famiglie** in cui è applicabile (Stack) e per i flag booleani sono esercitati entrambi i valori. Entrambi i valori di `edgeCase` usati in `WStackITest`.

*Chiamate nei test:*

- `WStackITest` (eseguito da `VStackITest`, `LLStackITest`): `Empty` ×1, `NonEmpty` ×3 — argomenti: `(null, true)`, `(2L, false)`, `(6L, false)`

**Flag e casi non coperti**

- Nessun altro controllo.

#### 5.18.4 `TestSwapTop`

**Firma** — `default void TestSwapTop(Data element)`

**Cosa verifica** — Chiama `SwapTop(element)` (sostituisce l'elemento in cima) e verifica che `Top()` restituisca `element`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Stack.

**Come usarlo in modo completo** *(opzionale)*

```java
// WStackITest, scenario NonEmpty
NewNonEmptyContainer();
TestSwapTop(9L);
TestSize(5, false);      // la size non deve cambiare
```

**Flag e casi non coperti**

- Mai usato. Il test non controlla la size: va affiancato a `TestSize`.
- Non copre `SwapTop` su stack vuoto.

#### 5.18.5 `TestTopNSwap`

**Firma** — `default void TestTopNSwap(Data element, Data expectedElement)`

**Cosa verifica** — Chiama `TopNSwap(element)` e verifica che restituisca il vecchio elemento in cima (`expectedElement`) e che `Top()` valga ora `element`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Stack.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();      // cima = 2
TestTopNSwap(9L, 2L);
```

**Flag e casi non coperti**

- Mai usato. Non controlla la size.

#### 5.18.6 `TestPush`

**Firma** — `default void TestPush(Data element)`

**Cosa verifica** — Chiama `Push(element)` e verifica che `Top()` restituisca `element` e che la size sia cresciuta di 1.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 1 famiglie** in cui è applicabile (Stack). Usato in `WStackITest`, nella `NewNonEmptyContainer` (0 e 1) e nel test `NonEmpty` (5 e 6).

*Chiamate nei test:*

- `WStackITest` (eseguito da `VStackITest`, `LLStackITest`): `NewNonEmptyContainer` ×2, `NonEmpty` ×2 — argomenti: `(0L)`, `(1L)`, `(5L)`, `(6L)`

**Flag e casi non coperti**

- Nessun flag.

### 5.19 `QueueTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.deqs` |
| **Classe** | `QueueTest` — interfaccia (metodi `default`) |
| **Estende** | `ClearableContainerTest`, `InsertableContainerTest` |
| **Estesa/composta da** | — (nessuna) |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.deqs.Queue` |
| **Famiglie concrete che la includono** | Queue |
| **Metodi di test propri** | 4 (✅ 4 · 🟡 0 · ❌ 0) |

```java
public interface QueueTest<Data, Con extends Queue<Con, Data>> extends ClearableContainerTest<Con>, InsertableContainerTest<Data, Con>
```

Verifica la coda (`Queue`): `Head`, `Dequeue`, `HeadNDequeue`, `Enqueue`. Estende `ClearableContainerTest` e `InsertableContainerTest` (`Insert` equivale a `Enqueue`).

#### 5.19.1 `TestHead`

**Firma** — `default void TestHead(Data expectedElement)`

**Cosa verifica** — Chiama `Head()` e verifica che il dato in testa alla coda sia `expectedElement`. Sulla coda vuota i test attendono `null` (quindi `Head()` non lancia eccezioni).

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 1 famiglie** in cui è applicabile (Queue). Usato in `WQueueITest` (vuoto: `null`; non vuoto: `0L` due volte e `1L`).

*Chiamate nei test:*

- `WQueueITest` (eseguito da `VQueueITest`, `LLQueueITest`): `Empty` ×1, `NonEmpty` ×3 — argomenti: `(null)`, `(0L)`, `(1L)`

**Flag e casi non coperti**

- Nessun flag. Non verifica che `Head()` non rimuova il dato (lo fa implicitamente la `TestHead` ripetuta con lo stesso valore).

#### 5.19.2 `TestDequeue`

**Firma** — `default void TestDequeue(boolean edgeCase)`

**Cosa verifica** — Chiama `Dequeue()` e controlla la size:
- `edgeCase == false`: la size deve diminuire di 1;
- `edgeCase == true`: il test impone che la coda fosse **vuota** (`initialSize == 0`) e che la size resti 0 (nessuna eccezione).

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 1 famiglie** in cui è applicabile (Queue) e per i flag booleani sono esercitati entrambi i valori. Entrambi i valori sono usati in `WQueueITest`: `true` sulla coda vuota, `false` sulla non vuota.

*Chiamate nei test:*

- `WQueueITest` (eseguito da `VQueueITest`, `LLQueueITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(true)`, `(false)`

**Flag e casi non coperti**

- `edgeCase` non è un parametro dell'operazione: è l'asserzione «la coda è vuota».
- Non controlla quale elemento sia stato rimosso (per quello serve `TestHeadNDequeue`).

#### 5.19.3 `TestHeadNDequeue`

**Firma** — `default void TestHeadNDequeue(Data expectedElement, boolean edgeCase)`

**Cosa verifica** — Chiama `HeadNDequeue()` (restituisce e rimuove il dato in testa) e verifica che il valore sia `expectedElement`. Poi, con `edgeCase == false`, la size deve calare di 1; con `edgeCase == true` la coda doveva essere vuota e deve restare vuota (valore atteso `null`).

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 1 famiglie** in cui è applicabile (Queue) e per i flag booleani sono esercitati entrambi i valori. Entrambi i valori di `edgeCase` sono usati in `WQueueITest` (vuoto/non vuoto/dopo `Clear`).

*Chiamate nei test:*

- `WQueueITest` (eseguito da `VQueueITest`, `LLQueueITest`): `Empty` ×1, `NonEmpty` ×3 — argomenti: `(null, true)`, `(4L, false)`, `(0L, false)`

**Flag e casi non coperti**

- Nessun controllo sull'ordine FIFO oltre ai valori attesi dello scenario.

#### 5.19.4 `TestEnqueue`

**Firma** — `default void TestEnqueue(Data element)`

**Cosa verifica** — Chiama `Enqueue(element)` e verifica solo che la size aumenti di 1.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 1 famiglie** in cui è applicabile (Queue). Usato in `WQueueITest` sia nella `NewNonEmptyContainer` (valori 4, 3, 2 alternati con `TestInsert`) sia nel test `NonEmpty` (5 e 6).

*Chiamate nei test:*

- `WQueueITest` (eseguito da `VQueueITest`, `LLQueueITest`): `NewNonEmptyContainer` ×3, `NonEmpty` ×2 — argomenti: `(4L)`, `(3L)`, `(2L)`, `(5L)`, `(6L)`

**Flag e casi non coperti**

- Non verifica la **posizione** dell'elemento accodato (si controlla solo indirettamente via `TestHead`/`TestHeadNDequeue`).

### 5.20 `SequenceTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.sequences` |
| **Classe** | `SequenceTest` — interfaccia (metodi `default`) |
| **Estende** | `IterableContainerTest` |
| **Estesa/composta da** | `MutableSequenceTest`, `RemovableAtSequenceTest`, `InsertableAtSequenceTest`, `OrderedSequenceTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.sequences.Sequence` |
| **Famiglie concrete che la includono** | Vector, DynVector, List, SortedChain |
| **Metodi di test propri** | 8 (✅ 3 · 🟡 0 · ❌ 5) |

```java
public interface SequenceTest<Data, Con extends Sequence<Con, Data>> extends IterableContainerTest<Data, Con>
```

Verifica la lettura e la ricerca per posizione in una sequenza: `GetAt/First/Last`, `Search`, `IsInBound`, `ExcIfOutOfBound`, `IsEqual`, `SubSequence`. Le posizioni fuori limite devono lanciare `IndexOutOfBoundsException`.

#### 5.20.1 `TestGetAt`

**Firma** — `default void TestGetAt(Natural position, Data expectedElement, boolean edgeCase)`

**Cosa verifica** — Chiama `GetAt(position)`:
- `edgeCase == true`: asserisce che venga lanciata una `IndexOutOfBoundsException` (posizione fuori limite);
- `edgeCase == false`: asserisce che il dato in quella posizione sia `expectedElement`.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 4 famiglie** in cui è applicabile (Vector, DynVector, List, SortedChain) e per i flag booleani sono esercitati entrambi i valori. Entrambi i valori di `edgeCase` sono usati in tutte e 4 le famiglie con sequenze (Vector, DynVector, List, SortedChain): `GetAt(1)` sulla sequenza vuota (eccezione) e una `GetAt` valida nel test `NonEmpty`.

*Chiamate nei test:*

- `XVectorITest` (eseguito da `VectorITest`, `CircularVectorITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(Natural.Of(1), 0L, true)`, `(Natural.Of(3), 0L, false)`
- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(Natural.Of(1), 0L, true)`, `(Natural.Of(3), 0L, false)`
- `XListITest` (eseguito da `VListITest`, `LLListITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(Natural.Of(1), 0L, true)`, `(Natural.Of(4), 4L, false)`
- `XSortedChainITest` (eseguito da `VSortedChainITest`, `LLSortedChainITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(Natural.Of(1), 0L, true)`, `(Natural.Of(4), 2L, false)`

**Flag e casi non coperti**

- Il caso fuori limite è provato solo sulla **sequenza vuota** (posizione 1): non su una sequenza non vuota con `position == size`, che è il tipico errore *off-by-one*.
- Non verifica `GetAt` su posizioni negative (impossibile con `Natural`).

#### 5.20.2 `TestGetFirst`

**Firma** — `default void TestGetFirst(Data expectedElement, boolean edgeCase)`

**Cosa verifica** — Chiama `GetFirst()`: con `edgeCase == true` asserisce `IndexOutOfBoundsException` (sequenza vuota), altrimenti che il primo elemento sia `expectedElement`.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 4 famiglie** in cui è applicabile (Vector, DynVector, List, SortedChain) e per i flag booleani sono esercitati entrambi i valori. Entrambi i valori usati in tutte e 4 le famiglie (vuoto → eccezione; non vuoto → valore).

*Chiamate nei test:*

- `XVectorITest` (eseguito da `VectorITest`, `CircularVectorITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(0L, true)`, `(4L, false)`
- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(0L, true)`, `(4L, false)`
- `XListITest` (eseguito da `VListITest`, `LLListITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(0L, true)`, `(1L, false)`
- `XSortedChainITest` (eseguito da `VSortedChainITest`, `LLSortedChainITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(0L, true)`, `(0L, false)`

**Flag e casi non coperti**

- Nessun altro controllo (per esempio che `GetFirst` non rimuova l'elemento).

#### 5.20.3 `TestGetLast`

**Firma** — `default void TestGetLast(Data expectedElement, boolean edgeCase)`

**Cosa verifica** — Chiama `GetLast()`: con `edgeCase == true` asserisce `IndexOutOfBoundsException` (sequenza vuota), altrimenti che l'ultimo elemento sia `expectedElement`.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 4 famiglie** in cui è applicabile (Vector, DynVector, List, SortedChain) e per i flag booleani sono esercitati entrambi i valori. Entrambi i valori usati in tutte e 4 le famiglie.

*Chiamate nei test:*

- `XVectorITest` (eseguito da `VectorITest`, `CircularVectorITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(0L, true)`, `(1L, false)`
- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(0L, true)`, `(1L, false)`
- `XListITest` (eseguito da `VListITest`, `LLListITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(0L, true)`, `(1L, false)`
- `XSortedChainITest` (eseguito da `VSortedChainITest`, `LLSortedChainITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(0L, true)`, `(9L, false)`

**Flag e casi non coperti**

- Nessun altro controllo.

#### 5.20.4 `TestSearch`

**Firma** — `default void TestSearch(Data element, Natural expectedPosition)`

**Cosa verifica** — Chiama `Search(element)` e confronta con `assertEquals` il `Natural` restituito con `expectedPosition` (la posizione della prima occorrenza; per un elemento assente ci si aspetta `null`, quindi si può passare `null`). Richiede che `Natural` implementi `equals`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain.

**Come usarlo in modo completo** *(opzionale)*

```java
// XListITest / XVectorITest dopo NewNonEmptyContainer()
TestSearch(5L, Natural.Of(2));    // lista [1,2,5,0,4,9,0,5,1]: prima occorrenza di 5
TestSearch(77L, null);            // elemento assente
```

**Flag e casi non coperti**

- Nessun flag. Mai usato: la ricerca per valore non è coperta (sulla catena ordinata esiste anche la versione specializzata).
- L'esito per elemento assente (`null` o altro) va deciso dallo studente: il test non lo codifica.

#### 5.20.5 `TestIsInBound`

**Firma** — `default void TestIsInBound(Natural position, boolean edgeCase)`

**Cosa verifica** — Chiama `IsInBound(position)`: con `edgeCase == true` asserisce `false` (posizione non valida), altrimenti `true`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();            // 5 elementi
TestIsInBound(Natural.Of(4), false);   // ultima posizione valida
TestIsInBound(Natural.Of(5), true);    // == Size(): fuori limite (edgeCase=true)
```

**Flag e casi non coperti**

- Mai usato.
- `edgeCase = true` significa «fuori limite» e produce `assertFalse`.

#### 5.20.6 `TestExcIfOutOfBound`

**Firma** — `default void TestExcIfOutOfBound(Natural position, boolean edgeCase)`

**Cosa verifica** — Chiama `ExcIfOutOfBound(position)`: con `edgeCase == true` asserisce `IndexOutOfBoundsException`; altrimenti verifica che restituisca come `long` lo stesso valore della posizione (`position.ToLong()`).

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain.

**Come usarlo in modo completo** *(opzionale)*

```java
TestExcIfOutOfBound(Natural.Of(2), false);   // restituisce 2
TestExcIfOutOfBound(Natural.Of(99), true);    // eccezione
```

**Flag e casi non coperti**

- Mai usato.

#### 5.20.7 `TestIsEqual`

**Firma** — `default void TestIsEqual(Sequence<?, Data> otherContainer, boolean shouldWork)`

**Cosa verifica** — Chiama `IsEqual(Sequence)` e verifica che due sequenze siano **identiche** (stessi dati nelle stesse posizioni) con `shouldWork == true`, oppure diverse con `false`. L'overload con parametro `Sequence` è distinto da quello con `TraversableContainer`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain.

**Come usarlo in modo completo** *(opzionale)*

```java
// XVectorITest: confronto con un altro vettore costruito allo stesso modo
Con other = GetNewEmptyContainer();
// ... popolo 'other' come il vettore sotto test ...
TestIsEqual(other, true);
```

**Flag e casi non coperti**

- Mai usato.
- Non copre il confronto tra sequenze di tipo diverso (`Vector` vs `LLList`).

#### 5.20.8 `TestSubSequence`

**Firma** — `default void TestSubSequence(Natural from, Natural to, boolean edgeCase)`

**Cosa verifica** — Chiama `SubSequence(from, to)`:
- `edgeCase == true`: la sottosequenza restituita deve essere **vuota** (`IsEmpty()`); non si attende eccezione;
- `edgeCase == false`: la sottosequenza non deve essere `null`, non può essere più grande dell'originale e ogni suo elemento `idx` deve coincidere con `GetAt(from + idx)`, con `from..to` **estremi inclusi** (il ciclo prosegue finché `from <= to`).

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List, SortedChain.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestSubSequence(Natural.ONE, Natural.Of(3), false);   // elementi 1..3
TestSubSequence(Natural.Of(3), Natural.ONE, true);    // intervallo invertito: vuota
```

**Flag e casi non coperti**

- Mai usato.
- Nel ramo `edgeCase` se `SubSequence` restituisse `null` il test lancerebbe `NullPointerException`.
- Non verifica la dimensione esatta (`to - from + 1`), solo l'uguaglianza elemento per elemento.

### 5.21 `MutableSequenceTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.sequences` |
| **Classe** | `MutableSequenceTest` — interfaccia (metodi `default`) |
| **Estende** | `SequenceTest`, `MutableIterableContainerTest` |
| **Estesa/composta da** | `ListTest`, `VectorTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.sequences.MutableSequence` |
| **Famiglie concrete che la includono** | Vector, DynVector, List |
| **Metodi di test propri** | 7 (✅ 3 · 🟡 1 · ❌ 3) |

```java
public interface MutableSequenceTest<Data, Con extends MutableSequence<Con, Data>> extends SequenceTest<Data, Con>, MutableIterableContainerTest<Data, Con>
```

Verifica la scrittura per posizione: `SetAt/First/Last`, `GetNSetAt/First/Last`, `Swap`.

#### 5.21.1 `TestSetAt`

**Firma** — `default void TestSetAt(Data element, Natural position, boolean edgeCase)`

**Cosa verifica** — Chiama `SetAt(element, position)`: con `edgeCase == true` asserisce `IndexOutOfBoundsException`; altrimenti rilegge con `GetAt(position)` e verifica che sia `element`.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 3 famiglie** in cui è applicabile (Vector, DynVector, List) e per i flag booleani sono esercitati entrambi i valori. Entrambi i valori di `edgeCase` usati in tutte e 3 le famiglie mutabili (Vector, DynVector, List): i casi `true` sono `SetAt(0L, 2)` sulla sequenza vuota e `SetAt(1L, 5)` su una sequenza di 5 elementi.

*Chiamate nei test:*

- `XVectorITest` (eseguito da `VectorITest`, `CircularVectorITest`): `NewNonEmptyContainer` ×3, `Empty` ×1, `NonEmpty` ×2 — argomenti: `(3L, Natural.Of(1), false)`, `(2L, Natural.Of(2), false)`, `(1L, Natural.Of(5), true)`, `(0L, Natural.Of(2), true)`, `(1L, Natural.Of(3), false)`, `(5L, Natural.Of(3), false)`
- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `NewNonEmptyContainer` ×3, `Empty` ×1, `NonEmpty` ×4 — argomenti: `(3L, Natural.Of(1), false)`, `(2L, Natural.Of(2), false)`, `(1L, Natural.Of(5), true)`, `(0L, Natural.Of(2), true)`, `(1L, Natural.Of(3), false)`, `(5L, Natural.ZERO, false)`, `(6L, Natural.Of(4), false)`, `(5L, Natural.Of(1), false)`
- `XListITest` (eseguito da `VListITest`, `LLListITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(0L, Natural.Of(2), true)`, `(3L, Natural.Of(4), false)`

**Flag e casi non coperti**

- Non verifica che gli altri elementi restino invariati.

#### 5.21.2 `TestGetNSetAt`

**Firma** — `default void TestGetNSetAt(Data newElement, Data expectedOld, Natural position, boolean edgeCase)`

**Cosa verifica** — Chiama `GetNSetAt(newElement, position)`, che restituisce il dato presente e lo sostituisce, e verifica che il valore restituito sia `expectedOld` e che `GetAt(position)` ora valga `newElement`. Con `edgeCase == true` dovrebbe asserire `IndexOutOfBoundsException`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List.

**Come usarlo in modo completo** *(opzionale)*

```java
// XVectorITest, dopo NewNonEmptyContainer() = [4,3,2,0,1]
TestGetNSetAt(9L, 3L, Natural.ONE, false);       // restituisce 3, mette 9
TestGetNSetAt(9L, null, Natural.Of(10), true);   // fuori limite
```

**Flag e casi non coperti**

- Mai usato.
- **Errore del framework nel ramo `edgeCase`**: lì il test chiama `SetAt(...)` e non `GetNSetAt(...)` (copia-incolla), quindi non verifica la gestione degli errori di `GetNSetAt`.

#### 5.21.3 `TestSetFirst`

**Firma** — `default void TestSetFirst(Data element, boolean edgeCase)`

**Cosa verifica** — Chiama `SetFirst(element)`: con `edgeCase == true` asserisce `IndexOutOfBoundsException` (sequenza vuota), altrimenti verifica con `GetFirst()` che il primo elemento sia `element`.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 3 famiglie** in cui è applicabile (Vector, DynVector, List) e per i flag booleani sono esercitati entrambi i valori. Entrambi i valori usati in tutte e 3 le famiglie mutabili (sequenza vuota → eccezione; non vuota → modifica).

*Chiamate nei test:*

- `XVectorITest` (eseguito da `VectorITest`, `CircularVectorITest`): `NewNonEmptyContainer` ×3, `Empty` ×1, `NonEmpty` ×1 — argomenti: `(0L, true)`, `(0L, false)`, `(4L, false)`, `(5L, false)`
- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `NewNonEmptyContainer` ×3, `Empty` ×1, `NonEmpty` ×1 — argomenti: `(0L, true)`, `(0L, false)`, `(4L, false)`, `(5L, false)`
- `XListITest` (eseguito da `VListITest`, `LLListITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(0L, true)`, `(2L, false)`

**Flag e casi non coperti**

- Non verifica che gli altri elementi non cambino.

#### 5.21.4 `TestGetNSetFirst`

**Firma** — `default void TestGetNSetFirst(Data newElement, Data expectedOld, boolean edgeCase)`

**Cosa verifica** — Chiama `GetNSetFirst(newElement)` e verifica che restituisca il vecchio primo elemento (`expectedOld`) e che `GetFirst()` valga `newElement`. Con `edgeCase == true` dovrebbe asserire l'eccezione su sequenza vuota.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();          // primo elemento 4 in XVectorITest
TestGetNSetFirst(9L, 4L, false);
NewEmptyContainer();
TestGetNSetFirst(9L, null, true);
```

**Flag e casi non coperti**

- Mai usato.
- **Errore del framework nel ramo `edgeCase`**: chiama `SetFirst` invece di `GetNSetFirst`.

#### 5.21.5 `TestSetLast`

**Firma** — `default void TestSetLast(Data element, boolean edgeCase)`

**Cosa verifica** — Chiama `SetLast(element)`: con `edgeCase == true` asserisce `IndexOutOfBoundsException` (sequenza vuota), altrimenti verifica con `GetLast()` che l'ultimo elemento sia `element`.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 3 famiglie** in cui è applicabile (Vector, DynVector, List) e per i flag booleani sono esercitati entrambi i valori. Entrambi i valori usati in tutte e 3 le famiglie mutabili.

*Chiamate nei test:*

- `XVectorITest` (eseguito da `VectorITest`, `CircularVectorITest`): `NewNonEmptyContainer` ×1, `Empty` ×1, `NonEmpty` ×1 — argomenti: `(1L, false)`, `(0L, true)`, `(4L, false)`
- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `NewNonEmptyContainer` ×1, `Empty` ×1, `NonEmpty` ×1 — argomenti: `(1L, false)`, `(0L, true)`, `(4L, false)`
- `XListITest` (eseguito da `VListITest`, `LLListITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(0L, true)`, `(6L, false)`

**Flag e casi non coperti**

- Nessun altro controllo.

#### 5.21.6 `TestGetNSetLast`

**Firma** — `default void TestGetNSetLast(Data newElement, Data expectedOld, boolean edgeCase)`

**Cosa verifica** — Chiama `GetNSetLast(newElement)` e verifica che restituisca il vecchio ultimo elemento (`expectedOld`) e che `GetLast()` valga `newElement`; con `edgeCase == true` dovrebbe asserire l'eccezione su sequenza vuota.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector, List.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();          // ultimo elemento 1 in XVectorITest
TestGetNSetLast(9L, 1L, false);
```

**Flag e casi non coperti**

- Mai usato.
- **Errore del framework nel ramo `edgeCase`**: chiama `SetLast` invece di `GetNSetLast`.

#### 5.21.7 `TestSwap`

**Firma** — `default void TestSwap(Natural firstPos, Natural secondPos, boolean edgeCase)`

**Cosa verifica** — Chiama `Swap(firstPos, secondPos)`:
- `edgeCase == false`: legge i due dati originali, scambia e verifica che siano nelle posizioni opposte;
- `edgeCase == true`: asserisce `IndexOutOfBoundsException`, ma **non chiama `Swap`**: chiama `GetAt(firstPos)` e `GetAt(secondPos)`, e passa se una delle due posizioni è invalida.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 2 famiglia/e su 3 applicabili (dynvector, vector) e **mai** in: list; valori di flag **mai usati**: `edgecase` = true. Chiamato una sola volta, in `NewNonEmptyContainer` di `XVectorITest` e `XDynVectorITest` (`TestSwap(0, 3, false)`); mai su `XListITest`.

*Chiamate nei test:*

- `XVectorITest` (eseguito da `VectorITest`, `CircularVectorITest`): `NewNonEmptyContainer` ×1 — argomenti: `(Natural.ZERO, Natural.Of(3), false)`
- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `NewNonEmptyContainer` ×1 — argomenti: `(Natural.ZERO, Natural.Of(3), false)`

**Come usarlo in modo completo** *(opzionale)*

```java
// XListITest, dopo NewNonEmptyContainer()
TestSwap(Natural.ZERO, Natural.Of(3), false);
TestSwap(Natural.ZERO, Natural.Of(99), true);   // oggi testa GetAt, non Swap
```

**Flag e casi non coperti**

- **Ramo `edgeCase = true` mai usato** e, se lo si usasse, non proverebbe `Swap` ma `GetAt`.
- Non verifica la `Swap` con le due posizioni uguali.

### 5.22 `InsertableAtSequenceTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.sequences` |
| **Classe** | `InsertableAtSequenceTest` — interfaccia (metodi `default`) |
| **Estende** | `SequenceTest`, `InsertableContainerTest` |
| **Estesa/composta da** | `ListTest`, `DynVectorTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.sequences.InsertableAtSequence` |
| **Famiglie concrete che la includono** | DynVector, List |
| **Metodi di test propri** | 3 (✅ 0 · 🟡 3 · ❌ 0) |

```java
public interface InsertableAtSequenceTest<Data, Con extends InsertableAtSequence<Con, Data>> extends SequenceTest<Data, Con>, InsertableContainerTest<Data, Con>
```

Verifica l'inserimento per posizione: `InsertAt`, `InsertFirst`, `InsertLast`.

#### 5.22.1 `TestInsertAt`

**Firma** — `default void TestInsertAt(Data element, Natural position, boolean edgeCase)`

**Cosa verifica** — Chiama `InsertAt(element, position)`:
- `edgeCase == true`: asserisce `IndexOutOfBoundsException`;
- `edgeCase == false`: la size deve crescere di 1 e `GetAt(position)` deve restituire `element`. La posizione `== Size()` è valida (equivale ad accodare), come usato nei test sulle liste (`InsertAt(5L, 6)` con 6 elementi).

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 1 famiglia/e su 2 applicabili (list) e **mai** in: dynvector; valori di flag **mai usati**: `edgecase` = true. Chiamato solo in `XListITest.NonEmpty` (due volte, sempre con `edgeCase=false`).

*Chiamate nei test:*

- `XListITest` (eseguito da `VListITest`, `LLListITest`): `NonEmpty` ×2 — argomenti: `(5L, Natural.Of(6), false)`, `(5L, Natural.Of(4), false)`

**Come usarlo in modo completo** *(opzionale)*

```java
// XListITest
NewNonEmptyContainer();                              // 9 elementi
TestInsertAt(7L, Natural.Of(100), true);             // fuori limite
// DynVector:
TestInsertAt(7L, Natural.ZERO, false);
```

**Flag e casi non coperti**

- **`edgeCase = true` mai usato.**
- Non verifica che gli elementi successivi siano stati spostati; non usato con `DynVector`.

#### 5.22.2 `TestInsertFirst`

**Firma** — `default void TestInsertFirst(Data element)`

**Cosa verifica** — Chiama `InsertFirst(element)` e verifica che la size cresca di 1 e che `GetFirst()` sia `element`.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 1 famiglia/e su 2 applicabili (list) e **mai** in: dynvector. Usato solo in `XListITest.NewNonEmptyContainer` (valori 5, 2, 1). Mai su `DynVector`.

*Chiamate nei test:*

- `XListITest` (eseguito da `VListITest`, `LLListITest`): `NewNonEmptyContainer` ×3 — argomenti: `(5L)`, `(2L)`, `(1L)`

**Come usarlo in modo completo** *(opzionale)*

```java
// XDynVectorITest, dopo NewNonEmptyContainer()
TestInsertFirst(7L);
```

**Flag e casi non coperti**

- Nessun flag.

#### 5.22.3 `TestInsertLast`

**Firma** — `default void TestInsertLast(Data element)`

**Cosa verifica** — Chiama `InsertLast(element)` e verifica che la size cresca di 1 e che `GetLast()` sia `element`.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 1 famiglia/e su 2 applicabili (list) e **mai** in: dynvector. Usato solo in `XListITest.NewNonEmptyContainer` (valori 4, 9, 1). Mai su `DynVector`.

*Chiamate nei test:*

- `XListITest` (eseguito da `VListITest`, `LLListITest`): `NewNonEmptyContainer` ×3 — argomenti: `(4L)`, `(9L)`, `(1L)`

**Come usarlo in modo completo** *(opzionale)*

```java
// XDynVectorITest, dopo NewNonEmptyContainer()
TestInsertLast(7L);
```

**Flag e casi non coperti**

- Nessun flag.

### 5.23 `RemovableAtSequenceTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.sequences` |
| **Classe** | `RemovableAtSequenceTest` — interfaccia (metodi `default`) |
| **Estende** | `SequenceTest`, `RemovableContainerTest` |
| **Estesa/composta da** | `ChainTest`, `DynVectorTest`, `OrderedRemovableAtSequenceTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.sequences.RemovableAtSequence` |
| **Famiglie concrete che la includono** | DynVector, List, SortedChain |
| **Metodi di test propri** | 6 (✅ 0 · 🟡 3 · ❌ 3) |

```java
public interface RemovableAtSequenceTest<Data, Con extends RemovableAtSequence<Con, Data>> extends SequenceTest<Data, Con>, RemovableContainerTest<Data, Con>
```

Verifica la rimozione per posizione: `RemoveAt`, `AtNRemove`, `RemoveFirst/Last`, `FirstNRemove`, `LastNRemove`. I test `RemoveFirst/Last` (e `*NRemove`) deducono da soli il ramo di errore dalla size.

#### 5.23.1 `TestRemoveAt`

**Firma** — `default void TestRemoveAt(Natural position, boolean edgeCase)`

**Cosa verifica** — Chiama `RemoveAt(position)`: con `edgeCase == true` asserisce `IndexOutOfBoundsException`; altrimenti la size deve diminuire di 1.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: DynVector, List, SortedChain.

**Come usarlo in modo completo** *(opzionale)*

```java
// XListITest
NewNonEmptyContainer();
TestRemoveAt(Natural.Of(2), false);
TestRemoveAt(Natural.Of(100), true);
```

**Flag e casi non coperti**

- Mai usato (né `edgeCase` true né false).
- Non verifica quale elemento sia stato rimosso.

#### 5.23.2 `TestAtNRemove`

**Firma** — `default void TestAtNRemove(Natural position, Data expectedElement, boolean edgeCase)`

**Cosa verifica** — Chiama `AtNRemove(position)`: con `edgeCase == true` asserisce `IndexOutOfBoundsException`; altrimenti verifica che il valore restituito sia `expectedElement` e che la size cali di 1.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 2 famiglia/e su 3 applicabili (sortedchain, list) e **mai** in: dynvector; valori di flag **mai usati**: `edgecase` = true. Chiamato in `XListITest.NonEmpty` (`AtNRemove(5)` atteso `0L`) e in `XSortedChainITest.NonEmpty` (`AtNRemove(5)` atteso `5L`), sempre con `edgeCase=false`. Non chiamato con `DynVector`.

*Chiamate nei test:*

- `XListITest` (eseguito da `VListITest`, `LLListITest`): `NonEmpty` ×1 — argomenti: `(Natural.Of(5), 0L, false)`
- `XSortedChainITest` (eseguito da `VSortedChainITest`, `LLSortedChainITest`): `NonEmpty` ×1 — argomenti: `(Natural.Of(5), 5L, false)`

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestAtNRemove(Natural.Of(100), null, true);   // fuori limite
```

**Flag e casi non coperti**

- **`edgeCase = true` mai usato.**
- Per `DynVector` esiste anche `TestAtNRemoveWithAutoReduction`, mai usato.

#### 5.23.3 `TestRemoveFirst`

**Firma** — `default void TestRemoveFirst()`

**Cosa verifica** — Rileva da solo lo stato: se la size iniziale è 0 asserisce `IndexOutOfBoundsException`, altrimenti chiama `RemoveFirst()` e verifica che la size cali di 1. Non ha flag perché il ramo di errore è scelto dalla size.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 2 famiglia/e su 3 applicabili (sortedchain, list) e **mai** in: dynvector. Entrambi i rami sono esercitati in `XListITest` e `XSortedChainITest` (nello scenario `Empty` e in `NonEmpty`). Non chiamato in `DynVector`.

*Chiamate nei test:*

- `XListITest` (eseguito da `VListITest`, `LLListITest`): `Empty` ×1, `NonEmpty` ×1
- `XSortedChainITest` (eseguito da `VSortedChainITest`, `LLSortedChainITest`): `Empty` ×1, `NonEmpty` ×1

**Come usarlo in modo completo** *(opzionale)*

```java
// XDynVectorITest
NewEmptyContainer();
TestRemoveFirst();         // ramo eccezione
NewNonEmptyContainer();
TestRemoveFirst();         // ramo size-1
```

**Flag e casi non coperti**

- Non controlla quale elemento sia stato rimosso (`TestFirstNRemove` lo farebbe).

#### 5.23.4 `TestFirstNRemove`

**Firma** — `default void TestFirstNRemove(Data expectedElement)`

**Cosa verifica** — Se la sequenza è vuota asserisce `IndexOutOfBoundsException`; altrimenti verifica che `FirstNRemove()` restituisca `expectedElement` e che la size cali di 1.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: DynVector, List, SortedChain.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();           // XListITest: primo elemento 1
TestFirstNRemove(1L);
NewEmptyContainer();
TestFirstNRemove(null);           // eccezione
```

**Flag e casi non coperti**

- Mai usato.

#### 5.23.5 `TestRemoveLast`

**Firma** — `default void TestRemoveLast()`

**Cosa verifica** — Se la sequenza è vuota asserisce `IndexOutOfBoundsException`, altrimenti chiama `RemoveLast()` e verifica che la size cali di 1.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 2 famiglia/e su 3 applicabili (sortedchain, list) e **mai** in: dynvector. Entrambi i rami esercitati in `XListITest` e `XSortedChainITest`. Non chiamato in `DynVector`.

*Chiamate nei test:*

- `XListITest` (eseguito da `VListITest`, `LLListITest`): `Empty` ×1, `NonEmpty` ×1
- `XSortedChainITest` (eseguito da `VSortedChainITest`, `LLSortedChainITest`): `Empty` ×1, `NonEmpty` ×1

**Come usarlo in modo completo** *(opzionale)*

```java
// XDynVectorITest
NewNonEmptyContainer();
TestRemoveLast();
```

**Flag e casi non coperti**

- Non controlla l'elemento rimosso.

#### 5.23.6 `TestLastNRemove`

**Firma** — `default void TestLastNRemove(Data expectedElement)`

**Cosa verifica** — Se la sequenza è vuota asserisce `IndexOutOfBoundsException`; altrimenti verifica che `LastNRemove()` restituisca `expectedElement` e che la size cali di 1.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: DynVector, List, SortedChain.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();           // XListITest: ultimo elemento 1
TestLastNRemove(1L);
```

**Flag e casi non coperti**

- Mai usato.

### 5.24 `VectorTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.sequences` |
| **Classe** | `VectorTest` — interfaccia (metodi `default`) |
| **Estende** | `MutableSequenceTest`, `ReallocableContainerTest` |
| **Estesa/composta da** | `DynVectorTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.sequences.Vector` |
| **Famiglie concrete che la includono** | Vector, DynVector |
| **Metodi di test propri** | 10 (✅ 2 · 🟡 2 · ❌ 6) |

```java
public interface VectorTest<Data, Con extends Vector<Con, Data>> extends MutableSequenceTest<Data, Con>, ReallocableContainerTest<Con>
```

Verifica gli spostamenti del vettore: `ShiftLeft` e `ShiftRight` (tre forme ciascuno), `ShiftFirst/LastLeft`, `ShiftFirst/LastRight`. Per il diagramma gli spostamenti lasciano `null` nelle posizioni liberate.

#### 5.24.1 `TestShiftLeft  (3 parametri)`

**Firma** — `default void TestShiftLeft(Natural start, Natural end, Natural number)`

**Cosa verifica** — Chiama `ShiftLeft(start, end, number)`: sposta a sinistra di `number` posizioni gli elementi dell'intervallo `[start, end)` inserendo `null` al posto dei valori spostati. Il test verifica che la size sia invariata; se il vettore era vuoto, che resti vuoto; altrimenti che le ultime `number` posizioni (fermandosi alla posizione 0) siano `null`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector.

**Come usarlo in modo completo** *(opzionale)*

```java
// XVectorITest, vettore di 5 elementi: l'intervallo deve finire a Size()
TestShiftLeft(Natural.ONE, Natural.Of(5), Natural.ONE);
```

**Flag e casi non coperti**

- Mai usata questa forma (3 parametri).
- **Il test assume `end == Size()`**: con `end < Size()` i `null` compaiono in `[end-number, end)` e non in coda, quindi il test fallirebbe pur con un'implementazione corretta.
- `start` non entra in nessuna asserzione; non controlla il contenuto spostato.

#### 5.24.2 `TestShiftLeft  (2 parametri)`

**Firma** — `default void TestShiftLeft(Natural position, Natural number)`

**Cosa verifica** — Chiama `ShiftLeft(position, number)`: sposta a sinistra di `number` posizioni tutti gli elementi da `position` alla fine, inserendo `null` nelle posizioni lasciate libere. Il test verifica size invariata e che le ultime `number` posizioni (escluso l'indice 0) siano `null`. Sul vettore vuoto verifica solo che resti vuoto.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 2 famiglie** in cui è applicabile (Vector, DynVector). Usato in `XVectorITest` (`ShiftLeft(0,1)`) e in `XDynVectorITest` (`ShiftLeft(1,1)` e `ShiftLeft(0,1)`): è coperta l'unica forma usata, in entrambe le famiglie.

*Chiamate nei test:*

- `XVectorITest` (eseguito da `VectorITest`, `CircularVectorITest`): `NonEmpty` ×1 — argomenti: `(Natural.ZERO, Natural.ONE)`
- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `NonEmpty` ×2 — argomenti: `(Natural.ONE, Natural.ONE)`, `(Natural.ZERO, Natural.ONE)`

**Flag e casi non coperti**

- Valori sempre piccoli (`number` = 1) e mai con `number` maggiore della size.
- **Non controlla** che gli elementi non nulli siano finiti nelle posizioni giuste, ma solo i `null` finali.

#### 5.24.3 `TestShiftLeft  (1 parametri)`

**Firma** — `default void TestShiftLeft(Natural position)`

**Cosa verifica** — Chiama `ShiftLeft(position)` (spostamento di 1 a sinistra da `position` alla fine) e verifica che la size sia invariata e che `GetLast()` sia `null`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestShiftLeft(Natural.ONE);
```

**Flag e casi non coperti**

- Mai usata questa forma (1 parametro).

#### 5.24.4 `TestShiftFirstLeft`

**Firma** — `default void TestShiftFirstLeft()`

**Cosa verifica** — Chiama `ShiftFirstLeft()` (sposta di 1 a sinistra tutti gli elementi dalla prima posizione alla fine): size invariata e `GetLast()` `null`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestShiftFirstLeft();
```

**Flag e casi non coperti**

- Mai usato. Non verifica il contenuto spostato.

#### 5.24.5 `TestShiftLastLeft`

**Firma** — `default void TestShiftLastLeft()`

**Cosa verifica** — Chiama `ShiftLastLeft()` (sposta di 1 a sinistra l'ultimo elemento): size invariata e `GetLast()` `null`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestShiftLastLeft();
```

**Flag e casi non coperti**

- Mai usato.

#### 5.24.6 `TestShiftRight  (3 parametri)`

**Firma** — `default void TestShiftRight(Natural start, Natural end, Natural number)`

**Cosa verifica** — Chiama `ShiftRight(start, end, number)`: sposta a destra di `number` posizioni gli elementi di `[start, end)` lasciando `null`. Verifica la size invariata e che, a partire da `start`, le `number` celle (fino alla size) siano `null`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestShiftRight(Natural.ONE, Natural.Of(4), Natural.ONE);
```

**Flag e casi non coperti**

- Mai usata questa forma.
- Non controlla dove siano finiti gli elementi spostati.

#### 5.24.7 `TestShiftRight  (2 parametri)`

**Firma** — `default void TestShiftRight(Natural position, Natural number)`

**Cosa verifica** — Chiama `ShiftRight(position, number)`: sposta a destra di `number` tutti gli elementi da `position` alla fine; le `number` celle a partire da `position` (limitate alla size) devono essere `null`. Size invariata.

**Modalità di utilizzo** — ✅ **COMPLETA**

È chiamato in **tutte le 2 famiglie** in cui è applicabile (Vector, DynVector). Usato in `XVectorITest` (`(1,2)`, `(0,2)`, `(0,10)`) e `XDynVectorITest` (`(1,1)`, `(1,2)`, `(0,2)`, `(0,10)`), anche con `number` maggiore della size.

*Chiamate nei test:*

- `XVectorITest` (eseguito da `VectorITest`, `CircularVectorITest`): `NonEmpty` ×3 — argomenti: `(Natural.ONE, Natural.Of(2))`, `(Natural.ZERO, Natural.Of(2))`, `(Natural.ZERO, Natural.Of(10))`
- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `NonEmpty` ×4 — argomenti: `(Natural.ONE, Natural.ONE)`, `(Natural.ONE, Natural.Of(2))`, `(Natural.ZERO, Natural.Of(2))`, `(Natural.ZERO, Natural.Of(10))`

**Flag e casi non coperti**

- Non verifica il contenuto non nullo dopo lo spostamento.

#### 5.24.8 `TestShiftRight  (1 parametri)`

**Firma** — `default void TestShiftRight(Natural position)`

**Cosa verifica** — Chiama `ShiftRight(position)` e verifica la size invariata e che `GetAt(position)` sia `null`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Vector, DynVector.

**Come usarlo in modo completo** *(opzionale)*

```java
NewNonEmptyContainer();
TestShiftRight(Natural.ONE);
```

**Flag e casi non coperti**

- Mai usata questa forma.

#### 5.24.9 `TestShiftFirstRight`

**Firma** — `default void TestShiftFirstRight()`

**Cosa verifica** — Chiama `ShiftFirstRight()`: size invariata e `GetFirst()` `null`.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 1 famiglia/e su 2 applicabili (dynvector) e **mai** in: vector. Chiamato solo da `XDynVectorITest.NonEmpty`, non da `XVectorITest`.

*Chiamate nei test:*

- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `NonEmpty` ×1

**Come usarlo in modo completo** *(opzionale)*

```java
// XVectorITest, scenario NonEmpty
TestShiftFirstRight();
```

**Flag e casi non coperti**

- Nessun controllo sul contenuto spostato.

#### 5.24.10 `TestShiftLastRight`

**Firma** — `default void TestShiftLastRight()`

**Cosa verifica** — Chiama `ShiftLastRight()`: size invariata e `GetLast()` `null`.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 1 famiglia/e su 2 applicabili (dynvector) e **mai** in: vector. Chiamato solo da `XDynVectorITest.NonEmpty`, non da `XVectorITest`.

*Chiamate nei test:*

- `XDynVectorITest` (eseguito da `DynVectorITest`, `DynCircularVectorITest`): `NonEmpty` ×1

**Come usarlo in modo completo** *(opzionale)*

```java
// XVectorITest, scenario NonEmpty
TestShiftLastRight();
```

**Flag e casi non coperti**

- Nessun controllo sul contenuto spostato.

### 5.25 `DynVectorTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.sequences` |
| **Classe** | `DynVectorTest` — interfaccia (metodi `default`) |
| **Estende** | `VectorTest`, `ResizableContainerTest`, `InsertableAtSequenceTest`, `RemovableAtSequenceTest` |
| **Estesa/composta da** | — (nessuna) |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.sequences.DynVector` |
| **Famiglie concrete che la includono** | DynVector |
| **Metodi di test propri** | 2 (✅ 0 · 🟡 0 · ❌ 2) |

```java
public interface DynVectorTest<Data, Con extends DynVector<Con, Data>> extends VectorTest<Data, Con>, ResizableContainerTest<Con>, InsertableAtSequenceTest<Data, Con>, RemovableAtSequenceTest<Data, Con>
```

Verifica le operazioni «con ridimensionamento automatico» del vettore dinamico: `InsertAt` e `AtNRemove`. Eredita da `VectorTest`, `ResizableContainerTest`, `InsertableAtSequenceTest`, `RemovableAtSequenceTest`.

#### 5.25.1 `TestInsertAtWithAutoExpansion`

**Firma** — `default void TestInsertAtWithAutoExpansion(Natural position, Data element)`

**Cosa verifica** — Chiama `InsertAt(element, position)` su un `DynVector` e verifica che la size sia aumentata di 1, cioè che il vettore si espanda da solo.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: DynVector.

**Come usarlo in modo completo** *(opzionale)*

```java
// XDynVectorITest
NewNonEmptyContainer();
TestInsertAtWithAutoExpansion(Natural.Of(5), 7L);
TestCapacity();       // il test controlla solo la size
```

**Flag e casi non coperti**

- Mai usato. Pur nel nome «AutoExpansion» **non controlla la capacità**: solo la size.

#### 5.25.2 `TestAtNRemoveWithAutoReduction`

**Firma** — `default void TestAtNRemoveWithAutoReduction(Natural position, Data expectedElement)`

**Cosa verifica** — Chiama `AtNRemove(position)` e verifica che restituisca `expectedElement` e che la size cali di 1.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: DynVector.

**Come usarlo in modo completo** *(opzionale)*

```java
// XDynVectorITest, contenuto [4,3,2,0,1]
NewNonEmptyContainer();
TestAtNRemoveWithAutoReduction(Natural.ZERO, 4L);
```

**Flag e casi non coperti**

- Mai usato. Pur nel nome «AutoReduction» non controlla la riduzione della capacità.

### 5.26 `OrderedSequenceTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.sequences.ordered` |
| **Classe** | `OrderedSequenceTest` — interfaccia (metodi `default`) |
| **Estende** | `SequenceTest`, `OrderedIterableContainerTest` |
| **Estesa/composta da** | `SortedSequenceTest`, `OrderedRemovableAtSequenceTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.sequences.ordered.OrderedSequence` |
| **Famiglie concrete che la includono** | SortedChain |
| **Metodi di test propri** | 2 (✅ 0 · 🟡 0 · ❌ 2) |

```java
public interface OrderedSequenceTest<Data extends Comparable<? super Data>, Con extends OrderedSequence<Con, Data>> extends SequenceTest<Data, Con>, OrderedIterableContainerTest<Data, Con>
```

Verifica `SearchPredecessor` e `SearchSuccessor` su sequenze ordinate (restituiscono posizioni).

#### 5.26.1 `TestSearchPredecessor`

**Firma** — `default void TestSearchPredecessor(Data element, Natural expectedPosition)`

**Cosa verifica** — Chiama `SearchPredecessor(element)` e confronta con `assertEquals` la posizione restituita (`Natural`) con `expectedPosition`: la posizione del predecessore dell'elemento nella sequenza ordinata.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: SortedChain.

**Come usarlo in modo completo** *(opzionale)*

```java
// XSortedChainITest, contenuto [0,0,1,1,2,4,5,5,9]
TestSearchPredecessor(4L, Natural.Of(4));    // predecessore 2, posizione 4
TestSearchPredecessor(0L, null);
```

**Flag e casi non coperti**

- Mai usato. Nessun flag.
- Con duplicati non si definisce quale occorrenza venga restituita.

#### 5.26.2 `TestSearchSuccessor`

**Firma** — `default void TestSearchSuccessor(Data element, Natural expectedPosition)`

**Cosa verifica** — Chiama `SearchSuccessor(element)` e verifica la posizione restituita: quella del successore dell'elemento.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: SortedChain.

**Come usarlo in modo completo** *(opzionale)*

```java
TestSearchSuccessor(4L, Natural.Of(6));       // successore 5, posizione 6
TestSearchSuccessor(9L, null);
```

**Flag e casi non coperti**

- Mai usato. Nessun flag.

### 5.27 `OrderedRemovableAtSequenceTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.sequences.ordered` |
| **Classe** | `OrderedRemovableAtSequenceTest` — interfaccia (metodi `default`) |
| **Estende** | `RemovableAtSequenceTest`, `OrderedSequenceTest` |
| **Estesa/composta da** | `OrderedChainTest`, `SortedRemovableAtSequenceTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.sequences.ordered.OrderedRemovableAtSequence` |
| **Famiglie concrete che la includono** | SortedChain |
| **Metodi di test propri** | 0 (✅ 0 · 🟡 0 · ❌ 0) |

```java
public interface OrderedRemovableAtSequenceTest<Data extends Comparable<? super Data>, Con extends OrderedRemovableAtSequence<Con, Data>> extends RemovableAtSequenceTest<Data, Con>, OrderedSequenceTest<Data, Con>
```

Interfaccia di **sola composizione**: unisce `RemovableAtSequenceTest` e `OrderedSequenceTest`. Nessun metodo proprio.

*Nessun metodo di test proprio.* Eredita da: `RemovableAtSequenceTest`, `SequenceTest`, `IterableContainerTest`, `TraversableContainerTest`, `MembershipContainerTest`, `ContainerTest`, `RemovableContainerTest`, `OrderedSequenceTest`, `OrderedContainerTest`.

### 5.28 `SortedSequenceTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.sequences.ordered` |
| **Classe** | `SortedSequenceTest` — interfaccia (metodi `default`) |
| **Estende** | `OrderedSequenceTest`, `SortedIterableContainerTest` |
| **Estesa/composta da** | `SortedChainTest`, `SortedRemovableAtSequenceTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.sequences.ordered.SortedSequence` |
| **Famiglie concrete che la includono** | SortedChain |
| **Metodi di test propri** | 0 (✅ 0 · 🟡 0 · ❌ 0) |

```java
public interface SortedSequenceTest<Data extends Comparable<? super Data>, Con extends SortedSequence<Con, Data>> extends OrderedSequenceTest<Data, Con>, SortedIterableContainerTest<Data, Con>
```

Interfaccia di **sola composizione**: unisce `OrderedSequenceTest` e `SortedIterableContainerTest`. Nessun metodo proprio.

*Nessun metodo di test proprio.* Eredita da: `OrderedSequenceTest`, `SequenceTest`, `IterableContainerTest`, `TraversableContainerTest`, `MembershipContainerTest`, `ContainerTest`, `OrderedContainerTest`, `SortedIterableContainerTest`, `SortedTraversableContainerTest`.

### 5.29 `SortedRemovableAtSequenceTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.sequences.ordered` |
| **Classe** | `SortedRemovableAtSequenceTest` — interfaccia (metodi `default`) |
| **Estende** | `OrderedRemovableAtSequenceTest`, `SortedSequenceTest` |
| **Estesa/composta da** | — (nessuna) |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.sequences.ordered.SortedRemovableAtSequence` |
| **Famiglie concrete che la includono** | **nessuna** |
| **Metodi di test propri** | 0 (✅ 0 · 🟡 0 · ❌ 0) |

```java
public interface SortedRemovableAtSequenceTest<Data extends Comparable<? super Data>, Con extends SortedRemovableAtSequence<Con, Data>> extends OrderedRemovableAtSequenceTest<Data, Con>, SortedSequenceTest<Data, Con>
```

Interfaccia di **sola composizione**: unisce `OrderedRemovableAtSequenceTest` e `SortedSequenceTest`. Nessun metodo proprio. **Non è ereditata da nessuna famiglia concreta.**

*Nessun metodo di test proprio.* Eredita da: `RemovableAtSequenceTest`, `SequenceTest`, `IterableContainerTest`, `TraversableContainerTest`, `MembershipContainerTest`, `ContainerTest`, `RemovableContainerTest`, `OrderedSequenceTest`, `OrderedContainerTest`, `SortedIterableContainerTest`, `SortedTraversableContainerTest`.

### 5.30 `CollectionTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.collections` |
| **Classe** | `CollectionTest` — interfaccia (metodi `default`) |
| **Estende** | `ClearableContainerTest`, `InsertableContainerTest`, `RemovableContainerTest`, `IterableContainerTest` |
| **Estesa/composta da** | `SetTest`, `ChainTest`, `OrderedCollectionTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.collections.Collection` |
| **Famiglie concrete che la includono** | List, SortedChain, Set, OrderedSet |
| **Metodi di test propri** | 6 (✅ 0 · 🟡 4 · ❌ 2) |

```java
public interface CollectionTest<Data, Con extends Collection<Con, Data>> extends ClearableContainerTest<Con>, InsertableContainerTest<Data, Con>, RemovableContainerTest<Data, Con>, IterableContainerTest<Data, Con>
```

Verifica le operazioni di `Collection`: `InsertIfAbsent`, `RemoveOccurrences`, `Filter` e le operazioni insiemistiche in loco `Union`, `Difference`, `Intersection`. Estende `Clearable`, `Insertable`, `Removable` e `IterableContainerTest`.

#### 5.30.1 `TestInsertIfAbsent`

**Firma** — `default void TestInsertIfAbsent(Data element, boolean shouldWork)`

**Cosa verifica** — Chiama `InsertIfAbsent(element)` (inserisce solo se il dato non è già presente) e verifica il risultato: `true` se `shouldWork`, altrimenti `false`.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
// WSetITest o XListITest, dopo NewNonEmptyContainer()
TestInsertIfAbsent(99L, true);
TestInsertIfAbsent(99L, false);   // ormai presente
```

**Flag e casi non coperti**

- Mai usato.
- Non controlla la size (si può affiancare `TestSize`).

#### 5.30.2 `TestRemoveOccurrences`

**Firma** — `default void TestRemoveOccurrences(Data element)`

**Cosa verifica** — Chiama `RemoveOccurrences(element)` (rimuove **tutte** le occorrenze del dato) e verifica solo che la size non sia aumentata.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: List, SortedChain, Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
// XListITest, lista con 5 duplicato
NewNonEmptyContainer();
TestRemoveOccurrences(5L);
TestExists(5L, false);       // verifica reale
TestSize(7, false);
```

**Flag e casi non coperti**

- Mai usato. L'asserzione interna è molto debole (`size <= initialSize`): non controlla che l'elemento sia sparito.

#### 5.30.3 `TestFilter`

**Firma** — `default void TestFilter(Predicate<Data> predicate)`

**Cosa verifica** — Chiama `Filter(predicate)` e verifica solo che la size non sia aumentata. Per la semantica del corso `Filter` rimuove gli elementi che **non** soddisfano il predicato.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 2 famiglia/e su 4 applicabili (orderedset, set) e **mai** in: list, sortedchain. Chiamato solo da `WSetITest.Empty` e `WOrderedSetITest.Empty`, con `dat -> false`, cioè su un contenitore vuoto: un'operazione che non fa nulla.

*Chiamate nei test:*

- `WSetITest` (eseguito da `VSetITest`, `LLSetITest`): `Empty` ×1 — argomenti: `(dat -> false)`
- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `Empty` ×1 — argomenti: `(dat -> false)`

**Come usarlo in modo completo** *(opzionale)*

```java
// scenario NonEmpty di WSetITest
NewNonEmptyContainer();
TestFilter(dat -> dat % 2 == 0);   // restano i pari
TestExists(1L, false);
TestSize(3, false);
```

**Flag e casi non coperti**

- Mai provato su contenitore non vuoto, né con predicato sempre vero o misto.
- Non verifica che gli elementi rimasti soddisfino il predicato.

#### 5.30.4 `TestUnion`

**Firma** — `default void TestUnion(Collection<?, Data> otherSet)`

**Cosa verifica** — Chiama `Union(otherSet)` (unione in loco) e verifica che la size non diminuisca; se `otherSet != null` controlla con `FoldForward` che **tutti** gli elementi dell'altro insieme esistano ora nel contenitore.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 2 famiglia/e su 4 applicabili (orderedset, set) e **mai** in: list, sortedchain. Chiamato in `WSetITest` (`Empty` con `ThisContainer()`, `NonEmpty` due volte con `newcon`) e in `WOrderedSetITest.Empty`. Mai su liste e catene ordinate.

*Chiamate nei test:*

- `WSetITest` (eseguito da `VSetITest`, `LLSetITest`): `Empty` ×1, `NonEmpty` ×2 — argomenti: `(ThisContainer())`, `(newcon)`
- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `Empty` ×1 — argomenti: `(ThisContainer())`

**Come usarlo in modo completo** *(opzionale)*

```java
// XListITest
Collection<?, Long> other = GetNewEmptyContainer();
other.Insert(3L); other.Insert(7L);
TestUnion(other);
```

**Flag e casi non coperti**

- Non verifica che non siano stati aggiunti elementi estranei né il numero preciso di elementi.
- Mai provato `Union(null)` (il test lo tollera con `otherSet != null`).

#### 5.30.5 `TestDifference`

**Firma** — `default void TestDifference(Collection<?, Data> otherSet)`

**Cosa verifica** — Prima della chiamata crea due `LLList` di supporto: una copia del contenitore e l'insieme `dupl` dei dati che compaiono **più volte**. Poi chiama `Difference(otherSet)` e verifica che la size non aumenti e che nessun elemento di `otherSet` sia rimasto, eccetto quelli duplicati all'origine (che in un multi-insieme possono sopravvivere).

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 2 famiglia/e su 4 applicabili (orderedset, set) e **mai** in: list, sortedchain. Chiamato in `WSetITest` (`Empty` e `NonEmpty`) e in `WOrderedSetITest.Empty`. Non su liste e catene ordinate, dove i duplicati renderebbero interessante la parte `dupl`.

*Chiamate nei test:*

- `WSetITest` (eseguito da `VSetITest`, `LLSetITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(ThisContainer())`, `(newcon)`
- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `Empty` ×1 — argomenti: `(ThisContainer())`

**Come usarlo in modo completo** *(opzionale)*

```java
// XListITest (con duplicati)
Collection<?, Long> other = GetNewEmptyContainer();
other.Insert(5L); other.Insert(0L);
TestDifference(other);
```

**Flag e casi non coperti**

- **Dipende da `LLList`** (costruttore da `TraversableContainer`, `FirstNRemove`, `Exists`, `InsertIfAbsent`): se `LLList` è errata, `TestDifference` fallisce anche con un contenitore corretto.
- Non verifica che gli elementi *non* in `otherSet` siano rimasti.

#### 5.30.6 `TestIntersection`

**Firma** — `default void TestIntersection(Collection<?, Data> otherSet)`

**Cosa verifica** — Chiama `Intersection(otherSet)` e verifica che la size non aumenti e, se `otherSet != null`, che **tutti** gli elementi rimasti esistano anche in `otherSet`.

**Modalità di utilizzo** — 🟡 **PARZIALE**

È chiamato in 2 famiglia/e su 4 applicabili (orderedset, set) e **mai** in: list, sortedchain. Chiamato in `WSetITest` e `WOrderedSetITest` (vuoto e, per il set, anche non vuoto). Mai in `XListITest` e `XSortedChainITest`.

*Chiamate nei test:*

- `WSetITest` (eseguito da `VSetITest`, `LLSetITest`): `Empty` ×1, `NonEmpty` ×1 — argomenti: `(ThisContainer())`, `(newcon)`
- `WOrderedSetITest` (eseguito da `VOrderedSetITest`, `LLOrderedSetITest`): `Empty` ×1 — argomenti: `(ThisContainer())`

**Come usarlo in modo completo** *(opzionale)*

```java
// XListITest
Collection<?, Long> other = GetNewEmptyContainer();
other.Insert(1L); other.Insert(2L);
TestIntersection(other);
```

**Flag e casi non coperti**

- Verifica solo l'inclusione `risultato ⊆ otherSet`: un'implementazione che svuota il contenitore passerebbe il test.
- Per `SortedChain` esiste l'overload tipizzato (`SortedChainTest.TestIntersection`), mai usato.

### 5.31 `SetTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.collections` |
| **Classe** | `SetTest` — interfaccia (metodi `default`) |
| **Estende** | `CollectionTest` |
| **Estesa/composta da** | `OrderedSetTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.collections.Set` |
| **Famiglie concrete che la includono** | Set, OrderedSet |
| **Metodi di test propri** | 1 (✅ 0 · 🟡 0 · ❌ 1) |

```java
public interface SetTest<Data, Con extends Set<Con, Data>> extends CollectionTest<Data, Con>
```

Verifica `IsEqual` tra insiemi, aggiungendo il suo overload a `CollectionTest`.

#### 5.31.1 `TestIsEqual`

**Firma** — `default void TestIsEqual(Set<?, Data> otherContainer, boolean shouldWork)`

**Cosa verifica** — Chiama `ThisContainer().IsEqual(otherContainer)` con un `Set<?, Data>`, quindi seleziona l'overload `IsEqual(Set)`. Asserisce `true` se `shouldWork`, altrimenti `false`: due insiemi sono uguali se contengono gli stessi elementi.

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: Set, OrderedSet.

**Come usarlo in modo completo** *(opzionale)*

```java
// WSetITest
Set<?, Long> other = GetNewEmptyContainer();
// popolo 'other' con gli stessi elementi ...
TestIsEqual(other, true);
other.Insert(500L);
TestIsEqual(other, false);
```

**Flag e casi non coperti**

- Mai usato (né il ramo `true` né quello `false`).
- Condivide il nome con `TraversableContainerTest.TestIsEqual` e `SequenceTest.TestIsEqual`: il tipo del parametro (`Set`) seleziona l'overload.

### 5.32 `ChainTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.collections` |
| **Classe** | `ChainTest` — interfaccia (metodi `default`) |
| **Estende** | `CollectionTest`, `RemovableAtSequenceTest` |
| **Estesa/composta da** | `ListTest`, `OrderedChainTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.collections.Chain` |
| **Famiglie concrete che la includono** | List, SortedChain |
| **Metodi di test propri** | 0 (✅ 0 · 🟡 0 · ❌ 0) |

```java
public interface ChainTest<Data, Con extends Chain<Con, Data>> extends CollectionTest<Data, Con>, RemovableAtSequenceTest<Data, Con>
```

Interfaccia di **sola composizione**: unisce `CollectionTest` e `RemovableAtSequenceTest`. Nessun metodo proprio.

*Nessun metodo di test proprio.* Eredita da: `CollectionTest`, `ClearableContainerTest`, `ContainerTest`, `InsertableContainerTest`, `RemovableContainerTest`, `IterableContainerTest`, `TraversableContainerTest`, `MembershipContainerTest`, `RemovableAtSequenceTest`, `SequenceTest`.

### 5.33 `ListTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.collections` |
| **Classe** | `ListTest` — interfaccia (metodi `default`) |
| **Estende** | `ChainTest`, `MutableSequenceTest`, `InsertableAtSequenceTest` |
| **Estesa/composta da** | `OrderedListTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.collections.List` |
| **Famiglie concrete che la includono** | List |
| **Metodi di test propri** | 0 (✅ 0 · 🟡 0 · ❌ 0) |

```java
public interface ListTest<Data, Con extends List<Con, Data>> extends ChainTest<Data, Con>, MutableSequenceTest<Data, Con>, InsertableAtSequenceTest<Data, Con>
```

Interfaccia di **sola composizione**: unisce `ChainTest`, `MutableSequenceTest` e `InsertableAtSequenceTest`. Nessun metodo proprio.

*Nessun metodo di test proprio.* Eredita da: `CollectionTest`, `ClearableContainerTest`, `ContainerTest`, `InsertableContainerTest`, `RemovableContainerTest`, `IterableContainerTest`, `TraversableContainerTest`, `MembershipContainerTest`, `RemovableAtSequenceTest`, `SequenceTest`, `MutableSequenceTest`, `MutableIterableContainerTest`, `InsertableAtSequenceTest`.

### 5.34 `OrderedCollectionTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.collections.ordered` |
| **Classe** | `OrderedCollectionTest` — interfaccia (metodi `default`) |
| **Estende** | `CollectionTest`, `OrderedRemovableContainerTest`, `OrderedIterableContainerTest` |
| **Estesa/composta da** | `OrderedSetTest`, `OrderedChainTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.collections.ordered.OrderedCollection` |
| **Famiglie concrete che la includono** | SortedChain, OrderedSet |
| **Metodi di test propri** | 0 (✅ 0 · 🟡 0 · ❌ 0) |

```java
public interface OrderedCollectionTest<Data extends Comparable<? super Data>, Con extends OrderedCollection<Con, Data>> extends CollectionTest<Data, Con>, OrderedRemovableContainerTest<Data, Con>, OrderedIterableContainerTest<Data, Con>
```

Interfaccia di **sola composizione**: unisce `CollectionTest`, `OrderedRemovableContainerTest` e `OrderedIterableContainerTest`. Nessun metodo proprio.

*Nessun metodo di test proprio.* Eredita da: `CollectionTest`, `ClearableContainerTest`, `ContainerTest`, `InsertableContainerTest`, `RemovableContainerTest`, `IterableContainerTest`, `TraversableContainerTest`, `MembershipContainerTest`, `OrderedRemovableContainerTest`, `OrderedContainerTest`.

### 5.35 `OrderedSetTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.collections.ordered` |
| **Classe** | `OrderedSetTest` — interfaccia (metodi `default`) |
| **Estende** | `SetTest`, `OrderedCollectionTest` |
| **Estesa/composta da** | — (nessuna) |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.collections.ordered.OrderedSet` |
| **Famiglie concrete che la includono** | OrderedSet |
| **Metodi di test propri** | 0 (✅ 0 · 🟡 0 · ❌ 0) |

```java
public interface OrderedSetTest<Data extends Comparable<? super Data>, Con extends OrderedSet<Con, Data>> extends SetTest<Data, Con>, OrderedCollectionTest<Data, Con>
```

Interfaccia di **sola composizione**: unisce `SetTest` e `OrderedCollectionTest`. Nessun metodo proprio.

*Nessun metodo di test proprio.* Eredita da: `SetTest`, `CollectionTest`, `ClearableContainerTest`, `ContainerTest`, `InsertableContainerTest`, `RemovableContainerTest`, `IterableContainerTest`, `TraversableContainerTest`, `MembershipContainerTest`, `OrderedRemovableContainerTest`, `OrderedContainerTest`.

### 5.36 `OrderedChainTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.collections.ordered` |
| **Classe** | `OrderedChainTest` — interfaccia (metodi `default`) |
| **Estende** | `ChainTest`, `OrderedCollectionTest`, `OrderedRemovableAtSequenceTest` |
| **Estesa/composta da** | `SortedChainTest`, `OrderedListTest` |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.collections.ordered.OrderedChain` |
| **Famiglie concrete che la includono** | SortedChain |
| **Metodi di test propri** | 0 (✅ 0 · 🟡 0 · ❌ 0) |

```java
public interface OrderedChainTest<Data extends Comparable<? super Data>, Con extends OrderedChain<Con, Data>> extends ChainTest<Data, Con>, OrderedCollectionTest<Data, Con>, OrderedRemovableAtSequenceTest<Data, Con>
```

Interfaccia di **sola composizione**: unisce `ChainTest`, `OrderedCollectionTest` e `OrderedRemovableAtSequenceTest`. Nessun metodo proprio.

*Nessun metodo di test proprio.* Eredita da: `CollectionTest`, `ClearableContainerTest`, `ContainerTest`, `InsertableContainerTest`, `RemovableContainerTest`, `IterableContainerTest`, `TraversableContainerTest`, `MembershipContainerTest`, `RemovableAtSequenceTest`, `SequenceTest`, `OrderedRemovableContainerTest`, `OrderedContainerTest`, `OrderedSequenceTest`.

### 5.37 `OrderedListTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.collections.ordered` |
| **Classe** | `OrderedListTest` — interfaccia (metodi `default`) |
| **Estende** | `ListTest`, `OrderedChainTest` |
| **Estesa/composta da** | — (nessuna) |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.collections.ordered.OrderedList` |
| **Famiglie concrete che la includono** | **nessuna** |
| **Metodi di test propri** | 0 (✅ 0 · 🟡 0 · ❌ 0) |

```java
public interface OrderedListTest<Data extends Comparable<? super Data>, Con extends OrderedList<Con, Data>> extends ListTest<Data, Con>, OrderedChainTest<Data, Con>
```

Interfaccia di **sola composizione**: unisce `ListTest` e `OrderedChainTest`. Nessun metodo proprio. **Non è ereditata da nessuna famiglia concreta** (non esiste una classe `OrderedList` di test).

*Nessun metodo di test proprio.* Eredita da: `CollectionTest`, `ClearableContainerTest`, `ContainerTest`, `InsertableContainerTest`, `RemovableContainerTest`, `IterableContainerTest`, `TraversableContainerTest`, `MembershipContainerTest`, `RemovableAtSequenceTest`, `SequenceTest`, `MutableSequenceTest`, `MutableIterableContainerTest`, `InsertableAtSequenceTest`, `OrderedRemovableContainerTest`, `OrderedContainerTest`, `OrderedSequenceTest`.

### 5.38 `SortedChainTest`

| Campo | Valore |
|---|---|
| **Package** | `zapsdtest.testframework.containers.collections.ordered` |
| **Classe** | `SortedChainTest` — interfaccia (metodi `default`) |
| **Estende** | `OrderedChainTest`, `SortedSequenceTest` |
| **Estesa/composta da** | — (nessuna) |
| **Interfaccia `apsd` verificata** | `apsd.interfaces.containers.collections.ordered.SortedChain` |
| **Famiglie concrete che la includono** | SortedChain |
| **Metodi di test propri** | 1 (✅ 0 · 🟡 0 · ❌ 1) |

```java
public interface SortedChainTest<Data extends Comparable<? super Data>, Con extends SortedChain<Con, Data>> extends OrderedChainTest<Data, Con>, SortedSequenceTest<Data, Con>
```

Verifica la catena ordinata: aggiunge l'overload `TestIntersection(SortedChain)` e compone `OrderedChainTest` e `SortedSequenceTest`.

#### 5.38.1 `TestIntersection`

**Firma** — `default void TestIntersection(SortedChain<?, Data> otherSet)`

**Cosa verifica** — Ha lo stesso corpo di `CollectionTest.TestIntersection` ma con parametro di tipo `SortedChain<?, Data>`: serve a invocare l'overload `Intersection(SortedChain)` della catena ordinata (sfruttando l'ordinamento).

**Modalità di utilizzo** — ❌ **ASSENTE**

Non è chiamato da nessuno scenario di `simpletest` né da `ContainerBaseTest`. Sarebbe applicabile alle famiglie: SortedChain.

**Come usarlo in modo completo** *(opzionale)*

```java
// XSortedChainITest
SortedChain<?, Long> other = GetNewEmptyContainer();
other.Insert(1L); other.Insert(2L);
TestIntersection(other);
```

**Flag e casi non coperti**

- Mai usato: l'intersezione ottimizzata delle catene ordinate non è coperta.
- Stesso limite di `CollectionTest.TestIntersection`: verifica solo l'inclusione.

## 6. Le classi di `simpletest` che usano il framework

Questa sezione descrive **chi chiama** i metodi di test: gli scenari delle 8 classi generiche «I». Sono la fonte dei dati di utilizzo della sezione 5.

### 6.1 Schema di ogni classe «I»

```java
abstract public class XVectorITest<Con extends Vector<Con, Long>> extends XVectorTest<Con, Long> {
  @Override public void NewNonEmptyContainer() { AddTest(13); NewEmptyContainer(); /* chiamate TestXxx */ }

  @Nested public class VectorBasics {
    @Test public void Empty()    { AddTest(9);  NewEmptyContainer();    /* chiamate TestXxx */ }
    @Test public void NonEmpty() { AddTest(29); NewNonEmptyContainer(); /* chiamate TestXxx */ }
  }
}
```

Ogni scenario dichiara con `AddTest` il numero di test attesi e poi li chiama. In `NewNonEmptyContainer` gli inserimenti sono a loro volta `TestInsert`/`TestSetAt`/…, quindi contano come test. Oltre agli scenari propri, tutte le classi eseguono i due scenari `ContainerBasics` ereditati da `ContainerBaseTest`.

### 6.2 Famiglia Vector — `XVectorITest`

| | |
|---|---|
| **Package** | `zapsdtest.simpletest.apsd.classes.containers.sequences.generic` |
| **Classe** | `XVectorITest` (astratta) |
| **Estende** | `XVectorTest` → `ContainerBaseTest` + `VectorTest` |
| **Classi concrete** | `VectorITest`, `CircularVectorITest` |

Costruisce un vettore statico di 5 elementi con `Realloc`, `Swap` e `Set*` (contenuto finale **[4,3,2,0,1]**). Lo scenario `Empty` verifica le eccezioni di lettura/scrittura sul vettore vuoto; `NonEmpty` esercita letture, `Fold`, `Realloc` (riduzione e ampliamento), `ShiftRight/Left` e `Clear`.

<details><summary><b>NewNonEmptyContainer</b> (15 istruzioni)</summary>

```java
AddTest(13);
NewEmptyContainer();
TestSetFirst(0L, true);
TestRealloc(1L);
TestSetFirst(0L, false);
TestRealloc(5L);
TestSize(5, false);
TestSwap(Natural.ZERO, Natural.Of(3), false);
TestSetFirst(4L, false);
TestSetAt(3L, Natural.Of(1), false);
TestSetAt(2L, Natural.Of(2), false);
TestSetAt(1L, Natural.Of(5), true);
TestSetLast(1L, false);
TestSize(5, false);
TestPrintContent("Initial Static Vector");
```

</details>

<details><summary><b>Scenario `Empty`</b> (11 istruzioni)</summary>

```java
AddTest(9);
NewEmptyContainer();
TestGetFirst(0L, true);
TestGetLast(0L, true);
TestSetFirst(0L, true);
TestSetLast(0L, true);
TestGetAt(Natural.Of(1), 0L, true);
TestSetAt(0L, Natural.Of(2), true);
TestExists(4L, false);
TestPrintContent("");
TestFoldBackward((dat, acc) -> acc + dat, 0L, 0L);
```

</details>

<details><summary><b>Scenario `NonEmpty`</b> (31 istruzioni)</summary>

```java
AddTest(29);
NewNonEmptyContainer();
TestGetFirst(4L, false);
TestGetLast(1L, false);
TestSetFirst(5L, false);
TestSetLast(4L, false);
TestExists(4L, true);
TestFoldForward((dat, acc) -> acc + dat, 0L, 14L);
TestFoldForward((dat, acc) -> acc * dat, 1L, 0L);
TestGetAt(Natural.Of(3), 0L, false);
TestSetAt(1L, Natural.Of(3), false);
TestFoldForward((dat, acc) -> acc * dat, 1L, 120L);
TestPrintContent("");
TestRealloc(2L);
TestPrintContent("");
TestFoldForward((dat, acc) -> acc * dat, 1L, 15L);
TestRealloc(4L);
TestShiftRight(Natural.ONE, Natural.Of(2));
TestPrintContent("");
TestShiftLeft(Natural.ZERO, Natural.ONE);
TestPrintContent("");
TestSize(4L, false);
TestShiftRight(Natural.ZERO, Natural.Of(2));
TestSize(4L, false);
TestPrintContent("");
TestSetAt(5L, Natural.Of(3), false);
TestPrintContent("");
TestShiftRight(Natural.ZERO, Natural.Of(10));
TestPrintContent("");
TestClear();
TestSize(0L, false);
```

</details>

### 6.3 Famiglia DynVector — `XDynVectorITest`

| | |
|---|---|
| **Package** | `zapsdtest.simpletest.apsd.classes.containers.sequences.generic` |
| **Classe** | `XDynVectorITest` (astratta) |
| **Estende** | `XDynVectorTest` → `ContainerBaseTest` + `DynVectorTest` |
| **Classi concrete** | `DynVectorITest`, `DynCircularVectorITest` |

Stesso vettore [4,3,2,0,1], ma creato con `Expand` invece di `Realloc`. Lo scenario `NonEmpty` aggiunge `ShiftFirstRight/LastRight` e termina con `Clear`. Contiene l'errore di conteggio `AddTest(34)` (§7, H).

<details><summary><b>NewNonEmptyContainer</b> (15 istruzioni)</summary>

```java
AddTest(13);
NewEmptyContainer();
TestSetFirst(0L, true);
TestExpandWithNumber(1L);
TestSetFirst(0L, false);
TestExpandWithNumber(4L);
TestSize(5, false);
TestSwap(Natural.ZERO, Natural.Of(3), false);
TestSetFirst(4L, false);
TestSetAt(3L, Natural.Of(1), false);
TestSetAt(2L, Natural.Of(2), false);
TestSetAt(1L, Natural.Of(5), true);
TestSetLast(1L, false);
TestSize(5, false);
TestPrintContent("Initial Dynamic Vector");
```

</details>

<details><summary><b>Scenario `Empty`</b> (11 istruzioni)</summary>

```java
AddTest(9);
NewEmptyContainer();
TestGetFirst(0L, true);
TestGetLast(0L, true);
TestSetFirst(0L, true);
TestSetLast(0L, true);
TestGetAt(Natural.Of(1), 0L, true);
TestSetAt(0L, Natural.Of(2), true);
TestExists(4L, false);
TestPrintContent("");
TestFoldBackward((dat, acc) -> acc + dat, 0L, 0L);
```

</details>

<details><summary><b>Scenario `NonEmpty`</b> (40 istruzioni)</summary>

```java
AddTest(34);
NewNonEmptyContainer();
TestGetFirst(4L, false);
TestGetLast(1L, false);
TestSetFirst(5L, false);
TestSetLast(4L, false);
TestExists(4L, true);
TestFoldForward((dat, acc) -> acc + dat, 0L, 14L);
TestFoldForward((dat, acc) -> acc * dat, 1L, 0L);
TestGetAt(Natural.Of(3), 0L, false);
TestSetAt(1L, Natural.Of(3), false);
TestFoldForward((dat, acc) -> acc * dat, 1L, 120L);
TestPrintContent("");
TestShiftRight(Natural.ONE, Natural.ONE);
TestPrintContent("");
TestShiftLeft(Natural.ONE, Natural.ONE);
TestPrintContent("");
TestSetAt(5L, Natural.ZERO, false);
TestSetAt(6L, Natural.Of(4), false);
TestRealloc(2L);
TestPrintContent("");
TestFoldForward((dat, acc) -> acc * dat, 1L, 15L);
TestRealloc(4L);
TestShiftRight(Natural.ONE, Natural.Of(2));
TestPrintContent("");
TestSize(2L, false);
TestShiftLeft(Natural.ZERO, Natural.ONE);
TestSize(2L, false);
TestShiftRight(Natural.ZERO, Natural.Of(2));
TestPrintContent("");
TestShiftFirstRight();
TestShiftLastRight();
TestSize(2L, false);
TestPrintContent("");
TestSetAt(5L, Natural.Of(1), false);
TestPrintContent("");
TestShiftRight(Natural.ZERO, Natural.Of(10));
TestPrintContent("");
TestClear();
TestSize(0L, false);
```

</details>

### 6.4 Famiglia List — `XListITest`

| | |
|---|---|
| **Package** | `zapsdtest.simpletest.apsd.classes.containers.collections.concretecollections.generic` |
| **Classe** | `XListITest` (astratta) |
| **Estende** | `XListTest` → `ContainerBaseTest` + `ListTest` |
| **Classi concrete** | `VListITest`, `LLListITest` |

Costruisce la lista [1,2,5,0,4,9,0,5,1] con `Insert`, `InsertFirst`, `InsertLast` (si deduce che `Insert` accoda). `Empty` prova eccezioni e rimozioni su lista vuota; `NonEmpty` verifica `Get/Set`, `Fold`, `RemoveFirst/Last`, `AtNRemove`, `InsertAt`, `Clear`.

<details><summary><b>NewNonEmptyContainer</b> (13 istruzioni)</summary>

```java
AddTest(11);
NewEmptyContainer();
TestInsert(0L, true);
TestInsertLast(4L);
TestInsertFirst(5L);
TestInsertLast(9L);
TestInsertFirst(2L);
TestInsertFirst(1L);
TestInsert(0L, true);
TestInsert(5L, true);
TestInsertLast(1L);
TestSize(9, false);
TestPrintContent("Initial List");
```

</details>

<details><summary><b>Scenario `Empty`</b> (14 istruzioni)</summary>

```java
AddTest(12);
NewEmptyContainer();
TestGetFirst(0L, true);
TestGetLast(0L, true);
TestSetFirst(0L, true);
TestSetLast(0L, true);
TestGetAt(Natural.Of(1), 0L, true);
TestSetAt(0L, Natural.Of(2), true);
TestExists(0L, false);
TestPrintContent("");
TestFoldBackward((dat, acc) -> acc + dat, 0L, 0L);
TestRemove(0L, false);
TestRemoveFirst();
TestRemoveLast();
```

</details>

<details><summary><b>Scenario `NonEmpty`</b> (26 istruzioni)</summary>

```java
AddTest(24);
NewNonEmptyContainer();
TestGetFirst(1L, false);
TestGetLast(1L, false);
TestSetFirst(2L, false);
TestSetLast(6L, false);
TestGetAt(Natural.Of(4), 4L, false);
TestSetAt(3L, Natural.Of(4), false);
TestExists(5L, true);
TestPrintContent("");
TestFoldForward((dat, acc) -> acc + dat, 0L, 32L);
TestFoldBackward((dat, acc) -> acc + dat, 0L, 32L);
TestRemoveFirst();
TestFoldForward((dat, acc) -> acc + dat, 0L, 30L);
TestRemoveLast();
TestFoldForward((dat, acc) -> acc + dat, 0L, 24L);
TestAtNRemove(Natural.Of(5), 0L, false);
TestFoldBackward((dat, acc) -> acc + dat, 0L, 24L);
TestSize(6, false);
TestInsertAt(5L, Natural.Of(6), false);
TestPrintContent("");
TestFoldBackward((dat, acc) -> acc + dat, 0L, 29L);
TestInsertAt(5L, Natural.Of(4), false);
TestFoldBackward((dat, acc) -> acc + dat, 0L, 34L);
TestClear();
TestSize(0, false);
```

</details>

### 6.5 Famiglia SortedChain — `XSortedChainITest`

| | |
|---|---|
| **Package** | `zapsdtest.simpletest.apsd.classes.containers.collections.concretecollections.generic` |
| **Classe** | `XSortedChainITest` (astratta) |
| **Estende** | `XSortedChainTest` → `ContainerBaseTest` + `SortedChainTest` |
| **Classi concrete** | `VSortedChainITest`, `LLSortedChainITest` |

Inserisce 9 valori (con duplicati) in disordine e si aspetta la catena ordinata [0,0,1,1,2,4,5,5,9]. Verifica `GetFirst/Last/At`, `Fold`, rimozioni in testa/coda/posizione, nuovo `Insert` e `Successor`.

<details><summary><b>NewNonEmptyContainer</b> (13 istruzioni)</summary>

```java
AddTest(11);
NewEmptyContainer();
TestInsert(4L, true);
TestInsert(0L, true);
TestInsert(5L, true);
TestInsert(9L, true);
TestInsert(2L, true);
TestInsert(1L, true);
TestInsert(0L, true);
TestInsert(5L, true);
TestInsert(1L, true);
TestSize(9, false);
TestPrintContent("Initial Sorted Chain");
```

</details>

<details><summary><b>Scenario `Empty`</b> (11 istruzioni)</summary>

```java
AddTest(9);
NewEmptyContainer();
TestGetFirst(0L, true);
TestGetLast(0L, true);
TestGetAt(Natural.Of(1), 0L, true);
TestExists(0L, false);
TestPrintContent("");
TestFoldBackward((dat, acc) -> acc + dat, 0L, 0L);
TestRemove(0L, false);
TestRemoveFirst();
TestRemoveLast();
```

</details>

<details><summary><b>Scenario `NonEmpty`</b> (22 istruzioni)</summary>

```java
AddTest(20);
NewNonEmptyContainer();
TestGetFirst(0L, false);
TestGetLast(9L, false);
TestGetAt(Natural.Of(4), 2L, false);
TestExists(4L, true);
TestPrintContent("");
TestFoldForward((dat, acc) -> acc + dat, 0L, 27L);
TestFoldBackward((dat, acc) -> acc + dat, 0L, 27L);
TestRemoveFirst();
TestFoldForward((dat, acc) -> acc + dat, 0L, 27L);
TestRemoveLast();
TestFoldForward((dat, acc) -> acc + dat, 0L, 18L);
TestAtNRemove(Natural.Of(5), 5L, false);
TestFoldBackward((dat, acc) -> acc + dat, 0L, 13L);
TestSize(6, false);
TestInsert(3L, true);
TestPrintContent("");
TestSuccessor(6L, null);
TestFoldBackward((dat, acc) -> acc + dat, 0L, 16L);
TestClear();
TestSize(0, false);
```

</details>

### 6.6 Famiglia Set — `WSetITest`

| | |
|---|---|
| **Package** | `zapsdtest.simpletest.apsd.classes.containers.collections.abstractcollections.generic` |
| **Classe** | `WSetITest` (astratta) |
| **Estende** | `WSetTest` → `ContainerBaseTest` + `SetTest` |
| **Classi concrete** | `VSetITest`, `LLSetITest` |

Inserisce {4,0,3,1,2} provando i duplicati (`TestInsert(x,false)`). `NonEmpty` esercita `Union`, `Difference`, `Intersection` con un secondo insieme {3,1,5} ottenuto da `GetNewEmptyContainer()`.

<details><summary><b>NewNonEmptyContainer</b> (12 istruzioni)</summary>

```java
AddTest(10);
NewEmptyContainer();
TestInsert(4L, true);
TestInsert(0L, true);
TestInsert(4L, false);
TestInsert(3L, true);
TestInsert(1L, true);
TestInsert(3L, false);
TestInsert(2L, true);
TestInsert(0L, false);
TestSize(5, false);
TestPrintContent("Initial Set");
```

</details>

<details><summary><b>Scenario `Empty`</b> (8 istruzioni)</summary>

```java
AddTest(6);
NewEmptyContainer();
TestExists(0L, false);
TestFilter(dat -> false);
TestUnion(ThisContainer());
TestIntersection(ThisContainer());
TestDifference(ThisContainer());
TestSize(0, false);
```

</details>

<details><summary><b>Scenario `NonEmpty`</b> (44 istruzioni)</summary>

```java
AddTest(38);
NewNonEmptyContainer();
Set<?, Long> newcon = GetNewEmptyContainer();
newcon.Insert(3L);
newcon.Insert(1L);
newcon.Insert(5L);
TestInsert(-1L, true);
TestExists(1L, true);
TestExists(2L, true);
TestExists(3L, true);
TestExists(5L, false);
TestUnion(newcon);
TestExists(1L, true);
TestExists(3L, true);
TestExists(5L, true);
TestSize(7, false);
TestDifference(newcon);
TestExists(1L, false);
TestExists(3L, false);
TestExists(5L, false);
TestSize(4, false);
TestUnion(newcon);
TestExists(1L, true);
TestExists(3L, true);
TestExists(5L, true);
TestSize(7, false);
TestAnyNull(false);
TestIntersection(newcon);
TestExists(-1L, false);
TestExists(2L, false);
TestSize(3, false);
TestInsert(4L, true);
TestInsert(0L, true);
TestInsert(4L, false);
TestInsert(3L, false);
TestInsert(1L, false);
TestInsert(3L, false);
TestInsert(2L, true);
TestInsert(0L, false);
TestInsert(5L, false);
TestPrintContent("");
TestSize(6, false);
TestClear();
TestSize(0, false);
```

</details>

### 6.7 Famiglia OrderedSet — `WOrderedSetITest`

| | |
|---|---|
| **Package** | `zapsdtest.simpletest.apsd.classes.containers.collections.abstractcollections.generic` |
| **Classe** | `WOrderedSetITest` (astratta) |
| **Estende** | `WOrderedSetTest` → `ContainerBaseTest` + `OrderedSetTest` |
| **Classi concrete** | `VOrderedSetITest`, `LLOrderedSetITest` |

Come il set ma con elementi ordinati {0,1,2,3,4}. `NonEmpty` verifica `Min/Max`, le rimozioni ordinate, `Predecessor/Successor` (anche su elementi assenti), `Remove`, `Fold` e `Clear`.

<details><summary><b>NewNonEmptyContainer</b> (12 istruzioni)</summary>

```java
AddTest(10);
NewEmptyContainer();
TestInsert(4L, true);
TestInsert(0L, true);
TestInsert(4L, false);
TestInsert(3L, true);
TestInsert(1L, true);
TestInsert(3L, false);
TestInsert(2L, true);
TestInsert(0L, false);
TestSize(5, false);
TestPrintContent("Initial Ordered Set");
```

</details>

<details><summary><b>Scenario `Empty`</b> (10 istruzioni)</summary>

```java
AddTest(8);
NewEmptyContainer();
TestExists(0L, false);
TestFilter(dat -> false);
TestUnion(ThisContainer());
TestIntersection(ThisContainer());
TestDifference(ThisContainer());
TestSize(0, false);
TestMin(null);
TestMax(null);
```

</details>

<details><summary><b>Scenario `NonEmpty`</b> (37 istruzioni)</summary>

```java
AddTest(35);
NewNonEmptyContainer();
TestMin(0L);
TestMax(4L);
TestRemoveMin();
TestMinNRemove(1L);
TestInsert(-1L, true);
TestInsert(1L, true);
TestMin(-1L);
TestMaxNRemove(4L);
TestSize(4, false);
TestInsert(6L, true);
TestSize(5, false);
TestMax(6L);
TestInsert(7L, true);
TestSize(6, false);
TestExists(6L, true);
TestExists(8L, false);
TestExists(0L, false);
TestExists(-1L, true);
TestExists(2L, true);
TestRemove(5L, false);
TestRemove(2L, true);
TestExists(5L, false);
TestExists(2L, false);
TestRemoveMax();
TestPrintContent("");
TestPredecessor(4L, 3L);
TestPredecessor(5L, 3L);
TestSuccessor(2L, 3L);
TestSuccessor(4L, 6L);
TestPredecessorNRemove(7L, 6L);
TestSuccessorNRemove(0L, 1L);
TestFoldForward((dat, acc) -> acc + dat, 0L, 2L);
TestFoldBackward((dat, acc) -> acc + dat, 0L, 2L);
TestClear();
TestSize(0, false);
```

</details>

### 6.8 Famiglia Stack — `WStackITest`

| | |
|---|---|
| **Package** | `zapsdtest.simpletest.apsd.classes.containers.deqs.generic` |
| **Classe** | `WStackITest` (astratta) |
| **Estende** | `WStackTest` → `ContainerBaseTest` + `StackTest` |
| **Classi concrete** | `VStackITest`, `LLStackITest` |

Alterna `Insert` e `Push` (pila dal fondo: 4,0,3,1,2 con cima 2). `Empty` prova `Top/Pop/TopNPop` sulla pila vuota (restituisce `null`); `NonEmpty` prova `TopNPop`, `Push`, `Pop`, `Clear`.

<details><summary><b>NewNonEmptyContainer</b> (8 istruzioni)</summary>

```java
AddTest(6);
NewEmptyContainer();
TestInsert(4L, true);
TestPush(0L);
TestInsert(3L, true);
TestPush(1L);
TestInsert(2L, true);
TestSize(5, false);
```

</details>

<details><summary><b>Scenario `Empty`</b> (5 istruzioni)</summary>

```java
AddTest(3);
NewEmptyContainer();
TestTop(null);
TestPop(true);
TestTopNPop(null, true);
```

</details>

<details><summary><b>Scenario `NonEmpty`</b> (13 istruzioni)</summary>

```java
AddTest(11);
NewNonEmptyContainer();
TestSize(4, true);
TestTopNPop(2L, false);
TestTop(1L);
TestPush(5L);
TestPush(6L);
TestTop(6L);
TestTopNPop(6L, false);
TestPop(false);
TestTop(1L);
TestClear();
TestTopNPop(null, true);
```

</details>

### 6.9 Famiglia Queue — `WQueueITest`

| | |
|---|---|
| **Package** | `zapsdtest.simpletest.apsd.classes.containers.deqs.generic` |
| **Classe** | `WQueueITest` (astratta) |
| **Estende** | `WQueueTest` → `ContainerBaseTest` + `QueueTest` |
| **Classi concrete** | `VQueueITest`, `LLQueueITest` |

Alterna `Enqueue` e `Insert` (coda dalla testa: 4,0,3,1,2). `Empty` prova `Head/Dequeue/HeadNDequeue` sulla coda vuota; `NonEmpty` verifica l'ordine FIFO e `Clear`.

<details><summary><b>NewNonEmptyContainer</b> (8 istruzioni)</summary>

```java
AddTest(6);
NewEmptyContainer();
TestEnqueue(4L);
TestInsert(0L, true);
TestEnqueue(3L);
TestInsert(1L, true);
TestEnqueue(2L);
TestSize(5, false);
```

</details>

<details><summary><b>Scenario `Empty`</b> (5 istruzioni)</summary>

```java
AddTest(3);
NewEmptyContainer();
TestHead(null);
TestDequeue(true);
TestHeadNDequeue(null, true);
```

</details>

<details><summary><b>Scenario `NonEmpty`</b> (13 istruzioni)</summary>

```java
AddTest(11);
NewNonEmptyContainer();
TestSize(4, true);
TestHeadNDequeue(4L, false);
TestHead(0L);
TestEnqueue(5L);
TestEnqueue(6L);
TestHead(0L);
TestHeadNDequeue(0L, false);
TestDequeue(false);
TestHead(1L);
TestClear();
TestHeadNDequeue(null, true);
```

</details>

### 6.10 `BoxTest` (test indipendente)

| | |
|---|---|
| **Package** | `zapsdtest.simpletest.apsd.classes.utilities` |
| **Classe** | `BoxTest` |
| **Estende** | nulla — **non usa il framework** (niente `ContainerBaseTest`, nessun metodo `TestXxx` di `testframework`) |
| **Verifica** | `apsd.classes.utilities.Box` (già fornita nel template) |

Contiene 18 test JUnit diretti, raggruppati in 4 classi `@Nested`:

| Gruppo | Test | Cosa verifica |
|---|---|---|
| Constructors & Assignments | `TestDefaultConstructor` | Default constructor should initialize with null; IsNull() should return true for default constructed box |
| Constructors & Assignments | `TestParameterizedConstructor` | initial; Parameterized constructor should set the value |
| Constructors & Assignments | `TestCopyConstructor_NullSource` | Copy constructor should throw NullPointerException for null source |
| Constructors & Assignments | `TestCopyConstructor` | original; Copy constructor should copy the value; modified; Copy should be independent of original |
| Constructors & Assignments | `TestAssign_NullSource` | target; Assign should throw NullPointerException for null source |
| Constructors & Assignments | `TestAssign` | target; source; Assign should copy the value from source |
| Object | `TestEquals_NullValues` | Boxes with null values should be equal |
| Object | `TestEquals_SameValue` | value; value; Boxes with same value should be equal; Boxes with same value should have same hashCode |
| Object | `TestEquals_DifferentValues` | value1; value2; Boxes with different values should not be equal |
| Object | `TestToString` | Box(Test); toString should contain class name and value |
| Reference Interface | `TestGet_NullValue` | Get() should return null for uninitialized box |
| Reference Interface | `TestGet_WithValue` | Get() should return the stored value |
| Reference Interface | `TestIsNull_NullValue` | IsNull() should return true for box with null value |
| Reference Interface | `TestIsNull_WithValue` | IsNull() should return false for box with value |
| MutableReference Interface | `TestSet_NullValue` | Get() should return null after Set(null); IsNull() should return true after Set(null) |
| MutableReference Interface | `TestGetNSet` | GetNSet should return the old value; Get() should return the new value after GetNSet(...) |
| MutableReference Interface | `TestSet_NewValue` | New Value; Get() should return the new value after Set(...) |
| MutableReference Interface | `TestGetNSet_Null` | GetNSet should return the old value; Get() should return null after GetNSet(null) |

## 7. Anomalie e limiti riscontrati nel framework

Elenco di quanto emerso dalla lettura del codice. Le voci A–E sono **difetti probabili** del framework (rilevanti se si usano i metodi interessati); le voci F–K sono osservazioni di coerenza.

| # | Dove | Descrizione | Effetto |
|---|---|---|---|
| A | `SortedTraversableContainerTest.TestSortedOrderViaTraverse` | L'asserzione è `assertTrue(TraverseForward(...))`, ma il predicato restituisce `true` solo se trova un'**inversione**; `TraverseForward` restituisce `true` quando trova un elemento che soddisfa il predicato (stessa semantica di `TestAnyNull`). | Su un contenitore **ordinato** il test fallirebbe. Latente perché mai chiamato. Correzione: `assertFalse`. |
| B | `MutableSequenceTest.TestGetNSetAt`, `TestGetNSetFirst`, `TestGetNSetLast` | Nel ramo `edgeCase` chiamano `SetAt/SetFirst/SetLast` invece di `GetNSet*`. | Il ramo `edgeCase=true` non verifica la gestione errori dei metodi `GetNSet*`. |
| C | `MutableSequenceTest.TestSwap` | Nel ramo `edgeCase` esegue `GetAt(first)` e `GetAt(second)`, non `Swap`. | `Swap` con posizioni fuori limite non è verificato. |
| D | `VectorTest.TestShiftLeft(start, end, number)` | Verifica che i `null` siano nelle **ultime** `number` celle; vale solo se `end == Size()` (per il diagramma l'intervallo è `[start, end)` e i `null` finiscono in `[end-number, end)`). | Falso errore con `end < Size()`. |
| E | `CollectionTest.TestDifference` | Per costruire il controllo usa `LLList` (costruttore di copia, `FirstNRemove`, `Exists`, `InsertIfAbsent`). | Il test dipende dalla correttezza di una classe **diversa** da quella testata. |
| F | `TestAllInserted` vs `TestAllRemoved` | Se l'operazione di massa fallisce, `AllInserted` ammette inserimenti parziali (`size < initial + other.Size()`), `AllRemoved` pretende nessuna modifica (`size == initial`). | Contratto asimmetrico. |
| G | `TestGrow`, `TestShrink`, `TestBIterator`, `TestBackwardIteration`, `TestAllInserted` | Messaggi d'errore non allineati alle asserzioni («plus one», «should not increase», «FIterator», «forwards», «should not change»). | Solo diagnostica fuorviante. |
| H | `XDynVectorITest.NonEmpty` | `AddTest(34)` ma 38 chiamate `Test*` (47 dichiarati contro 51 reali con la `NewNonEmptyContainer`). | `Errors` mostra `-4` per `DynVector` e `DynCircularVector`. |
| I | `GetNewNonEmptyContainer(TraversableContainer)` | Definito (senza `@Override`) in tutte e 16 le classi concrete, ma **non è dichiarato** in `ContainerBaseTest` né chiamato da nessuno. `GetNewEmptyContainer()` è usato solo da `WSetITest`. | Codice morto. |
| J | Gerarchia dei test | `OrderedListTest` e `SortedRemovableAtSequenceTest` non sono ereditati da nessuna famiglia concreta; `SortedChainTest` non estende `SortedRemovableAtSequenceTest` (diversamente da `SortedChain` nelle interfacce `apsd`). | Interfacce di test orfane. |
| K | `makefile` | I target `runtestfull*` e `runtestexer` puntano a pacchetti non presenti; `winbuild.ps1` non definisce `runtestseq/deq/col`. | Target che non eseguono nulla. |

## 8. Copertura mancante per famiglia e come colmarla

Per ogni famiglia: i metodi di test **applicabili** (cioè raggiunti dalla sua catena di interfacce) che nessuno scenario chiama. Aggiungerli nelle classi «I» (sezione 6) porta la famiglia a una copertura completa delle chiamate.

### Vector — `XVectorITest` (`VectorITest`, `CircularVectorITest`)

Applicabili: **57** · chiamati: **19** · mancanti: **38**

- `TraversableContainerTest`: `TestTraverseForwardNullPredicate`, `TestTraverseBackwardNullPredicate`, `TestTraverseForward`, `TestTraverseBackward`, `TestFoldForwardNullAccumulator`, `TestFoldBackwardNullAccumulator`, `TestMultiplicity`, `TestIsEqualSelf`, `TestIsEqual`, `TestAnyNull`
- `ClearableContainerTest`: `TestDoubleClear`
- `IterableContainerTest`: `TestFIterator`, `TestBIterator`, `TestForwardIteration`, `TestBackwardIteration`
- `MembershipContainerTest`: `TestExistsNull`
- `MutableIterableContainerTest`: `TestSetCurrentForward`, `TestSetCurrentBackward`
- `ReallocableContainerTest`: `TestCapacity`, `TestGrow`, `TestGrowWithNumber`, `TestShrink`
- `VectorTest`: `TestShiftLeft/3`, `TestShiftLeft/1`, `TestShiftFirstLeft`, `TestShiftLastLeft`, `TestShiftRight/3`, `TestShiftRight/1`, `TestShiftFirstRight`, `TestShiftLastRight`
- `MutableSequenceTest`: `TestGetNSetAt`, `TestGetNSetFirst`, `TestGetNSetLast`
- `SequenceTest`: `TestSearch`, `TestIsInBound`, `TestExcIfOutOfBound`, `TestIsEqual`, `TestSubSequence`

### DynVector — `XDynVectorITest` (`DynVectorITest`, `DynCircularVectorITest`)

Applicabili: **78** · chiamati: **22** · mancanti: **56**

- `TraversableContainerTest`: `TestTraverseForwardNullPredicate`, `TestTraverseBackwardNullPredicate`, `TestTraverseForward`, `TestTraverseBackward`, `TestFoldForwardNullAccumulator`, `TestFoldBackwardNullAccumulator`, `TestMultiplicity`, `TestIsEqualSelf`, `TestIsEqual`, `TestAnyNull`
- `RemovableContainerTest`: `TestRemove`, `TestAllRemoved`, `TestSomeRemoved`
- `InsertableContainerTest`: `TestInsert`, `TestAllInserted`, `TestSomeInserted`
- `ClearableContainerTest`: `TestDoubleClear`
- `IterableContainerTest`: `TestFIterator`, `TestBIterator`, `TestForwardIteration`, `TestBackwardIteration`
- `ResizableContainerTest`: `TestExpand`, `TestReduce`, `TestReduceWithNumber`
- `MembershipContainerTest`: `TestExistsNull`
- `MutableIterableContainerTest`: `TestSetCurrentForward`, `TestSetCurrentBackward`
- `ReallocableContainerTest`: `TestCapacity`, `TestGrow`, `TestGrowWithNumber`, `TestShrink`
- `DynVectorTest`: `TestInsertAtWithAutoExpansion`, `TestAtNRemoveWithAutoReduction`
- `VectorTest`: `TestShiftLeft/3`, `TestShiftLeft/1`, `TestShiftFirstLeft`, `TestShiftLastLeft`, `TestShiftRight/3`, `TestShiftRight/1`
- `MutableSequenceTest`: `TestGetNSetAt`, `TestGetNSetFirst`, `TestGetNSetLast`
- `SequenceTest`: `TestSearch`, `TestIsInBound`, `TestExcIfOutOfBound`, `TestIsEqual`, `TestSubSequence`
- `RemovableAtSequenceTest`: `TestRemoveAt`, `TestAtNRemove`, `TestRemoveFirst`, `TestFirstNRemove`, `TestRemoveLast`, `TestLastNRemove`
- `InsertableAtSequenceTest`: `TestInsertAt`, `TestInsertFirst`, `TestInsertLast`

### List — `XListITest` (`VListITest`, `LLListITest`)

Applicabili: **63** · chiamati: **23** · mancanti: **40**

- `TraversableContainerTest`: `TestTraverseForwardNullPredicate`, `TestTraverseBackwardNullPredicate`, `TestTraverseForward`, `TestTraverseBackward`, `TestFoldForwardNullAccumulator`, `TestFoldBackwardNullAccumulator`, `TestMultiplicity`, `TestIsEqualSelf`, `TestIsEqual`, `TestAnyNull`
- `RemovableContainerTest`: `TestAllRemoved`, `TestSomeRemoved`
- `InsertableContainerTest`: `TestAllInserted`, `TestSomeInserted`
- `ClearableContainerTest`: `TestDoubleClear`
- `IterableContainerTest`: `TestFIterator`, `TestBIterator`, `TestForwardIteration`, `TestBackwardIteration`
- `MembershipContainerTest`: `TestExistsNull`
- `MutableIterableContainerTest`: `TestSetCurrentForward`, `TestSetCurrentBackward`
- `CollectionTest`: `TestInsertIfAbsent`, `TestRemoveOccurrences`, `TestFilter`, `TestUnion`, `TestDifference`, `TestIntersection`
- `MutableSequenceTest`: `TestGetNSetAt`, `TestGetNSetFirst`, `TestGetNSetLast`, `TestSwap`
- `SequenceTest`: `TestSearch`, `TestIsInBound`, `TestExcIfOutOfBound`, `TestIsEqual`, `TestSubSequence`
- `RemovableAtSequenceTest`: `TestRemoveAt`, `TestFirstNRemove`, `TestLastNRemove`

### SortedChain — `XSortedChainITest` (`VSortedChainITest`, `LLSortedChainITest`)

Applicabili: **68** · chiamati: **18** · mancanti: **50**

- `TraversableContainerTest`: `TestTraverseForwardNullPredicate`, `TestTraverseBackwardNullPredicate`, `TestTraverseForward`, `TestTraverseBackward`, `TestFoldForwardNullAccumulator`, `TestFoldBackwardNullAccumulator`, `TestMultiplicity`, `TestIsEqualSelf`, `TestIsEqual`, `TestAnyNull`
- `RemovableContainerTest`: `TestAllRemoved`, `TestSomeRemoved`
- `InsertableContainerTest`: `TestAllInserted`, `TestSomeInserted`
- `ClearableContainerTest`: `TestDoubleClear`
- `IterableContainerTest`: `TestFIterator`, `TestBIterator`, `TestForwardIteration`, `TestBackwardIteration`
- `MembershipContainerTest`: `TestExistsNull`
- `SortedTraversableContainerTest`: `TestSortedOrderViaTraverse`
- `SortedIterableContainerTest`: `TestSortedOrderViaIterator`
- `OrderedRemovableContainerTest`: `TestRemoveMin`, `TestRemoveMax`, `TestMinNRemove`, `TestMaxNRemove`, `TestRemovePredecessor`, `TestRemoveSuccessor`, `TestPredecessorNRemove`, `TestSuccessorNRemove`
- `OrderedContainerTest`: `TestMin`, `TestMax`, `TestPredecessor`
- `CollectionTest`: `TestInsertIfAbsent`, `TestRemoveOccurrences`, `TestFilter`, `TestUnion`, `TestDifference`, `TestIntersection`
- `SortedChainTest`: `TestIntersection`
- `SequenceTest`: `TestSearch`, `TestIsInBound`, `TestExcIfOutOfBound`, `TestIsEqual`, `TestSubSequence`
- `RemovableAtSequenceTest`: `TestRemoveAt`, `TestFirstNRemove`, `TestLastNRemove`
- `OrderedSequenceTest`: `TestSearchPredecessor`, `TestSearchSuccessor`

### Set — `WSetITest` (`VSetITest`, `LLSetITest`)

Applicabili: **38** · chiamati: **13** · mancanti: **25**

- `TraversableContainerTest`: `TestTraverseForwardNullPredicate`, `TestTraverseBackwardNullPredicate`, `TestTraverseForward`, `TestTraverseBackward`, `TestFoldForwardNullAccumulator`, `TestFoldBackwardNullAccumulator`, `TestFoldForward`, `TestFoldBackward`, `TestMultiplicity`, `TestIsEqualSelf`, `TestIsEqual`
- `RemovableContainerTest`: `TestRemove`, `TestAllRemoved`, `TestSomeRemoved`
- `InsertableContainerTest`: `TestAllInserted`, `TestSomeInserted`
- `ClearableContainerTest`: `TestDoubleClear`
- `IterableContainerTest`: `TestFIterator`, `TestBIterator`, `TestForwardIteration`, `TestBackwardIteration`
- `MembershipContainerTest`: `TestExistsNull`
- `CollectionTest`: `TestInsertIfAbsent`, `TestRemoveOccurrences`
- `SetTest`: `TestIsEqual`

### OrderedSet — `WOrderedSetITest` (`VOrderedSetITest`, `LLOrderedSetITest`)

Applicabili: **50** · chiamati: **25** · mancanti: **25**

- `TraversableContainerTest`: `TestTraverseForwardNullPredicate`, `TestTraverseBackwardNullPredicate`, `TestTraverseForward`, `TestTraverseBackward`, `TestFoldForwardNullAccumulator`, `TestFoldBackwardNullAccumulator`, `TestMultiplicity`, `TestIsEqualSelf`, `TestIsEqual`, `TestAnyNull`
- `RemovableContainerTest`: `TestAllRemoved`, `TestSomeRemoved`
- `InsertableContainerTest`: `TestAllInserted`, `TestSomeInserted`
- `ClearableContainerTest`: `TestDoubleClear`
- `IterableContainerTest`: `TestFIterator`, `TestBIterator`, `TestForwardIteration`, `TestBackwardIteration`
- `MembershipContainerTest`: `TestExistsNull`
- `OrderedRemovableContainerTest`: `TestRemovePredecessor`, `TestRemoveSuccessor`
- `CollectionTest`: `TestInsertIfAbsent`, `TestRemoveOccurrences`
- `SetTest`: `TestIsEqual`

### Stack — `WStackITest` (`VStackITest`, `LLStackITest`)

Applicabili: **15** · chiamati: **10** · mancanti: **5**

- `StackTest`: `TestSwapTop`, `TestTopNSwap`
- `InsertableContainerTest`: `TestAllInserted`, `TestSomeInserted`
- `ClearableContainerTest`: `TestDoubleClear`

### Queue — `WQueueITest` (`VQueueITest`, `LLQueueITest`)

Applicabili: **13** · chiamati: **10** · mancanti: **3**

- `InsertableContainerTest`: `TestAllInserted`, `TestSomeInserted`
- `ClearableContainerTest`: `TestDoubleClear`

### Priorità suggerite

1. **Iteratori e attraversamento** (`TestFIterator`, `TestBIterator`, `TestForwardIteration`, `TestBackwardIteration`, `TestTraverse*`, `TestMultiplicity`, `TestIsEqual*`): nessuno è usato e valgono per 6 famiglie.
2. **Capacità dei vettori** (`TestCapacity`, `TestGrow*`, `TestShrink`, `TestExpand`, `TestReduce*`): la gestione della memoria di `Vector`/`DynVector` oggi è verificata solo con `TestRealloc` e `TestExpandWithNumber`.
3. **Catena ordinata**: `TestMin/Max`, `TestPredecessor`, `TestRemoveMin/Max`, `TestSortedOrder*` (dopo aver corretto l'anomalia A), `TestSearchPredecessor/Successor`.
4. **Pile**: `TestSwapTop`, `TestTopNSwap` (due righe di scenario).
5. **Collezioni su liste e catene**: `TestFilter`, `TestUnion`, `TestDifference`, `TestIntersection`, `TestInsertIfAbsent`, `TestRemoveOccurrences`.
6. Controllare anche i **rami degli errori** (`edgeCase = true`) mai esercitati: `TestInsertAt`, `TestAtNRemove`, `TestSwap`, `TestIsEmpty`.

## Appendice — Glossario

| Termine | Significato |
|---|---|
| **Container `Con`** | tipo generico del contenitore sotto test (`Con extends Interfaccia<Con, Data>`), con *recursive bound* tipica del corso |
| **`Data`** | tipo dell'elemento; le classi «I» lo fissano a `Long` |
| **Famiglia** | gruppo di classi concrete che condividono la stessa classe generica «I» (es. `Vector` e `CircularVector`) |
| **`Natural`** | numero naturale immutabile della libreria `apsd` (`Natural.Of(3)`, `Natural.ZERO`) |
| **Scenario** | un metodo `@Test` di una classe «I» (`Empty`, `NonEmpty`) o la `NewNonEmptyContainer` |
| **Caso limite** (`edgeCase`) | ramo del test che verifica il comportamento ai bordi (vuoto, fuori limite) |
| **Smoke test** | test senza asserzioni: passa se non lancia eccezioni |
