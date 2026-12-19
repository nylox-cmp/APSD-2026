package apsd.classes.containers.collections.concretecollections.bases;

import apsd.classes.containers.sequences.Vector;
import apsd.classes.utilities.Box;
import apsd.classes.utilities.MutableNatural;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.iterators.ForwardIterator;
import apsd.interfaces.traits.Predicate;
import apsd.interfaces.containers.collections.Chain;
import apsd.interfaces.containers.iterators.MutableBackwardIterator;
import apsd.interfaces.containers.iterators.MutableForwardIterator;

/** Object: Abstract chain base implementation on linked-list. */
abstract public class LLChainBase<T extends LLChainBase<T, Data>, Data> implements Chain<T, Data> {
  // Must implement Chain.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Fields and constructors                                                  */
  /* ************************************************************************ */

  protected final MutableNatural size = new MutableNatural();
  protected final Box<LLNode<Data>> headref = new Box<>();
  protected final Box<LLNode<Data>> tailref = new Box<>();

  public LLChainBase(){}

  public LLChainBase(TraversableContainer<?, Data> con) {
	if (con == null) return;
	con.TraverseForward(dat -> {
	  Insert(dat);
	  return false;
	});
  }

  /* ************************************************************************ */
  /* Specific member functions of LLChainBase                                 */
  /* ************************************************************************ */

  protected Box<LLNode<Data>> GetNodeAt(Natural pos){
	MutableForwardIterator<Box<LLNode<Data>>> iter = FRefIterator();
	iter.Next(pos);
	return iter.GetCurrent();
  }

	protected class ListFRefIterator implements  MutableForwardIterator<Box<LLNode<Data>>>{
  		protected Box<LLNode<Data>> cur_nod = headref;

		@Override
		public Box<LLNode<Data>> DataNNext() {
		  if(!IsValid()) throw new IllegalStateException("Iterator out of bound");
		  Box<LLNode<Data>> node = GetCurrent();
		  cur_nod = cur_nod.Get().GetNext();
		  return node;
		}

	    @Override
		public void SetCurrent(Box<LLNode<Data>> new_cur) {
	      if(!IsValid()) throw new IllegalStateException("Iterator out of bound");
	      cur_nod = new_cur;
		}

	    @Override
		public boolean IsValid() {
		  return cur_nod.Get() != null;
		}

	    @Override
		public void Reset() {
		  cur_nod = headref;
		}

	    @Override
		public Box<LLNode<Data>> GetCurrent() {
			if(!IsValid()) throw new IllegalStateException("Iterator out of bound");
			return cur_nod;
		}
    };

    protected class ListBRefIterator implements MutableBackwardIterator<Box<LLNode<Data>>> {
        protected long cur_pos = -1L;
        protected Vector<Box<LLNode<Data>>> arr = null;

        public ListBRefIterator() {
            Reset();
        }

        public ListBRefIterator(ListBRefIterator ref) {
            cur_pos = ref.cur_pos;
            arr = (ref.arr != null) ? new Vector<>(ref.arr) : null;
        }

        @Override
        public boolean IsValid() {
            return cur_pos >= 0 && cur_pos < Size().ToLong();
        }

        @Override
        public void Reset() {
            cur_pos = -1L;
            if (Size().IsZero()) {
                arr = null;
                return;
            }
            arr = new Vector<>(Size());
            ForwardIterator<Box<LLNode<Data>>> itr = FRefIterator();
            while (itr.IsValid()) {
                arr.SetAt(itr.DataNNext(), Natural.Of(++cur_pos));
            }
        }

        @Override
        public Box<LLNode<Data>> GetCurrent() {
          if (!IsValid()) throw new NullPointerException("Iterator out of bound");
          return arr.GetAt(Natural.Of(cur_pos));
        }

	    @Override
		public void SetCurrent(Box<LLNode<Data>> new_cur) {
	      if(!IsValid()) throw new IllegalStateException("Iterator out of bound");
	      arr.SetAt(new_cur,Natural.Of(cur_pos));
		}

        @Override
        public Box<LLNode<Data>> DataNPrev() {
          if (!IsValid()) throw new NullPointerException("Iterator out of bound");
          return arr.GetAt(Natural.Of(cur_pos--));
        }
    }

  protected MutableForwardIterator<Box<LLNode<Data>>> FRefIterator(){ return new ListFRefIterator();}
  protected MutableBackwardIterator<Box<LLNode<Data>>> BRefIterator(){ return new ListBRefIterator();}

  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  public Natural Size(){ return size.ToNatural(); }

  /* ************************************************************************ */
  /* Override specific member functions from ClearableContainer               */
  /* ************************************************************************ */

  @Override
  public void Clear(){
  	headref.Set(null);
  	tailref.Set(null);
  	size.Assign(0);
  }

  /* ************************************************************************ */
  /* Override specific member functions from RemovableContainer               */
  /* ************************************************************************ */

   @Override
   public boolean Remove(Data data) {
    if (data == null) return false;
    final Box<LLNode<Data>> prev = new Box<>();

    return FRefIterator().ForEachForward(cur_nod -> {
    LLNode<Data> node = cur_nod.Get();

     if(node.Get().equals(data)) {
       cur_nod.Set(node.GetNext().Get());
       if (tailref.Get() == node) { tailref.Set(prev.Get()); }
        size.Decrement();
        return true;
      }
      prev.Set(node);
      return false;
     });
   }

  /* ************************************************************************ */
  /* Override specific member functions from IterableContainer                */
  /* ************************************************************************ */

	public class ListFIterator implements MutableForwardIterator<Data>{
	  Box<LLNode<Data>> cur_nod = headref;

