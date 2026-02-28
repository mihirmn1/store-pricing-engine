package com.storetech.pricing;

import java.util.List;
import java.util.ArrayList;

class Cart {
    final List<CartItem> items;
    Cart(List<CartItem> items) { this.items = items != null ? items : new ArrayList<>(); }
}

class CartItem {
    final String sku;
    final double unitPrice;
    final int    qty;
    CartItem(String sku, double unitPrice, int qty) {
        this.sku = sku; this.unitPrice = unitPrice; this.qty = qty;
    }
}

class Customer {
    final String  id;
    final String  tier;        // STANDARD | GOLD | PLATINUM
    final String  region;      // two-letter state/province code
    final boolean employee;
    final boolean suspended;
    int loyaltyPoints;

    Customer(String id, String tier, String region, boolean employee, boolean suspended, int loyaltyPoints) {
        this.id = id; this.tier = tier; this.region = region;
        this.employee = employee; this.suspended = suspended;
        this.loyaltyPoints = loyaltyPoints;
    }
}
