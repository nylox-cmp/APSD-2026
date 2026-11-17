package apsd.classes.containers.sequences.abstractbases;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;

/** Object: Abstract (static) linear vector base implementation. */
abstract public class LinearVectorBase<T extends LinearVectorBase<T, Data>, Data> extends VectorBase<T, Data>{
  // Must extend VectorBase.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Fields and constructors                                                  */
  /* ************************************************************************ */

  public LinearVectorBase(){}
  public LinearVectorBase(Natural inisize){ super(inisize); }
  public LinearVectorBase(TraversableContainer<?, Data> con){ super(con); }

  /* ************************************************************************ */
  /* Override specific member functions from ReallocableContainer             */
  /* ************************************************************************ */

  @Override
  public void Realloc(Natural newsize){
    if(newsize == null) throw new NullPointerException("Natual cant be null");
    Data[] old_arr = arr;
    long min_size = Math.min(Size().ToLong(),newsize.ToLong());

    ArrayAlloc(newsize);
    System.arraycopy(old_arr,0,arr,0,(int) min_size);
  }

  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  @Override
  public Data GetAt(Natural indx){ return arr[(int) ExcIfOutOfBound(indx)];  }

  /* ************************************************************************ */
  /* Override specific member functions from MutableSequence                  */
  /* ************************************************************************ */

  @Override
  public void SetAt(Data data,Natural indx){ arr[(int) ExcIfOutOfBound(indx)] = data; }

}
