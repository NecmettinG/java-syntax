package com.javatutorial.OOP.interfaceAndAbstractClass;

/*

2. The Half-Blueprint: BasePayment (Abstract Class)

*Declare an abstract class named BasePayment.

*Add a protected double amount field.

*Write a constructor that sets the amount.

*Write an abstract void processPayment(); method (No body!).

*/

public abstract class BasePayment {

    protected double amount;

    public BasePayment(double amount){

        this.amount = amount;
    }

    public abstract void processPayment();


/*
An abstract class is a blueprint that is missing some pieces. Because it is incomplete, you cannot instantiate it
(you cannot say new AbstractClass()).

What it CAN have: Instance variables (state), constructors, and fully completed methods.

What makes it special: It can have abstract methods—methods with no body, just a signature. The child class is legally forced to provide the body.

The Rule: A child can only extends ONE abstract class (single inheritance).

Backend Use Case: You have a BaseEntity abstract class that holds id, createdAt, and updatedAt variables.
User and Product extend it so you don't have to rewrite those fields.
*/
}
