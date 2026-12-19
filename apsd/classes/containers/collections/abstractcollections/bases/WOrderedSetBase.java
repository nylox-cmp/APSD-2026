package apsd.classes.containers.collections.abstractcollections.bases;

import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.collections.ordered.OrderedSet;
import apsd.interfaces.containers.collections.ordered.SortedChain;


/** Object: Abstract wrapper set base implementation via chain. */
abstract public class WOrderedSetBase<T extends WOrderedSetBase<T,Data,Chn>, Data extends Comparable<Data>, Chn extends SortedChain<?,Data>> extends WSetBase<T, Data, Chn> implements OrderedSet<T, Data>{
  // Must extend WSetBase.
  // Must implement OrderedSet.
  // T must have a recursive bound.
  // Data must extend Comparable.
  // Chn must extend SortedChain.

  /* ************************************************************************ */
  /* Fields and constructors                                                  */
  /* ************************************************************************ */

  public WOrderedSetBase(){ super();}
  public WOrderedSetBase(TraversableContainer<?, Data> con){ super(con);}
  public WOrderedSetBase(Chn chn, TraversableContainer<?, Data> con){ super(chn,con); }

  /* ************************************************************************ */
  /* Specific member functions of WOrderedSetBase                             */
  /* ************************************************************************ */

  public boolean IsEqual(WOrderedSetBase<?, Data, ?> set){
  	if(set == null) return false;
  	return chn.IsEqual(set.chn);
  }

  /* ************************************************************************ */
  /* Override specific member functions from OrderedSet                       */
  /* ************************************************************************ */

    public Data Min() {
        return chn.Min();
    }

    public void RemoveMin() {
        chn.RemoveMin();
    }

    public Data MinNRemove() {
        return chn.MinNRemove();
    }

    public Data Max() {
        return chn.Max();
    }

    public void RemoveMax() {
        chn.RemoveMax();
    }

    public Data MaxNRemove() {
        return chn.MaxNRemove();
    }

    public Data Predecessor(Data data) {
      if (data == null) return null;
      return chn.Predecessor(data);
    }

    public void RemovePredecessor(Data data) {
      if (data != null) chn.RemovePredecessor(data);
    }

    public Data PredecessorNRemove(Data data) {
      if (data == null) return null;
      return chn.PredecessorNRemove(data);
    }

    public Data Successor(Data data) {
      if (data == null) return null;
      return chn.Successor(data);
    }

    public void RemoveSuccessor(Data data) {
      if (data != null) chn.RemoveSuccessor(data);
    }

    public Data SuccessorNRemove(Data data) {
      if (data == null) return null;
      return chn.SuccessorNRemove(data);
    }
}
