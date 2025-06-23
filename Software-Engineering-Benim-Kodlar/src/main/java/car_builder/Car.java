package car_builder;

public class Car {

    private Brand brand;
    private Model model;
    private int horsePower;
    private String color;


    public String getBrand(){

        return brand.getBrand();
    }

    public void setBrand(Brand brand){

        this.brand = brand;
    }

    public String getModel(){

        return model.getModel();
    }

    public void setModel(Model model){

        this.model = model;
    }

    public int getHorsePower(){

        return horsePower;
    }

    public void setHorsePower(int horsePower){

        this.horsePower = horsePower;
    }

    public String getColor(){

        return color;
    }

    public void setColor(String color){

        this.color = color;
    }


}
