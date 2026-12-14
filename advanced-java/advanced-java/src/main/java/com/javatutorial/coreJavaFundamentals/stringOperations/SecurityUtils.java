package com.javatutorial.coreJavaFundamentals.stringOperations;

/*

Write a class named SecurityUtils with a public method named extractBearerToken.

*It should accept a String named header.

*It should return a String.

*The Logic:

**If the header is null or is completely empty/blank, return an empty string "". (Hint: always check for null first to avoid a NullPointerException!)

**If the header does not start with the exact prefix "Bearer ", return an empty string "".

**If it is a valid Bearer token, extract just the token part (everything after "Bearer ").

**Remove any accidental leading or trailing whitespace from the extracted token.

**Return the clean token.

*/

public class SecurityUtils {


    public String extractBearerToken(String header){

        StringBuilder stringBuilder = new StringBuilder();

        if(header == null || header.isEmpty() || header.isBlank() || !header.startsWith("Bearer ")){

            return "";

        }

        else{

            String result = header.substring(7).trim();

            return result;

        }

    }
}
