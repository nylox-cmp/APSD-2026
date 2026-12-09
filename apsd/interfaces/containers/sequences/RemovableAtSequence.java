package apsd.interfaces.containers.sequences;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.RemovableContainer;

/** Interface: Sequence con supporto alla rimozione di un dato tramite posizione. */
public interface RemovableAtSequence<T extends RemovableAtSequence<T, Data>, Data> extends Sequence<T, Data>,RemovableContainer<T, Data>{
  // Must extend Sequence and RemovableContainer.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of RemovableAtSequence                         */
  /* ************************************************************************ */

  default public void RemoveAt(Natural idx){
  	ExcIfOutOfBound(idx);
	AtNRemove(idx);
  }

  public Data AtNRemove(Natural idx);

	  /* ************************************************************************ */
	  /* Remove Operation Varation							                      */
	  /* ************************************************************************ */

  default public void RemoveFirst(){ RemoveAt(Natural.ZERO);}

  default public void RemoveLast(){
    if(IsEmpty()) throw new IndexOutOfBoundsException("Index out Of Bound,The Sequence is Empty");
    RemoveAt(Natural.Of(Size().ToLong() -1));
  }

  default public Data FirstNRemove(){ return AtNRemove(Natural.ZERO);}

  default public Data LastNRemove(){
     if(IsEmpty()) throw new IndexOutOfBoundsException("Index out Of Bound,The Sequence is Empty");
     return  AtNRemove(Natural.Of(Size().ToLong() -1));
  }

  /* ************************************************************************ */
  /* Override specific member functions from RemovableContainer               */
  /* ************************************************************************ */

  default public boolean Remove(Data data){
  	Natural idx = Search(data);
  	if(idx == null) return false;

  	RemoveAt(idx);
  	return true;
  }

}
