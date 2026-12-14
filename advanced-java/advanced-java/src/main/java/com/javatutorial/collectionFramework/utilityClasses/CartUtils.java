package com.javatutorial.collectionFramework.utilityClasses;

import com.javatutorial.collectionFramework.comparableComparator.Product;

import java.util.ArrayList;
import java.util.List;

/*
Let's build a custom e-commerce utility class for SmartyCommerce to handle common operations on product lists.

Create a class named CartUtils.


Step 1: The Utility Rules

*Make the class public final class CartUtils.

*Write a private CartUtils() {} constructor to prevent instantiation.


Step 2: The Static Helper Methods

Write two public static methods inside CartUtils:

*public static double calculateTotalPrice(List<Product> products):

**Loop through the list of products, sum up their prices, and return the total double.

**public static Product findMostExpensiveProduct(List<Product> products):

***Loop through the list and return the product with the highest price. (If the list is empty, return null).


Step 3: The Main Execution

Create a runner class (or put a main method in CartUtils for testing):

*Create a List<Product> containing three products of your choice with different prices.

*Call your utility methods directly using the class name:

**double total = CartUtils.calculateTotalPrice(catalog);

**Product expensive = CartUtils.findMostExpensiveProduct(catalog);

*Print the results.
*/

//This is a utility class.
//The class must be marked final so nobody can try to inherit from it
public final class CartUtils {

    //You must write a private constructor and leave it empty (or throw an error inside it).
    //Because a utility class only contains static methods, you should never be able to instantiate it.
    private CartUtils(){

    }

    //Every method inside the class must be static so it can be called directly using the class name:
    // (CartUtils.calculateTotalPrice(...)).
    public static double calculateTotalPrice(List<Product> products){

        double sum = 0.0;

        for(Product product : products){

            sum += product.price;
        }

        return sum;

    }

    public static Product findMostExpensiveProduct(List<Product> products){


        if(products == null || products.isEmpty()){

            return null;
        }

        Product mostExpensive = products.get(0);



        for(Product product : products){

            if(product.price > mostExpensive.price){

                mostExpensive = product;
            }
        }

        return mostExpensive;


    }

    public static void main(String[] args){

        List<Product> productList = new ArrayList<>();

        productList.add(new Product("Laptop", 1200.0));
        productList.add(new Product("Mouse", 25.0));
        productList.add(new Product("Monitor", 300.0));

        double total = CartUtils.calculateTotalPrice(productList);

        Product expensive = CartUtils.findMostExpensiveProduct(productList);

        System.out.println("total: "+total);
        System.out.println("The most expensive price: " + expensive);
    }
}
