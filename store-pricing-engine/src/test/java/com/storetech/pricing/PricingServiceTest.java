package com.storetech.pricing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PricingServiceTest {

    PricingService service;

    @BeforeEach
    void setUp() {
        service = new PricingService(new TaxResolver());
    }

    @Test
    void fails_whenCartIsNull() {
        var c = new Customer("C1", "STANDARD", "TX", false, false, 0);
        assertFalse(service.price(null, c, null).ok);
    }

    @Test
    void fails_whenCustomerSuspended() {
        var cart = new Cart(List.of(new CartItem("A", 50.0, 1)));
        var c    = new Customer("C2", "GOLD", "TX", false, true, 0);
        assertEquals("SUSPENDED", service.price(cart, c, null).error);
    }

    @Test
    void correctSubtotal_standardCustomer_noPromo() {
        var cart = new Cart(List.of(new CartItem("A", 20.0, 3), new CartItem("B", 10.0, 1)));
        var c    = new Customer("C3", "STANDARD", "TX", false, false, 0);
        assertEquals(70.0, service.price(cart, c, null).subtotal, 0.001);
    }

    // TODO STOR-1205: MAX_DISCOUNT cap enforced when PLATINUM + SAVE20 combined > 0.40
    // TODO STOR-1205: California customer taxed at 13% instead of 7.25% (TaxResolver bug)
    // TODO STOR-1205: loyalty points NOT accumulated for employee customers
    // TODO STOR-1205: negative unit price items silently skipped — no error returned
}
