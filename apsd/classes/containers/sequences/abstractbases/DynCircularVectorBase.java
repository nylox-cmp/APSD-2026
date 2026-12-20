package apsd.classes.containers.sequences.abstractbases;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.sequences.DynVector;

import apsd.interfaces.containers.sequences.DynVector;

/** Object: Abstract dynamic circular vector base implementation. */
abstract public class DynCircularVectorBase<T extends DynCircularVectorBase<T,Data>, Data> extends  CircularVectorBase<T,Data> implements DynVector<T,Data> {
  // Must extend CircularVectorBase.
  // Must implement DynVector.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Fields and constructors                                                  */
  /* ************************************************************************ */

  protected long size = 0L;

  public DynCircularVectorBase(){ super(); }

  public DynCircularVectorBase(Natural inicapacity){ super(inicapacity); }

  public DynCircularVectorBase(TraversableContainer<?, Data> con){
    super(con);
    if(con != null) size = con.Size().ToLong();
  }

  /* ************************************************************************ */
  /* Specific member functions of DynCircularVectorBase                       */
  /* ************************************************************************ */

  @Override
  protected void ArrayAlloc(Natural newsize){
    super.ArrayAlloc(newsize);
    size = 0L;
  }

  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  @Override
  public Natural Size(){ return Natural.Of(size); }

  /* ************************************************************************ */
  /* Override specific member functions from ClearableContainer               */
  /* ************************************************************************ */

  @Override
  public void Clear(){
    size = 0L;
    ArrayAlloc(Natural.ZERO);
  }

  /* ************************************************************************ */
  /* Override specific member functions from ReallocableContainer             */
  /* ************************************************************************ */

  @Override
  public void Realloc(Natural newsize){
  	if (newsize == null) throw new NullPointerException("Natural cant be null");

  	long old_size = size;
    super.Realloc(newsize);
    size = Math.min(newsize.ToLong(),old_size);
  }

  /* ************************************************************************ */
  /* Override specific member functions from ResizableContainer               */
  /* ************************************************************************ */

  @Override
  public void Expand(Natural num){
    if(num == null) throw new NullPointerException("Natural cant be null");
  	long new_size = size + num.ToLong();

  	if(new_size > Capacity().ToLong()) Grow(Natural.Of(num));
	size = new_size;
  }

  @Override
  public void Reduce(Natural num){
    if(num == null) throw new NullPointerException("Natural cant be null");
	long new_size = size - num.ToLong();
	if(new_size < 0) throw new IllegalArgumentException("num cant be bigger then the Size");

	size = new_size;
	Shrink();
	start = Capacity().ToLong() == 0 ? 0 : start % Capacity().ToLong();
  }

}
