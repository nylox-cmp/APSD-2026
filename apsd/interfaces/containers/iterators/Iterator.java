package apsd.interfaces.containers.iterators;

/** Interface: Iteratore arbitrario. */
public interface Iterator<Data> {

  /* ************************************************************************ */
  /* Specific member functions of Iterator                                    */
  /* ************************************************************************ */

  public boolean IsValid();
  public void Reset();
  public Data GetCurrent();

}
