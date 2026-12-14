package com.javatutorial.coreJavaFundamentals.switchCase;

public class HttpResponseParser {


    public String getCategory(int statusCode){

        return switch(statusCode){

            //If multiple cases should have the exact same result, you just separate them with commas.
            case 200, 201, 202 -> "SUCCESS";

            case 400, 401, 403, 404 -> "CLIENT_ERROR";

            case 500, 502, 503 -> {

                System.out.println("Server crashed!");
                //You can open a block using {}.
                // However, because you are inside a switch expression that needs to output a value, you cannot use the word return inside that block.
                // Instead, Java created the keyword yield. yield means "I am done with this block, send this value out of the switch."
                yield "SERVER_ERROR";
            }

            default -> "UNKNOWN";
        };

    }
}
