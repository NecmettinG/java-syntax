package com.javatutorial.coreJavaFundamentals.accessModifiers;

/*
You are going to write the skeleton for two separate files that both live in this package.

File 1: OrderRepository.java

*Declare the package at the top.

*Create a public class OrderRepository.

*Inside, write a method named saveToDatabase that returns void.

The Catch: We only want other classes in the orders package to be able to save orders.
Do not let classes in other packages (like users or inventory) call this method. (Choose the correct access modifier!)

*/

public class OrderRepository {

    void saveToDatabase(){

        //Imaginary code for database transactions etc.
        System.out.println("Order is created.");
    }

/*
This is how you control what other classes are allowed to see and touch:

*private (The Vault): Only the code inside this exact class can see it.
Backend Use: All database entity fields and service dependencies should be private.

*Default / Package-Private (The Neighborhood): If you type nothing (no keyword), the field/method is package-private.
Only classes in the exact same folder (package) can see it.
Backend Use: Highly underrated. If you have an OrderService and an OrderValidator in the same package, the validator's methods can be default.
No one outside the orders folder needs to know the validator even exists.

*protected (The Bloodline): Visible to classes in the same package, PLUS any subclasses that inherit from this class,
even if they live in a different package.

*public (The Billboard): Anyone, anywhere in the application can see it (as long as they import the package).
Backend Use: API Controller endpoints and the main entry point of a Service class.
*/
}
