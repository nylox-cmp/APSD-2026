package apsd.classes.containers.deqs;

import apsd.classes.containers.collections.concretecollections.VList;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import apsd.interfaces.containers.collections.List;
import apsd.interfaces.containers.deqs.Queue;

/** Object: Wrapper lstue implementation. */
public class WQueue<Data> implements Queue<WQueue<Data>,Data> {
  // Must implement Queue.

  /* ************************************************************************ */
  /* Fields and constructors                                                  */
  /* ************************************************************************ */

  protected final List<?, Data> lst;

  public WQueue(){
	this.lst = new VList<>();
  }

  public WQueue(List<?, Data> lst){
  	this.lst = (lst != null) ? lst : new VList<>();
  }

  public WQueue(TraversableContainer<?, Data> con){
    this();
    if(con == null) return;

    con.TraverseForward(cur_dat ->{
    	Enqueue(cur_dat);
    	return false;
    });
  }

  public WQueue(List<?, Data> lst, TraversableContainer<?, Data> con){
   this(lst);
   if (con == null) return;

   con.TraverseForward(cur_dat -> {
     Enqueue(cur_dat);
     return false;
   });
  }

  /* ************************************************************************ */
  /* Override specific member functions from Container                        */
  /* ************************************************************************ */

  public Natural Size(){ return lst.Size();}
  public WQueue<Data> Empty(){ return new WQueue<>(); }

  /* ************************************************************************ */
  /* Override specific member functions from ClearableContainer               */
  /* ************************************************************************ */

  public void Clear(){ lst.Clear(); }

  /* ************************************************************************ */
  /* Override specific member functions from Queue                            */
  /* ************************************************************************ */

  public Data Head(){
    if(IsEmpty()) return null;
    return lst.GetFirst();
   }
  public void Dequeue(){
    if(IsEmpty()) return;
    lst.RemoveFirst();
  }
  public void Enqueue(Data data){
    lst.Insert(data);
  }

  public Data HeadNDequeue(){
    if(IsEmpty()) return null;
    return lst.FirstNRemove();
  }


}
