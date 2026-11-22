package apsd.classes.containers.sequences.abstractbases;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;

/** Object: Abstract (static) circular vector base implementation. */
abstract public class CircularVectorBase<T extends CircularVectorBase<T,Data>, Data> extends VectorBase<T,Data>{
  // Must extend VectorBase.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Fields and constructors                                                  */
  /* ************************************************************************ */

  protected long start = 0L;

  public CircularVectorBase(){ ArrayAlloc(Natural.ZERO);}
  public CircularVectorBase(Natural inisize){ super(inisize); }
  public CircularVectorBase(TraversableContainer<?, Data> con){ super(con);}

  /* ************************************************************************ */
  /* Specific member functions of CircularVectorBase                          */
  /* ************************************************************************ */

  protected void ArrayAlloc(Natural newsize){
    super.ArrayAlloc(newsize);
    start = 0L;
  }

   protected int GetIdx(Natural idx){
    System.out.println("  DIO CANE   CIRCULAR VECTOR                                   IDX  " + idx + " CAP " + Capacity().ToLong() + "  SIZE " + Size().ToLong());
    long pos = (start + ExcIfOutOfBound(idx)) % Capacity().ToLong();
    return (int) pos;
  }

  /* ************************************************************************ */
  /* Override specific member functions from ReallocableContainer             */
  /* ************************************************************************ */

  @Override
  public void Realloc(Natural newsize){
  	if(newsize == null) throw new NullPointerException("Natural cant be null");
    Data[] old_arr = arr;
    long old_start = start;
    long min_size = Math.min(Size().ToLong(), newsize.ToLong());

    ArrayAlloc(newsize);

    for(long i = 0; i < min_size; i++)
      arr[(int) i] = old_arr[(int) ((old_start + i) % Capacity().ToLong())];
  }

  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  public Data GetAt(Natural indx){
    return arr[GetIdx(indx)];
  }

  /* ************************************************************************ */
  /* Override specific member functions from MutableSequence                  */
  /* ************************************************************************ */

  public void SetAt(Data data,Natural indx){
    arr[GetIdx(indx)] = data;
  }

  /* ************************************************************************ */
  /* Specific member functions of Vector                                      */
  /* ************************************************************************ */

  @Override
  public void ShiftLeft(Natural begin,Natural end,Natural num){
    if(begin.ToLong() == start && end.ToLong() == Size().ToLong()) start = begin.ToLong() + start;
    else super.ShiftLeft(Natural.Of(GetIdx(begin)),Natural.Of(GetIdx(end)),Natural.Of(end));
  }

  @Override
  public void ShiftRight(Natural begin,Natural end,Natural num){
    if(begin.ToLong() == start && end.ToLong() == Size().ToLong()) start = begin.ToLong() + start;
    else super.ShiftRight(Natural.Of(GetIdx(begin)),Natural.Of(GetIdx(end)),Natural.Of(end));
  }

}
