package apsd.classes.containers.sequences;

import apsd.classes.containers.sequences.abstractbases.DynLinearVectorBase;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;

import java.util.Date;

/** Object: Concrete dynamic (linear) vector implementation. */
public class DynVector<Data> extends DynLinearVectorBase<DynVector<Data>,Data> {
  // Must extend DynLinearVectorBase.

  /* ************************************************************************ */
  /* Fields and constructors                                                  */
  /* ************************************************************************ */

  public DynVector(){ super(); }
  public DynVector(Natural inisize){ super(inisize);}
  public DynVector(TraversableContainer<?, Data> con){ super(con);}

  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  public DynVector<Data> Empty(){
  	return new DynVector<>();
  }

}
