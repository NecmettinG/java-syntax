package car_factory;

public class TestCar_2{

    public static void main(String[] args){

        Car_Factory factory = new AudiFactory();

        System.out.println("Audi factory working");

        features_of_Cars(factory);

        factory = new BMW_Factory();

        System.out.println("BMW factory working");

        features_of_Cars(factory);

    }

    public static void features_of_Cars(Car_Factory factory){

        for(Car car : factory.getCarList()){

            System.out.println("\nMark: " + car.getMark()
            + "\nModel: " + car.getModel()
            + "\nhorsepower: " + car.getHorsePower() + "\n");
        }
    }
}
