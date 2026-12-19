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
    if (num.IsZero()) return;

    long lpos = pos.ToLong();
    long step = num.ToLong();
    long size = Size().ToLong();

    if (lpos >= size | step >= size | lpos > step && lpos - step >= size - lpos) {
       super.ShiftLeft(pos, num);
       return;
    }

    long new_start = (start + step + arr.length) % arr.length;
    long count = Math.max(0L, lpos - step);
    long rd = (start + count - 1 + arr.length) % arr.length;
    long wr = (new_start + count - 1 + arr.length) % arr.length;

    for (long i = 0; i < count; i++) {
      arr[(int) wr] = arr[(int) rd];
      rd = (rd - 1 + arr.length) % arr.length;
      wr = (wr - 1 + arr.length) % arr.length;
    }

    start = new_start;
    wr = (start - step + size) % arr.length;

    for (long i = 0; i < step; i++) {
      arr[(int) wr] = null;
      wr = (wr + 1) % arr.length;
    }

  }

  @Override
  public void ShiftRight(Natural pos, Natural num) {
    if (num.IsZero()) return;

    long lpos = pos.ToLong();
    long step = num.ToLong();
    long size = Size().ToLong();

    if (lpos >= size | step >= size - lpos | lpos >= size - lpos - step) {
      super.ShiftRight(pos, num);
      return;
    }

    long new_start = (start - step + arr.length) % arr.length;
    long rd = start;
    long wr = new_start;

    for (long i = 0; i < lpos; i++) {
      arr[(int) wr] = arr[(int) rd];
      rd = (rd + 1) % arr.length;
      wr = (wr + 1) % arr.length;
    }

    while (wr != rd) {
      arr[(int) wr] = null;
      wr = (wr + 1) % arr.length;
    }

    start = new_start;
  }

}
