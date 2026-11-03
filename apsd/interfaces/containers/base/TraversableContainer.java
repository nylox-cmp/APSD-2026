package apsd.interfaces.containers.base;

// import apsd.classes.utilities.MutableNatural;
// import apsd.classes.utilities.Natural;

import apsd.classes.utilities.Box;
import apsd.classes.utilities.Natural;
import apsd.interfaces.traits.Accumulator;
import apsd.interfaces.traits.Predicate;
import org.hamcrest.core.IsEqual;

/** Interface: MembershipContainer con supporto all'attraversamento. */
public interface TraversableContainer<T extends TraversableContainer<T, Data>, Data> extends MembershipContainer<T,Data> {
  // Must extend MembershipContainer.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of TraversableContainer                        */
  /* ************************************************************************ */

    public boolean TraverseForward(Predicate<Data> predicate);
    public boolean TraverseBackward(Predicate<Data> predicate);

    default <Acc> Acc FoldForward(Accumulator<Data,Acc> func, Acc ini) {
        final Box<Acc> acc = new Box<>(ini);
        if (func != null)
            TraverseForward(cur_dat -> {
                acc.Set(func.Apply(cur_dat, acc.Get()));
                return false;
            });
        return acc.Get();
    }

    default <Acc> Acc FoldBackward(Accumulator<Data,Acc> func,Acc ini){
        final Box<Acc> acc = new Box<>(ini);
        if(func != null)
            TraverseBackward(cur_dat -> {
            acc.Set(func.Apply(cur_dat, acc.Get()));
            return false;
            });
        return acc.Get();
    }

    default public Natural Multiplicity(Data dat){
        return FoldForward( (cur_dat,acc) -> {
           if( (dat == null && cur_dat == null) || (cur_dat != null && cur_dat.equals(dat))) return acc.Increment();
           return acc;
        }
        , new Natural(0));
    }

    default public boolean IsEqual(TraversableContainer<?,Data> cont){
        if(Size().ToLong() == cont.Size().ToLong()) return false;

        return TraverseForward(cur_dat -> {
           return (this.Multiplicity(cur_dat).ToLong() == cont.Multiplicity(cur_dat).ToLong());
        });
    }


  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

    @Override
    default public Natural Size() {
        return FoldForward((dat, acc) -> acc.Increment(), new Natural(0));
    }

  /* ************************************************************************ */
  /* Override specific member functions from MembershipContainer              */
  /* ************************************************************************ */

  @Override
  default public boolean Exists(Data dat){
      return TraverseForward(cur_dat -> (cur_dat == null && dat == null) || (cur_dat != null && cur_dat.equals(dat)));
  }
}
