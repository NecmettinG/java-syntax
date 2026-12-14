package com.javatutorial.exceptionDebuggingLogging.tryCatchFinally;

/*

Let's simulate a fragile part of an e-commerce API: converting a query parameter string from a URL into an integer for inventory stock.

Write a class named StockParser.
Inside, write a method: public int parseStockQuantity(String stockStr).

The Logic:

*Open a try block and attempt to parse stockStr into an int using Integer.parseInt().

*Print "Successfully parsed: " + stockStr and return the parsed int.

*Open a catch block specifically for NumberFormatException.

*If it triggers, print "Error: Invalid number format provided." and return -1 (acting as our error code).

*Open a finally block.

*Have it print "Parser operation completed."

*The Proof:
**Write a main method. Call parseStockQuantity twice:

**First with a valid string: "150"

**Second with an invalid string: "fifty"

*/

public class StockParser {

    public int parseStockQuantity(String stockStr){

        try{

            int parsedInt = Integer.parseInt(stockStr);
            System.out.println("Successfully parsed: " + stockStr);
            return parsedInt;
        }
        catch(NumberFormatException e){

            System.out.println("Error: Invalid number format provided.");

            return -1;
        }

        /*
        The finally block is executed no matter what.

        *If the try succeeds, finally runs.

        *If the catch triggers, finally runs.

        *The Trap: Even if you write return inside the try or catch block, the JVM will pause the return, jump down to execute finally,
        and then actually return the value.

        *Backend Context: Historically, finally was absolutely critical for preventing memory leaks.
        If you opened a connection to your PostgreSQL database,
        you had to close it in the finally block to guarantee the connection was released back to the pool, even if the SQL query crashed.
        */
        finally{

            System.out.println("Parser operation completed.");
        }
    }

    public static void main(String[] args){

        StockParser parser = new StockParser();

        //Output: (Pay attention to output orders!)
        //Successfully parsed: 150
        //Parser operation completed.
        //Error: Invalid number format provided.
        //Parser operation completed.
        parser.parseStockQuantity("150");
        parser.parseStockQuantity("fifty");
    }
}
