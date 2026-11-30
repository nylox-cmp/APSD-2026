package apsd.interfaces.containers.deqs;

import apsd.interfaces.containers.base.ClearableContainer;
import apsd.interfaces.containers.base.InsertableContainer;



public interface Stack<T extends  Stack<T,Data>, Data> extends ClearableContainer<T>, InsertableContainer<T,Data> {
  // Must extend ClearableContainer and InsertableContainer.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of Stack                                       */
  /* ************************************************************************ */

  public Data Top();
  public void Pop();
  public void Push(Data data);

  default public Data TopNPop(){
  	Data data = Top();
  	Pop();
  	return data;
  }

  default public void SwapTop(Data data){
  	Pop();
  	Push(data);
  }

  default public Data TopNSwap(Data data){
	Data old_data = TopNPop();
	Push(data);
	return old_data;
  }

  /* ************************************************************************ */
  /* Override specific member functions from ClearableContainer               */
  /* ************************************************************************ */

  default public void Clear(){ //TODO dovrei dimunire la Size qui dentro?
	  while(Size().ToLong() != 0){ Pop(); }
  }

  /* ************************************************************************ */
  /* Override specific member functions from InsertableContainer              */
  /* ************************************************************************ */

  default public  boolean Insert(Data data){
  	Push(data);
  	return true;
  }

}
