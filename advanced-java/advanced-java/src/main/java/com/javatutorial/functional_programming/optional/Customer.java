package com.javatutorial.functional_programming.optional;

import java.util.Optional;

/*
Part 1: The types. Each goes in its own file.

public record Customer(String id, String email, String couponCode). The couponCode component may be null. Add the method:
public Optional<String> coupon(): returns Optional.ofNullable(couponCode).
*/

public record Customer(String id, String email, String couponCode) {


    public Optional<String> coupon(){

        //The couponCode component may be null.
        return Optional.ofNullable(couponCode); // null → empty Optional; otherwise wraps the value
    }
}
