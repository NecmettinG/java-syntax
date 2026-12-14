package com.javatutorial.genericsEnumAnnotationInnerClass.typeSafety;

import java.util.ArrayList;
import java.util.List;

/*
Part 3: Heap pollution (prediction only).
Without running it first, tell me which line throws and why it’s not the line containing the actual bug. Then run it to confirm.
(addLegacyId will work due to two references with different compile-time types point to the same object on the heap.)

Hint for Part 3: Think about which line contains a hidden compiler-inserted cast (section 4).
System.out.println(ids) calls toString() on each element, and that works on any Object
*/

public class HeapPollutionDemo {

    // Legacy helper written by "someone else", using a raw type (List list).
    //This heap pollution problem could be solved when the parameter was changed as "List<String> list"!
    public static void addLegacyId(List list) {

        //This line would give the error if the parameter was "List<String list>". But it will continue to operate due to raw type.
        list.add(9999);
    }

    public static void main(String[] args) {

        /*
        This is the part most tutorials skip. Generics exist only at compile time. After the compiler checks your types, it erases them,
        so in the bytecode a List<String> is just a raw List of Objects again. The compiler then quietly inserts the casts for you,
        the same way it inserted .intValue() calls for unboxing:

        // What you write:
        String first = ids.get(0);

        // What the compiler actually generates:
        String first = (String) ids.get(0);

        The consequence is important. If raw-typed code (addLegacyId(List list)) smuggles an Integer into a List<String>, nothing stops it when it’s-
        added. The crash happens later, at one of those hidden casts, and the stack trace points at innocent code. This is called heap pollution.
        */
        List<String> ids = new ArrayList<>();

        ids.add("ORD-1001");

        addLegacyId(ids);

        //It will print both elements.
        System.out.println(ids);

        //But this line will give error because we are trying to reach an element that is int. But we didn't get error in method.
        String last = ids.get(1);
        System.out.println(last);
    }
}
