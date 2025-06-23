package car_factory;

public class Car{

    private int horsePower;
    private String mark;
    private String model;

    public Car(int horsePower, String mark, String model){

        this.horsePower = horsePower;
        this.mark = mark;
        this.model = model;
    }

    public int getHorsePower(){

        return horsePower;
    }

    public void setHorsePower(int horsePower){

        this.horsePower = horsePower;
    }

    public String getMark(){

        return mark;
    }

    public void setMark(String mark){

        this.mark = mark;
    }

    public String getModel(){

        return model;
    }

    public void setModel(String model){

        this.model = model;
    }
}
