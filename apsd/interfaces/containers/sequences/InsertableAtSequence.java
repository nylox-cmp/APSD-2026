package apsd.interfaces.containers.sequences;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.InsertableContainer;
import apsd.interfaces.containers.iterators.ForwardIterator;
import apsd.interfaces.traits.Reallocable;

/** Interface: Sequence con supporto all'inserimento di un dato tramite posizione. */
public interface InsertableAtSequence<T extends InsertableAtSequence<T,Data>, Data> extends InsertableContainer<T,Data>,Sequence<T,Data> {
  // Must extend Sequence and InsertableContainer.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of InsertableAtSequence                        */
  /* ************************************************************************ */

  public void InsertAt(Data data, Natural idx);

  default public void InsertFirst(Data data){ InsertAt(data,Natural.ZERO); }
  default public void InsertLast(Data data){ InsertAt(data,Natural.Of(Size().ToLong() -1));}

  /* ************************************************************************ */
  /* Override specific member functions from InsertableContainer              */
  /* ************************************************************************ */

  @Override
  default public boolean Insert(Data data){ //TODO verificare se sia corretto
    InsertLast(data);
    return true;
  }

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
