package apsd.classes.containers.collections.concretecollections;

import apsd.classes.containers.collections.concretecollections.bases.LLChainBase;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.collections.List;
import apsd.classes.containers.collections.concretecollections.bases.LLNode;
import apsd.classes.utilities.Box;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.iterators.MutableBackwardIterator;
import apsd.interfaces.containers.iterators.MutableForwardIterator;


/** Object: Concrete list implementation on linked-list. */
public class LLList<Data> extends LLChainBase<LLList<Data>,Data> implements List<LLList<Data>,Data> {
  // Must extend LLChainBase.
  // Must implement List.

  /* ************************************************************************ */
  /* Fields and constructors                                                  */
  /* ************************************************************************ */

  public LLList(){ super();}
  public LLList(TraversableContainer<?, Data> con){ super(con);}

  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  public LLList<Data> Empty(){ return new LLList<>(); }

  /* ************************************************************************ */
  /* Override specific member functions from MutableIterableContainer         */
  /* ************************************************************************ */

  public MutableForwardIterator<Data> FIterator(){ return  super.FIterator(); }
  public MutableBackwardIterator<Data> BIterator(){ return super.BIterator(); }

  /* ************************************************************************ */
  /* Override specific member functions from MutableSequence                  */
  /* ************************************************************************ */

  public void SetAt(Data data,Natural idx){
    ExcIfOutOfBound(idx);
    GetNodeAt(idx).Get().Set(data);
  }

  public void SetFirst(Data data){
    if(IsEmpty()) throw new IndexOutOfBoundsException("Index out Of Bound,The Sequence is Empty");;
    headref.Get().Set(data);
  }

  public void SetLast(Data data){
    if(IsEmpty()) throw new IndexOutOfBoundsException("Index out Of Bound,The Sequence is Empty");
    tailref.Get().Set(data);
  }

  /* ************************************************************************ */
  /* Override specific member functions from InsertableAtSequence             */
  /* ************************************************************************ */

  public void InsertAt(Data data,Natural idx){
  	if (data == null) return;
    if(idx == null) throw new NullPointerException("Natural cant be null");
    if(idx.ToLong() > Size().ToLong()) throw new IndexOutOfBoundsException("Index out of bounds: " + idx + "; Size: " + Size() + "!");
  	LLNode<Data> new_node = new LLNode<>(data);
  	Box<LLNode<Data>> prev = headref;
  	Box<LLNode<Data>> next = null;

	if(!IsEmpty()){
		if(idx.IsZero()) { // <- Head Case
		  new_node.SetNext(headref.Get());
		  headref.Set(new_node);
		}
		else {
		  for(long i = 0; i < idx.ToLong() - 1; i++) { prev = prev.Get().GetNext(); }
		  next = prev.Get().GetNext();

		  if (next.Get() != null) new_node.SetNext(next.Get());
		  else tailref.Set(new_node); //<- Tail Case
		  prev.Get().SetNext(new_node);
		}
	}
	else{ // Empty Case :
		headref.Set(new_node);
		tailref.Set(new_node);
	}
	size.Increment();
  }

  public void InsertFirst(Data data){
  	LLNode<Data> new_node = new LLNode<>(data);
  	if(IsEmpty()){
	  headref.Set(new_node);
	  tailref.Set(new_node);
	}
	else{
	  new_node.SetNext(headref.Get());
  	  headref.Set(new_node);
	}
  	size.Increment();
  }

  public void InsertLast(Data data){
    LLNode<Data> new_node = new LLNode<>(data);
  	if(IsEmpty()) {
  	  headref.Set(new_node);
	  tailref.Set(new_node);
	}
	else{
	  tailref.Get().SetNext(new_node);
	  tailref.Set(new_node);
	}
	size.Increment();
  }

}
