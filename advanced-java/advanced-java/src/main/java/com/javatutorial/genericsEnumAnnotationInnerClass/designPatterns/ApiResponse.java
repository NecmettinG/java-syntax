package com.javatutorial.genericsEnumAnnotationInnerClass.designPatterns;

import java.util.ArrayList;
import java.util.List;

/*
Part 1: ApiResponse<T> (record)

Components: boolean success, T data, String message.

Static factory public static <T> ApiResponse<T> ok(T data) → success = true, the given data, message = "OK".

Static factory public static <T> ApiResponse<T> error(String message) → success = false, data = null, the given message.
*/

public record ApiResponse <T>(boolean success, T data, String message) {

    public static <T> ApiResponse<T> ok(T data){

        return new ApiResponse<>(true, data, "OK");

    }

    public static <T> ApiResponse<T> error(String message){

        return new ApiResponse<>(false, null, message);
    }
}
