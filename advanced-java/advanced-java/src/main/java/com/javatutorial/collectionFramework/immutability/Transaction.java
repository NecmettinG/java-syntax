package com.javatutorial.collectionFramework.immutability;

/*
Let's build an immutable financial transaction record for SmartyCommerce.

Create a class named Transaction using the modern Java record syntax.

1. Define the Record

*Create a public record Transaction(String transactionId, double amount, String currency) {}.

2. The Execution

In a runner class (or a main method):

*Instantiate a transaction: Transaction tx = new Transaction("TX-9988", 450.00, "USD");.

*Print the transaction (observe how the automatically generated toString() formats it cleanly without you writing a single line of display logic).

*Try to modify one of the fields (e.g., tx.amount = 500.00;) and observe the compiler error—this is Java enforcing immutability at compile-time!
*/


//An immutable object is an object whose internal state cannot be changed after it is instantiated.
// If you want to "change" an immutable object, you must create a new object with the updated values.

//Old Java Implementation:
/*

* *Mark the class public final (so nobody can inherit and override its behavior).

* *Make all fields private final (so they can only be assigned once in the constructor).

* *Do not provide setter methods.

* * If your class holds mutable objects (like a Date or a List),
 you must perform defensive copying so callers can't mutate the internal collections from the outside.
*/

//New Java: record keyword:
/*
A record is a special kind of class designed specifically for immutable data carriers (like DTOs—Data Transfer Objects).

Behind the scenes, Java automatically generates the final class, private final fields,
the constructor, getters, equals(), hashCode(), and a clean toString() for you!
*/

public record Transaction(String transactionId, double amount, String currency) {


    public static void main(String[] args){

        //You instantiate a record normally.
        Transaction tx = new Transaction("TX-998", 450.0, "USD");

        System.out.println(tx);

        //But this implementation will cause error.
        //tx.amount = 500.0; //cannot assign value to final variable.
    }


}
