package apsd.classes.containers.deqs;

import apsd.classes.containers.collections.concretecollections.VList;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.collections.List;
import apsd.interfaces.containers.deqs.Stack;

import apsd.interfaces.containers.deqs.Stack;

/** Object: Wrapper stack implementation. */
public class WStack<Data> implements Stack<WStack<Data>,Data> {
  // Must implement Stack.

  /* ************************************************************************ */
  /* Fields and constructors                                                  */
  /* ************************************************************************ */

  protected final List<?, Data> lst;

  public WStack(){ lst = new VList<>(); }

  public WStack(List<?, Data> lst){
  	 this.lst = (lst != null) ? lst : new VList<>();
  }

  public WStack(TraversableContainer<?, Data> con){
    this();
    if(con == null) return;

    con.TraverseForward(cur_dat ->{
    	Push(cur_dat);
    	return false;
    });
  }

  public WStack(List<?, Data> lst, TraversableContainer<?, Data> con){
     this(lst);
     if (con == null) return;

     con.TraverseForward(cur_dat -> {
       Push(cur_dat);
       return false;
   });
  }

  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  public Natural Size(){ return lst.Size();}
  public WStack<Data> Empty(){ return new WStack<>(); }

  /* ************************************************************************ */
  /* Override specific member functions from ClearableContainer               */
  /* ************************************************************************ */

  public void Clear(){ lst.Clear(); }

  /* ************************************************************************ */
  /* Override specific member functions from Stack                            */
  /* ************************************************************************ */

  public Data Top(){
    if(IsEmpty()) return null;
    return lst.GetFirst();
  }

  public void Pop(){
    if(IsEmpty()) return;
    lst.RemoveFirst();
  }

  public void Push(Data data){ lst.InsertFirst(data); }

  public Data TopNPop(){
    if(IsEmpty()) return null;
    return lst.FirstNRemove();
  }

  public void SwapTop(Data data){ lst.GetNSetFirst(data); }

  public Data TopNSwap(Data data){
    if(IsEmpty()) return null;
    return lst.GetNSetFirst(data);
  }

}
