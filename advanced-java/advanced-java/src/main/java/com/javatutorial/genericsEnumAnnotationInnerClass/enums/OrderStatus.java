package com.javatutorial.genericsEnumAnnotationInnerClass.enums;

/*
Part 1: The enum. Create OrderStatus with these constants and data (Declared on below by the way).

Fields: private final String description, private final boolean terminal.
A constructor, getDescription(), and isTerminal(). (For boolean getters, the Java convention is an is prefix.)

Part 2: A state machine. Add public boolean canTransitionTo(OrderStatus next), implemented as a switch expression on this with no default:

PENDING → can go to PAID or CANCELLED
PAID → can go to SHIPPED or CANCELLED
SHIPPED → can go to DELIVERED
DELIVERED, CANCELLED → can’t go anywhere (false)

Compare enums with ==.

Part 3: Safe parsing. Add public static OrderStatus fromString(String input):

If input is null or blank, throw new IllegalArgumentException("Status must not be blank").
Otherwise, trim it, convert it to uppercase, and call valueOf.
Catch the IllegalArgumentException from valueOf and rethrow with the message "Unknown order status: " + input, chaining the original as the cause.
*/

//An enum is a type with a fixed, closed set of instances:
public enum OrderStatus {

    /*
    What an enum really is: a class. Each constant is a public static final instance of that class, created once when the class loads.
    You can never create more instances. There’s no new OrderStatus(), because the constructor is implicitly private.
    Every enum implicitly extends java.lang.Enum, so it can’t extend anything else, though it can implement interfaces.
    */

    //These are instances and calling OrderStatus constructor by the way.
    PENDING("Awaiting Payment", false),
    PAID("Payment received", false),
    SHIPPED("Handed to courier", false),
    DELIVERED("Delivered to customer", true),
    CANCELLED("Order cancelled", true);

    //fields in enum must be private final.
    private final String description;
    private final boolean terminal;

    //constructor also must be private.
    private OrderStatus(String description, boolean terminal){

        this.description = description;
        this.terminal = terminal;
    }

    public String getDescription(){

        return description;
    }

    public boolean isTerminal(){

        return terminal;
    }

    public boolean canTransitionTo(OrderStatus next){

        /*
        In a switch over an enum, case labels use the bare constant name: case PAID, not case OrderStatus.PAID.

        A switch expression that covers every constant needs no default. The compiler can verify that all cases are covered.
        That pays off later: if someone adds a new constant, every switch expression that doesn’t handle it becomes a compile error,
        so the compiler finds every place you need to update.

        Inside an enum’s own methods, you can switch on this: switch (this) { ... }.

        If you add a default branch, you lose this protection:
        new constants silently fall into default. For enum switch expressions, leaving out default is the safer choice.
        */
        return switch (this){

            /*
            Why == is safe here, and only here: for strings and wrapper objects you learned “never use ==.” Enums are the exception.
            Since exactly one PENDING, PAID etc. instance exists in the whole JVM, any two references to PAID point to the same object.

            OrderStatus status = OrderStatus.PAID;
            status == OrderStatus.PAID is correct and idiomatic, and it’s also null-safe, unlike status.equals(...).
            */
            case PENDING -> (next == PAID || next == CANCELLED);
            case PAID -> (next == SHIPPED || next == CANCELLED);
            case SHIPPED -> next == DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
        //OrderStatus.PENDING.canTransitionTo(OrderStatus.PAID): "this" instance is PENDING while "next" is PAID.
    }

    public static OrderStatus fromString(String input){

        if(input == null || input.isBlank()){

            throw new IllegalArgumentException("Status must not be blank");
        }

        try {
            OrderStatus returnStatus = OrderStatus.valueOf(input.trim().toUpperCase());
            return returnStatus;
        } catch (IllegalArgumentException e) {
            //"input, e" adds "Caused by:" section to stack trace.
            throw new IllegalArgumentException("Unknown order status: " + input, e);
        }
    }

}
