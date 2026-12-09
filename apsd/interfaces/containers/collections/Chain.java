package apsd.interfaces.containers.collections;

import apsd.classes.utilities.Box;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.iterators.ForwardIterator;
import apsd.interfaces.containers.sequences.RemovableAtSequence;

public interface Chain<T extends Chain<T, Data>, Data> extends Collection<T, Data>, RemovableAtSequence<T, Data> {
  // Must extend Collection and RemovableAtSequence.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Override specific member functions from RemovableContainer               */
  /* ************************************************************************ */

  @Override
  default public boolean Remove(Data data){
	boolean removed = false;
	Natural count = Natural.ZERO;

	ForwardIterator<Data> iter = FIterator();
	Data cur_dat;

	 while (iter.IsValid()) {
	 	 cur_dat = iter.DataNNext();
	 	 if((data == null && cur_dat == null) || (data != null && data.equals(cur_dat))){
			  AtNRemove(count);
			  removed = true;
			  break;
		 }
		 count = count.Increment();
	 }

  	return removed;
  }


  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  @Override
  default public Natural Search(Data data){
    ForwardIterator<Data> iter = FIterator();
    final Box<Natural> count = new Box<>(Natural.ZERO);
    final Box<Boolean> founded = new Box<>(Boolean.FALSE);

    iter.ForEachForward(cur_dat -> {
        if((cur_dat == null && data == null) || (cur_dat != null && cur_dat.equals(data)))  founded.Set(Boolean.TRUE);
        else count.Set(count.Get().Increment());
        return founded.Get();
    });

    if(founded.Get() == false) return null;
    return count.Get();
  }

}
