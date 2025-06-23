package car_factory;

public class BMW_Factory extends Car_Factory{

    @Override
    public void createCar(){

        getCarList().add(new BMWZ4(300));
    }
}
