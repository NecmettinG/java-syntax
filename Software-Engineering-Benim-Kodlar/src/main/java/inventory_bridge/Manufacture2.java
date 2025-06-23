package inventory_bridge;

public class Manufacture2 implements Manufacture{

    private Factory2 factory = new Factory2();

    @Override
    public void produceNoteBook(){

        factory.produceCheckeredNoteBook();
    }

    @Override
    public void producePen(){

        factory.producePencil();
    }
}
