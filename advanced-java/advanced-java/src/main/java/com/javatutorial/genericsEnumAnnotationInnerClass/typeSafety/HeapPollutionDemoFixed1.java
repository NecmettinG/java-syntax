package com.javatutorial.genericsEnumAnnotationInnerClass.typeSafety;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HeapPollutionDemoFixed1 {

    // Legacy helper written by "someone else", using a raw type
    public static void addLegacyId(List list) {
        list.add(9999);
    }

    public static void main(String[] args) {
        //List<String> ids = new ArrayList<>();

        /*
        A runtime guard for when you can’t fix the legacy code: Collections.checkedList(list, String.class).
        It wraps a list so that every add checks the element’s type at runtime and throws immediately if it’s wrong.
        This prevents heap pollution. This time, we will get error on "list.add(9999)" line inside of addLegacyId function.
        */
        List<String> ids = Collections.checkedList(new ArrayList<>(), String.class);
        ids.add("ORD-1001");

        addLegacyId(ids);                    // Line A
        System.out.println(ids);             // Line B
        String last = ids.get(1);            // Line C
        System.out.println(last);
    }
}

