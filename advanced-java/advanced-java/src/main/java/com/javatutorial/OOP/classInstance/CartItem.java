package com.javatutorial.OOP.classInstance;

/*
Write a complete Java class named CartItem.

*The Blueprint (Fields): It needs three private fields: String productName, int quantity, and double price.

*The Builder (Constructor): Write a constructor that accepts all three values as parameters and assigns them to the instance fields using this.

*The Behavior (Method): Write a public method named calculateSubtotal that takes no parameters and returns a double
(which is simply the price multiplied by the quantity).

*The Proof (main method):

**Inside main, instantiate two separate CartItem objects (for example, a laptop and a mouse).

**Call calculateSubtotal() on both instances and print the results to prove that they hold completely independent state in memory.

*/

public class CartItem {

    private String productName;

    private int quantity;

    private double price;

    //I would love to write ""@Autowired" here if I am not required to use "this." :D.
    public CartItem(String productName, int quantity, double price){

        this.productName = productName;

        this.quantity = quantity;

        this.price = price;
    }

    public double calculateSubtotal(){

        return (quantity * price);
    }


    public static void main(String[] args){

        CartItem mouse = new CartItem("Logitech G502 Hero", 1, 215.99);
        CartItem laptop = new CartItem("Asus TUF Gaming A15", 1, 1499.99);

        //They will print memory addresses of CartItem instances.
        System.out.println(mouse);
        System.out.println(laptop);

        //You can access the private instance variables in the same class' static method. It will print mouse's productName.
        System.out.println(mouse.productName);

        System.out.println(mouse.calculateSubtotal());
        System.out.println(laptop.calculateSubtotal());
    }
}
