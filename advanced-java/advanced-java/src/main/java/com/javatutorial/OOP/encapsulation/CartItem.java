package com.javatutorial.OOP.encapsulation;

/*

Take the exact CartItem class you just wrote and add the following:

*Write a Getter for productName (we don't want a setter because the name shouldn't change after it's in the cart).

*Write a Getter and a Setter for quantity.

*Inside the Setter for quantity, add a guard clause: If the provided quantity is 0 or negative, do not update the field.
Instead, print "Error: Quantity must be at least 1." to the console.

*In your main method, try to change the mouse quantity to -2 using your setter. Then try changing it to 3.

*Print the updated subtotal to prove the setter worked.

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

    public String getProductName(){
        return productName;

    }

    public int getQuantity(){

        return quantity;

    }

    public void setQuantity(int quantity){

        if(quantity > 0){

            this.quantity = quantity;
        }

        else{

            System.out.println("Error: Quantity must be at least 1.");

        }
    }

    public double calculateSubtotal(){

        return (quantity * price);

    }

    public static void main(String[] args){

        CartItem mouse = new CartItem("Logitech G502 Hero", 1, 215.99);

        CartItem laptop = new CartItem("Asus TUF Gaming A15", 1, 1499.99);

        mouse.setQuantity(-2);
        mouse.setQuantity(3);

        System.out.println(mouse.calculateSubtotal());

    }
}
