package apsd.interfaces.containers.base;

/** Interface: Container con supporto alla verifica di appartenenza. */
public interface MembershipContainer<T extends Container<T>, Data> extends Container<T> {
  // Must extend Container.
  // T must have a recursive bound.

  /* ************************************************************************ */
  /* Specific member functions of MembershipContainer                         */
  /* ************************************************************************ */

  public boolean Exists(Data dat);
}
