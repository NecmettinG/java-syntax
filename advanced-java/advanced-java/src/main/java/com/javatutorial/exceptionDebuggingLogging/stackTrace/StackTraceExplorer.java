package com.javatutorial.exceptionDebuggingLogging.stackTrace;

/*
Let's simulate a multi-layered architecture (like a Controller calling a Service, which calls a Repository) to generate a deep stack trace.

*Write a class named StackTraceExplorer.

*Write a method public void connectToDatabase() that throws a new RuntimeException("Database connection timed out!");.

*Write a method public void fetchUserData() that simply calls connectToDatabase().

*Write a method public void handleUserRequest() that simply calls fetchUserData().

*In your main method, open a try/catch block.

*Try to call handleUserRequest().

*Catch the RuntimeException e.

*Instead of printing e.getMessage(), call e.printStackTrace();.
*/
public class StackTraceExplorer {

    public void connectDatabase(){

        throw new RuntimeException("Database connection timed out!");
    }

    public void fetchUserData(){

        connectDatabase();
    }

    public void handleUserRequest(){

        fetchUserData();
    }

    public static void main(String[] args){

        StackTraceExplorer explorer = new StackTraceExplorer();

        try{

            explorer.handleUserRequest();
        }
        catch(RuntimeException e){

            //System.out.println("Error: "+ e.getMessage());
            //In previous challenges, you used System.out.println(e.getMessage()); which only prints the headline.
            //To get the full map, you call .printStackTrace() directly on the exception object.
            e.printStackTrace();
        }

        System.out.println("Bitti");

        /*Output:
        java.lang.RuntimeException: Database connection timed out!
	        at com.javatutorial.exceptionDebuggingLogging.stackTrace.StackTraceExplorer.connectDatabase(StackTraceExplorer.java:26)
	        at com.javatutorial.exceptionDebuggingLogging.stackTrace.StackTraceExplorer.fetchUserData(StackTraceExplorer.java:31)
	        at com.javatutorial.exceptionDebuggingLogging.stackTrace.StackTraceExplorer.handleUserRequest(StackTraceExplorer.java:36)
	        at com.javatutorial.exceptionDebuggingLogging.stackTrace.StackTraceExplorer.main(StackTraceExplorer.java:45)
        Bitti
        */
    }
}

/*
Anatomy of a Java Stack Trace:

When an exception explodes, it prints in a very specific format:

Exception in thread "main" java.lang.ArithmeticException: / by zero
	at com.javatutorial.Calculator.divide(Calculator.java:15)
	at com.javatutorial.Calculator.process(Calculator.java:10)
	at com.javatutorial.Application.main(Application.java:5)

*The Headline (Line 1): The exact Exception class (ArithmeticException) and the message (/ by zero).

*The Ground Zero (Line 2): The very top at ... line is the exact file and line number where the explosion happened (Calculator.java, line 15).

*The Breadcrumbs (Lines 3+): Every line below that shows how the program got there. main called process, which called divide.

Backend Pro-Tip: When you get a massive stack trace in Spring Boot, ignore the 190 lines of org.springframework... or org.apache.catalina....
Scroll until you see the first line that starts with your own package name (e.g., com.smartycommerce...).
That is where your code broke the framework.
*/
