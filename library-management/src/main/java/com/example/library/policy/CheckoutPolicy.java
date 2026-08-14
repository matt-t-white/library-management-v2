package com.example.library.policy;

/**
 * Interface for checkout policies that determine loan duration and other checkout rules.
 */
public interface CheckoutPolicy {
    
    /**
     * Gets the number of days an item can be checked out under this policy.
     * 
     * @return The checkout duration in days
     */
    int getCheckoutDays();
    
    /**
     * Gets the display name of this policy.
     * 
     * @return The policy's display name
     */
    String getPolicyName();
}
