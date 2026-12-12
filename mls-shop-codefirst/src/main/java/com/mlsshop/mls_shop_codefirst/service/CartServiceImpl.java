package com.mlsshop.mls_shop_codefirst.service;

import com.mlsshop.mls_shop_codefirst.entity.Cart;
import com.mlsshop.mls_shop_codefirst.entity.CartItem;
import com.mlsshop.mls_shop_codefirst.entity.Product;
import com.mlsshop.mls_shop_codefirst.entity.ProductVariant;
import com.mlsshop.mls_shop_codefirst.entity.User;
import com.mlsshop.mls_shop_codefirst.repository.CartRepository;
import com.mlsshop.mls_shop_codefirst.repository.ProductVariantRepository;
import com.mlsshop.mls_shop_codefirst.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    private static final Logger log = LoggerFactory.getLogger(CartServiceImpl.class);

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductVariantRepository variantRepository;
    private final DiscountService discountService;

    public CartServiceImpl(CartRepository cartRepository, UserRepository userRepository,
                           ProductVariantRepository variantRepository, DiscountService discountService) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.variantRepository = variantRepository;
        this.discountService = discountService;
    }

    @Override
    @Transactional(readOnly = true)
    public CartSummary getCart(Integer userId, String promoCode) {
        requireUser(userId);
        List<CartItem> items = cartRepository.findDetailedByUserId(userId)
                .map(Cart::getItems)
                .orElse(List.of());
        return summarize(userId, items, promoCode);
    }

    @Override
    @Transactional
    public CartSummary addItem(Integer userId, Integer variantId, int quantity) {
        if (quantity < 1) {
            throw new BusinessRuleException("The quantity must be at least 1");
        }
        Cart cart = findOrCreateCart(userId);
        ProductVariant variant = findAvailableVariant(variantId);

        CartItem item = findItem(cart, variantId);
        int newQuantity = (item == null ? 0 : item.getQuantity()) + quantity;
        checkStock(variant, newQuantity);

        if (item == null) {
            item = new CartItem();
            item.setCart(cart);
            item.setVariant(variant);
            item.setQuantity(newQuantity);
            cart.getItems().add(item);
        } else {
            item.setQuantity(newQuantity);
        }
        cartRepository.save(cart);

        log.info("Cart of user {}: variant {} now has quantity {}", userId, variantId, newQuantity);
        return summarize(userId, cart.getItems(), null);
    }

    @Override
    @Transactional
    public CartSummary updateQuantity(Integer userId, Integer variantId, int quantity) {
        if (quantity < 1) {
            throw new BusinessRuleException("The quantity must be at least 1 (remove the line to delete it)");
        }
        Cart cart = findExistingCart(userId);
        CartItem item = requireItem(cart, variantId);
        checkStock(item.getVariant(), quantity);

        item.setQuantity(quantity);
        log.info("Cart of user {}: variant {} quantity set to {}", userId, variantId, quantity);
        return summarize(userId, cart.getItems(), null);
    }

    @Override
    @Transactional
    public CartSummary removeItem(Integer userId, Integer variantId) {
        Cart cart = findExistingCart(userId);
        CartItem item = requireItem(cart, variantId);

        cart.getItems().remove(item);      // orphanRemoval: the line is deleted from the database
        log.info("Cart of user {}: variant {} removed", userId, variantId);
        return summarize(userId, cart.getItems(), null);
    }

    @Override
    @Transactional
    public void clear(Integer userId) {
        requireUser(userId);
        cartRepository.findDetailedByUserId(userId).ifPresent(cart -> {
            cart.getItems().clear();
            log.info("Cart of user {} emptied", userId);
        });
    }

    // ---------- private helpers ----------

    private User requireUser(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Cart findOrCreateCart(Integer userId) {
        User user = requireUser(userId);
        return cartRepository.findDetailedByUserId(userId).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUser(user);
            log.info("Cart created for user {}", userId);
            return cartRepository.save(cart);
        });
    }

    private Cart findExistingCart(Integer userId) {
        requireUser(userId);
        return cartRepository.findDetailedByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("This item is not in the cart"));
    }

    /** A variant can be bought only if it exists and its product is visible. */
    private ProductVariant findAvailableVariant(Integer variantId) {
        return variantRepository.findDetailedById(variantId)
                .filter(v -> Boolean.TRUE.equals(v.getProduct().getActive()))
                .orElseThrow(() -> new ResourceNotFoundException("Product variant not found"));
    }

    private CartItem findItem(Cart cart, Integer variantId) {
        return cart.getItems().stream()
                .filter(i -> i.getVariant().getId().equals(variantId))
                .findFirst()
                .orElse(null);
    }

    private CartItem requireItem(Cart cart, Integer variantId) {
        CartItem item = findItem(cart, variantId);
        if (item == null) {
            throw new ResourceNotFoundException("This item is not in the cart");
        }
        return item;
    }

    private void checkStock(ProductVariant variant, int quantity) {
        if (quantity > variant.getStock()) {
            throw new BusinessRuleException(String.format(
                    "Not enough stock for %s (%s, %s): the quantity %d is not available",
                    variant.getProduct().getName(), variant.getSize(), variant.getColor(), quantity));
        }
    }

    /** Builds what the customer sees: lines, subtotal, best discount, total. */
    private CartSummary summarize(Integer userId, List<CartItem> items, String promoCode) {
        List<CartLineView> lines = items.stream()
                .map(i -> {
                    ProductVariant v = i.getVariant();
                    Product p = v.getProduct();
                    BigDecimal lineTotal = p.getPrice().multiply(BigDecimal.valueOf(i.getQuantity()));
                    return new CartLineView(v.getId(), p.getId(), p.getName(), v.getSize(), v.getColor(),
                            p.getPrice(), i.getQuantity(), lineTotal);
                })
                .sorted(Comparator.comparing(CartLineView::productName)
                        .thenComparing(CartLineView::size)
                        .thenComparing(CartLineView::color))
                .toList();

        List<PricedLine> priced = items.stream()
                .map(i -> {
                    Product p = i.getVariant().getProduct();
                    return new PricedLine(p.getId(), p.getCategory().getId(), p.getPrice(), i.getQuantity());
                })
                .toList();

        BigDecimal subtotal = DiscountCalculator.subtotal(priced).setScale(2, RoundingMode.HALF_UP);
        DiscountResult discount = discountService.findBestDiscount(userId, priced, promoCode);
        BigDecimal discountAmount = discount.amount().setScale(2, RoundingMode.HALF_UP);
        int itemCount = items.stream().mapToInt(CartItem::getQuantity).sum();

        return new CartSummary(userId, lines, itemCount, subtotal,
                discount.isPresent() ? discount.discount().getName() : null,
                discount.isPresent() ? discount.discount().getCode() : null,
                discountAmount, subtotal.subtract(discountAmount));
    }
}