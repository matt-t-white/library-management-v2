package com.example.library.policy;

import org.springframework.stereotype.Component;

/**
 * Standard checkout policy: 14-day loan period.
 * Default policy for most items.
 */
@Component
public class StandardCheckoutPolicy implements CheckoutPolicy {
    
    @Override
    public int getCheckoutDays() {
        return 14;
    }
    
    @Override
    public String getPolicyName() {
        return CheckoutPolicyType.STANDARD.getDisplayName();
    }
}
