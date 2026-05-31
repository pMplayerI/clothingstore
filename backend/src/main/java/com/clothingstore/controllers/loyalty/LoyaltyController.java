package com.clothingstore.controllers.loyalty;


import com.clothingstore.dtos.loyalty.LoyaltyResponse;
import com.clothingstore.middlewares.security.CurrentUserResolver;
import com.clothingstore.models.user.User;
import com.clothingstore.repositories.persistence.loyalty.LoyaltyRepository;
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
