package apsd.interfaces.containers.sequences.ordered;

// import apsd.classes.utilities.Natural;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.ordered.SortedIterableContainer;

/** Interface: OrderedSequence & SortedIterableContainer. */
public interface SortedSequence<T extends SortedSequence<T, Data>, Data extends Comparable<Data>> extends OrderedSequence<T, Data>, SortedIterableContainer<T, Data> {
  // Must extend OrderedSequence and SortedIterableContainer.
  // T must have a recursive bound.
  // Data must extend Comparable.

  /* ************************************************************************ */
  /* Override specific member functions from MembershipContainer              */
  /* ************************************************************************ */

  default public boolean Exists(Data data){
    return Search(data) != null;
  }

  /* ************************************************************************ */
  /* Override specific member functions from OrderedContainer                 */
  /* ************************************************************************ */

  default public Data Min(){ return GetFirst();}
  default public Data Max(){ return GetLast(); }

  default public Data Predecessor(Data data){
    Natural pos = SearchPredecessor(data);
    if(pos == null) return null;
    return GetAt(pos);
  }

  default public Data Successor(Data data){
    Natural pos = SearchSuccessor(data);
    if(pos == null) return null;
    return GetAt(pos);
  }

  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  default public Natural Search(Data data){
    long low = 0L, high = Size().ToLong() -1;
    int result = 0;

    while(low <= high){
      long mid = low + (high - low) / 2;
      Data cur_dat = GetAt(Natural.Of(mid));
      if(data != null) result = data.compareTo(cur_dat);

      if(result == 0 || (data == null && cur_dat == null)) return Natural.Of(mid);
      if(result < 0) low = mid +1;
      if(result > 0) high = mid -1;
    }

    return null;
  }

  /* ************************************************************************ */
  /* Override specific member functions from OrderedSequence                  */
  /* ************************************************************************ */

  default public Natural SearchPredecessor(Data data){
    Natural pos = Search(data).Decrement();
    if(!IsInBound(pos)) return null;
    return pos;
  }

  default public Natural SearchSuccessor(Data data){
    Natural pos = Search(data).Increment();
     if(!IsInBound(pos)) return null;
    return pos;
  }

}
