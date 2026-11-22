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

  default public void SetAt(Data data,Natural indx){
  	ExcIfOutOfBound(indx);
	MutableForwardIterator<Data> iter = FIterator();
	iter.Next(indx);
	iter.SetCurrent(data);
  }

  default public void SetFirst(Data data){
  	SetAt(data,Natural.ZERO);
  }

  default public void SetLast(Data data){
  	if(Size().ToLong() == 0) throw new IndexOutOfBoundsException("Index out Of Bound,The Sequence is Empty");
  	SetAt(data,Natural.Of(Size().ToLong() - 1));
  }

  default public void Swap(Natural fst,Natural snd){
  	if(fst == null || snd == null) throw new NullPointerException("Natural cant be null");

  	Data firstValue = GetAt(fst);
    Data secondValue = GetAt(snd);

    SetAt(secondValue, fst);
    SetAt(firstValue, snd);
   }

	  /* ************************************************************************ */
	  /* Get + Set Operation                                                      */
	  /* ************************************************************************ */

   default public Data GetNSetAt(Data data,Natural indx){
  	ExcIfOutOfBound(indx);
  	MutableForwardIterator<Data> iter = FIterator();
	iter.Next(indx);
	final Data old_data = iter.GetCurrent();
	iter.SetCurrent(data);
	return old_data;
  }

  default public Data GetNSetFirst(Data data){
  	MutableForwardIterator<Data> iter = FIterator();
  	final Data old_data = iter.GetCurrent();
  	iter.SetCurrent(data);
  	return old_data;
  }


  default public Data GetNSetLast(Data data){
    MutableBackwardIterator<Data> iter = BIterator();
    final Data old_data = iter.GetCurrent();
  	iter.SetCurrent(data);
  	return old_data;
  }

}
