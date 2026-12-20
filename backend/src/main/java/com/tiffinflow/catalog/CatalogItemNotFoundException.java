package com.tiffinflow.catalog;

public class CatalogItemNotFoundException extends RuntimeException {

    public CatalogItemNotFoundException(Long id) {
        super("Catalogue item not found with ID: " + id);
    }
}