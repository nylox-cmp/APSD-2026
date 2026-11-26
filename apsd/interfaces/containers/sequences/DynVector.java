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

  default public void InsertAt(Data data,Natural idx) { SetAt(data,idx); }

  /* ************************************************************************ */
  /* Override specific member functions from RemovableAtSequence              */
  /* ************************************************************************ */

  default public Data AtNRemove(Natural idx){ return GetNSetAt(null,idx); }

  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  public Natural Size();

  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  @Override
  default public T SubSequence(Natural from, Natural to) {
    long start = ExcIfOutOfBound(from);
    long end   = ExcIfOutOfBound(to);
    if (start > end) throw new IndexOutOfBoundsException("from (" + start + ") > to (" + end + ")");

	T sub = Empty();
    for (long i = start; i <= end; i++) {
      sub.InsertLast(GetAt(Natural.Of(i)));
    }
    return sub;
  }

}
