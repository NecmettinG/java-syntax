package inventory_bridge;

public class Notebook extends Inventory{

    public Notebook(Manufacture manufacture){

        super(manufacture);
    }

    @Override
    public void produce(){

        produceNoteBook();
    }

    public void produceNoteBook(){

        getManufacture().produceNoteBook();
    }
}
