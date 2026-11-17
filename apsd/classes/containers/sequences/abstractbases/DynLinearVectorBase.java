package apsd.classes.containers.sequences.abstractbases;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.sequences.DynVector;

/** Object: Abstract dynamic linear vector base implementation. */ //TODO sistemare il problema della T
abstract public class DynLinearVectorBase<T extends DynLinearVectorBase<T,Data>, Data> extends LinearVectorBase<T,Data> implements DynVector<T,Data> {
  // Must extend LinearVectorBase.
  // Must implement DynVector.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Fields and constructors                                                  */
  /* ************************************************************************ */

  protected long size = 0L;

  public DynLinearVectorBase(){}

  public DynLinearVectorBase(Natural inicapacity){ super(inicapacity); }

  public DynLinearVectorBase(TraversableContainer<?, Data> con){
	  super(con);
	  size = con.Size().ToLong();
   }

  /* ************************************************************************ */
  /* Specific member functions of DynLinearVectorBase                         */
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
  public Natural Size(){ return Natural.Of(size);}

  /* ************************************************************************ */
  /* Override specific member functions from ClearableContainer               */
  /* ************************************************************************ */

  @Override
  public void Clear(){
  	size = 0L;
  	super.Clear();
  }

  /* ************************************************************************ */
  /* Override specific member functions from ReallocableContainer             */
  /* ************************************************************************ */

   public void Realloc(Natural newsize){
	super.Realloc(newsize);
	size = Math.min(newsize.ToLong(),size);
   }

  /* ************************************************************************ */
  /* Override specific member functions from ResizableContainer               */
  /* ************************************************************************ */

  public void Expand(Natural num){
  	if(num == null) throw new NullPointerException("Natural cant be null");
  	long new_size = size + num.ToLong();

  	if(new_size > Capacity().ToLong()) Grow(Natural.Of(num));
	size = new_size;
   }

  public void Reduce(Natural num){
    if(num == null) throw new NullPointerException("Natural cant be null");
	long new_size = size - num.ToLong();
	if(new_size < 0) throw new IllegalArgumentException("num cant be bigger then the Size");

	size = new_size;
	Shrink();
  }

}
