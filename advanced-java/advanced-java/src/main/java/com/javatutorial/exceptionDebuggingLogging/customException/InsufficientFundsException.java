package com.javatutorial.exceptionDebuggingLogging.customException;

/*
Let's build a banking component using the Spring Boot preferred method: the Unchecked Exception. You will write two classes.

Class 1: The Custom Exception (InsufficientFundsException.java)

*Create a public class that extends RuntimeException.

*Write a constructor that accepts a String message.

*Inside the constructor, call super(message);.
*/


/*
Unchecked Exceptions (extends RuntimeException):

If your custom class extends RuntimeException, it becomes an Unchecked Exception.

The Rule: The compiler completely ignores it.
You do not need to add throws to your method signature, and whoever calls your method is not forced to wrap it in a try/catch.
It will just crash the thread silently if unhandled.

Backend Context (Spring Boot): Modern Java backend development almost exclusively uses Unchecked Exceptions.
If a user searches for an ID that doesn't exist, you throw a custom UserNotFoundException (which extends RuntimeException).
You don't want to clutter 50 different methods with throws UserNotFoundException.
Instead, you throw it, let it bubble up, and Spring Boot catches it at the global level using a @ControllerAdvice class to return an HTTP 404 Not Found.
*/
public class InsufficientFundsException extends RuntimeException{

    public InsufficientFundsException(String message){

        super(message);
    }

}
/*
Checked Exceptions (extends Exception):

If your custom class extends the base Exception class, it becomes a Checked Exception.

The Rule: The Java compiler will strictly enforce the throws keyword and try/catch blocks (just like your last challenge).

When to use: When the error is outside the application's control, and you expect the user or system to recover from it
(e.g., FileNotFoundException—the user can try a different file path).
*/