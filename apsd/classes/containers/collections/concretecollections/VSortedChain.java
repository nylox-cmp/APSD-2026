package apsd.classes.containers.collections.concretecollections;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.classes.containers.collections.concretecollections.bases.VChainBase;
import apsd.interfaces.containers.collections.ordered.SortedChain;

/** Object: Concrete set implementation via (dynamic circular) vector. */
public class VSortedChain<Data extends Comparable<? super Data>> extends VChainBase<VSortedChain<Data>, Data> implements SortedChain<VSortedChain<Data>, Data>  {
  // Must extend VChainBase.
  // Must implement SortedChain.
  // Data must extend Comparable.

  /* ************************************************************************ */
  /* Fields and constructors                                                  */
  /* ************************************************************************ */

  public VSortedChain(){ super();}
  public VSortedChain(TraversableContainer<?, Data> con){ super(con); }

  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  public VSortedChain<Data> Empty(){ return new VSortedChain<>();}

  /* ************************************************************************ */
  /* Override specific member functions from InsertableContainer              */
  /* ************************************************************************ */

  public boolean Insert(Data data){
   if(data == null) return false;
   Natural prev = SearchPredecessor(data);
   Natural pos = (prev == null) ? Natural.ZERO : prev.Increment();

   vec.Expand();
   vec.ShiftRight(pos);
   vec.SetAt(data,pos);
   return true;
  }

  /* ************************************************************************ */
  /* Override specific member functions from Chain                            */
  /* ************************************************************************ */

  public boolean InsertIfAbsent(Data data){
    if(data == null) return false;
    Natural prev = SearchPredecessor(data);
    Natural pos = (prev == null) ? Natural.ZERO : prev.Increment();
    if(IsInBound(pos) && vec.GetAt(pos).equals(data)) return false;

    vec.Expand();
    vec.ShiftRight(pos);
    vec.SetAt(data,pos);
    return true;
  }

  public void RemoveOccurrences(Data data) {
    if (data == null) return;

    Natural prev = SearchPredecessor(data);
    Natural next = SearchSuccessor(data);

    long start = (prev == null) ? 0L : prev.ToLong() + 1;
    long end = (next == null) ? Size().ToLong() : next.ToLong();

    long count = end - start;
    if (count <= 0) return;
    if (end < Size().ToLong()) vec.ShiftLeft(Natural.Of(end), Natural.Of(count));
    vec.Reduce(Natural.Of(count));
  }

}
