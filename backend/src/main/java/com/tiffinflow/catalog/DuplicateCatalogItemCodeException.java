package com.tiffinflow.catalog;

public class DuplicateCatalogItemCodeException extends RuntimeException {

    public DuplicateCatalogItemCodeException(String code) {
        super("Catalogue item code already exists: " + code);
    }
}