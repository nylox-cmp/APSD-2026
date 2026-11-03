package apsd.interfaces.containers.base;

// import apsd.classes.utilities.Natural;

import apsd.classes.utilities.Natural;

/** Interface: Container, la base di tutti i contenitori. */
public interface Container<T extends Container<T>> {
  // T must have a recursive bound.


  /* ************************************************************************ */
  /* Specific member functions of Container                                   */
  /* ************************************************************************ */

  public T Empty();
  public Natural Size();

  default public boolean IsEmpty(){
      return Size().IsZero();
  }

}
