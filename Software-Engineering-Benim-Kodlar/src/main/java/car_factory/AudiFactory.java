package car_factory;

public class AudiFactory extends Car_Factory{

    @Override
    public void createCar(){

        getCarList().add(new AudiA4(370));
        getCarList().add(new AudiR8(650));
    }
}
