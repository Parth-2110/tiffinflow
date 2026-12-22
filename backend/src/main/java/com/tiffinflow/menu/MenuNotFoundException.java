
package com.tiffinflow.menu;

public class MenuNotFoundException extends RuntimeException {

    public MenuNotFoundException(Long id) {
        super("Menu not found with ID: " + id);
    }
}
