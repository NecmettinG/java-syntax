package inventory_bridge;

public class Manufacture1 implements Manufacture{

    private Factory1 factory = new Factory1();

    @Override
    public void produceNoteBook(){

        factory.produceLineNoteBook();
    }

    @Override
    public void producePen(){

        factory.produceBallPointPen();
    }
}
