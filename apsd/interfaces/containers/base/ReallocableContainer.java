package apsd.interfaces.containers.base;

import apsd.classes.utilities.Natural;
import apsd.interfaces.traits.Reallocable;

/** Interface: ClearableContainer che è anche Reallocable. */
public interface ReallocableContainer<T extends ReallocableContainer<T>> extends ClearableContainer<T>, Reallocable {
  // Must extend ClearableContainer and Reallocable.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of ReallocableContainer                        */
  /* ************************************************************************ */

  double GROW_FACTOR = 2.0; // Must be strictly greater than 1.
  double SHRINK_FACTOR = 2.0; // Must be strictly greater than 1.

  public Natural Capacity();

  default void Grow(){ Grow(Natural.ONE);}

  // TODO non allocare una nuova variabile new_dim
  default void Grow(Natural dim){
    if(dim == null) throw new NullPointerException("Size can't be null");
    double new_dim = (dim.ToLong() + Size().ToLong()) * GROW_FACTOR;
    Realloc(Natural.Of((long) new_dim));
  }

  // TODO non allocare una nuova variabile new_dim
  default void Shrink(){
    double new_dim = Size().ToLong() / SHRINK_FACTOR;
    Realloc(Natural.Of((long) new_dim));
  }


  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  @Override
  public default Natural Size(){ return Capacity(); }

  /* ************************************************************************ */
  /* Override specific member functions from ClearableContainer               */
  /* ************************************************************************ */

  @Override
  public default void Clear(){ Realloc(Natural.ZERO); }

}
