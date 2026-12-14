package com.javatutorial.genericsEnumAnnotationInnerClass.typeSafety;

import java.util.ArrayList;
import java.util.List;

/*
Part 1: Predict, then run. Copy this legacy code into IntelliJ. Before running it, write down:

(a) what gets printed,
(b) which line throws,
(c) which exception it throws.

Then run it and check your prediction.
*/

public class LegacyOrderService1 {

    public static void main(String[] args) {

        /*
        Life Before Generics: Raw Types (pre-Java 5)

        Before Java 5, collections had no <>. They stored everything as Object, the parent of every class. That caused two problems:

        Casting syntax: (String) obj tells the compiler, “trust me, this Object is really a String.” If you’re wrong,
        the JVM throws a ClassCastException when that line runs.

        Iterating a raw list: for (Object o : ids) works, because each element comes out typed as Object.
        */
        List orderIds = new ArrayList();

        orderIds.add("ORD-1001");
        orderIds.add("ORD-1002");
        orderIds.add(1003);

        for (Object o : orderIds) {
            String id = (String) o;
            System.out.println(id.toLowerCase());
        }
    }
}
