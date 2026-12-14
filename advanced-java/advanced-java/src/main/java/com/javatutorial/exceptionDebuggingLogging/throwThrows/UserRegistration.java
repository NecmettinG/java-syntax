package com.javatutorial.exceptionDebuggingLogging.throwThrows;

/*

Let's simulate a user registration system where a valid password is required.

Write a class named UserRegistration.

Step 1: The Dangerous Method

*Write a method with the signature: public void register(String password) throws Exception.

*Inside the method, check if the password is less than 6 characters long (Tool: password.length() < 6).

*If it is too short, physically throw a new Exception("Password must be at least 6 characters.");.

*If it is valid, print "User registered successfully.".

Step 2: The Caller (main method)

*Create an instance of UserRegistration.

*Try to call register("12345").

*Notice: Because the register method has throws Exception in its signature, the compiler will refuse to compile main unless you handle it.

*Wrap your register() call inside a try/catch block. Catch the Exception e and print its message using e.getMessage().

*/

public class UserRegistration {


    /*
    throws: The warning label

    You use throws in the method signature (next to the return type) to warn whoever is calling the method that it contains dangerous code.

    Syntax: public void readFile() throws IOException { ... }

    The Java Strictness: Java has a category called "Checked Exceptions" (like IOException or a general Exception).
    If your method throws a checked exception, the Java compiler holds a gun to your head:
    you must either wrap the dangerous code in a try/catch block,
    OR you must add throws to your method signature to pass the buck to whoever called you.

    If you pass the buck using throws, the method that called you is now forced to either try/catch it or pass it up again.
    */
    //This function throws checked exception by the way. We are required to use "throws"!
    public void register(String password) throws Exception{


        if(password.length() < 6){

            /*
            throw: The action.

            You use throw inside the body of your method when a business rule is violated and you want to intentionally crash the current flow.

            Syntax: throw new ExceptionType("Message");

            Backend Context: In Spring Boot, you rarely return null when a database search fails.
            Instead, you throw new EntityNotFoundException("User not found");.
            Spring intercepts that thrown exception and automatically converts it into a 404 Not Found HTTP response for the frontend.
            */
            throw new Exception("Password must be at least 6 characters.");
        }

        else{

            System.out.println("User registered successfully.");
        }

    }

    public static void main(String[] args){

        UserRegistration userRegistration = new UserRegistration();
        //The caller needs to use try-catch block if the called method is declared with "throws".
        try{

            userRegistration.register("123");
        }
        catch (Exception e){

            System.out.println("Error: "+ e.getMessage());
        }

    }
}
