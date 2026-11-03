package apsd.interfaces.containers.iterators;

/** Interface: Iteratore mutabile. */
public interface MutableIterator<Data> extends Iterator<Data> {
  // Must extend Iterator.

  /* ************************************************************************ */
  /* Specific member functions of MutableIterator                             */
  /* ************************************************************************ */

  public void SetCurrent(Data new_cur);

}
