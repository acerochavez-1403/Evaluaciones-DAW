package com.acero.dawi.exception;

public class StockUnavailableException extends RuntimeException {
	
	private static final long serialVersionUID = 1L;

    public StockUnavailableException(String message) {
        super(message);
    }
}
