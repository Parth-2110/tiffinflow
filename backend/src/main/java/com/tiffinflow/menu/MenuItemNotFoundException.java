
package com.tiffinflow.menu;

public class MenuItemNotFoundException extends RuntimeException {

    public MenuItemNotFoundException(Long id) {
        super("Menu item not found with ID: " + id);
    }
}
