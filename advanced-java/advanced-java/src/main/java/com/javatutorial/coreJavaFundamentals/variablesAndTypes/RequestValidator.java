package com.javatutorial.coreJavaFundamentals.variablesAndTypes;

/*

Write a standard Java class named RequestValidator.

Inside it, write a public method named countWriteOperations:

*It should accept an array of Strings named httpMethods (syntax: String[] httpMethods).

*It should return an int.

*It needs to iterate through the array. If it encounters "POST", "PUT", or "DELETE" (case-insensitive), it should increment a counter.

*If it encounters "GET" or anything else, ignore it.

*Return the final count.

*/

public class RequestValidator {


    public int countWriteOperations(String[] httpMethods){

        int counter = 0;

        for(String element : httpMethods){

            if(element.equalsIgnoreCase("POST") || element.equalsIgnoreCase("PUT") || element.equalsIgnoreCase("DELETE")){

                counter += 1;

            }

            else{

                continue;
            }

        }

        return counter;
    }

    public static void main(String[] args) {

        String[] methodArray = {"GET", "POST", "PUT", "DELETE"};

        RequestValidator requestValidator = new RequestValidator();

        System.out.println(requestValidator.countWriteOperations(methodArray));

    }
}
