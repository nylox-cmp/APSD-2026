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
    if(IsEmpty()) return;
    if (pos == null || num == null) throw new NullPointerException("Natural cant be null");

    long size = Size().ToLong();
    long idx = pos.ToLong();
    if (size == 0) {
      if (idx == 0) return;
      throw new IndexOutOfBoundsException("Index out of bounds: " + idx + "; Size: 0");
    }
    if (idx >= size) throw new IndexOutOfBoundsException("Index out of bounds: " + idx + "; Size: " + size);

    long shift = Math.min(num.ToLong(), size);
    long begin = idx > shift ? idx - shift : 0;
    long end = size - shift;

    for (long i = begin; i < end; i++) {
      SetAt(GetAt(Natural.Of(i + shift)), Natural.Of(i));
    }

    for (long i = end; i < size; i++) {
      SetAt(null, Natural.Of(i));
    }
  }

  @Override
  public void ShiftRight(Natural pos, Natural num) {
    if(IsEmpty())return;
    if(pos == null || num == null) throw new NullPointerException("Natural cant be null");

    long idx = pos.ToLong();
    long size = Size().ToLong();

    if (idx >= size) throw new IndexOutOfBoundsException("Index out of bounds: " + idx + "; Size: " + size);

    long shift = num.ToLong();
    if (shift == 0) return;

    for (long i = size; i > idx;) {
      i--;
      if (shift < size - i) {
        SetAt(GetAt(Natural.Of(i)), Natural.Of(i + shift));
      }
    }

    long clearEnd = idx + Math.min(shift, size - idx);
    for (long i = idx; i < clearEnd; i++) {
      SetAt(null, Natural.Of(i));
    }
  }

}
