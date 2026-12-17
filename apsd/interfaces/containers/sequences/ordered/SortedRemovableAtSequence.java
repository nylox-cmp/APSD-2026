package apsd.interfaces.containers.sequences.ordered;

// import apsd.classes.utilities.Natural;

/** Interface: RemovableAtSequence & OrderedSequence. */
public interface SortedRemovableAtSequence<T extends SortedRemovableAtSequence<T, Data>, Data extends Comparable<? super Data>> extends SortedSequence<T, Data>,OrderedRemovableAtSequence<T, Data> {
  // Must extend SortedSequence and OrderedRemovableAtSequence.
  // T must have a recursive bound.
  // Data must extend Comparable.

  /* ************************************************************************ */
  /* Override specific member functions from OrderedRemovableContainer        */
  /* ************************************************************************ */

  default public Data MinNRemove(){
  	Data min = Min();
  	Remove(min);
  	return min;
  }

  default public Data MaxNRemove(){
  	Data max = Max();
  	Remove(max);
  	return max;
  }

  default public Data PredecessorNRemove(Data data){
  	Data pred = Predecessor(data);
  	if(pred != null) Remove(pred);
  	return pred;
  }

  default public Data SuccessorNRemove(Data data){
  	Data next = Successor(data);
  	if(next != null) Remove(next);
  	return next;
  }
}
