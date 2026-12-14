package com.javatutorial.collectionFramework.comparableComparator;

/*
Let's simulate sorting products in an e-commerce application (like SmartyCommerce).
You will implement natural ordering for IDs, and a custom comparator for prices.

Step 1: The Comparable Product Class

*Create a class inside your file named Product that implements Comparable<Product>:

*Fields: String name and double price.

*Constructor to initialize both.

*Override public int compareTo(Product other): Sort products naturally by their price
(Hint: you can use Double.compare(this.price, other.price);).

*Override toString() so it prints cleanly (e.g., return name + " ($" + price + ")";).
*/

/*
You use Comparable when a class has a single, default, obvious way it should be sorted.

The Contract: Your custom class must implements Comparable<YourClass>.

The Method: You must override the compareTo(YourClass other) method.
*/
public class Product implements Comparable<Product>{

    public String name;
    public double price;

    public Product(String name, double price){

        this.name = name;
        this.price = price;
    }

    //You have to override compareTo function to use comparable (natural ordering).
    @Override
    public int compareTo(Product other){


        //It compares this object against the other object and returns:
        //*A negative integer if this object is smaller (comes first).
        //*Zero if they are equal.
        //*A positive integer if this object is larger (comes after).
        //It seems it is only swapping elements when .compare returns positive integer.
        return Double.compare(this.price, other.price);
    }


    @Override
    public String toString(){

        //prints each element in this format while printing, and puts "," after each element. Example:
        //[Mouse ($25.0), Monitor ($300.0), Laptop ($1200.0)]
        return name + " ($" + price + ")";
    }
}
