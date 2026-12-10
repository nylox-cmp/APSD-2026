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
    long old_capacity = Capacity().ToLong();
    long min_size = Math.min(Size().ToLong(), newsize.ToLong());

    ArrayAlloc(newsize);
    for(long i = 0; i < min_size; i++)
      arr[(int) i] = old_arr[(int) ((old_start + i) % old_capacity)];
  }

  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  @Override
  public Data GetAt(Natural idx){
    return arr[GetIdx(idx)];
  }

  /* ************************************************************************ */
  /* Override specific member functions from MutableSequence                  */
  /* ************************************************************************ */

  @Override
  public void SetAt(Data data,Natural idx){
    arr[GetIdx(idx)] = data;
  }

  /* ************************************************************************ */
  /* Specific member functions of Vector                                      */
  /* ************************************************************************ */

  @Override
  public void ShiftLeft(Natural pos, Natural num) {
    if (pos == null || num == null) throw new NullPointerException("Natural cannot be null!");

    long idx = pos.ToLong();
    long len = num.ToLong();
    long size = Size().ToLong();

    if (len > idx) len = idx;

    if (idx < size - idx) {
      long wrt = idx - 1;
      long rdr = wrt - len;
      for (; 0 <= rdr; rdr--, wrt--) {
        Natural natrdr = Natural.Of(rdr);
        SetAt(GetAt(natrdr), Natural.Of(wrt));
      }
      start = (start + num.ToLong()) % arr.length;
      for (wrt = size - len; wrt < size; wrt++) {
        SetAt(null, Natural.Of(wrt));
      }
    }
    else super.ShiftLeft(pos, num);
  }

  @Override
  public void ShiftRight(Natural pos, Natural num) {
    if (pos == null || num == null) throw new NullPointerException("Natural cannot be null!");

    long idx = pos.ToLong();
    long len = num.ToLong();
    long size = Size().ToLong();

    if (len > size) len = size;

    if(idx < size - idx) {
      start = (arr.length + start - len) % arr.length;
      super.ShiftLeft(Natural.Of(len), Natural.Of(idx + len), Natural.Of(len));
    }
    else super.ShiftRight(pos, num);
  }

}
