package apsd.interfaces.containers.collections.ordered;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.collections.Collection;
import apsd.interfaces.containers.sequences.ordered.SortedRemovableAtSequence;

public interface SortedChain<T extends SortedChain<T, Data>, Data extends Comparable<Data>> extends OrderedChain<T, Data>, SortedRemovableAtSequence<T, Data> {
  // Must extend OrderedChain and SortedRemovableAtSequence.
  // T must have a recursive bound.
  // Data must extend Comparable.

  /* ************************************************************************ */
  /* Specific member functions of SortedChain                                 */
  /* ************************************************************************ */

  default public void Intersection(SortedChain<?, Data> cont){
	if(cont == null) return;
	((Collection<?, Data>) this).Intersection(cont);
  }

  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  default public Natural Search(Data data){
	if(data == null) return null;

  }

}
