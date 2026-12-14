package com.javatutorial.coreJavaFundamentals.methodOverloading;

/*
Write a class named PriceUpdater. Inside it, you are going to write two methods with the exact same name: updatePrice.
Method 1 (The Primitive photocopy):

*Signature: public double updatePrice(double currentPrice)

*Logic: Add 5.0 to currentPrice and return the new value.

Method 2 (The Object pointer):

*Signature: public void updatePrice(double[] prices)

*Logic: Check if the array is null or if its length is 0. If so, do nothing (return; exits a void method instantly).
Otherwise, add 5.0 to the first element of the array (at index 0).
You don't need to return anything because you are using the pointer to mutate the original array in memory.

The Tools You Need:

*Array length check: prices.length == 0

*Array access: prices[0]

*Early exit from a void method: return;

*/

public class PriceUpdater {

    public static double[] priceArrayInstance;

    public double updatePrice(double currentPrice){

        return (currentPrice + 5.0);

    }

    public void updatePrice(double[] prices){

        if(prices == null || prices.length==0){

            //This is void. I guess it is not even null. We cannot print it.
            return;

        }

        else{

            prices[0] = prices[0] + 5.0;
        }

    }

    public static void main(String[] args){

        PriceUpdater priceUpdater = new PriceUpdater();

        double pricePrimitive = 3.0;

        double[] priceArray1 = {1.0, 2.0, 3.0, 4.0};

        double[] priceArray2;

        double[] priceArray3 = {};

        System.out.println(priceUpdater.updatePrice(pricePrimitive));

        System.out.println(priceArray1);

        for (double index : priceArray1){

            System.out.println(index);
        }

        priceUpdater.updatePrice(priceArray1);

        System.out.println(priceArray1);

        for (double index : priceArray1){

            System.out.println(index);

        }

        //System.out.println(priceArray2); -> This gives "not initialized" because it is declared in method, stored in stack.

        //But this gives null. Because it is declared in Class, stored in heap.
        System.out.println(priceUpdater.priceArrayInstance);

        System.out.println(priceArray3);

        /*
        Outputs:
        8.0
        [D@45f45fa1
        1.0
        2.0
        3.0
        4.0
        [D@45f45fa1
        6.0
        2.0
        3.0
        4.0
        null
        [D@4c6e276e
        */

    }
}
