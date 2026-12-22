
package com.tiffinflow.menu;

public class DuplicateMenuItemException extends RuntimeException {

    public DuplicateMenuItemException(
            Long menuId,
            Long catalogItemId
    ) {
        super(
                "Catalogue item with ID " + catalogItemId
                        + " already exists in menu with ID " + menuId
        );
    }
}
