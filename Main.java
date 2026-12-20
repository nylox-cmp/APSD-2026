import apsd.classes.containers.collections.abstractcollections.WOrderedSet;
import apsd.classes.containers.collections.abstractcollections.WSet;
import apsd.classes.containers.collections.concretecollections.LLSortedChain;
import apsd.classes.containers.collections.concretecollections.VList;
import apsd.classes.containers.collections.concretecollections.VSortedChain;
import apsd.classes.containers.sequences.CircularVector;
import apsd.classes.containers.sequences.DynVector;
import apsd.classes.containers.sequences.Vector;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.sequences.InsertableAtSequence;
import apsd.interfaces.containers.sequences.Sequence;

public class Main {

static public void main(String[] args) {
  // Bug ShiftLeft: lo shift supera l'intervallo
  DynVector<Long> dynLeft = new DynVector<>();
  fillCont(dynLeft, 4);


  try {
    dynLeft.ShiftLeft(
            Natural.ZERO,
            Natural.Of(3),
            Natural.Of(10)
    );
  } catch (Exception exception) {
    System.out.println("ShiftLeft bug:" + exception.getMessage());
    //exception.printException();
  }

  // Bug ShiftRight: end + num supera la dimensione o va in overflow
  DynVector<Long> dynRight = new DynVector<>();
  fillCont(dynRight, 4);

  try {
    dynRight.ShiftRight(
            Natural.ZERO,
            Natural.Of(3),
            Natural.Of(Long.MAX_VALUE)
    );
  } catch (Exception exception) {
    System.out.println("ShiftRight bug:" + exception.getMessage());
    //exception.printException();
  }

  // Bug anche nella specializzazione circolare
  CircularVector<Long> circular = new CircularVector<>(Natural.Of(4));

  for (long i = 0; i < 4; i++) {
    circular.SetAt(i, Natural.Of(i));
  }

  try {
    circular.ShiftLeft(
            Natural.ZERO,
            Natural.Of(3),
            Natural.Of(5)
    );
  } catch (Exception exception) {
    System.out.println("Circular ShiftLeft bug:" + exception.getMessage());
    //exception.printException();
  }
}

  public static InsertableAtSequence<?,?> fillCont(InsertableAtSequence<?,Long> cont, long n){
    for(long i = 0;i<n;i++){  cont.Insert(Long.valueOf(i)); }
    return cont;
  }

  public static void print(TraversableContainer<?,Long> cont){
    System.out.println("\n\nSize : " + cont.Size().ToLong());
    cont.TraverseForward(cur_dat -> {System.out.print(cur_dat + " "); return false;});
  }

}