package sn.l3gl.biblio.exception;

public class BiblioException extends Exception{
    public BiblioException(String message) {
        super(message);
    }

    public BiblioException(String message, Throwable cause) {
        super(message, cause);
    }
}
