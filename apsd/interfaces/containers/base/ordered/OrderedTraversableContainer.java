package apsd.interfaces.containers.base.ordered;

import apsd.classes.utilities.Box;
import apsd.interfaces.containers.base.TraversableContainer;

/** Interface: OrderedContainer & TraversableContainer. */
public interface OrderedTraversableContainer<T extends OrderedTraversableContainer<T,Data>, Data extends Comparable<? super Data>>  extends OrderedContainer<T,Data>,TraversableContainer<T,Data> {
  // Must extend OrderedContainer and TraversableContainer.
  // T must have a recursive bound.
  // Data must extend Comparable.

  /* ************************************************************************ */
  /* Specific member functions of OrderedTraversableContainer                 */
  /* ************************************************************************ */

  default public Data Min(){
	return FoldForward((value,min) -> {
	if(value == null) return min;
	return ((min == null) || (value.compareTo(min) < 0)) ? value : min;
	},(Data) null);
  }

  default public Data Max(){
  	return FoldBackward((value,max) -> {
  	if(value == null) return max;
	return ((max == null) || (value.compareTo(max) > 0)) ? value : max;
	},(Data) null);
  }

  //TODO puo restituire null se non lo trova  data = 0  [1,3,4] return 1
  default public Data Predecessor(Data data){
  	return FoldForward((value,prev) -> {
  	  if(value == null || value.compareTo(data) >= 0) return prev;
  	  return ((prev == null) || value.compareTo(prev) < 0) ? value : prev;
  	},(Data) null);
  }

  default public Data Successor(Data data){
  return FoldForward((value,next) -> {
      if (value == null || value.compareTo(data) <= 0) return next;
      return (next == null || value.compareTo(next) < 0) ? value : next;
  	},(Data) null);
  }

}
