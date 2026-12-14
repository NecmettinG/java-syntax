package com.javatutorial.exceptionDebuggingLogging.loggingFundamentals;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/*
Let's write a Spring Boot style service class.
(Note: If you paste this into IntelliJ without a Maven project, the org.slf4j imports will be red. Just ignore the red for now,
or write the code directly here in the chat, as we are focusing on the architectural syntax).

Write a class named CheckoutService.

1. The Logger:
*Declare the standard SLF4J logger at the top of the class using the private static final pattern.

2. The Logic:
*Write a method: public void processPayment(double amount).

*If the amount is less than 0, log an ERROR message: "Payment failed. Invalid amount: {}" and pass the amount.

*If the amount is greater than 10000, log a WARN message: "Large transaction detected. Flagging amount: {}" and pass the amount.

*Otherwise, log an INFO message: "Payment processed successfully for amount: {}" and pass the amount.

3. The Proof:
*Write a main method. Instantiate CheckoutService and call processPayment three times: once with -50.0, once with 15000.0, and once with 250.0.
*/
public class CheckoutService {

    /*
    In enterprise Java and Spring Boot, System.out.println() is considered a cardinal sin.

    If you push System.out.println() to a production server, it blocks the main thread to write to the console, slowing down your API.
    More importantly, it cannot be filtered, turned off, or forwarded to monitoring systems like Datadog or ELK (Elasticsearch, Logstash, Kibana).

    Instead, we use a formal Logging Framework.

    Spring Boot uses SLF4J (Simple Logging Facade for Java) as the Interface (the contract),
    and Logback as the Implementation (the actual code doing the writing).

    Because you code against the SLF4J interface,
    you can completely swap out your logging engine in the future without changing a single line of your business logic.

    Every class gets its own logger. It is declared as a constant at the very top of the class.
    */
    private static final Logger log = LoggerFactory.getLogger(CheckoutService.class);

    public void processPayment(double amount){

        if(amount < 0){

            //In Java logging, string concatenation ("User " + name) is bad for memory. Instead, SLF4J uses curly braces {} as placeholders.
            //The framework injects the variable efficiently.
            log.error("Payment failed. Invalid amount: {}", amount);
        }

        else if (amount > 10000) {

            log.warn("Large transaction detected. Flagging amount: {}", amount);
        }

        else{

            log.info("Payment processed successfully for amount: {}", amount);
        }
    }

    public static void main(String[] args){

        CheckoutService checkoutService = new CheckoutService();

        checkoutService.processPayment(-50.0);
        checkoutService.processPayment(15000.0);
        checkoutService.processPayment(250.0);
        /*Output:
01:13:04.684 [main] ERROR com.javatutorial.exceptionDebuggingLogging.loggingFundamentals.CheckoutService -- Payment failed. Invalid amount: -50.0
01:13:04.688 [main] WARN com.javatutorial.exceptionDebuggingLogging.loggingFundamentals.CheckoutService -- Large transaction detected. Flagging amount: 15000.0
01:13:04.690 [main] INFO com.javatutorial.exceptionDebuggingLogging.loggingFundamentals.CheckoutService -- Payment processed successfully for amount: 250.0
        */
    }
}

/*
The 5 Levels of Logging:

Instead of printing everything, you categorize your messages. By default, Spring Boot only prints INFO, WARN, and ERROR to the console.
(You can see the implementation of them in processPayment function.)

*ERROR: The system broke. (Usually placed inside a catch block).

*WARN: Something strange happened, but the system recovered. (e.g., "Retrying database connection...").

*INFO: Important business events. (e.g., "User Necmettin logged in", "App started on port 8080").

*DEBUG: Detailed developer information. (e.g., "Sending SQL query: SELECT * FROM users").

*TRACE: Hyper-detailed step-by-step logic (rarely used).
*/