package com.B2BMarket.ordering.domain.model.product;
import com.B2BMarket.ordering.domain.model.DomainEntityNotFoundException;
import com.B2BMarket.ordering.domain.model.ErrorMessages;


public class ProductNotFoundException extends DomainEntityNotFoundException {

    public ProductNotFoundException(ProductId id) {
        super(String.format(ErrorMessages.ERROR_PRODUCT_NOT_FOUND, id));
    }
}
