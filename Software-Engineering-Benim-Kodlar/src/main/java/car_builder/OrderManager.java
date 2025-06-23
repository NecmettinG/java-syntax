package car_builder;

public class OrderManager{

    private OrderBuilder builder;
    private Car CAR;

    public Car createOrder(String model, String brand, String color, int horsePower) throws Exception{

        if(brand.equals("Audi")){

            builder = new AudiOrderBuilder();
        }

        else if(brand.equals("Ford")){

            builder = new FordOrderBuilder();
        }

        else{
            throw new Exception("This brand is not supported");
        }

        builder.setBrand(brand);
        builder.setModel(model);
        builder.setColor(color);
        builder.setHorsePower(horsePower);

        CAR = builder.getCar();

        return CAR;
    }

    public void printOrder(){

        System.out.println("Brand: " + CAR.getBrand()
        + "\nModel: " + CAR.getModel()
        + "\nColor: " + CAR.getColor()
        + "\nHorsepower: " + CAR.getHorsePower());
    }
}
