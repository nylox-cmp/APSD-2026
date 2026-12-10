package apsd.interfaces.containers.collections;

import apsd.classes.utilities.Box;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.sequences.RemovableAtSequence;

public interface Chain<T extends Chain<T, Data>, Data> extends Collection<T, Data>, RemovableAtSequence<T, Data> {
  // Must extend Collection and RemovableAtSequence.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Override specific member functions from RemovableContainer               */
  /* ************************************************************************ */

  @Override
  default public boolean Remove(Data data){ //TODO capire cosa cambi dalla Remove della RemovableSequenceAt
  	if(data == null) return false;

	Natural idx = Search(data);
	if(idx == null) return false;

	AtNRemove(idx);
	return true;
  }

  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  @Override
  default public Natural Search(Data data){
  	if(data == null) return null;
  	Box<Natural> pos = new Box<>(Natural.Of(0));

	boolean result = TraverseForward(cur_dat -> {
		if(data.equals(cur_dat)) return true;
		pos.Set(pos.Get().Increment());
		return false;
	});

	if(result) return pos.Get();
	return null;
  }

}
