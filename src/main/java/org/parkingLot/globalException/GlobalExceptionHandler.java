package org.parkingLot.globalException;

public class GlobalExceptionHandler extends RuntimeException {
    GlobalExceptionHandler(String message)
    {
        super(message);
    }
}
