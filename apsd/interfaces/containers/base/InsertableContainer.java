package apsd.interfaces.containers.base;

import apsd.classes.utilities.Box;

/** Interface: Container con supporto all'inserimento di un dato. */
public interface InsertableContainer<T extends Container<T>, Data> extends Container<T> {
  // Must extend Container.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of InsertableContainer                         */
  /* ************************************************************************ */

  public boolean Insert(Data dat);

  default public boolean AllInserted(TraversableContainer<?,Data> cont){
    if(cont == null) return false;

    final Box<Boolean> all_inserted = new Box<>(Boolean.TRUE);
    cont.TraverseForward( cur_dat -> {
      if(Insert(cur_dat) == false) all_inserted.Set(Boolean.FALSE);
      return false;
    });
    return all_inserted.Get();
  }

  default public boolean SomeInserted(TraversableContainer<?,Data> cont){
    if(cont == null) return false;

    final Box<Boolean> some_inserted = new Box<>(Boolean.FALSE);
    cont.TraverseForward(cur_dat ->{
      if(Insert(cur_dat) == true) some_inserted.Set(Boolean.TRUE);
      return false;
    });
    return some_inserted.Get();
  }

}
