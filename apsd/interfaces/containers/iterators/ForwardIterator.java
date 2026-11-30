package apsd.interfaces.containers.iterators;


import apsd.classes.utilities.Natural;
import apsd.interfaces.traits.Predicate;

/** Interface: Iteratore in avanti. */
public interface ForwardIterator<Data> extends Iterator<Data>{
  // Must extend Iterator.

  /* ************************************************************************ */
  /* Specific member functions of ForwardIterator                             */
  /* ************************************************************************ */

  default public void Next(){ Next(Natural.ONE);}

  default public void Next(Natural num){
    if(num == null) return;

    while(num.ToLong() > 0){
    DataNNext();
    num.Decrement();
    }
  }

  default public void Next(long num){
    if(num > 0) return;

    while(num > 0){
        DataNNext();
        num--;
    }
  }

  public Data DataNNext();

  default boolean ForEachForward(Predicate<Data> func) { //TODO controllare sei sia giusto che io ritorni questo
    if (func != null) {
       while (IsValid()) { if (func.Apply(DataNNext()))  return true; }
     }
    return false;
  }

}
