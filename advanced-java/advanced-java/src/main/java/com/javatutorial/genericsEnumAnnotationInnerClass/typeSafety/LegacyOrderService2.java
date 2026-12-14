package com.javatutorial.genericsEnumAnnotationInnerClass.typeSafety;

import java.util.ArrayList;
import java.util.List;

/*
Part 2: Refactor to generics.

(LegacyOrderService1's correction)

Make orderIds a List<String> and use the diamond <>.

Change the loop to for (String o : orderIds), with no cast.

Tell me exactly where the compiler now complains and what the error says.

Then fix the data so the program compiles and prints all three IDs in lowercase.
*/

public class LegacyOrderService2 {

    public static void main(String[] args) {

        /*
        Generics: Moving the Error to Compile Time

        Generics give you two guarantees:

        1. Writes are checked. Only a String can go in.
        2. Reads need no cast. Whatever comes out is guaranteed to be a String.
        */

        List<String> orderIds = new ArrayList<>();


        orderIds.add("ORD-1001");
        orderIds.add("ORD-1002");
        //orderIds.add(1003); This line causes the error so it is fixed. "'add(java.lang.String)' in 'java.util.List' cannot be applied to '(int)'"
        orderIds.add("ORD-1003");

        for (String o : orderIds) {

            System.out.println(o.toLowerCase());
        }
    }
}

