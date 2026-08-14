package com.example.library.policy;

import org.springframework.stereotype.Component;

/**
 * Long-term checkout policy: 28-day loan period.
 * Used for items that may take longer to consume (reference books, etc.).
 */
@Component
public class LongTermCheckoutPolicy implements CheckoutPolicy {
    
    @Override
    public int getCheckoutDays() {
        return 28;
    }
    
    @Override
    public String getPolicyName() {
        return CheckoutPolicyType.LONG_TERM.getDisplayName();
    }
}
