package com.javatutorial.OOP.interfaceAndAbstractClass;

/*

Let's build a miniature payment processing architecture to prove you understand how state (Abstract Class) and contracts (Interface) behave differently.

You need to write three files/components:

1. The Contract: ReceiptGenerator (Interface)

*Declare an interface named ReceiptGenerator.

*Add a single method signature: void printReceipt(); (No body!)

*/

public interface ReceiptGenerator {

    public void printReceipt();

/*
An interface is purely a list of promises. It defines what an object can do, but not how it does it.

What it CANNOT have: State. You cannot put normal instance variables in an interface.
(Any variable you put in an interface is secretly forced by the compiler to be public static final—a global constant).
It also has no constructors.

The Rule: A class can implements MULTIPLE interfaces.

Backend Use Case: Spring Data JPA's JpaRepository is an interface. You just define the contract (findById()),
and Spring Boot generates the actual implementation code for you at runtime.
*/
}
