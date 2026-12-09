package zapsdtest.simpletest.apsd.classes.containers.sequences;

import apsd.classes.containers.sequences.CircularVector;
import apsd.classes.containers.sequences.DynCircularVector;
import apsd.classes.utilities.Natural;
import apsd.interfaces.containers.base.TraversableContainer;
import org.junit.jupiter.api.Test;
import zapsdtest.simpletest.apsd.classes.containers.sequences.generic.XVectorITest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CircularVectorITest extends XVectorITest<CircularVector<Long>> {

  public CircularVectorITest() {
    System.out.println("**** CircularVectorI (02) ***************************");
    name = "02 - CircularVectorI";
  }

  @Override
  public void NewEmptyContainer() { container = new CircularVector<>(); }

  @Override
  public CircularVector<Long> GetNewEmptyContainer() { return container.Empty(); }

  public CircularVector<Long> GetNewNonEmptyContainer(TraversableContainer<?, Long> con) { return new CircularVector<>(con); }

  @Test
  public void ShiftOperationsStayWithinLogicalBounds() {
    CircularVector<Long> vector = new CircularVector<>(Natural.Of(5));
    DynCircularVector<Long> dynamicVector = new DynCircularVector<>(Natural.Of(8));
    dynamicVector.Expand(Natural.Of(5));

    for (long i = 0; i < 5; i++) {
      vector.SetAt(i, Natural.Of(i));
      dynamicVector.SetAt(i, Natural.Of(i));
    }

    vector.ShiftRight(Natural.ONE, Natural.Of(2));
    dynamicVector.ShiftRight(Natural.ONE, Natural.Of(2));
    Long[] expectedValues = {0L, null, null, 1L, 2L};
    for (long i = 0; i < 5; i++) {
      assertEquals(expectedValues[(int) i], vector.GetAt(Natural.Of(i)));
      assertEquals(expectedValues[(int) i], dynamicVector.GetAt(Natural.Of(i)));
    }

    vector.ShiftLeft(Natural.ZERO, Natural.Of(Long.MAX_VALUE));
    dynamicVector.ShiftLeft(Natural.ZERO, Natural.Of(Long.MAX_VALUE));
    for (long i = 0; i < 5; i++) {
      assertEquals(null, vector.GetAt(Natural.Of(i)));
      assertEquals(null, dynamicVector.GetAt(Natural.Of(i)));
    }

    assertDoesNotThrow(() -> vector.ShiftRight(Natural.ONE, Natural.Of(Long.MAX_VALUE)));
    assertDoesNotThrow(() -> dynamicVector.ShiftRight(Natural.ONE, Natural.Of(Long.MAX_VALUE)));
    assertDoesNotThrow(() -> new CircularVector<Long>().ShiftRight(Natural.ZERO));
    assertDoesNotThrow(() -> new DynCircularVector<Long>().ShiftLeft(Natural.ZERO));
  }

}
