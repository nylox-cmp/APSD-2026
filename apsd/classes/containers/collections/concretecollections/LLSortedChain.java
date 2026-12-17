package apsd.classes.containers.collections.concretecollections;

import apsd.classes.utilities.Box;
import apsd.classes.utilities.Natural;
import apsd.classes.containers.collections.concretecollections.bases.LLChainBase;
import apsd.classes.containers.collections.concretecollections.bases.LLNode;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.base.ordered.SortedTraversableContainer;
import apsd.interfaces.containers.iterators.ForwardIterator;


/** Object: Concrete sorted chain implementation on linked-list. */
public class LLSortedChain<Data extends Comparable<? super Data>> extends LLChainBase<LLSortedChain<Data>,Data> implements SortedTraversableContainer<LLSortedChain<Data>,Data> {
  // Must extend LLChainBase.
  // Must implement SortedChain.
  // Data must extend Comparable.

  /* ************************************************************************ */
  /* Fields and constructors                                                  */
  /* ************************************************************************ */

  public LLSortedChain(){ super(); }
  public LLSortedChain(LLSortedChain<Data> chn){ super(chn);}
  public LLSortedChain(TraversableContainer<?, Data> con){ super(con);}

  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  public LLSortedChain<Data> Empty(){ return new LLSortedChain<>(); }

  /* ************************************************************************ */
  /* Specific member functions of LLSortedChain                               */
  /* ************************************************************************ */

  protected LLNode<Data> PredFind(Data data){
  	if(data == null) return null;

    Box<LLNode<Data>> cur_nod = headref;
    long len = size.ToLong();
    LLNode<Data> pred = null;

    while (len > 0) {
      long mid = len / 2;
      Box<LLNode<Data>> next = cur_nod;
      for(long i = 0; i < mid; i++) { next = next.Get().GetNext(); }

      LLNode<Data> node = next.Get();
      int result = node.Get().compareTo(data);

      if (result < 0) {
          pred = cur_nod.Get();
          cur_nod = cur_nod.Get().GetNext();
          len = len - mid - 1;
      }
      else len = mid;
    }

    return pred;
  }

  protected LLNode<Data> PredPredFind(Data data){
	if(data == null) return null;

    Box<LLNode<Data>> cur_nod = headref;
    long len = size.ToLong();
    LLNode<Data> prev = null;
    LLNode<Data> predpred = null;

    while (len > 0) {
      long mid = len / 2;
      LLNode<Data> prev_next = prev;
      Box<LLNode<Data>> next = cur_nod;

      for(long i = 0; i < mid; i++) {
        prev_next = next.Get();
        next = prev_next.GetNext();
      }
      LLNode<Data> node = next.Get();
      int result = node.Get().compareTo(data);

      if (result < 0) {
        predpred = prev_next;
        prev = node;
        cur_nod = node.GetNext();
        len = len - mid - 1;
      }
      else len = mid;
    }

    return predpred;
  }

  protected LLNode<Data> PredSuccFind(Data data){
	if(data == null) return null;

    Box<LLNode<Data>> cur_nod = headref;
    long len = size.ToLong();
    LLNode<Data> pred = null;

    while (len > 0) {
      long mid = len / 2;
      Box<LLNode<Data>> next = cur_nod;
      for (long i = 0; i < mid; i++) { next = next.Get().GetNext(); }

      LLNode<Data> node = next.Get();
      if (node.Get().compareTo(data) <= 0) {
        pred = node;
        cur_nod = node.GetNext();
        len = len - mid - 1;
      }
      else len = mid;
    }

    return pred;
  }

  /* ************************************************************************ */
  /* Override specific member functions from InsertableContainer              */
  /* ************************************************************************ */

  public boolean Insert(Data data){
	if(data == null) return false;
	LLNode<Data> new_node = new LLNode<>(data);
	LLNode<Data> prev = PredFind(data);

	if(prev == null){
		if(IsEmpty()){ // IsEmpty Case :
			headref.Set(new_node);
			tailref.Set(new_node);
		}
		else if(headref.Get().Get().compareTo(data) <= 0){ // Head Case :
			LLNode<Data> old_head = headref.Get();
			headref.Set(new_node);
			headref.Get().SetNext(old_head);
		}
	}
	else prev.SetNext(new_node); // <- Normal/Tail Case

	return true;
  }

  /* ************************************************************************ */
  /* Override specific member functions from RemovableContainer               */
  /* ************************************************************************ */

  public boolean Remove(Data data){
    if(data == null) return false;
	LLNode<Data> prev = PredFind(data);

	if(prev == null && headref.Get().Get().equals(data)){ // Head Case :
		LLNode<Data> next = headref.Get().GetNext().Get();
		headref.Get().SetNext(null);
		headref.Set(next);
	}
	else{
		if(prev.equals(tailref)) return false; // <- Tail Case
		LLNode<Data> target = prev.GetNext().Get();

		if (target.equals(data)) {  // Normal Case :
			Box<LLNode<Data>> next = target.GetNext();
			target.SetNext(null);
			if(next != null) prev.SetNext(next.Get());
		}
	}

	size.Decrement();
	return true;
  }


  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  public Natural Search(Data data){
    if(data == null) return null;

    Box<LLNode<Data>> cur_nod = headref;
    long len = size.ToLong();
    long pos = 0;

    while (len > 0) {
      long mid = len / 2;
      Box<LLNode<Data>> next = GetNodeAt(Natural.Of(mid));

      Data cur_dat = cur_nod.Get().Get();
      int result = cur_dat.compareTo(data);

      if (result == 0) return Natural.Of(pos + mid);
      if (result > 0) len = mid;
      if (result < 0) {
        cur_nod = cur_nod.Get().GetNext();
        pos += mid + 1;
        len -= mid + 1;
      }
    }

    return null;
  }


