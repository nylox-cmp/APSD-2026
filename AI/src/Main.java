import apsd.classes.containers.sequences.DynCircularVector;
import apsd.classes.containers.sequences.DynVector;
import apsd.classes.containers.sequences.Vector;
import apsd.classes.containers.collections.concretecollections.LLList;
import apsd.classes.containers.collections.concretecollections.VList;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.RemovableContainer;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.deqs.Queue;
import apsd.interfaces.containers.iterators.BackwardIterator;
import apsd.interfaces.containers.iterators.ForwardIterator;
import apsd.interfaces.containers.sequences.Sequence;

import java.util.ArrayList;
import java.util.List;

public class Main {
  public static void main(String[] args) {
    run("01 Next(Natural)", Main::testNextNatural);
    run("02 Next(long)", Main::testNextLong);
    run("03 Prev(Natural)", Main::testPrevNatural);
    run("04 Search", Main::testSearch);
    run("05 Sequence.IsEqual", Main::testSequenceEquality);
    run("06 TraversableContainer.IsEqual", Main::testTraversableEquality);
    run("07 DynVector.InsertAt", Main::testInsertAt);
    run("08 InsertLast", Main::testInsertLast);
    run("09 Vector.ShiftLeft", Main::testShiftLeft);
    run("10 VectorBase copy constructor", Main::testVectorCopyConstructor);
    run("11 dynamic vector shrink", Main::testShrink);
    run("12 CircularVectorBase.Realloc", Main::testCircularRealloc);
    run("13 CircularVectorBase shift", Main::testCircularShift);
    run("14 DynCircularVectorBase.Reduce", Main::testCircularReduceToEmpty);
    run("15 LastNRemove", Main::testLastNRemove);
    run("16 AllRemoved/SomeRemoved", Main::testRemovedTraversal);
    run("17 Queue.Clear", Main::testQueueClear);
    run("18 VList.InsertLast", Main::testVListInsertLast);
    run("19 LLList.InsertLast after Insert", Main::testLLListInsertLastAfterInsert);
    run("20 LLList.InsertAt at index zero", Main::testLLListInsertAtZero);
    run("21 LLList FoldForward after end inserts", Main::testLLListFoldAfterEndInserts);
    run("22 VList FoldForward after RemoveLast", Main::testVListFoldAfterRemoveLast);
  }

  private static void run(String name, TestCase test) {
    try {
      System.out.println(name + " -> " + test.run());
    } catch (Throwable error) {
      System.out.println(name + " -> threw " + error.getClass().getSimpleName());
    }
  }

  private static DynVector<Integer> dynamicVector(int... elements) {
    DynVector<Integer> vector = new DynVector<>(Natural.Of(elements.length));
    vector.Expand(Natural.Of(elements.length));
    for (int i = 0; i < elements.length; i++) vector.SetAt(elements[i], Natural.Of(i));
    return vector;
  }

  private static String testNextNatural() {
    ForwardIterator<Integer> iterator = dynamicVector(10, 20, 30).FIterator();
    try {
      iterator.Next(Natural.ONE);
      return "current=" + iterator.GetCurrent();
    } catch (RuntimeException error) {
      return "threw " + error.getClass().getSimpleName();
    }
  }

  private static String testNextLong() {
    ForwardIterator<Integer> iterator = dynamicVector(10, 20, 30).FIterator();
    iterator.Next(1L);
    return "current=" + iterator.GetCurrent() + " (expected 20)";
  }

  private static String testPrevNatural() {
    BackwardIterator<Integer> iterator = dynamicVector(10, 20, 30).BIterator();
    try {
      iterator.Prev(Natural.ONE);
      return "current=" + iterator.GetCurrent();
    } catch (RuntimeException error) {
      return "threw " + error.getClass().getSimpleName();
    }
  }

  private static String testSearch() {
    return "Search(30)=" + dynamicVector(10, 20, 30).Search(30) + " (expected 2)";
  }

  private static String testSequenceEquality() {
    Sequence<?, Integer> sequence = dynamicVector(10, 20, 30);
    try {
      return "equal-to-self=" + sequence.IsEqual(sequence);
    } catch (RuntimeException error) {
      return "threw " + error.getClass().getSimpleName();
    }
  }

  private static String testTraversableEquality() {
    DynVector<Integer> left = dynamicVector(1, 2);
    DynVector<Integer> right = dynamicVector(1, 3);
    boolean equal = ((TraversableContainer<?, Integer>) left).IsEqual(right);
    return "[1,2] == [1,3]: " + equal + " (expected false)";
  }

  private static String testInsertAt() {
    DynVector<Integer> vector = dynamicVector(10, 20, 30);
    vector.InsertAt(99, Natural.ONE);
    return "size=" + vector.Size() + ", values=" + values(vector) + " (expected size=4, [10,99,20,30])";
  }

