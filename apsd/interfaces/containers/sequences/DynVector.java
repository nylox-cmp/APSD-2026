package apsd.interfaces.containers.sequences;

// import apsd.classes.utilities.Natural;
// import apsd.interfaces.containers.base.ResizableContainer;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.ResizableContainer;

public interface DynVector<T extends DynVector<T, Data>, Data> extends Vector<T, Data>,ResizableContainer<T>,InsertableAtSequence<T, Data>,RemovableAtSequence<T, Data> {
  // Must extend ResizableContainer, InsertableAtSequence, RemovableAtSequence, and Vector.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Override specific member functions from InsertableAtSequence             */
  /* ************************************************************************ */

  default public void InsertAt(Data data,Natural idx) {
    if(idx == null) throw new NullPointerException("Natural cant be null");
    if(idx.ToLong() > Size().ToLong()) throw new IndexOutOfBoundsException("Index out of bounds: " + idx + "; Size: " + Size() + "!");

    Expand(Natural.ONE);
    ShiftRight(idx,Natural.ONE);
    SetAt(data,idx);
   }

  /* ************************************************************************ */
  /* Override specific member functions from RemovableAtSequence              */
  /* ************************************************************************ */

  default public Data AtNRemove(Natural idx){
    ExcIfOutOfBound(idx);
    Data data = GetAt(idx);

    if(IsInBound(idx.Increment())) ShiftLeft(idx.Increment(),Natural.ONE);
    Reduce(Natural.ONE);
    return data;
  }

  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  public Natural Size();

  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  @Override
  default public T SubSequence(Natural from, Natural to) {
    return InsertableAtSequence.super.SubSequence(from,to);
  }

}
