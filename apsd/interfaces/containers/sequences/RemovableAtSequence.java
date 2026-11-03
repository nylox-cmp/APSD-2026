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

  default public void RemoveAt(Natural indx){ AtNRemove(indx);}

  public Data AtNRemove(Natural indx);

	  /* ************************************************************************ */
	  /* Remove Operation Varation							                      */
	  /* ************************************************************************ */

  default public void RemoveFirst(){ RemoveAt(Natural.ZERO);}
  default public void RemoveLast(){ RemoveAt(Size());}

  default public Data FirstNRemove(){ return AtNRemove(Natural.ZERO);}
  default public Data LastNRemove(){ return  AtNRemove(Size());}

  /* ************************************************************************ */
  /* Override specific member functions from RemovableContainer               */
  /* ************************************************************************ */

  default public boolean Remove(Data data){
  	Natural indx = Search(data);
  	if(indx == null) return false;

  	RemoveAt(indx);
  	return true;
   }

}
