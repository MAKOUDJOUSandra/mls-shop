package com.mlsshop.mls_shop_codefirst.service;

import com.mlsshop.mls_shop_codefirst.entity.Discount;
import com.mlsshop.mls_shop_codefirst.repository.DiscountRepository;
import com.mlsshop.mls_shop_codefirst.repository.DiscountUsageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DiscountServiceImpl implements DiscountService {

    private static final Logger log = LoggerFactory.getLogger(DiscountServiceImpl.class);

    private final DiscountRepository discountRepository;
    private final DiscountUsageRepository usageRepository;

    public DiscountServiceImpl(DiscountRepository discountRepository, DiscountUsageRepository usageRepository) {
        this.discountRepository = discountRepository;
        this.usageRepository = usageRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DiscountResult findBestDiscount(Integer userId, List<PricedLine> lines, String promoCode) {
        if (lines.isEmpty()) {
            return DiscountResult.none();
        }

        // Rules that are active and inside their dates
        List<Discount> valid = discountRepository.findValidAt(LocalDateTime.now());

        // Candidates: the automatic rules (no code) ...
        List<Discount> candidates = new ArrayList<>(
                valid.stream().filter(d -> d.getCode() == null).toList());

        // ... plus the rule of the promo code, if the customer typed one
        if (promoCode != null && !promoCode.isBlank()) {
            candidates.add(checkPromoCode(promoCode.trim(), userId, lines, valid));
        }
        log.debug("Discount candidates for user {}: {}", userId, candidates.stream().map(Discount::getName).toList());
        // The best candidate: the largest amount taken off
        DiscountResult best = DiscountResult.none();
        for (Discount discount : candidates) {
            if (limitReached(discount) || usedAlready(discount, userId)) {
                continue;
            }
            BigDecimal amount = DiscountCalculator.amountFor(discount, lines);
            if (amount.compareTo(best.amount()) > 0) {
                best = new DiscountResult(discount, amount);
            }
        }

        log.info("Best discount for user {}: {}", userId,
                best.isPresent() ? best.discount().getName() + " (" + best.amount() + ")" : "none");
        return best;
    }

    /** A promo code that is typed must be usable: otherwise the customer is told why. */
    private Discount checkPromoCode(String code, Integer userId, List<PricedLine> lines, List<Discount> valid) {
        Discount discount = discountRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new InvalidPromoCodeException("Unknown promo code: " + code));

        if (valid.stream().noneMatch(v -> v.getId().equals(discount.getId()))) {
            throw new InvalidPromoCodeException("This promo code is expired or not active");
        }
        if (limitReached(discount)) {
            throw new InvalidPromoCodeException("This promo code has reached its usage limit");
        }
        if (usedAlready(discount, userId)) {
            throw new InvalidPromoCodeException("You have already used this promo code");
        }
        if (DiscountCalculator.amountFor(discount, lines).signum() == 0) {
            throw new InvalidPromoCodeException("This promo code does not apply to your cart");
        }
        return discount;
    }

    /** Total number of uses of the rule is limited. */
    private boolean limitReached(Discount discount) {
        return discount.getUsageLimit() != null
                && usageRepository.countByDiscountId(discount.getId()) >= discount.getUsageLimit();
    }

    /** "One per customer" rule. */
    private boolean usedAlready(Discount discount, Integer userId) {
        return discount.isOnePerCustomer()
                && usageRepository.existsByDiscountIdAndUserId(discount.getId(), userId);
    }
}