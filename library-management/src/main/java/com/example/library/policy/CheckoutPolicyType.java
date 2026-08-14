package com.example.library.policy;

/**
 * Enumeration of checkout policy types available in the system.
 * Each type corresponds to a different loan duration strategy.
 */
public enum CheckoutPolicyType {
    STANDARD("Standard", 14),           // Standard checkout: 14 days
    POPULAR_ITEM("Popular Item", 7),   // Popular items: 7 days
    LONG_TERM("Long Term", 28);        // Long-term items: 28 days
    
    private final String displayName;
    private final int checkoutDays;
    
    CheckoutPolicyType(String displayName, int checkoutDays) {
        this.displayName = displayName;
        this.checkoutDays = checkoutDays;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public int getCheckoutDays() {
        return checkoutDays;
    }
}
