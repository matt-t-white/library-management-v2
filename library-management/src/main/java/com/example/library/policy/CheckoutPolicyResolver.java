package com.example.library.policy;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Resolver for determining and injecting the appropriate CheckoutPolicy based on policy type.
 * Uses Spring dependency injection to manage policy instances.
 */
@Component
public class CheckoutPolicyResolver {
    
    @Autowired
    private StandardCheckoutPolicy standardPolicy;
    
    @Autowired
    private PopularItemCheckoutPolicy popularItemPolicy;
    
    @Autowired
    private LongTermCheckoutPolicy longTermPolicy;
    
    /**
     * Resolves the appropriate CheckoutPolicy based on the policy type.
     * 
     * @param policyType The CheckoutPolicyType to resolve
     * @return The corresponding CheckoutPolicy implementation
     * @throws IllegalArgumentException if the policy type is unknown
     */
    public CheckoutPolicy resolvePolicy(CheckoutPolicyType policyType) {
        if (policyType == null) {
            return standardPolicy; // Default to standard policy
        }
        
        return switch (policyType) {
            case STANDARD -> standardPolicy;
            case POPULAR_ITEM -> popularItemPolicy;
            case LONG_TERM -> longTermPolicy;
            default -> throw new IllegalArgumentException("Unknown checkout policy type: " + policyType);
        };
    }
}
