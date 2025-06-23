package inventory_bridge;

public abstract class Inventory{

    private Manufacture manufacture;

    public Inventory(Manufacture manufacture){

        this.manufacture = manufacture;
    }

    public Manufacture getManufacture(){

        return manufacture;
    }

    public abstract void produce();

    public void setManufacture(Manufacture manufacture){

        this.manufacture = manufacture;
    }


}