  /* ************************************************************************ */
  /* Override specific member functions from SortedSequence                   */
  /* ************************************************************************ */

  public Natural SearchPredecessor(Data data){
	if(data ==  null) return null;

	Box<LLNode<Data>> cur_nod = headref;
	long len = Size().ToLong();
	long pos = 0;
	long best = -1L;

	while (len > 0){
	  long mid = len / 2;
	  cur_nod = GetNodeAt(Natural.Of(mid));

	  Data cur_dat = cur_nod.Get().Get();
	  int result = cur_dat.compareTo(data);

	  if(result < 0){
		best = pos + mid;
		cur_nod = cur_nod.Get().GetNext();
		pos += mid + 1;
		len -= mid + 1;
	  }
	  else len = mid;
	}

	if(best > -1) return Natural.Of(best);
	return null;
  }

  public Natural SearchSuccessor(Data data){
  	if(data ==  null) return null;

	Box<LLNode<Data>> cur_nod = headref;
	long len = Size().ToLong();
	long pos = 0;
	long best = -1L;

    while (len > 0){
	  long mid = len / 2;
	  Box<LLNode<Data>> next = cur_nod;
	  for(long i = 0;i < mid;i++){ next = next.Get().GetNext(); }

	  Data cur_dat = cur_nod.Get().Get();
	  int result = cur_dat.compareTo(data);

	  if(result < 0){
		best = pos + mid;
		len = mid;
	  }
	  else{
		cur_nod = cur_nod.Get().GetNext();
		pos += mid + 1;
		len -= mid + 1;
	  }
	}

	if(best > -1) return Natural.Of(best);
  	return null;
  }


  /* ************************************************************************ */
  /* Override specific member functions from OrderedSet                       */
  /* ************************************************************************ */

  public Data Predecessor(Data data){
	if(data == null) return null;

	LLNode<Data> prev = PredFind(data);
	if(prev == null) return null;
	return prev.Get();
  }

  public Data PredecessorNRemove(Data data){
	if(data == null) return null;

	LLNode<Data> predpred = PredPredFind(data);
	Box<LLNode<Data>> cur_nod = (predpred == null ? headref : predpred.GetNext());
	LLNode<Data> node = cur_nod.Get();

	if(node == null || node.Get().compareTo(data) < 0) return null;
	cur_nod.Set(node.GetNext().Get());
	if(node.equals(tailref)) tailref.Set(predpred);

	size.Decrement();
	return node.Get();
  }

  public void RemovePredecessor(Data data){
  	if(data == null) return;
	PredecessorNRemove(data);
  }

  public Data Successor(Data data){
  	if(data == null) return null;

  	LLNode<Data> prev = PredSuccFind(data);
  	Box<LLNode<Data>> cur_nod = (prev == null ? headref : prev.GetNext());

 	return cur_nod.Get().Get();
  }

  public Data SuccessorNRemove(Data data){
  	if(data == null) return null;

	LLNode<Data> pred = PredSuccFind(data);
    Box<LLNode<Data>> cur_nod = (pred == null ? headref : pred.GetNext());
    LLNode<Data> node = cur_nod.Get();

	if(node == null) return null;
	cur_nod.Set(node.GetNext().Get());
	if(node.equals(tailref)) tailref.Set(pred);

	size.Decrement();
  	return node.Get();
  }

  public void RemoveSuccessor(Data data){
  	if(data == null) return;
  	SuccessorNRemove(data);
  }

  /* ************************************************************************ */
  /* Override specific member functions from Chain                            */
  /* ************************************************************************ */

  public boolean InsertIfAbsent(Data data){
	if(data == null) return false;

	LLNode<Data> prev = PredFind(data);
    Box<LLNode<Data>> cur_nod = (prev == null ? headref : prev.GetNext());
    LLNode<Data> node = cur_nod.Get();

	if(node != null && node.Get().equals(data)) return false;
	LLNode<Data> new_node = new LLNode<>(data,node);
    cur_nod.Set(new_node);
    if (prev.equals(tailref)) tailref.Set(new_node);

	size.Increment();
    return true;
  }


  public void RemoveOccurrences(Data data){
  	if(data == null) return;

	LLNode<Data> prev = PredFind(data);
	Box<LLNode<Data>> cur_nod = (prev == null ? headref : prev.GetNext());
	if(cur_nod.Get() == null) return;

	LLNode<Data> scan = cur_nod.Get();
	while(scan.Get() != null && scan.Get().compareTo(data) == 0){
		size.Decrement();
		scan = scan.GetNext().Get();
	}

	if(scan == null){ // Tail Case :
		prev.SetNext(null);
		tailref.Set(prev);
	}
	else cur_nod.Set(scan); // <- Normal Case
  }

}
