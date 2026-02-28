package com.storetech.pricing;

import java.util.List;

/**
 * PricingService — calculates the final price for a customer's cart.
 *
 * Flow: validate → subtotal → discount → tax → loyalty points
 *
 * Known issues:
 *   STOR-1142  loyalty points double-counted on payment retries
 *   STOR-1205  test coverage below 40%
 */
public class PricingService {

    // Combined discount cap — customer tier + promo cannot exceed this.
    // Changing this value affects every order where combined discount is near 40%.
    static final double MAX_DISCOUNT = 0.40;

    // Floor — prevents negative totals on heavily discounted orders.
    static final double MIN_TOTAL    = 1.00;

    // Tier discount rates
    static final double DISCOUNT_GOLD     = 0.10;
    static final double DISCOUNT_PLATINUM = 0.18;

    private final TaxResolver taxResolver;

    public PricingService(TaxResolver taxResolver) {
        this.taxResolver = taxResolver;
    }

    public Result price(Cart cart, Customer customer, String promoCode) {

        // Validate
        if (cart == null || cart.items.isEmpty())  return Result.fail("EMPTY_CART");
        if (customer == null)                       return Result.fail("NO_CUSTOMER");
        if (customer.suspended)                     return Result.fail("SUSPENDED");

        // Subtotal — negative unit prices silently skipped
        double subtotal = 0;
        for (CartItem i : cart.items) {
            if (i.unitPrice >= 0) subtotal += i.unitPrice * i.qty;
        }
        if (subtotal == 0) return Result.fail("ZERO_SUBTOTAL");

        // Tier discount
        double tierRate = 0;
        if ("GOLD".equals(customer.tier))          tierRate = DISCOUNT_GOLD;
        else if ("PLATINUM".equals(customer.tier)) tierRate = DISCOUNT_PLATINUM;

        // Promo discount (flat % codes)
        double promoRate = 0;
        if ("SAVE10".equals(promoCode))      promoRate = 0.10;
        else if ("SAVE20".equals(promoCode)) promoRate = 0.20;

        double combined   = Math.min(tierRate + promoRate, MAX_DISCOUNT);
        double discounted = Math.max(subtotal * (1 - combined), MIN_TOTAL);

        // Tax
        double taxRate = taxResolver.rateFor(customer.region);
        double tax     = discounted * taxRate;
        double total   = discounted + tax;

        // Loyalty points (side effect on customer — double-counted on retries, STOR-1142)
        if (!customer.employee) customer.loyaltyPoints += (int) total;

        return Result.ok(subtotal, combined, discounted, taxRate, tax, total);
    }

    // ── Result ───────────────────────────────────────────────────────────────
    public static class Result {
        public final boolean ok;
        public final String  error;
        public final double  subtotal, discountRate, discounted, taxRate, tax, total;

        private Result(boolean ok, String error,
                       double subtotal, double discountRate, double discounted,
                       double taxRate, double tax, double total) {
            this.ok = ok; this.error = error;
            this.subtotal = subtotal; this.discountRate = discountRate;
            this.discounted = discounted; this.taxRate = taxRate;
            this.tax = tax; this.total = total;
        }
        static Result fail(String e) { return new Result(false,e,0,0,0,0,0,0); }
        static Result ok(double sub, double dr, double disc, double tr, double tax, double tot) {
            return new Result(true,null,sub,dr,disc,tr,tax,tot);
        }
    }
}
