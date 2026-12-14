package com.javatutorial.genericsEnumAnnotationInnerClass.annotations;

/*
Part 2: The request class (a normal class, not a record)
*/

public class ProductRequest {

    @NotBlank
    private String name;

    //The value shortcut: if an element is named exactly value, and it’s the only element you set, you can drop the name:
    @Min(1)
    private int quantity;

    //If you set two elements: names required
    @Min(value = 0, message = "price cannot be negative")
    private double price;

    public ProductRequest(String name, int quantity, double price){

        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }
}
