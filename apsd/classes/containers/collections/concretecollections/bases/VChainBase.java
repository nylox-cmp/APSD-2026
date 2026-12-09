package apsd.classes.containers.collections.concretecollections.bases;

import apsd.classes.containers.sequences.DynCircularVector;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.collections.Chain;
// import apsd.interfaces.containers.iterators.BackwardIterator;
import apsd.interfaces.containers.iterators.MutableBackwardIterator;
import apsd.interfaces.containers.iterators.MutableForwardIterator;
import apsd.interfaces.containers.sequences.DynVector;
import apsd.interfaces.traits.Predicate;

/** Object: Abstract list base implementation on (dynamic circular) vector. */
abstract public class VChainBase<T extends VChainBase<T,Data>, Data>  implements Chain<T,Data> {
  // Must implement Chain.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Fields and constructors                                                  */
  /* ************************************************************************ */

   protected DynVector<?,Data> vec = new DynCircularVector<>();

   public VChainBase(){}
   public VChainBase(TraversableContainer<?, Data> con){
   	if (con == null) return;
	con.TraverseForward(dat -> {
	  Insert(dat);
	  return false;
	});
   }

  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  @Override
  public Natural Size(){ return vec.Size(); }

  /* ************************************************************************ */
  /* Override specific member functions from ClearableContainer               */
  /* ************************************************************************ */

  @Override
  public void Clear(){ vec.Clear(); }

  /* ************************************************************************ */
  /* Override specific member functions from IterableContainer                */
  /* ************************************************************************ */

  public MutableForwardIterator<Data> FIterator(){ return vec.FIterator(); }
  public MutableBackwardIterator<Data> BIterator(){ return vec.BIterator();}

  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  @Override
  public Data GetAt(Natural idx){ return vec.GetAt(idx); }

  @Override
  public T SubSequence(Natural from,Natural to){
  	if(from == null || to == null) throw new NullPointerException("Natural cant be null");

  	long start = ExcIfOutOfBound(from);
  	long end = ExcIfOutOfBound(to);
  	if (start > end) throw new IndexOutOfBoundsException("from (" + start + ") > to (" + end + ")");

  	T sub = Empty();
  	sub.vec.Expand(Natural.Of(end - start + 1));
  	for(long i = start; i <= end; i++) {
      sub.Insert(GetAt(Natural.Of(i)));
    }
  	return sub;
  }

  /* ************************************************************************ */
  /* Override specific member functions from RemovableAtSequence              */
  /* ************************************************************************ */

  @Override
  public Data AtNRemove(Natural idx){
  return vec.AtNRemove(idx);
  }

  /* ************************************************************************ */
  /* Override specific member functions from Collection                       */
  /* ************************************************************************ */

  @Override
  public boolean Filter(Predicate<Data> func){
  	if(func == null) return false;
  	Natural old_size = Size();

  	for(long i = 0;i < Size().ToLong(); i++){
		if(func.Apply(GetAt(Natural.Of(i))) ) AtNRemove(Natural.Of(i));
	}
  	return !old_size.equals(Size());
  }

}
