package com.javatutorial.collectionFramework.iterator;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/*
Create a class named CartCleaner.

1. Setup the Data:

*In the main method, create a List<String> named cart using ArrayList.

*Add these items: "Laptop", "Out of Stock", "Mouse", "Out of Stock".

*Print the cart: "Original cart: " + cart.


2. The Iterator:

*Create an Iterator<String> named it and assign it by calling cart.iterator().

*Open a while loop that runs as long as it.hasNext() is true.

*Inside the loop, get the current item using it.next() and store it in a String item variable.

*Check if the item is equal to "Out of Stock" (Remember: in Java, use item.equals("Out of Stock"), not ==).

*If it is, call it.remove().


3. The Proof:

After the while loop finishes, print the cart again: "Cleaned cart: " + cart.
*/
public class CartCleaner {

    public static void main(String[] args){

        List<String> cart = new ArrayList<>();

        cart.add("Laptop");
        cart.add("Out of Stock");
        cart.add("Mouse");
        cart.add("Out of Stock");

        System.out.println("Original cart: " + cart);


        //cart.removeIf(item -> item.equals("Out of Stock"));
        //This one-liner creates the Iterator and runs the while loop for you behind the scenes.
        // It is extremely common in Spring Boot applications to prune lists of database results before returning them to the frontend.

        /*
        If you use a standard for-each loop in Java and try to .remove() an element inside the loop,
        the JVM will immediately crash and throw a ConcurrentModificationException.
        Java demands that if you are reading a collection, you cannot simultaneously change its structural size without special permission.

        An Iterator is a dedicated object whose entire job is to safely traverse a collection and, if needed,
        safely remove elements during that traversal.

        When you ask a Collection for its Iterator, it hands you a cursor pointing to the space right before the first element.
        */

        Iterator<String> it = cart.iterator(); //Cursor starts from right before the first index.

        //hasNext(): Returns a boolean. Asks, "Is there another element ahead of the cursor?"
        while(it.hasNext()){ //returns bool. Is there an element that comes after the cursor?

            //next(): Returns the actual object, and moves the cursor forward one step.
            String item = it.next(); //Grab the element that comes after the cursor, then step forward.

            if(item.equals("Out of Stock")){

                //remove(): Safely deletes the last element that was returned by next().
                it.remove(); //Remove the element from the list safely, without crashing.
            }
        }

        System.out.println("Cleaned cart:" + cart);
    }
}
