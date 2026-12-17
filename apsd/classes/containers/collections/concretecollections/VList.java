package apsd.classes.containers.collections.concretecollections;

import apsd.classes.containers.collections.concretecollections.bases.VChainBase;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.collections.List;
import apsd.interfaces.containers.iterators.MutableBackwardIterator;
import apsd.interfaces.containers.iterators.MutableForwardIterator;

/** Object: Concrete list implementation on (dynamic circular) vector. */
public class VList<Data> extends VChainBase<VList<Data>,Data> implements List<VList<Data>,Data> {
  // Must extend VChainBase.
  // Must implement List.

  /* ************************************************************************ */
  /* Fields and constructors                                                  */
  /* ************************************************************************ */

  public VList(){ super(); }
  public VList(TraversableContainer<?, Data> con){ super(con);}

  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  public VList<Data> Empty(){ return new VList<>(); }

  /* ************************************************************************ */
  /* Override specific member functions from MutableIterableContainer         */
  /* ************************************************************************ */

  public MutableForwardIterator<Data> FIterator(){ return vec.FIterator();}
  public MutableBackwardIterator<Data> BIterator(){ return vec.BIterator();}

  /* ************************************************************************ */
  /* Override specific member functions from MutableSequence                  */
  /* ************************************************************************ */

  public void SetAt(Data data,Natural idx){
    if(data == null) return;
    vec.SetAt(data,idx);
  }

  /* ************************************************************************ */
  /* Override specific member functions from InsertableAtSequence             */
  /* ************************************************************************ */

  public void InsertAt(Data data,Natural idx){
    if(data == null) return;
    vec.InsertAt(data,idx);
  }

}
