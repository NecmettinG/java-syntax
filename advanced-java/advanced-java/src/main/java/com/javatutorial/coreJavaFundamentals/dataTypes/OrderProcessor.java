package com.javatutorial.coreJavaFundamentals.dataTypes;

/*
Write a class named OrderProcessor.
Inside it, write a public method named calculateTotal that takes two parameters:

*A String named priceStr (e.g., "19.99").

*An Integer (the object wrapper) named quantity.

*It should return a primitive int.

*The Logic:

**Because quantity is an Integer object, it might be missing from the request. Check if quantity is null. If it is null, default it to 1.
(Tool: if (quantity == null) { quantity = 1; })

**Parse the priceStr into a primitive double. (Tool: Double.parseDouble(priceStr))

**Multiply the parsed price by the quantity to get the totalPrice (which will be a double).

**Force-cast the totalPrice down to a primitive int to drop the cents, and return that int. (Tool: (int) totalPrice)
*/

public class OrderProcessor {

    public int calculateTotal(String priceStr, Integer quantity){

        if(quantity == null){

            quantity = 1;

        }

        double priceDbl = Double.parseDouble(priceStr);

        int totalPrice = (int) (priceDbl * quantity);

        return totalPrice;

    }
}
