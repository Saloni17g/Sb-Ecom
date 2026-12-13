package com.ecommerce.project.repositories;

import com.ecommerce.project.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface CartItemRepository extends JpaRepository<CartItem,Long> {

    @Query("SELECT ci FROM CartItem ci where ci.cart.cartId=?1 AND ci.product.productId=?2")
    CartItem findCartItemByProductIdandCartId(Long cartId, Long productId);

    @Modifying
    @Query("DELETE from  CartItem  ci where ci.cart.cartId=?1 AND ci.product.productId=?2")
    void deleteCartItemByProductIdAndCartId(Long cartId, Long productId);
}
