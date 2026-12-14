package com.javatutorial.OOP.inheritance;

/*
Class 1: Product (The Parent)

*Create two protected fields: String name and double price. (Using protected means the child can see them directly).

*Write a constructor that takes name and price and assigns them using this.

*Write a method public double getFinalPrice() that simply returns the price.
*/

public class Product {

    protected String name;

    protected double price;

    public Product(String name, double price){

        this.name = name;

        this.price = price;

    }

    public double getFinalPrice(){

        return price;
    }
}
