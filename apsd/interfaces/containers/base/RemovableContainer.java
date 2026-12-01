package apsd.interfaces.containers.base;

import apsd.classes.utilities.Box;

/** Interface: Container con supporto alla rimozione di un dato. */
public interface RemovableContainer<T extends Container<T>, Data> extends Container<T> {
  // Must extend Container.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of RemovableContainer                          */
  /* ************************************************************************ */

  public boolean Remove(Data dat);

  default public boolean AllRemoved(TraversableContainer<?,Data> cont){
    if(cont == null) return false;
    final Box<Boolean> all_removed = new Box<>(Boolean.TRUE);

    cont.TraverseForward(cur_dat ->{
      if(Remove(cur_dat) == false) all_removed.Set(Boolean.FALSE);
      return false;
    });
    return all_removed.Get();
  }

  default public boolean SomeRemoved(TraversableContainer<?,Data> cont){
    if(cont == null) return true;
    final Box<Boolean> some_removed = new Box<>(Boolean.FALSE);

    cont.TraverseForward(cur_dat ->{
      if(Remove(cur_dat) == true) some_removed.Set(Boolean.TRUE);
      return false;
    });
    return some_removed.Get();
  }

}
