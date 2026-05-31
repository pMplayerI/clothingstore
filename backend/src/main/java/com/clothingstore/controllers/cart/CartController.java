package com.clothingstore.controllers.cart;


import com.clothingstore.dtos.cart.AddCartItemRequest;
import com.clothingstore.dtos.cart.CartResponse;
import com.clothingstore.dtos.cart.UpdateCartItemRequest;
import com.clothingstore.middlewares.security.CurrentUserResolver;
import com.clothingstore.services.cart.AddCartItemUseCase;
import com.clothingstore.services.cart.GetCartUseCase;
import com.clothingstore.services.cart.RemoveCartItemUseCase;
import com.clothingstore.services.cart.UpdateCartItemUseCase;
import com.clothingstore.models.user.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CurrentUserResolver currentUserResolver;
    private final GetCartUseCase getCart;
    private final AddCartItemUseCase addCartItem;
    private final UpdateCartItemUseCase updateCartItem;
    private final RemoveCartItemUseCase removeCartItem;

    public CartController(
            CurrentUserResolver currentUserResolver,
            GetCartUseCase getCart,
            AddCartItemUseCase addCartItem,
            UpdateCartItemUseCase updateCartItem,
            RemoveCartItemUseCase removeCartItem
    ) {
        this.currentUserResolver = currentUserResolver;
        this.getCart = getCart;
        this.addCartItem = addCartItem;
        this.updateCartItem = updateCartItem;
        this.removeCartItem = removeCartItem;
    }

    @GetMapping
    public CartResponse get(Authentication authentication) {
        User user = currentUserResolver.resolve(authentication);
        return CartResponse.from(getCart.execute(user.id()));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> add(@RequestBody AddCartItemRequest request, Authentication authentication) {
        try {
            User user = currentUserResolver.resolve(authentication);
            return ResponseEntity.ok(CartResponse.from(addCartItem.execute(user.id(), request.productSlug(), request.variantId(), request.quantity())));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/items/{variantId}")
    public ResponseEntity<CartResponse> update(@PathVariable Long variantId, @RequestBody UpdateCartItemRequest request, Authentication authentication) {
        try {
            User user = currentUserResolver.resolve(authentication);
            return ResponseEntity.ok(CartResponse.from(updateCartItem.execute(user.id(), variantId, request.quantity())));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/items/{variantId}")
    public CartResponse remove(@PathVariable Long variantId, Authentication authentication) {
        User user = currentUserResolver.resolve(authentication);
        return CartResponse.from(removeCartItem.execute(user.id(), variantId));
    }
}
