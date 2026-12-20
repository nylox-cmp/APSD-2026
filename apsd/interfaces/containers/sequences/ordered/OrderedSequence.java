package apsd.interfaces.containers.sequences.ordered;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.ordered.OrderedIterableContainer;
import apsd.interfaces.containers.iterators.ForwardIterator;
import apsd.interfaces.containers.sequences.Sequence;

/** Interface: Sequence & OrderedIterableContainer. */
public interface OrderedSequence<T extends OrderedSequence<T, Data>, Data extends Comparable<? super Data>> extends OrderedIterableContainer<T, Data>,Sequence<T, Data> {
  // Must extend Sequence and OrderedIterableContainer.
  // T must have a recursive bound.
  // Data must extend Comparable.

  /* ************************************************************************ */
  /* Specific member functions of OrderedSequence                             */
  /* ************************************************************************ */

  default public Natural SearchPredecessor(Data data){
  	if(data == null || IsEmpty()) return null;
  	ForwardIterator<Data> iter = FIterator();
  	Data prev = null;
  	Natural pos = null;

  	for(long i = 0;i < Size().ToLong();i++){
		  Data cur_dat = iter.DataNNext();
		  if((cur_dat != null && cur_dat.compareTo(data) < 0) && (prev == null || cur_dat.compareTo(prev) >= 0)){
		    prev = cur_dat;
			pos = Natural.Of(i);
		}
	}

	return pos;
  }

  default public Natural SearchSuccessor(Data data){
  	if(data == null || IsEmpty()) return null;
	ForwardIterator<Data> iter = FIterator();
	Data succ = null;
  	Natural pos = null;

  	for(long i = 0;i < Size().ToLong();i++){
		  Data cur_dat = iter.DataNNext();
		  if((cur_dat != null && cur_dat.compareTo(data) > 0) && (succ == null || cur_dat.compareTo(succ) < 0)){
			  succ = cur_dat;
			  pos = Natural.Of(i);
		}
	}

	return pos;
  }

}
