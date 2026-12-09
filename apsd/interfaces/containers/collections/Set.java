package apsd.interfaces.containers.collections;

// import apsd.interfaces.containers.base.TraversableContainer;

import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.iterators.ForwardIterator;

public interface Set<T extends Set<T,Data>, Data> extends Collection<T,Data> {
  // Must extend Collection.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of Set                                         */
  /* ************************************************************************ */

  default public boolean IsEqual(Set<?,Data> set){
  	if(set == null || set.Size().ToLong() != Size().ToLong()) return false;
  	return !TraverseForward( cur_dat -> !set.Exists(cur_dat));
  }


  /* ************************************************************************ */
  /* Override specific member functions from TraversableContainer             */
  /* ************************************************************************ */

  @Override
  default public boolean IsEqual(TraversableContainer<?,Data> cont){
  	if(cont == null || cont.Size().ToLong() != Size().ToLong()) return false;
  	return !TraverseForward( cur_dat -> !cont.TraverseForward( cont_dat -> (cur_dat == null && cont_dat == null) || (cur_dat != null && cur_dat.equals(cont_dat))) );
  }

  /* ************************************************************************ */
  /* Override specific member functions from Collection                       */
  /* ************************************************************************ */

  @Override
  default public void Intersection(Collection<?,Data> collection){
	if(collection == null) return;

	ForwardIterator<Data> col_iter = collection.FIterator();
	while(col_iter.IsValid()){
		final Data data = col_iter.DataNNext();
		collection.Filter(cur_dat ->{ return !(cur_dat != null && cur_dat.equals(data)); });
	}
  }

}
