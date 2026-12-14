package com.javatutorial.genericsEnumAnnotationInnerClass.enums;

/*
Part 4: main (in a separate class OrderStatusDemo)

Loop over OrderStatus.values() and print each constant’s name(), ordinal(), description, and terminal flag on one line.
Print the results of PENDING → PAID, PAID → DELIVERED, and DELIVERED → CANCELLED.
Print fromString(" shipped ").
Call fromString("LOST") inside a try/catch, and print the message. Then also call e.printStackTrace() and find the Caused by: line.
*/

/*
Every enum gets these for free:

name(): the constant’s exact name. Example: PAID.name() → "PAID"

ordinal(): its position, starting at 0. Example: PAID.ordinal() → 1 (DO NOT USE IT IN BACKEND APPLICATIONS!)

values() (static): an array of all constants, in declaration order. Example: OrderStatus.values()

valueOf(String) (static): the constant with that exact name. Example: OrderStatus.valueOf("PAID")

toString(): same as name() by default. Example: printing PAID shows PAID

*/

public class OrderStatusDemo {

    public static void main(String[] args){

        for(OrderStatus orderStatus : OrderStatus.values()){

            System.out.println(orderStatus.name()+ ", " + orderStatus.ordinal() + ", " + orderStatus.getDescription() + ", " + orderStatus.isTerminal());

        }

        System.out.println(OrderStatus.PENDING.canTransitionTo(OrderStatus.PAID));
        System.out.println(OrderStatus.PAID.canTransitionTo(OrderStatus.DELIVERED));
        System.out.println(OrderStatus.DELIVERED.canTransitionTo(OrderStatus.CANCELLED));

        //This prints SHIPPED.
        System.out.println(OrderStatus.fromString("  shipped  "));

        try{

            System.out.println(OrderStatus.fromString("LOST"));
        } catch (IllegalArgumentException e) {
            System.out.println("Error: "+ e + "\n\n");

            e.printStackTrace();
        }
    }
}
