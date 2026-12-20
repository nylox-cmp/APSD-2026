package apsd.classes.containers.collections.concretecollections;

import apsd.classes.containers.collections.concretecollections.bases.LLChainBase;
import apsd.classes.containers.collections.concretecollections.bases.LLNode;
import apsd.classes.utilities.Box;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.collections.ordered.SortedChain;

/** Object: Concrete sorted chain implementation on linked-list. */
public class LLSortedChain<Data extends Comparable<? super Data>> extends LLChainBase<LLSortedChain<Data>, Data> implements SortedChain<LLSortedChain<Data>, Data> {
  // Must extend LLChainBase.
  // Must implement SortedChain.
  // Data must extend Comparable.

  /* ************************************************************************ */
  /* Fields and constructors                                                  */
  /* ************************************************************************ */

  public LLSortedChain() { super();}
  public LLSortedChain(LLSortedChain<Data> chn) { super(chn); }
  public LLSortedChain(TraversableContainer<?, Data> con) { super(con); }


  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  public LLSortedChain<Data> Empty() {
    return new LLSortedChain<>();
  }

  /* ************************************************************************ */
  /* Specific member functions of LLSortedChain                               */
  /* ************************************************************************ */

  protected LLNode<Data> PredFind(Data data) {
    if (data == null) return null;

    Box<LLNode<Data>> cur_nod = headref;
    long length = size.ToLong();
    LLNode<Data> prev = null;

    while (length > 0) {
      long mid = length / 2;
      Box<LLNode<Data>> next = cur_nod;
      for (long i = 0; i < mid; i++) next = next.Get().GetNext();

      LLNode<Data> node = next.Get();
      if (node.Get().compareTo(data) < 0) {
        prev = node;
        cur_nod = node.GetNext();
        length = length - mid - 1;
      }
      else length = mid;
    }

    return prev;
  }

  protected LLNode<Data> PredPredFind(Data data) {
    if (data == null) return null;

    Box<LLNode<Data>> cur_nod = headref;
    long length = size.ToLong();
    LLNode<Data> prev = null;
    LLNode<Data> prevprev = null;

    while (length > 0) {
      long mid = length / 2;
      LLNode<Data> prev_next = prev;
      Box<LLNode<Data>> next = cur_nod;

      for (long i = 0; i < mid; i++) {
        prev_next = next.Get();
        next = prev_next.GetNext();
      }

      LLNode<Data> node = next.Get();
      if (node.Get().compareTo(data) < 0) {
        prevprev = prev_next;
        prev = node;
        cur_nod = node.GetNext();
        length = length - mid - 1;
      }
      else length = mid;
    }

    return prevprev;
  }

  protected LLNode<Data> PredSuccFind(Data data) {
    if (data == null) return null;

    Box<LLNode<Data>> cur_nod = headref;
    long length = size.ToLong();
    LLNode<Data> prev = null;

    while (length > 0) {
      long mid = length / 2;
      Box<LLNode<Data>> next = cur_nod;
      for (long i = 0; i < mid; i++) next = next.Get().GetNext();

      LLNode<Data> node = next.Get();
      if (node.Get().compareTo(data) <= 0) {
        prev = node;
        cur_nod = node.GetNext();
        length = length - mid - 1;
      }
      else length = mid;
    }

    return prev;
  }

  /* ************************************************************************ */
  /* Override specific member functions from InsertableContainer              */
  /* ************************************************************************ */

  public boolean Insert(Data data) {
    if (data == null) return false;

    LLNode<Data> prev = PredFind(data);
    Box<LLNode<Data>> cur_nod = (prev == null ? headref : prev.GetNext());
    LLNode<Data> new_node = new LLNode<>(data, cur_nod.Get());

    cur_nod.Set(new_node);
    if (tailref.Get() == prev) tailref.Set(new_node);

    size.Increment();
    return true;
  }

  /* ************************************************************************ */
  /* Override specific member functions from RemovableContainer               */
  /* ************************************************************************ */

  public boolean Remove(Data data) {
    if (data == null) return false;

    LLNode<Data> pred = PredFind(data);
    Box<LLNode<Data>> cur = (pred == null ? headref : pred.GetNext());
    LLNode<Data> node = cur.Get();

    if (node != null && node.Get().equals(data)) {

      cur.Set(node.GetNext().Get());
      if (tailref.Get() == node) tailref.Set(pred);

      size.Decrement();
      return true;
    }

    return false;
  }

  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  public Natural Search(Data data) {
    if (data == null) return null;

    Box<LLNode<Data>> cur_nod = headref;
    long length = size.ToLong();
    long pos = 0;

    while (length > 0) {
      long mid = length / 2;
      Box<LLNode<Data>> next = cur_nod;
      for (long i = 0; i < mid; i++) next = next.Get().GetNext();
      int result = (next.Get().Get()).compareTo(data);

      if (result == 0) return Natural.Of(pos + mid);
      else if (result < 0) {
        cur_nod = next.Get().GetNext();
        pos += mid + 1;
        length -= mid + 1;
        }
        else length = mid;
      }

    return null;
  }

