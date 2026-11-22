package apsd.interfaces.containers.sequences;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.ReallocableContainer;
import org.hamcrest.core.Is;

public interface Vector<T extends Vector<T, Data>, Data> extends MutableSequence<T, Data>,ReallocableContainer<T> {
  // Must extend ReallocableContainer and MutableSequence.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of Vector                                      */
  /* ************************************************************************ */

  default public void ShiftLeft(Natural begin,Natural end,Natural num){
  	ExcIfOutOfBound(begin);
  	ExcIfOutOfBound(end);
  	if (begin.ToLong() > end.ToLong()) throw new IndexOutOfBoundsException("begin must not be greater than end");

	long rd = begin.ToLong();
	long wr = begin.ToLong() - num.ToLong();

	while(rd <= end.ToLong()){
		if(wr > 0) SetAt(GetAt(Natural.Of(wr)),Natural.Of(rd));
		rd++;
		wr++;
	}
	while(wr <= end.ToLong()){
		SetAt(null,Natural.Of(wr));
		wr++;
	}
  }

  default public void ShiftRight(Natural begin,Natural end,Natural num){
  	ExcIfOutOfBound(begin);
  	ExcIfOutOfBound(end);
  	if (begin.ToLong() > end.ToLong()) throw new IndexOutOfBoundsException("begin must not be greater than end");

    long rd = end.ToLong();
	long wr = end.ToLong() + num.ToLong();
	System.out.println("DIO MERDA CANE rd " + rd + " wr " + wr + " begin "  + begin.ToLong() + " end " + end.ToLong() + " num " + num.ToLong());

	while(rd >= begin.ToLong()){
		if(IsInBound(Natural.Of(wr))) SetAt(GetAt(Natural.Of(wr)),Natural.Of(rd));
		rd--;
		wr--;
	}
	while(wr >= begin.ToLong()){
		if(IsInBound(Natural.Of(wr))) SetAt(null,Natural.Of(wr));
		wr--;
	}
  }

	  /* ************************************************************************ */
	  /* Shift Operation Variant                                                  */
	  /* ************************************************************************ */

  default public void ShiftLeft(Natural pos,Natural num){ ShiftLeft(pos,Natural.Of(Size().ToLong() - 1),num);}
  default public void ShiftRight(Natural pos,Natural num){ ShiftRight(pos,Natural.Of(Size().ToLong() - 1),num);}

  default public void ShiftLeft(Natural pos)  { ShiftLeft(pos, Natural.Of(1)); }
  default public void ShiftRight(Natural pos) { ShiftRight(pos, Natural.Of(1)); }

		  /* ************************************************************************ */
		  /* Shift Last/First                                                         */
		  /* ************************************************************************ */

 default public void ShiftFirstLeft() {if (!IsEmpty()) ShiftLeft(Natural.ZERO);}
 default public void ShiftFirstRight() { if (!IsEmpty()) ShiftRight(Natural.ZERO);}

 default public void ShiftLastLeft() {if (!IsEmpty()) ShiftLeft(Natural.Of(Size().ToLong() - 1));}
 default public void ShiftLastRight() { if (!IsEmpty()) ShiftRight(Natural.Of(Size().ToLong() - 1));}

  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  @Override
  default Natural Size(){
   return Capacity();
  }

  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  @Override
  default public T SubSequence(Natural from,Natural to){
  	long start = ExcIfOutOfBound(from);
  	long end = ExcIfOutOfBound(to);
  	if (start > end) throw new IndexOutOfBoundsException("from (" + start + ") > to (" + end + ")");

  	T sub = Empty();
  	for (long i = start; i <= end; i++) {
      sub.SetAt(GetAt(Natural.Of(i)),Natural.Of(i - start));
    }
  	return sub;
  }

}
