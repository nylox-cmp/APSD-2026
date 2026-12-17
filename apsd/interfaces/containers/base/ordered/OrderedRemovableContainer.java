package apsd.interfaces.containers.base.ordered;

import apsd.interfaces.containers.base.RemovableContainer;


/** Interface: OrderedContainer & RemovableContainer. */
public interface OrderedRemovableContainer<T extends OrderedRemovableContainer<T,Data>, Data extends Comparable<? super Data>> extends OrderedContainer<T,Data>,RemovableContainer<T,Data> {
  // Must extend OrderedContainer and RemovableContainer.
  // T must have a recursive bound.
  // Data must extend Comparable.

  /* ************************************************************************ */
  /* Specific member functions of OrderedRemovableContainer                   */
  /* ************************************************************************ */

  default public void RemoveMin(){
  	MinNRemove();
  }
  default public void RemoveMax(){ MaxNRemove(); }

  default public Data MinNRemove(){
    Data min = Min();
    if (min != null) Remove(min);
    return min;
  }

  default public Data MaxNRemove(){
    Data max = Max();
    if (max != null) Remove(max);
    return max;
  }

  default public void RemovePredecessor(Data data) { PredecessorNRemove(data); }
  default public void RemoveSuccessor(Data data){ SuccessorNRemove(data); }

  default public Data PredecessorNRemove(Data data) {
    Data pred = Predecessor(data);
    if (pred != null) Remove(pred);
    return pred;
  }

  default public Data SuccessorNRemove(Data data) {
    Data next = Successor(data);
    if (next != null) Remove(next);
    return next;
  }

}