  /* ************************************************************************ */
  /* Override specific member functions from SortedSequence                   */
  /* ************************************************************************ */

  public Natural SearchPredecessor(Data data) {
    if (data == null) return null;

    Box<LLNode<Data>> cur_nod = headref;
    long length = size.ToLong();
    long pos = 0;
    long best = -1L;

    while (length > 0) {
      long mid = length / 2;
      Box<LLNode<Data>> next = cur_nod;
      for (long i = 0; i < mid; i++) next = next.Get().GetNext();

      if ((next.Get().Get()).compareTo(data) < 0) {
        best = pos + mid;
        cur_nod = next.Get().GetNext();
        pos += mid + 1;
        length -= mid + 1;
      }
      else length = mid;
    }

    return (best >= 0 ? Natural.Of(best) : null);
  }

  public Natural SearchSuccessor(Data data) {
    if (data == null) return null;

    Box<LLNode<Data>> cur_nod = headref;
    long length = size.ToLong();
    long pos = 0;
    long best = -1L;

    while (length > 0) {
      long mid = length / 2;
      Box<LLNode<Data>> next = cur_nod;
      for (long i = 0; i < mid; i++) next = next.Get().GetNext();

      if ((next.Get().Get()).compareTo(data) > 0) {
        best = pos + mid;
        length = mid;
      }
      else {
        cur_nod = next.Get().GetNext();
        pos += mid + 1;
        length -= mid + 1;

      }
    }

    return (best >= 0 ? Natural.Of(best) : null);
  }

  /* ************************************************************************ */
  /* Override specific member functions from OrderedSet                       */
  /* ************************************************************************ */

  public Data Predecessor(Data data) {
    if(data == null || headref.IsNull()) return null;

    LLNode<Data> pred = PredFind(data);
    return (pred != null) ? pred.Get() : null;
  }

  public void RemovePredecessor(Data dat) {
    PredecessorNRemove(dat);
  }

  public Data PredecessorNRemove(Data data) {
    if (data == null || headref.IsNull()) return null;

    LLNode<Data> predPred = PredPredFind(data);
    Box<LLNode<Data>> cur_nod = (predPred == null) ? headref : predPred.GetNext();

    LLNode<Data> node = cur_nod.Get();
    if (node == null || node.Get().compareTo(data) >= 0) return null;

    cur_nod.Set(node.GetNext().Get());
    if (tailref.Get() == node) tailref.Set(predPred);

    size.Decrement();
    return node.Get();
  }

  public Data Successor(Data data) {
    if (data == null || headref.IsNull()) return null;

    LLNode<Data> pred = PredSuccFind(data);
    Box<LLNode<Data>> cur_nod = (pred == null) ? headref : pred.GetNext();

    return (!cur_nod.IsNull() ? cur_nod.Get().Get() : null);
  }

  public void RemoveSuccessor(Data data) {
    SuccessorNRemove(data);
  }

  public Data SuccessorNRemove(Data data) {
    if (data == null || headref.IsNull()) return null;

    LLNode<Data> pred = PredSuccFind(data);
    Box<LLNode<Data>> cur_nod = (pred == null) ? headref : pred.GetNext();

    LLNode<Data> node = cur_nod.Get();
    if (node == null) return null;

    cur_nod.Set(node.GetNext().Get());
    if (tailref.Get() == node) tailref.Set(pred);

    size.Decrement();
    return node.Get();
  }

  /* ************************************************************************ */
  /* Override specific member functions from Chain                            */
  /* ************************************************************************ */


  public boolean InsertIfAbsent(Data data) {
    if (data == null) return false;

    LLNode<Data> pred = PredFind(data);
    Box<LLNode<Data>> cur_nod = (pred == null ? headref : pred.GetNext());
    LLNode<Data> node = cur_nod.Get();

    if (node != null && node.Get().equals(data)) return false;

    LLNode<Data> new_node = new LLNode<>(data, node);
    cur_nod.Set(new_node);
    if (tailref.Get() == pred) tailref.Set(new_node);

    size.Increment();
    return true;
  }

  public void RemoveOccurrences(Data data) {
    if (data == null || headref.IsNull()) return;

    LLNode<Data> pred = PredFind(data);
    Box<LLNode<Data>> start_box = (pred == null ? headref : pred.GetNext());

    LLNode<Data> first = start_box.Get();
    if (first == null || !first.Get().equals(data)) return;

    LLNode<Data> last = PredSuccFind(data);
    LLNode<Data> after = last.GetNext().Get();

    LLNode<Data> scan = first;
    while (scan != after) {
      size.Decrement();
      scan = scan.GetNext().Get();
    }

    start_box.Set(after);
    if (tailref.Get() == last) tailref.Set(pred);
  }

}
