package apsd.interfaces.containers.collections;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.ClearableContainer;
import apsd.interfaces.containers.base.InsertableContainer;
import apsd.interfaces.containers.base.IterableContainer;
import apsd.interfaces.containers.base.RemovableContainer;
import apsd.interfaces.containers.iterators.ForwardIterator;
import apsd.interfaces.traits.Predicate;

public interface Collection<T extends Collection<T,Data>, Data> extends ClearableContainer<T>, InsertableContainer<T,Data>, RemovableContainer<T,Data>, IterableContainer<T,Data> {
  // Must extend ClearableContainer, InsertableContainer, RemovableContainer, and IterableContainer.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of Collection                                  */
  /* ************************************************************************ */

  default public boolean InsertIfAbsent(Data data){
  	if(Exists(data)) return false;
	Insert(data);
	return true;
  }

  default public void RemoveOccurrences(Data data){
	if(data == null) return;
	Filter(cur_dat -> data.equals(cur_dat));
  }

  default public boolean Filter(Predicate<Data> fun) {
     Natural old_size = Size();
     if (fun != null) {
     ForwardIterator<Data> iter = FIterator();
     while (iter.IsValid()) {
	      Data data = iter.GetCurrent();
 	      if (fun.Apply(data)) iter.Next();
  	      else {
          	Remove(data);
          	iter.Reset();
         }
       }
     }
    return !Size().equals(old_size);
  }

  default public void Union(Collection<?,Data> collection){
  	if(collection == null) return;
	collection.TraverseForward( cur_dat ->{
		Insert(cur_dat);
		return true;
	});
  }

  default public void Difference(Collection<?,Data> collection){
  	if(collection == null) return;
	ForwardIterator<Data> col_iter = collection.FIterator();
	while(col_iter.IsValid()){
		final Data data = col_iter.DataNNext();
		Filter(cur_dat ->{ return cur_dat != null && cur_dat.equals(data);});
	}
  }

  default public void Intersection(Collection<?,Data> collection){
   	if(collection == null) return;
	ForwardIterator<Data> col_iter = collection.FIterator();
	while(col_iter.IsValid()){
		final Data data = col_iter.DataNNext();
		Filter(cur_dat ->{ return cur_dat != null && !cur_dat.equals(data);});
	}
  }


  /* ************************************************************************ */
  /* Override specific member functions from ClearableContainer               */
  /* ************************************************************************ */

  default public void Clear(){ //TODO vedere se possa fare di meglio
	ForwardIterator<Data> iter = FIterator();
	while(iter.IsValid()) Remove(iter.DataNNext());
  }

}