  private static String testInsertLast() {
    DynVector<Integer> vector = dynamicVector(10, 20, 30);
    vector.InsertLast(40);
    String nonEmptyResult = "non-empty size=" + vector.Size() + ", values=" + values(vector);

    DynVector<Integer> empty = new DynVector<>(Natural.Of(2));
    try {
      empty.InsertLast(40);
      return nonEmptyResult + "; empty size=" + empty.Size();
    } catch (RuntimeException error) {
      return nonEmptyResult + "; empty insertion threw " + error.getClass().getSimpleName();
    }
  }

  private static String testVListInsertLast() {
    VList<Long> list = new VList<>();
    list.Insert(0L);
    list.InsertLast(4L);
    return "size=" + list.Size() + ", first=" + list.GetFirst() + ", last=" + list.GetLast()
        + " (expected size=2, first=0, last=4)";
  }

  private static String testLLListInsertLastAfterInsert() {
    LLList<Integer> list = new LLList<>();
    list.Insert(11);
    try {
      list.InsertLast(4);
      return "last=" + list.GetLast() + " (expected 4)";
    } catch (RuntimeException error) {
      return "InsertLast after Insert threw " + error.getClass().getSimpleName();
    }
  }

  private static String testLLListInsertAtZero() {
    LLList<Integer> list = new LLList<>();
    list.InsertLast(10);
    list.InsertLast(20);
    list.InsertAt(99, Natural.ZERO);
    List<Integer> result = new ArrayList<>();
    var iterator = list.FIterator();
    for (long i = 0; i < list.Size().ToLong(); i++) result.add(iterator.DataNNext());
    return "first=" + list.GetFirst() + ", values=" + result + " (expected [99, 10, 20])";
  }

  private static String testLLListFoldAfterEndInserts() {
    LLList<Long> list = new LLList<>();
    list.Insert(0L);
    list.InsertLast(4L);
    list.InsertFirst(5L);
    list.InsertLast(9L);
    list.InsertFirst(2L);
    list.InsertFirst(1L);
    list.Insert(0L);
    list.Insert(5L);
    list.InsertLast(1L);
    list.SetFirst(2L);
    list.SetLast(6L);
    list.SetAt(3L, Natural.Of(4));
    long sum = list.FoldForward((value, acc) -> value + acc, 0L);
    return "size=" + list.Size() + ", FoldForward=" + sum + " (expected size=9, sum=32)";
  }

  private static String testVListFoldAfterRemoveLast() {
    VList<Long> list = new VList<>();
    list.Insert(0L);
    list.InsertLast(4L);
    list.InsertFirst(5L);
    list.InsertLast(9L);
    list.InsertFirst(2L);
    list.InsertFirst(1L);
    list.Insert(0L);
    list.Insert(5L);
    list.InsertLast(1L);
    list.SetFirst(2L);
    list.SetLast(6L);
    list.SetAt(3L, Natural.Of(4));
    long beforeRemoval = list.FoldForward((value, acc) -> value + acc, 0L);
    list.RemoveFirst();
    long afterRemoveFirst = list.FoldForward((value, acc) -> value + acc, 0L);
    list.RemoveLast();
    long afterRemoveLast = list.FoldForward((value, acc) -> value + acc, 0L);
    return "sum before removals=" + beforeRemoval + ", after RemoveFirst=" + afterRemoveFirst
        + ", after RemoveLast=" + afterRemoveLast + " (expected 32, 30, 24)";
  }

  private static String testShiftLeft() {
    Vector<Integer> vector = new Vector<>(Natural.Of(3));
    vector.SetAt(10, Natural.ZERO);
    vector.SetAt(20, Natural.ONE);
    vector.SetAt(30, Natural.Of(2));
    vector.ShiftLeft(Natural.ZERO, Natural.ONE);
    return "values=" + values(vector) + " (expected [20,30,null])";
  }

  private static String testVectorCopyConstructor() {
    DynVector<Integer> source = dynamicVector(1, 2, 3);
    Vector<Integer> copy = new Vector<>(source);
    return "copied values=" + values(copy) + " (expected [1,2,3])";
  }

  private static String testShrink() {
    DynVector<Integer> vector = new DynVector<>(Natural.Of(8));
    vector.Expand(Natural.Of(2));
    vector.SetAt(10, Natural.ZERO);
    vector.SetAt(20, Natural.ONE);
    vector.Reduce();
    return "size=" + vector.Size() + ", capacity=" + vector.Capacity() + " (expected size=1, first value=10)";
  }

