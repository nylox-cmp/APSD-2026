package apsd.interfaces.containers.base.ordered;

import apsd.classes.utilities.Box;
import apsd.interfaces.containers.base.TraversableContainer;

/** Interface: OrderedContainer & TraversableContainer. */
public interface OrderedTraversableContainer<T extends OrderedTraversableContainer<T,Data>, Data extends Comparable<Data>>  extends TraversableContainer<T,Data> {
  // Must extend OrderedContainer and TraversableContainer.
  // T must have a recursive bound.
  // Data must extend Comparable.

  /* ************************************************************************ */
  /* Specific member functions of OrderedTraversableContainer                 */
  /* ************************************************************************ */

  default public Data Min(){
	return FoldForward((value,acc) -> {
	return ((acc == null) || (value != null &&  value.compareTo(acc) < 0)) ? value : acc;
	},(Data) null);
  }

  default public Data Max(){
  	return FoldBackward((value,acc) -> {
	return ((acc == null) || (value != null && value.compareTo(acc) > 0)) ? value : acc;
	},(Data) null);
  }

  default public Data Predecessor(Data data){
  	return FoldForward((value,acc) -> {
  	return ((acc == null) || (value != null && value.compareTo(acc) > 0 && data.compareTo(value) < 0)) ? value : acc;
  	},(Data) null);
  }

  default public Data Successor(Data data){
    return FoldForward((value,acc) -> {
  	return ((acc == null) || (value != null && value.compareTo(acc) < 0 && data.compareTo(value) > 0)) ? value : acc;
  	},(Data) null);
  }

}
