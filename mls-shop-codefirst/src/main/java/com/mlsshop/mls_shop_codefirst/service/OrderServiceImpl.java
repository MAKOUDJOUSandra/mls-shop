package com.mlsshop.mls_shop_codefirst.service;

import com.mlsshop.mls_shop_codefirst.entity.Cart;
import com.mlsshop.mls_shop_codefirst.entity.CartItem;
import com.mlsshop.mls_shop_codefirst.entity.CustomerOrder;
import com.mlsshop.mls_shop_codefirst.entity.DiscountUsage;
import com.mlsshop.mls_shop_codefirst.entity.OrderItem;
import com.mlsshop.mls_shop_codefirst.entity.OrderStatus;
import com.mlsshop.mls_shop_codefirst.entity.Product;
import com.mlsshop.mls_shop_codefirst.entity.ProductVariant;
import com.mlsshop.mls_shop_codefirst.entity.User;
import com.mlsshop.mls_shop_codefirst.repository.CartRepository;
import com.mlsshop.mls_shop_codefirst.repository.CustomerOrderRepository;
import com.mlsshop.mls_shop_codefirst.repository.DiscountUsageRepository;
import com.mlsshop.mls_shop_codefirst.repository.ProductVariantRepository;
import com.mlsshop.mls_shop_codefirst.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.mlsshop.mls_shop_codefirst.event.OrderPlacedEvent;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CustomerOrderRepository orderRepository;
    private final DiscountUsageRepository usageRepository;
    private final ProductVariantRepository variantRepository;
    private final DiscountService discountService;
    private final ApplicationEventPublisher eventPublisher;

    public OrderServiceImpl(UserRepository userRepository, CartRepository cartRepository,
                            CustomerOrderRepository orderRepository, DiscountUsageRepository usageRepository,
                            ProductVariantRepository variantRepository, DiscountService discountService,ApplicationEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.usageRepository = usageRepository;
        this.variantRepository = variantRepository;
        this.discountService = discountService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional   // all or nothing: any exception below cancels everything
    public OrderSummary placeOrder(Integer userId, String promoCode) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // 1. The cart must contain something
        Cart cart = cartRepository.findDetailedByUserId(userId)
                .filter(c -> !c.getItems().isEmpty())
                .orElseThrow(() -> new BusinessRuleException("The cart is empty"));
        List<CartItem> items = new ArrayList<>(cart.getItems());

        // 2. The products must still be available
        for (CartItem item : items) {
            Product product = item.getVariant().getProduct();
            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new BusinessRuleException(product.getName() + " is no longer available");
            }
        }

        // 3. Total and best discount (the promo code is checked again now)
        List<PricedLine> priced = items.stream()
                .map(i -> {
                    Product p = i.getVariant().getProduct();
                    return new PricedLine(p.getId(), p.getCategory().getId(), p.getPrice(), i.getQuantity());
                })
                .toList();
        BigDecimal subtotal = DiscountCalculator.subtotal(priced).setScale(2, RoundingMode.HALF_UP);
        DiscountResult discount = discountService.findBestDiscount(userId, priced, promoCode);
        BigDecimal discountAmount = discount.amount().setScale(2, RoundingMode.HALF_UP);

        // 4. The order and its lines (the price of the purchase is copied)
        CustomerOrder order = new CustomerOrder();
        order.setUser(user);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setSubtotal(subtotal);
        order.setDiscount(discount.discount());          // null if no discount
        order.setDiscountAmount(discountAmount);
        order.setTotalAmount(subtotal.subtract(discountAmount));
        for (CartItem item : items) {
            OrderItem line = new OrderItem();
            line.setOrder(order);
            line.setVariant(item.getVariant());
            line.setQuantity(item.getQuantity());
            line.setUnitPrice(item.getVariant().getProduct().getPrice());
            order.getItems().add(line);
        }

        // 5. The stock: one atomic statement per line
        for (CartItem item : items) {
            ProductVariant variant = item.getVariant();
            if (variantRepository.decreaseStock(variant.getId(), item.getQuantity()) == 0) {
                throw new BusinessRuleException(String.format("Not enough stock for %s (%s, %s)",
                        variant.getProduct().getName(), variant.getSize(), variant.getColor()));
            }
        }

        CustomerOrder saved = orderRepository.save(order);

        // 6. The use of the discount (for the usage limit and "one per customer")
        if (discount.isPresent()) {
            DiscountUsage usage = new DiscountUsage();
            usage.setDiscount(discount.discount());
            usage.setUser(user);
            usage.setOrder(saved);
            usageRepository.save(usage);
        }

        // 7. The cart is emptied (orphanRemoval deletes the lines)
        cart.getItems().clear();

        // 8. The event: the consumers react AFTER the commit of this transaction
        eventPublisher.publishEvent(new OrderPlacedEvent(
                saved.getId(), userId, user.getFirstName(), user.getEmail(), saved.getTotalAmount(),
                items.stream()
                        .map(i -> new OrderPlacedEvent.Line(i.getVariant().getId(),
                                i.getVariant().getProduct().getName(), i.getVariant().getSize(),
                                i.getVariant().getColor(), i.getQuantity()))
                        .toList()));

        log.info("Order {} placed by user {}: subtotal {}, discount {}, total {}",
                saved.getId(), userId, subtotal,
                discount.isPresent() ? discount.discount().getName() + " -" + discountAmount : "none",
                saved.getTotalAmount());
        return toSummary(saved, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummary> getOrders(Integer userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }
        return orderRepository.findDetailedByUserId(userId).stream()
                .map(o -> toSummary(o, userId))
                .toList();
    }

    private OrderSummary toSummary(CustomerOrder order, Integer userId) {
        List<OrderLineView> lines = order.getItems().stream()
                .map(i -> {
                    ProductVariant v = i.getVariant();
                    return new OrderLineView(v.getId(), v.getProduct().getName(), v.getSize(), v.getColor(),
                            i.getUnitPrice(), i.getQuantity(),
                            i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())));
                })
                .sorted(Comparator.comparing(OrderLineView::productName)
                        .thenComparing(OrderLineView::size)
                        .thenComparing(OrderLineView::color))
                .toList();
        int itemCount = order.getItems().stream().mapToInt(OrderItem::getQuantity).sum();

        return new OrderSummary(order.getId(), userId, order.getOrderDate(), order.getStatus(), lines, itemCount,
                order.getSubtotal(),
                order.getDiscount() == null ? null : order.getDiscount().getName(),
                order.getDiscount() == null ? null : order.getDiscount().getCode(),
                order.getDiscountAmount(), order.getTotalAmount());
    }
}