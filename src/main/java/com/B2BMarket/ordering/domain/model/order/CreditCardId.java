package com.B2BMarket.ordering.domain.model.order;

import com.B2BMarket.ordering.domain.model.IdGenerator;

import java.util.Objects;
import java.util.UUID;

public record CreditCardId(UUID value) {

    public CreditCardId {
        Objects.requireNonNull(value);
    }

    public CreditCardId() {
        this(IdGenerator.generateTimeBasedUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
