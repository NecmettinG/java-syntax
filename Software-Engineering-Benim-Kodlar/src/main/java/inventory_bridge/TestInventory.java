package inventory_bridge;

public class TestInventory{

    public static void main(String[] args){

        Inventory notebook1 = new Notebook(new Manufacture1());
        Inventory notebook2 = new Notebook(new Manufacture2());

        Inventory pen1 = new Pen(new Manufacture1());
        Inventory pen2 = new Pen(new Manufacture2());


        notebook1.produce();
        notebook2.produce();
        pen1.produce();
        pen2.produce();

    }
}
