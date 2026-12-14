package com.javatutorial.io.serialization;

import java.io.Serializable;
import java.util.List;

/*
Part 1: The classes.

A normal class Customer implements Serializable with serialVersionUID = 1L, and the fields String email, transient String password,
int loyaltyPoints, List<String> favorites. Its constructor takes all four and prints "Customer constructor called".
Override toString() to show every field.
*/

/*Java Built-In Serialization: mark the class.

Serializable has no methods at all. It’s a marker interface: it only marks the class as “allowed to be serialized.”
Before annotations existed in Java 5, marker interfaces were how Java attached metadata to classes.
Today you’d probably use an annotation for this, but Serializable predates them.
*/
public class Customer implements Serializable {

    /*
    serialVersionUID: The Version Check

    The stream records the class’s serialVersionUID. When reading, Java compares it with the current class’s value. If they differ,
    it throws InvalidClassException: “this data was written by a different version of the class.”

    If you don’t declare one, the compiler calculates it from the class’s structure,
    so almost any change to the class (adding a field, adding a method) changes it, and old files suddenly can’t be read.
    That’s why you declare it explicitly. Then you decide when a change is incompatible, by bumping the number.

    When you declare it explicitly, Java stops guessing from the class structure and compares only the numbers.
    */
    // version number
    //Usually serialVersionUID is private static final in DTOs and Entities.
    private static final long serialVersionUID  = 1L;

    public String email;

    // transient: NOT serialized
    public transient String password;
    public int loyaltyPoints;

    // ArrayList is Serializable, so this works
    public List<String> favourites;

    /*
    The Constructor Surprise:

    For a normal class, deserialization does not call your constructor. The JVM creates the object directly and fills its fields from the stream.
    Any validation in your constructor, like “price must not be negative,” is bypassed.
    A modified or corrupted file can produce objects your constructor would never have allowed.
    */
    public Customer(String email, String password, int loyaltyPoints, List<String> favourites){

        this.email = email;
        this.password = password;
        this.loyaltyPoints = loyaltyPoints;
        this.favourites = favourites;

        System.out.println("Customer constructor called");
    }

    @Override
    public String toString(){

        //Integer.toHexString(System.identityHashCode(this)) returns the memory address that holds the instance (I made a quick research about it.).
        return "Customer object @" + Integer.toHexString(System.identityHashCode(this)) + ": [Email: " +  email +", password: " + password + ", loyaltyPoints: " + loyaltyPoints +
                ", favourites: " + favourites + "]";
    }


}
