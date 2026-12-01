package apsd.classes.containers.sequences.abstractbases;

import apsd.classes.utilities.Box;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.iterators.MutableBackwardIterator;
import apsd.interfaces.containers.iterators.MutableForwardIterator;
import apsd.interfaces.containers.sequences.Vector;


/** Object: Abstract vector base implementation. */
abstract public class VectorBase<T extends VectorBase<T, Data>, Data> implements Vector<T, Data> {
  // Must implement Vector.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Fields and constructors                                                  */
  /* ************************************************************************ */

  protected Data[] arr = null;

  public VectorBase(){ ArrayAlloc(Natural.ZERO); }

  public VectorBase(Natural inisize){
   if(inisize == null) throw new NullPointerException("Natural cant be null");
   ArrayAlloc(inisize);
   }

  public VectorBase(TraversableContainer<?, Data> con){
    if(con == null) throw new NullPointerException("Natural cant be null");
    ArrayAlloc(con.Size());
    final Box<Natural> count = new Box<>(Natural.ZERO);

    con.TraverseForward( cur_dat -> {
      arr[(int) count.Get().ToLong()] = cur_dat;
      count.Set(count.Get().Increment());
      return false;
    });
  }

  /* ************************************************************************ */
  /* Specific member functions of VectorBase                                  */
  /* ************************************************************************ */

  protected void ArrayAlloc(Natural newsize){
    if(newsize.ToLong() > Integer.MAX_VALUE) throw  new ArithmeticException("Overflow : the size cant be bigger than Integer.MAX_VALUE");
    arr = (Data[]) new Object[(int) newsize.ToLong()];
   }

  /* ************************************************************************ */
  /* Override specific member functions from ClearableContainer               */
  /* ************************************************************************ */

  @Override
  public void Clear(){ ArrayAlloc(Natural.ZERO);}

  /* ************************************************************************ */
  /* Override specific member functions from ResizableContainer               */
  /* ************************************************************************ */

  public Natural Capacity(){
  	if(arr == null) return null;
  	return Natural.Of(arr.length);
  }

  /* ************************************************************************ */
  /* Override specific member functions from IterableContainer                */
  /* ************************************************************************ */

  public MutableForwardIterator<Data> FIterator(){ return VectorFIterator(); }
  public MutableBackwardIterator<Data> BIterator(){ return VectorBIterator();}

    /* ************************************************************************ */
    /* Vector Iteretor                                                          */
    /* ************************************************************************ */

  protected MutableForwardIterator<Data> VectorFIterator(){
    return new MutableForwardIterator<Data>() {
      private long cur = 0L;

      @Override
      public Data DataNNext() {
      if(!IsValid()) throw new IllegalStateException("Iterator out of bound");
      Data data =  GetAt(Natural.Of(cur));
      cur++;
      return data;
      }

      @Override
      public void Next(){
        if(!IsValid()) throw new IllegalStateException("Iterator out of bound");
        cur++;
      }

      @Override
      public boolean IsValid() {
        return (cur >= 0) && cur < Size().ToLong();
      }

      @Override
      public void SetCurrent(Data data) {
      if(!IsValid()) throw new IllegalStateException("Iterator out of bound");
      SetAt(data,Natural.Of(cur));
      }

      @Override
      public Data GetCurrent() {
      if(!IsValid()) throw new IllegalStateException("Iterator out of bound");
      return GetAt(Natural.Of(cur));
       }

      @Override
      public void Reset() { cur = 0L; }

   };
  }

  protected MutableBackwardIterator<Data> VectorBIterator(){
  return new MutableBackwardIterator<Data>() {
      private long cur = Size().ToLong() - 1;

      @Override
      public Data DataNPrev() {
        if(!IsValid()) throw new IllegalStateException("Iterator out of bound");
        Data data = GetAt(Natural.Of(cur));
        cur--;
        return data;
      }

      @Override
      public void Prev(){
        if(!IsValid()) throw new IllegalStateException("Iterator out of bound");
        cur--;
      }


      @Override
      public void SetCurrent(Data data) {
      if(!IsValid()) throw new IllegalStateException("Iterator out of bound");
      SetAt(data,Natural.Of(cur));
      }

      @Override
      public Data GetCurrent() {
      if(!IsValid()) throw new IllegalStateException("Iterator out of bound");
      return GetAt(Natural.Of(cur));
      }

      @Override
      public boolean IsValid() {
        return (cur >= 0) && cur < Size().ToLong();
      }

      @Override
      public void Reset() { cur = Size().ToLong() - 1; }

    };
  }

  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  @Override
  public Data GetAt(Natural idx){
   return arr[(int) ExcIfOutOfBound(idx)];}

  /* ************************************************************************ */
  /* Override specific member functions from MutableSequence                  */
  /* ************************************************************************ */

  @Override
  public void SetAt(Data data,Natural idx){
  arr[(int) ExcIfOutOfBound(idx)] = data;
  }

}
