package car_builder;

public abstract class OrderBuilder {

    private Car car;

    public Car getCar(){

        if(car == null){

            car = new Car();
        }

        return car;
    }

    public abstract void setBrand(String brand);
    public abstract void setColor(String color);
    public abstract void setHorsePower(int horsePower);
    public abstract void setModel(String model);
}
