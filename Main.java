import apsd.classes.containers.collections.abstractcollections.WOrderedSet;
import apsd.classes.containers.collections.abstractcollections.WSet;
import apsd.classes.containers.collections.concretecollections.LLSortedChain;
import apsd.classes.containers.collections.concretecollections.VList;
import apsd.classes.containers.sequences.DynVector;
import apsd.classes.containers.sequences.Vector;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.sequences.InsertableAtSequence;
import apsd.interfaces.containers.sequences.Sequence;

public class Main {

  static public void main(String[] args) {
    WSet<Long> set = new WSet<>();
    System.out.print(set.Size().ToLong());
  }

  public static InsertableAtSequence<?,?> fillCont(InsertableAtSequence<?,Long> cont, long n){
    for(long i = 0;i<n;i++){  cont.Insert(Long.valueOf(i)); }
    return cont;
  }

  public static void print(TraversableContainer<?,Long> cont){
    System.out.println("Size : " + cont.Size().ToLong());
    cont.TraverseForward(cur_dat -> {System.out.print(cur_dat + " "); return false;});
  }

  public static void TestShift(){

  }

  public static void TestCircularShift(){

  }
}