package com.clothingstore.adapters.web.loyalty;

import com.clothingstore.adapters.web.CurrentUserResolver;
import com.clothingstore.domain.user.User;
import com.clothingstore.ports.persistence.LoyaltyRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loyalty")
public class LoyaltyController {

    private final CurrentUserResolver currentUserResolver;
    private final LoyaltyRepository loyaltyRepository;

    public LoyaltyController(CurrentUserResolver currentUserResolver, LoyaltyRepository loyaltyRepository) {
        this.currentUserResolver = currentUserResolver;
        this.loyaltyRepository = loyaltyRepository;
    }

    @GetMapping("/me")
    public LoyaltyResponse me(Authentication authentication) {
        User user = currentUserResolver.resolve(authentication);
        return new LoyaltyResponse(loyaltyRepository.getPoints(user.id()));
    }
}
