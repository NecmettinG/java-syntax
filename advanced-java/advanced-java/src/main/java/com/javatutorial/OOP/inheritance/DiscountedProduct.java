package com.javatutorial.OOP.inheritance;

/*

Class 2: DiscountedProduct (The Child)

*Declare the class so it extends Product.

*Add one private field: double discountRate (e.g., 0.20 for 20% off).

*Write a constructor that takes name, price, and discountRate.

*Use super(...) to pass the name and price up to the parent.

*Assign discountRate using this.

*Override the getFinalPrice() method. Use the @Override annotation. It should calculate and return the price after the discount is applied.
(Math: price - (price * discountRate)).

*The Proof:
**Write a main method in DiscountedProduct.

**Instantiate a Product (e.g., $100) and a DiscountedProduct (e.g., $100 with a 0.20 discount).

**Print the getFinalPrice() for both to prove the override works.

*/

public class DiscountedProduct extends Product{

    private double discountRate;

    public DiscountedProduct(String name, double price, double discountRate){

        super(name, price);

        this.discountRate = discountRate;

    }

    @Override
    public double getFinalPrice(){

        return (price-(price * discountRate));
    }


    public static void main(String[] args){

        Product product = new Product("iPhone 17 Pro", 1000);
        DiscountedProduct discountedProduct = new DiscountedProduct("iPhone 17 Pro", 1000, 0.25);

        System.out.println(product.getFinalPrice());
        System.out.println(discountedProduct.getFinalPrice());
    }
}
