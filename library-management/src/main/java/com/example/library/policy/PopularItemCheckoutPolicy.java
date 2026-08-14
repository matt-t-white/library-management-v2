package com.example.library.policy;

import org.springframework.stereotype.Component;

/**
 * Popular item checkout policy: 7-day loan period.
 * Used for high-demand items to maximize availability.
 */
@Component
public class PopularItemCheckoutPolicy implements CheckoutPolicy {
    
    @Override
    public int getCheckoutDays() {
        return 7;
    }
    
    @Override
    public String getPolicyName() {
        return CheckoutPolicyType.POPULAR_ITEM.getDisplayName();
    }
}
