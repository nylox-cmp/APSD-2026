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

  	T sub = Empty();
  	sub.vec = vec.SubSequence(from,to);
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
    if (func == null) return false;

    long removed = 0;
    MutableForwardIterator<Data> rdr = vec.FIterator();
    MutableForwardIterator<Data> wrt = vec.FIterator();

    while (rdr.IsValid()) {
      Data dat = rdr.DataNNext();
      if (func.Apply(dat)) {
        wrt.SetCurrent(dat);
        wrt.Next();
        }
        else removed++;
    }

    if (removed > 0) vec.Reduce(Natural.Of(removed));
    return removed > 0;
  }

}
