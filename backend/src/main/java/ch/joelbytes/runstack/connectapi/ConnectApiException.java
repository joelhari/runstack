package ch.joelbytes.runstack.connectapi;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_GATEWAY)
public class ConnectApiException extends RuntimeException {

    public ConnectApiException(String message) {
        super(message);
    }

    public ConnectApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
