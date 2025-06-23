package car_builder;

import java.util.Scanner;

public class Client {

    public static void main(String[] args){

        OrderManager manager = new OrderManager();
        Scanner input = new Scanner(System.in);

        for(int i = 1; i <= 3; i++){

            try {
                System.out.println("Enter the brand: ");
                String brand = input.nextLine();

                System.out.println("Enter the model: ");
                String model = input.nextLine();

                System.out.println("Enter the power: ");
                int horsePower = input.nextInt();
                input.nextLine();

                System.out.println("Enter the color: ");
                String color = input.nextLine();

                Car car = manager.createOrder(model, brand, color, horsePower); //Ya bu fonksiyonda neden araba return ediyon amk. bos is tamamen.

                manager.printOrder();
            }

            catch(Exception e){

                e.printStackTrace();
            }


        }

    }
}
