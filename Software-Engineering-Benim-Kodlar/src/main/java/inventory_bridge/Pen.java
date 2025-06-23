package inventory_bridge;

public class Pen extends Inventory{


    public Pen(Manufacture manufacture){

        super(manufacture);
    }

    @Override
    public void produce(){

        producePen();
    }

    public void producePen(){

        getManufacture().producePen();
    }
}
