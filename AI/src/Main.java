import apsd.classes.containers.collections.concretecollections.LLList;
import apsd.classes.containers.collections.concretecollections.VList;
import apsd.classes.containers.collections.concretecollections.VSortedChain;
import apsd.classes.containers.sequences.DynCircularVector;
import apsd.classes.containers.sequences.DynVector;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.iterators.BackwardIterator;
import apsd.interfaces.containers.iterators.ForwardIterator;
import apsd.interfaces.containers.sequences.Sequence;
import apsd.interfaces.containers.sequences.ordered.SortedSequence;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class Main {
  private static int passed;
  private static int failed;

  public static void main(String[] args) {
    run("Sequence.IsEqual detects different elements", Main::sequenceEquality);
    run("TraversableContainer.IsEqual accepts equal containers", Main::traversableEquality);
    run("TraversableContainer.IsEqual rejects different containers", Main::traversableInequality);
    run("CircularVectorBase.ShiftLeft at zero", Main::circularShiftLeft);
    run("CircularVectorBase.ShiftRight at zero", Main::circularShiftRight);
    run("VList inserts into an empty list", Main::emptyVListInsert);
    run("DynVector.SubSequence preserves range and size", Main::dynamicVectorSubSequence);
    run("VChainBase.SubSequence preserves range and size", Main::vectorChainSubSequence);
    run("LLChainBase.SubSequence includes the final index", Main::linkedListSubSequence);
    run("LLChainBase.Filter updates Size after removal", Main::linkedListFilterSize);
    run("LLChainBase.Filter handles removing every element", Main::linkedListFilterAll);
    run("VChainBase.Filter keeps elements accepted by predicate", Main::vectorChainFilter);
    run("SortedSequence.Search finds the first element", Main::sortedSequenceSearch);
    run("SortedChain.Search finds the first element", Main::sortedChainSearch);
    run("Ordered predecessor and successor are relative to the key", Main::orderedNeighbors);
    run("SortedChain.Intersection changes the receiver", Main::sortedChainIntersection);
    run("VSortedChain.Insert preserves order", Main::sortedChainInsertOrder);
    run("VSortedChain.InsertIfAbsent inserts missing data", Main::sortedChainInsertIfAbsent);
    run("VSortedChain.RemoveOccurrences removes every match", Main::sortedChainRemoveOccurrences);

    System.out.println("Risultato: " + passed + " superati, " + failed + " falliti.");
    if (failed > 0) throw new AssertionError(failed + " test di regressione falliti");
  }

  private static void run(String name, Runnable test) {
    try {
      test.run();
      passed++;
      System.out.println("PASS: " + name);
    } catch (Throwable error) {
      failed++;
      System.out.println("FAIL: " + name + " — " + error);
    }
  }

  private static void check(boolean condition, String message) {
    if (!condition) throw new AssertionError(message);
  }

  private static DynVector<Integer> vector(int... elements) {
    DynVector<Integer> result = new DynVector<>(Natural.Of(elements.length));
    result.Expand(Natural.Of(elements.length));
    for (int i = 0; i < elements.length; i++) result.SetAt(elements[i], Natural.Of(i));
    return result;
  }

  private static List<Integer> sequenceValues(Sequence<?, Integer> sequence) {
    List<Integer> values = new ArrayList<>();
    for (long i = 0; i < sequence.Size().ToLong(); i++) {
      values.add(sequence.GetAt(Natural.Of(i)));
    }
    return values;
  }

  private static List<Integer> iteratorValues(
      apsd.interfaces.containers.base.IterableContainer<?, Integer> container) {
    List<Integer> values = new ArrayList<>();
    ForwardIterator<Integer> iterator = container.FIterator();
    while (iterator.IsValid()) values.add(iterator.DataNNext());
    return values;
  }

  private static void sequenceEquality() {
    check(!vector(1, 2).IsEqual(vector(1, 3)),
        "sequenze di uguale dimensione ma con dati diversi risultano uguali");
  }

  private static void traversableEquality() {
    TraversableContainer<?, Integer> first = vector(1, 2);
    TraversableContainer<?, Integer> second = vector(1, 2);
    check(first.IsEqual(second), "contenitori uguali risultano diversi");
  }

  private static void traversableInequality() {
    TraversableContainer<?, Integer> first = vector(1);
    TraversableContainer<?, Integer> second = vector(2);
    check(!first.IsEqual(second), "contenitori diversi risultano uguali");
  }

  private static void circularShiftLeft() {
    DynCircularVector<Integer> vector = circularVector(1, 2, 3);
    vector.ShiftLeft(Natural.ZERO, Natural.ONE);
    check(sequenceValues(vector).equals(Arrays.asList(2, 3, null)),
        "atteso [2, 3, null], ottenuto " + sequenceValues(vector));
  }

  private static void circularShiftRight() {
    DynCircularVector<Integer> vector = circularVector(1, 2, 3);
    vector.ShiftRight(Natural.ZERO, Natural.ONE);
    check(sequenceValues(vector).equals(Arrays.asList(null, 1, 2)),
        "atteso [null, 1, 2], ottenuto " + sequenceValues(vector));
  }

  private static DynCircularVector<Integer> circularVector(int... elements) {
    DynCircularVector<Integer> result = new DynCircularVector<>(Natural.Of(elements.length));
    result.Expand(Natural.Of(elements.length));
    for (int i = 0; i < elements.length; i++) result.SetAt(elements[i], Natural.Of(i));
    return result;
  }

  private static void emptyVListInsert() {
    VList<Integer> list = new VList<>();
    list.Insert(1);
    check(list.Size().ToLong() == 1 && Objects.equals(list.GetFirst(), 1),
        "l'inserimento iniziale non ha prodotto una lista di un elemento");
  }

  private static void dynamicVectorSubSequence() {
    DynVector<Integer> result = vector(4, 5).SubSequence(Natural.ZERO, Natural.ONE);
    check(result.Size().ToLong() == 2 && sequenceValues(result).equals(List.of(4, 5)),
        "attesi dimensione 2 e [4, 5], ottenuti " + result.Size() + " e " + sequenceValues(result));
  }

  private static void vectorChainSubSequence() {
    SeededVList source = new SeededVList(4, 5);
    VList<Integer> result = source.SubSequence(Natural.ZERO, Natural.ONE);
    check(result.Size().ToLong() == 2 && sequenceValues(result).equals(List.of(4, 5)),
        "attesi dimensione 2 e [4, 5], ottenuti " + result.Size() + " e " + sequenceValues(result));
  }

  private static void linkedListSubSequence() {
    LLList<Integer> source = new LLList<>();
    source.InsertLast(4);
    source.InsertLast(5);
    source.InsertLast(6);
    LLList<Integer> result = source.SubSequence(Natural.ZERO, Natural.Of(2));
    check(result.Size().ToLong() == 3 && iteratorValues(result).equals(List.of(4, 5, 6)),
        "attesi dimensione 3 e [4, 5, 6], ottenuti " + result.Size() + " e " + iteratorValues(result));
  }

  private static void linkedListFilterSize() {
    LLList<Integer> list = new LLList<>();
    list.InsertLast(1);
    list.InsertLast(2);
    list.InsertLast(3);
    try {
      list.Filter(value -> value != 2);
    } catch (NullPointerException ignored) {
    }
    check(list.Size().ToLong() == 2, "dopo una rimozione Size() restituisce " + list.Size());
  }

  private static void linkedListFilterAll() {
    LLList<Integer> list = new LLList<>();
    list.InsertLast(1);
    list.InsertLast(2);
    list.Filter(value -> false);
    check(list.Size().ToLong() == 0 && iteratorValues(list).isEmpty(),
        "la lista non è stata svuotata");
  }

  private static void vectorChainFilter() {
    SeededVList list = new SeededVList(1, 2);
    list.Filter(value -> value != 1);
    check(iteratorValues(list).equals(List.of(2)),
        "atteso [2], ottenuto " + iteratorValues(list));
  }

  private static void sortedSequenceSearch() {
    SimpleSortedSequence sequence = new SimpleSortedSequence(1, 2, 3);
    check(Objects.equals(sequence.Search(1), Natural.ZERO),
        "Search(1) dovrebbe restituire l'indice 0, ha restituito " + sequence.Search(1));
  }

  private static void sortedChainSearch() {
    SeededSortedChain chain = new SeededSortedChain(1, 2, 3);
    check(Objects.equals(chain.Search(1), Natural.ZERO),
        "Search(1) dovrebbe restituire l'indice 0, ha restituito " + chain.Search(1));
  }

  private static void orderedNeighbors() {
    SeededSortedChain chain = new SeededSortedChain(1, 3, 5);
    check(chain.Predecessor(0) == null && Objects.equals(chain.Successor(4), 5),
        "attesi predecessor(0)=null e successor(4)=5, ottenuti "
            + chain.Predecessor(0) + " e " + chain.Successor(4));
  }

  private static void sortedChainIntersection() {
    SeededSortedChain receiver = new SeededSortedChain(1, 2, 3);
    SeededSortedChain other = new SeededSortedChain(2);
    receiver.Intersection(other);
    check(iteratorValues(receiver).equals(List.of(2)),
        "atteso [2], ottenuto " + iteratorValues(receiver));
  }

  private static void sortedChainInsertOrder() {
    SeededSortedChain chain = new SeededSortedChain(2, 4);
    chain.Insert(3);
    check(iteratorValues(chain).equals(List.of(2, 3, 4)),
        "atteso [2, 3, 4], ottenuto " + iteratorValues(chain));
  }

  private static void sortedChainInsertIfAbsent() {
    SeededSortedChain chain = new SeededSortedChain(1, 2);
    boolean inserted = chain.InsertIfAbsent(3);
    check(inserted && chain.Size().ToLong() == 3,
        "attesi inserimento=true e dimensione 3, ottenuti " + inserted + " e " + chain.Size());
  }

  private static void sortedChainRemoveOccurrences() {
    SeededSortedChain chain = new SeededSortedChain(1, 2, 2, 3);
    chain.RemoveOccurrences(2);
    check(!chain.Exists(2), "il dato 2 è ancora presente");
  }

  private static final class SeededVList extends VList<Integer> {
    private SeededVList(int... elements) {
      vec.Expand(Natural.Of(elements.length));
      for (int i = 0; i < elements.length; i++) vec.SetAt(elements[i], Natural.Of(i));
    }
  }

  private static final class SeededSortedChain extends VSortedChain<Integer> {
    private SeededSortedChain(int... elements) {
      vec.Expand(Natural.Of(elements.length));
      for (int i = 0; i < elements.length; i++) vec.SetAt(elements[i], Natural.Of(i));
    }
  }

  private static final class SimpleSortedSequence
      implements SortedSequence<SimpleSortedSequence, Integer> {
    private final List<Integer> elements;

    private SimpleSortedSequence(Integer... elements) {
      this.elements = new ArrayList<>(Arrays.asList(elements));
    }

    @Override
    public SimpleSortedSequence Empty() {
      return new SimpleSortedSequence();
    }

    @Override
    public Natural Size() {
      return Natural.Of(elements.size());
    }

    @Override
    public SimpleSortedSequence SubSequence(Natural from, Natural to) {
      return new SimpleSortedSequence(elements.subList((int) from.ToLong(), (int) to.ToLong() + 1)
          .toArray(Integer[]::new));
    }

    @Override
    public ForwardIterator<Integer> FIterator() {
      return new ForwardIterator<>() {
        private int current;

        @Override
        public boolean IsValid() {
          return current < elements.size();
        }

        @Override
        public void Reset() {
          current = 0;
        }

        @Override
        public Integer GetCurrent() {
          return elements.get(current);
        }

        @Override
        public Integer DataNNext() {
          return elements.get(current++);
        }
      };
    }

    @Override
    public BackwardIterator<Integer> BIterator() {
      return new BackwardIterator<>() {
        private int current = elements.size() - 1;

        @Override
        public boolean IsValid() {
          return current >= 0;
        }

        @Override
        public void Reset() {
          current = elements.size() - 1;
        }

        @Override
        public Integer GetCurrent() {
          return elements.get(current);
        }

        @Override
        public Integer DataNPrev() {
          return elements.get(current--);
        }
      };
    }
  }
}