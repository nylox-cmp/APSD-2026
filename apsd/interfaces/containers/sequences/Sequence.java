package apsd.interfaces.containers.sequences;

import apsd.classes.utilities.Box;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.IterableContainer;
import apsd.interfaces.containers.iterators.ForwardIterator;
import com.sun.source.tree.WhileLoopTree;

/** Interface: IterableContainer con supporto alla lettura e ricerca tramite posizione. */
public interface Sequence<T extends Sequence<T,Data> , Data> extends IterableContainer<T,Data> {
  // Must extend IterableContainer.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of Sequence                                    */
  /* ************************************************************************ */

  default public Natural Search(Data data){
    ForwardIterator<Data> iter = FIterator();
    final Box<Natural> count = new Box<>(Natural.ZERO);
    final Box<Boolean> founded = new Box<>(Boolean.FALSE);

    iter.ForEachForward(cur_dat -> {
        count.Get().Increment();
        if((cur_dat == null && data == null) || (cur_dat != null && cur_dat.equals(data)))  founded.Set(Boolean.TRUE);
        return founded.Get();
    });

    if(founded.Get() == false) return null;
    return count.Get();
  }

    default public boolean IsEqual(Sequence<?,Data> sequence){  //TODO testare
      if(sequence == null || Size().ToLong()  != sequence.Size().ToLong()) return false;
      Box<Boolean> is_equal = new Box<>(Boolean.FALSE);

     for(Natural idx = Size();idx.ToLong() > 0;idx.Decrement()){ //STESSA CONDIZIONE DI MULTIPLICITY
          if((GetAt(idx) == null && sequence.GetAt(idx) == null) || (sequence.GetAt(idx) != null && sequence.GetAt(idx).equals(GetAt(idx)))) is_equal.Set(Boolean.TRUE);
          return is_equal.Get();
      }

     return is_equal.Get();
  }

  public T SubSequence(Natural from,Natural to);

      /* ************************************************************************ */
      /* Get Operation                                                            */
      /* ************************************************************************ */

    default Data GetAt(Natural idx) {
    ExcIfOutOfBound(idx);
    ForwardIterator<Data> iter = FIterator();
    iter.Next(idx);
    return iter.GetCurrent();
  }

  default public Data GetFirst(){ return GetAt(Natural.ZERO); }

  default public Data GetLast(){
    if (Size().ToLong() == 0) throw new IndexOutOfBoundsException("Index out Of Bound,The Sequence is Empty");
   return GetAt(Natural.Of(Size().ToLong() -1));
   }

      /* ************************************************************************ */
      /* Index Verification Operation                                             */
      /* ************************************************************************ */

  default public boolean IsInBound(Natural idx){
        if(idx == null) throw new NullPointerException("Natural cant be null");
        if(idx.ToLong() >= Size().ToLong()) return  false;
        return true;
  }

  default public long ExcIfOutOfBound(Natural num) {
    if (num == null) throw new NullPointerException("Natural cant be null!");
    long idx = num.ToLong();
    if (!IsInBound(Natural.Of(idx))) throw new IndexOutOfBoundsException("Index out of bounds: " + idx + "; Size: " + Size() + "!");
    return idx;
  }

}
