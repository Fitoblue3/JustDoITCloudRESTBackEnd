package teccr.justdoitcloud.exceptions;

public class ForbiddenTaskAccessException extends RuntimeException{

    public ForbiddenTaskAccessException(String message){
        super(message);
    }
}
