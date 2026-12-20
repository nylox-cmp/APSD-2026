package apsd.interfaces.containers.sequences;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.MutableIterableContainer;
import apsd.interfaces.containers.iterators.MutableBackwardIterator;
import apsd.interfaces.containers.iterators.MutableForwardIterator;

/** Interface: Sequence & MutableIterableContainer con supporto alla scrittura tramite posizione. */
public interface MutableSequence<T extends  MutableSequence<T, Data>, Data> extends Sequence<T, Data>,MutableIterableContainer<T, Data> {
  // Must extend Sequence and MutableIterableContainer.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of MutableSequence                             */
  /* ************************************************************************ */

  default public void SetAt(Data data,Natural idx){
  	ExcIfOutOfBound(idx);
	MutableForwardIterator<Data> iter = FIterator();
	iter.Next(idx);
	iter.SetCurrent(data);
  }

  default public void SetFirst(Data data){
  	SetAt(data,Natural.ZERO);
  }

  default public void SetLast(Data data){
    SetAt(data, IsEmpty() ? Natural.ZERO : Size().Decrement());
  }

  default public void Swap(Natural first,Natural second){
  	if(first == null || second == null) throw new NullPointerException("Natural cant be null");

  	Data first_val = GetAt(first);
    Data second_val = GetAt(second);

    SetAt(second_val, first);
    SetAt(first_val, second);
   }

	  /* ************************************************************************ */
	  /* Get + Set Operation                                                      */
	  /* ************************************************************************ */

   default public Data GetNSetAt(Data data,Natural idx){
    Data dat = GetAt(idx);
    SetAt(data, idx);
    return dat;
  }

  default public Data GetNSetFirst(Data data){
     return GetNSetAt(data, Natural.ZERO);
  }


  default public Data GetNSetLast(Data data){
	 return GetNSetAt(data, IsEmpty() ? Natural.ZERO : Size().Decrement());
  }

}
