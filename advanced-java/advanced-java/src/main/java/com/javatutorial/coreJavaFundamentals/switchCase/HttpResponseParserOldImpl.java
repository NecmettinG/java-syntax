package com.javatutorial.coreJavaFundamentals.switchCase;

public class HttpResponseParserOldImpl {

    public String getCategory(int statusCode){

        switch (statusCode) {
            // Stacking cases mimics the modern comma separation
            case 200:
            case 201:
            case 202:
                return "SUCCESS";

            case 400:
            case 401:
            case 403:
            case 404:
                return "CLIENT_ERROR";

            case 500:
            case 502:
            case 503:
                System.out.println("Server crashed!");
                return "SERVER_ERROR"; // 'yield' did not exist

            default:
                return "UNKNOWN";
        }
    }
}
