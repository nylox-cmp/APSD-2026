import apsd.classes.containers.sequences.DynCircularVector;
import apsd.classes.utilities.Natural;

public class Main {

  static public void main(String[] args) {

    DynCircularVector<Long> dv = new DynCircularVector<>(Natural.Of(10));
    dv.Expand(Natural.Of(10));

    for(long i=0;i<dv.Size().ToLong();i++){
      dv.SetAt(Long.valueOf(i),Natural.Of(i));
      //System.out.println(i);
    }


    dv.TraverseForward(cur_dat ->{ System.out.print(cur_dat + " ");return false;});
    System.out.print("\n\n\n");
    dv.ShiftLeft(Natural.Of(5),Natural.Of(7),Natural.Of(2));

    dv.TraverseForward(cur_dat ->{ System.out.print(cur_dat + " ");return false;});
    System.out.print("\n\n\n");
    // Aggiungere test personali!

  }

}
