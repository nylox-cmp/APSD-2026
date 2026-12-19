package apsd.classes.containers.collections.abstractcollections.bases;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.collections.Chain;
import apsd.interfaces.containers.collections.Collection;
import apsd.interfaces.containers.collections.Set;
import apsd.interfaces.containers.iterators.BackwardIterator;
import apsd.interfaces.containers.iterators.ForwardIterator;
import apsd.interfaces.traits.Predicate;

/** Object: Abstract wrapper set base implementation via chain. */
abstract public class WSetBase<T extends WSetBase<T,Data,Chn>, Data, Chn extends Chain<?,Data>> implements Set<T,Data>{
  // Must implement Set.
  // T must have a recursive bound.
  // Chn must extend Chain.

  /* ************************************************************************ */
  /* Fields and constructors                                                  */
  /* ************************************************************************ */

  protected Chn chn;

  public WSetBase() { ChainAlloc(); }

  public WSetBase(TraversableContainer<?, Data> con){
  	ChainAlloc();
	AllInserted(con);
  }

  public WSetBase(Chn chn, TraversableContainer<?, Data> con){
  	if(chn == null) ChainAlloc();
  	else this.chn = chn;
  	AllInserted(con);
  }

  /* ************************************************************************ */
  /* Specific member functions of WSetBase                                    */
  /* ************************************************************************ */

  protected abstract void ChainAlloc();

  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  public Natural Size(){ return chn.Size(); }

  /* ************************************************************************ */
  /* Override specific member functions from ClearableContainer               */
  /* ************************************************************************ */

  public void Clear(){ chn.Clear();}

  /* ************************************************************************ */
  /* Override specific member functions from InsertableContainer              */
  /* ************************************************************************ */

  public boolean Insert(Data data){ return chn.InsertIfAbsent(data); }

  /* ************************************************************************ */
  /* Override specific member functions from RemovableContainer               */
  /* ************************************************************************ */

  public boolean Remove(Data data){ return chn.Remove(data); }

  /* ************************************************************************ */
  /* Override specific member functions from IterableContainer                */
  /* ************************************************************************ */

   public ForwardIterator<Data> FIterator() { return chn.FIterator(); }
   public BackwardIterator<Data> BIterator() { return chn.BIterator(); }

  /* ************************************************************************ */
  /* Override specific member functions from Collection                       */
  /* ************************************************************************ */

    @Override
    public boolean Filter(Predicate<Data> func) {
        if(func == null) return false;
        return chn.Filter(func);
    }

    // Intersection
    @Override
    public void Intersection(Collection<?, Data> collection) {
        if(collection == null) return;
        chn.Intersection(collection);
    }
}
