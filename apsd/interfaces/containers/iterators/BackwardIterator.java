package apsd.interfaces.containers.iterators;

// import apsd.classes.utilities.Natural;
// import apsd.interfaces.traits.Predicate;

import apsd.classes.utilities.Natural;
import apsd.interfaces.traits.Predicate;

/** Interface: Iteratore all'indietro. */
public interface BackwardIterator<Data> extends Iterator<Data>{
  // Must extend Iterator.

  /* ************************************************************************ */
  /* Specific member functions of BackwardIterator                            */
  /* ************************************************************************ */

  default public void Prev(){ Prev(Natural.ONE); }

  default public void Prev(Natural num){
    if(num == null) return;
    while(num.ToLong() > 0){
        DataNPrev();
        num.Decrement();
    }
  }

  default public void Prev(long num){
      if(num < 0) return;
      while(num > 0){
          DataNPrev();
          num--;
      }
  }

  public Data DataNPrev();

  default boolean ForEachForward(Predicate<Data> func) {
      if (func != null) {
          while (IsValid()) {
              if (func.Apply(DataNPrev()))  return true;
          }
      }
      return false;
    }

}
