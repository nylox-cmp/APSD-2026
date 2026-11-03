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

  default Data GetAt(Natural indx) {
    ExcIfOutOfBound(indx);
    ForwardIterator<Data> iter = FIterator();
    iter.Next(indx);
    return iter.GetCurrent();
  }

  default public Data GetFirst(){ return GetAt(Natural.ZERO); }
  default public Data GetLast(){ return GetAt(Size());}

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

  default public boolean IsInBound(Natural indx){
        if(indx == null || indx.ToLong() > Size().ToLong() || indx.ToLong() < 0) return  false;
        return true;
  }


  default long ExcIfOutOfBound(Natural num) {
    if (num == null) throw new NullPointerException("Natural number cannot be null!");
    long indx = num.ToLong();
    if (indx >= Size().ToLong()) throw new IndexOutOfBoundsException("Index out of bounds: " + indx + "; Size: " + Size() + "!");
    return indx;
  }

  default public boolean IsEqual(Sequence<?,Data> sequence){
      if(sequence == null || Size().ToLong()  != sequence.Size().ToLong()) return false;
      Box<Boolean> is_equal = new Box<>(Boolean.FALSE);

     for(Natural indx = Size();indx.ToLong() > 0;indx.Decrement()){
          if((GetAt(indx) == null && sequence.GetAt(indx) == null) || (sequence.GetAt(indx) != null && sequence.GetAt(indx).equals(GetAt(indx)))) is_equal.Set(Boolean.TRUE);
          return is_equal.Get();
      }

     return is_equal.Get();
  }

  public T SubSequence(Natural from,Natural to);

}
