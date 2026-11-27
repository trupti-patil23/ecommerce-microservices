package com.productservice.exception;

/**
* Custom exception thrown when product not found
*/

public class ProductNotFoundException extends RuntimeException {

 private static final long serialVersionUID = 1L;

public ProductNotFoundException(String message) {
       super(message);
   }
}