		@Override
		public Data DataNNext() {
		  if(!IsValid()) throw new IllegalStateException("Iterator out of bound");
		  Data data = cur_nod.Get().dat;
		  cur_nod = cur_nod.Get().GetNext();
		  return data;
		}

		@Override
		public void SetCurrent(Data new_cur) {
		   if(!IsValid()) throw new IllegalStateException("Iterator out of bound");
		   cur_nod.Get().Set(new_cur);
		}

		@Override
		public boolean IsValid() {
			return cur_nod.Get() != null;
		}

		@Override
		public void Reset() { cur_nod = headref; }

		@Override
		public Data GetCurrent() {
			if(!IsValid()) throw new IllegalStateException("Iterator out of bound");
			return cur_nod.Get().dat;
		}
	};

	public class ListBIterator implements MutableBackwardIterator<Data> {
		protected MutableBackwardIterator<Box<LLNode<Data>>> iter = BRefIterator();

		@Override
		public Data DataNPrev() {
		  if(!IsValid()) throw new IllegalStateException("Iterator out of bound");
		  return iter.DataNPrev().Get().dat;
		}

		@Override
		public void SetCurrent(Data new_cur) {
		  if(new_cur == null) return;
		  if(!IsValid()) throw new IllegalStateException("Iterator out of bound");
		  iter.GetCurrent().Get().Set(new_cur);
		}

		@Override
		public boolean IsValid() {
			return iter.IsValid();
		}

		@Override
		public void Reset() { iter.Reset(); }

		@Override
		public Data GetCurrent() {
			return iter.GetCurrent().Get().dat;
		}
	};


  public MutableForwardIterator<Data> FIterator(){ return new  ListFIterator(); }
  public MutableBackwardIterator<Data> BIterator(){ return new  ListBIterator(); }

  /* ************************************************************************ */
  /* Override specific member functions from Sequence                         */
  /* ************************************************************************ */

  @Override
  public Data GetFirst(){
  	ExcIfOutOfBound(Natural.Of(0));
  	return headref.Get().dat;
  }

  @Override
  public Data GetLast(){
    if (IsEmpty()) throw new IndexOutOfBoundsException("Index out Of Bound,The Sequence is Empty");
    return tailref.Get().dat;
  }

  @Override
  public T SubSequence(Natural from,Natural to){
  	if(from == null || to == null) throw new NullPointerException("Natural cant be null");
  	ExcIfOutOfBound(from);
  	ExcIfOutOfBound(to);
	if (from.ToLong() > to.ToLong()) throw new IndexOutOfBoundsException("from (" + from.ToLong() + ") > to (" + to.ToLong() + ")");

	final MutableNatural count = MutableNatural.Of(0);
	T sub = Empty();
	FIterator().ForEachForward(cur_dat ->{
		if(count.ToLong() >= from.ToLong()) sub.Insert(cur_dat);
		count.Increment();
		return (count.ToLong() > to.ToLong());
	});
	return sub;
  }

  /* ************************************************************************ */
  /* Override specific member functions from RemovableAtSequence              */
  /* ************************************************************************ */

  @Override
  public Data AtNRemove(Natural idx){
	ExcIfOutOfBound(idx);
	Box<LLNode<Data>> node = headref;
	Data data;

	if(idx.IsZero()){ //Head Case :
		data = headref.Get().dat;
		headref.Set(headref.Get().GetNext().Get());
		if(headref.Get() == null) tailref.Set(null);
	}
	else{
		for(long i = 0;i < idx.ToLong() - 1; i++){
			node = node.Get().GetNext();
		}
		Box<LLNode<Data>> target = node.Get().GetNext();
		data = target.Get().dat;

		if (target.equals(tailref)) { //Tail Case :
			tailref.Set(node.Get());
			tailref.Get().SetNext(null);
		}
		else node.Get().SetNext(target.Get().GetNext().Get()); // <- Normal Case
	}
	size.Decrement();
	return data;
  }

  @Override
  public Data FirstNRemove(){ return AtNRemove(Natural.Of(0)); }

  @Override
  public Data LastNRemove(){
    if (IsEmpty()) throw new IndexOutOfBoundsException("Index out Of Bound,The Sequence is Empty");
	return AtNRemove(Natural.Of(Size().ToLong() -1));
  }

  /* ************************************************************************ */
  /* Override specific member functions from Collection                       */
  /* ************************************************************************ */

  @Override
  public boolean Filter(Predicate<Data> func){
	if(func == null) return false;
	Natural old_size = Size();

	Box<LLNode<Data>> prev = headref;
	Box<LLNode<Data>> cur_node = prev.Get().GetNext();
	while(!func.Apply(prev.Get().dat)){ //Head Case :

		if(cur_node.Get() == null){ // <- Nobody Respect The Filter Case :
			headref.Set(null);
			tailref.Set(null);
			size.Assign(0);
			return !old_size.equals(Size());
		}

		prev = cur_node;
		cur_node = prev.Get().GetNext();
		headref.Set(prev.Get());
		size.Decrement();
	}

	while(cur_node.Get() != null){
		if(!func.Apply(cur_node.Get().dat)){
			if(cur_node.equals(tailref)){ //Tail Case :
				tailref.Set(prev.Get());
				tailref.Get().SetNext(null);
			}
			else prev.Get().SetNext(cur_node.Get().GetNext().Get()); // <- Normal Case
			size.Decrement();
		}
		else prev = cur_node;
		cur_node = cur_node.Get().GetNext();
	}

	return !old_size.equals(Size());
  }

}
