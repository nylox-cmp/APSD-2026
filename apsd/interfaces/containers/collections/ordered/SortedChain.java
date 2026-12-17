package apsd.interfaces.containers.collections.ordered;

import apsd.classes.utilities.Natural;
  import apsd.interfaces.containers.collections.Collection;
import apsd.interfaces.containers.sequences.RemovableAtSequence;
import apsd.interfaces.containers.sequences.ordered.SortedRemovableAtSequence;

public interface SortedChain<T extends SortedChain<T, Data>, Data extends Comparable<? super Data>> extends OrderedChain<T, Data>, SortedRemovableAtSequence<T, Data> {
  // Must extend OrderedChain and SortedRemovableAtSequence.
  // T must have a recursive bound.
  // Data must extend Comparable.

  /* ************************************************************************ */
  /* Specific member functions of SortedChain                                 */
  /* ************************************************************************ */

  default void Intersection(SortedChain<?,Data> collection) {
    Natural i = Natural.ZERO, j = Natural.ZERO;

    while (i.compareTo(Size()) < 0 && j.compareTo(collection.Size()) < 0) {
      int result = GetAt(i).compareTo(collection.GetAt(j));
      if (result < 0) RemoveAt(i);
      else {
        j = j.Increment();
        if (result == 0) i = i.Increment();
      }
   }
   while (i.compareTo(Size()) < 0) { RemoveAt(i); }
  }

  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  default public Natural Search(Data data){
    return SortedRemovableAtSequence.super.Search(data);
  }

}
