package com.javatutorial.io.serialization;

import java.io.Serializable;

/*
Part 1: The classes.

public record Product(Long id, String name, double price) implements Serializable with a compact constructor that prints "Product constructor called"
-and throws IllegalArgumentException if price < 0.
*/

public record Product(Long id, String name, double price) implements Serializable{

    //This shape of constructor inside a Java Record is called Compact Constructor.
    /*
    The Constructor Surprise:

    For a normal class, deserialization does not call your constructor. The JVM creates the object directly and fills its fields from the stream.
    Any validation in your constructor, like “price must not be negative,” is bypassed.
    A modified or corrupted file can produce objects your constructor would never have allowed.

    Records are the exception. A serializable record is rebuilt through its canonical constructor,
    so the validation in a compact constructor runs even during deserialization. It’s another reason records are the safer choice for data objects.
    (Records also skip the serialVersionUID matching check, so the version demo below uses a normal class.)
    */
    public Product{

        System.out.println("Product constructor called.");

        if(price < 0){

            throw new IllegalArgumentException("Price cannot be negative.");
        }
    }
}
