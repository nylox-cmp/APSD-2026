package apsd.interfaces.containers.collections;

import apsd.interfaces.containers.sequences.InsertableAtSequence;
import apsd.interfaces.containers.sequences.MutableSequence;

public interface List<T extends List<T, Data>, Data> extends  Chain<T, Data>,MutableSequence<T, Data>,InsertableAtSequence<T, Data>{
  // Must extend Chain, MutableSequence, and InsertableAtSequence.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Override specific member functions from InsertableContainer              */
  /* ************************************************************************ */

  @Override
  default public boolean Insert(Data data){
  	if(data == null) return false;
  	InsertAt(data,Size());
  	return true;
  }

}
