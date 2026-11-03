package apsd.interfaces.containers.base;

import apsd.interfaces.containers.iterators.BackwardIterator;
import apsd.interfaces.containers.iterators.ForwardIterator;
import apsd.interfaces.traits.Predicate;

/** Interface: TraversableContainer con supporto all'iterazione. */
public interface IterableContainer<T extends TraversableContainer<T, Data>, Data> extends TraversableContainer<T,Data>{
  // Must extend TraversableContainer.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of IterableContainer                           */
  /* ************************************************************************ */

  public ForwardIterator<Data> FIterator();
  public BackwardIterator<Data> BIterator();

  /* ************************************************************************ */
  /* Override specific member functions from TraversableContainer             */
  /* ************************************************************************ */


  @Override
  default public boolean TraverseForward(Predicate<Data> func){
    return FIterator().ForEachForward(func);
  }

  default public boolean TraverseBackward(Predicate<Data> func){
    return BIterator().ForEachForward(func);
  }

}