  private static String testCircularRealloc() {
    DynCircularVector<Integer> vector = new DynCircularVector<>(Natural.Of(5));
    vector.Expand(Natural.Of(5));
    for (int i = 0; i < 5; i++) vector.SetAt(i, Natural.Of(i));
    try {
      setCircularStart(vector, 2L);
      vector.Realloc(Natural.Of(3));
      return "logical values=" + values(vector) + " (expected [2,3,4])";
    } catch (ReflectiveOperationException error) {
      return "could not arrange wrapped state: " + error.getClass().getSimpleName();
    }
  }

  private static String testCircularShift() {
    DynCircularVector<Integer> vector = new DynCircularVector<>(Natural.Of(5));
    vector.Expand(Natural.Of(5));
    try {
      setCircularStart(vector, 2L);
      vector.ShiftLeft(Natural.ZERO, Natural.ONE);
      return "shift completed (logical values=" + values(vector) + ")";
    } catch (ReflectiveOperationException | RuntimeException error) {
      return "threw " + error.getClass().getSimpleName();
    }
  }

  private static void setCircularStart(DynCircularVector<?> vector, long start)
      throws ReflectiveOperationException {
    var field = apsd.classes.containers.sequences.abstractbases.CircularVectorBase.class
        .getDeclaredField("start");
    field.setAccessible(true);
    field.setLong(vector, start);
  }

  private static String testCircularReduceToEmpty() {
    DynCircularVector<Integer> vector = new DynCircularVector<>(Natural.ONE);
    vector.Expand();
    vector.SetAt(1, Natural.ZERO);
    try {
      vector.Reduce();
      return "size=" + vector.Size() + ", capacity=" + vector.Capacity();
    } catch (RuntimeException error) {
      return "threw " + error.getClass().getSimpleName();
    }
  }

  private static String testLastNRemove() {
    try {
      return "removed=" + dynamicVector(10, 20, 30).LastNRemove();
    } catch (RuntimeException error) {
      return "threw " + error.getClass().getSimpleName();
    }
  }

  private static String testRemovedTraversal() {
    ListContainer source = ListContainer.of(1, 2);
    TestRemovable allTarget = new TestRemovable();
    boolean allRemoved = allTarget.AllRemoved(source);
    TestRemovable someTarget = new TestRemovable();
    boolean someRemoved = someTarget.SomeRemoved(source);
    return "AllRemoved=" + allRemoved + "/" + allTarget.attempts + " attempts; SomeRemoved="
        + someRemoved + "/" + someTarget.attempts
        + " attempts (expected false/2 and true/2)";
  }

  private static String testQueueClear() {
    TestQueue queue = new TestQueue();
    queue.Enqueue(1);
    queue.Clear();
    return "size after Clear=" + queue.Size() + " (expected 0)";
  }

  private static String values(Sequence<?, Integer> sequence) {
    List<Integer> result = new ArrayList<>();
    for (long i = 0; i < sequence.Size().ToLong(); i++) result.add(sequence.GetAt(Natural.Of(i)));
    return result.toString();
  }

  @FunctionalInterface
  private interface TestCase {
    String run();
  }

  private static class ListContainer implements TraversableContainer<ListContainer, Integer> {
    private final List<Integer> elements;

    private ListContainer(List<Integer> elements) {
      this.elements = elements;
    }

    static ListContainer of(Integer... elements) {
      return new ListContainer(List.of(elements));
    }

    @Override
    public boolean TraverseForward(apsd.interfaces.traits.Predicate<Integer> predicate) {
      for (Integer element : elements) if (predicate.Apply(element)) return true;
      return false;
    }

    @Override
    public boolean TraverseBackward(apsd.interfaces.traits.Predicate<Integer> predicate) {
      for (int i = elements.size() - 1; i >= 0; i--) if (predicate.Apply(elements.get(i))) return true;
      return false;
    }

    @Override
    public ListContainer Empty() {
      return new ListContainer(new ArrayList<>());
    }
  }

  private static class TestRemovable implements RemovableContainer<TestRemovable, Integer> {
    private int attempts;

    @Override
    public boolean Remove(Integer data) {
      attempts++;
      return data == 2;
    }

    @Override
    public TestRemovable Empty() {
      return new TestRemovable();
    }

    @Override
    public Natural Size() {
      return Natural.ZERO;
    }
  }

  private static class TestQueue implements Queue<TestQueue, Integer> {
    private final List<Integer> elements = new ArrayList<>();

    @Override
    public Integer Head() {
      return elements.get(0);
    }

    @Override
    public void Enqueue(Integer data) {
      elements.add(data);
    }

    @Override
    public void Dequeue() {
      elements.remove(0);
    }

    @Override
    public TestQueue Empty() {
      return new TestQueue();
    }

    @Override
    public Natural Size() {
      return Natural.Of(elements.size());
    }
  }
}
