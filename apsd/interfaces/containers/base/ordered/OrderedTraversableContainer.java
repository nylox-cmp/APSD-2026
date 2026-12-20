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

  default public Data Predecessor(Data data){
  	return FoldForward((cur_dat,prev) -> {
  	  if(cur_dat != null || cur_dat.compareTo(data) < 0)  return ((prev == null) || cur_dat.compareTo(prev) > 0) ? cur_dat : prev;
	  return prev;
  	},(Data) null);
  }

  default public Data Successor(Data data){
  return FoldForward((cur_dat,succ) -> {
      if (cur_dat != null || cur_dat.compareTo(data) > 0) return (succ == null || cur_dat.compareTo(succ) < 0) ? cur_dat : succ;
      return succ;
  	},(Data) null);
  }

}
