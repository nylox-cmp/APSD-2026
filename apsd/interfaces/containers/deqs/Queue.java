package apsd.interfaces.containers.deqs;

import apsd.interfaces.containers.base.ClearableContainer;
import apsd.interfaces.containers.base.InsertableContainer;

public interface Queue<T extends  Queue<T,Data>,Data> extends ClearableContainer<T>,InsertableContainer<T,Data> {
  // Must extend ClearableContainer and InsertableContainer.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of Queue                                       */
  /* ************************************************************************ */

  public Data Head();
  public void Enqueue(Data data);
  public void Dequeue();


  default public Data HeadNDequeue(){
  	Data data = Head();
  	Dequeue();
  	return data;
  }

  /* ************************************************************************ */
  /* Override specific member functions from ClearableContainer               */
  /* ************************************************************************ */

  default public void Clear(){ //TODO dovrei dimunire la Size qui dentro?
  	while(Size().ToLong() == 0){
		Dequeue();
	}
  }

  /* ************************************************************************ */
  /* Override specific member functions from InsertableContainer              */
  /* ************************************************************************ */

  default public boolean Insert(Data data){
  	Enqueue(data);
  	return true;
  }

}
