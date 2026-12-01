package apsd.interfaces.containers.sequences;

import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.ReallocableContainer;

public interface Vector<T extends Vector<T, Data>, Data> extends MutableSequence<T, Data>,ReallocableContainer<T> {
  // Must extend ReallocableContainer and MutableSequence.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of Vector                                      */
  /* ************************************************************************ */

  default public void ShiftLeft(Natural begin,Natural end,Natural num){
  	if(begin == null || end == null || num == null) throw new NullPointerException("Natural cant be null");
  	ExcIfOutOfBound(begin);
  	ExcIfOutOfBound(end);
  	//if (begin.ToLong() > end.ToLong()) throw new IndexOutOfBoundsException("begin must not be greater than end");

	long rd = begin.ToLong();
	long wr = begin.ToLong() - num.ToLong();

	while(rd <= end.ToLong()){
		if(wr >= 0) SetAt(GetAt(Natural.Of(rd)),Natural.Of(wr));
		rd++;
		wr++;
	}
	while(wr <= end.ToLong()){
		SetAt(null,Natural.Of(wr));
		wr++;
	}
  }
  // CircularVec : start = 3 , size = 10 , arr = [0,1,2,3,4,5,6,7,8,9,10] expected = [0,1,2,3,null,4,5,6,8,9,10]
  // Input : begin = ( 1 (idx) + 3 (start) ) % 10 = 4 , end = ( 3 (idx) + 3 (start) ) %  10 = 6 , num = 1
  default public void ShiftRight(Natural begin,Natural end,Natural num){
    if(begin == null || end == null || num == null) throw new NullPointerException("Natural cant be null");
  	ExcIfOutOfBound(begin);
  	ExcIfOutOfBound(end);
  	if (begin.ToLong() > end.ToLong()) throw new IndexOutOfBoundsException("begin must not be greater than end");

    long rd = end.ToLong();
	long wr = end.ToLong() + num.ToLong();

	while(rd >= begin.ToLong()){
		if(IsInBound(Natural.Of(wr))) SetAt(GetAt(Natural.Of(rd)),Natural.Of(wr));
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

  default public void ShiftLeft(Natural position,Natural num){ ShiftLeft(position,Natural.Of(Size().ToLong() - 1),num);}
  default public void ShiftRight(Natural position,Natural num){ ShiftRight(position,Natural.Of(Size().ToLong() - 1),num);}

  default public void ShiftLeft(Natural pos)  { ShiftLeft(pos, Natural.ONE); }
  default public void ShiftRight(Natural pos) { ShiftRight(pos, Natural.ONE); }

		  /* ************************************************************************ */
		  /* Shift Last/First                                                         */
		  /* ************************************************************************ */

 default public void ShiftFirstLeft() { ShiftLeft(Natural.ZERO);}
 default public void ShiftFirstRight() { ShiftRight(Natural.ZERO);}

 default public void ShiftLastLeft() { ShiftLeft(Natural.Of(Size().ToLong() - 1));}
 default public void ShiftLastRight() { ShiftRight(Natural.Of(Size().ToLong() - 1));}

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
  	if(from == null || to == null) throw new NullPointerException("Natural cant be null");

  	long start = ExcIfOutOfBound(from);
  	long end = ExcIfOutOfBound(to);
  	if (start > end) throw new IndexOutOfBoundsException("from (" + start + ") > to (" + end + ")");

  	T sub = Empty();
  	sub.Realloc(Natural.Of(end - start + 1));
  	for (long i = start; i <= end; i++) {
      sub.SetAt(GetAt(Natural.Of(i)),Natural.Of(i - start));
    }
  	return sub;
  }

}
