package com.bookstore.service;

import com.bookstore.model.Order;
import com.bookstore.model.User;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * ReportService — generates sales reports and business analytics.
 *
 * Fan-in  (Ca) : OrderService = 1
 * Fan-out (Ce) : UserService  = 1
 * Instability  : 1 / (1 + 1) = 0.50  →  Moderately Stable
 */
public class ReportService {

    private final UserService userService;

    public ReportService(UserService userService) {
        this.userService = userService;
    }

    // ── Sales Reports ──────────────────────────────────────────────────────────

    public Map<String, Object> generateSalesSummary(List<Order> orders) {
        Map<String, Object> summary = new HashMap<>();

        BigDecimal totalRevenue = BigDecimal.ZERO;
        int deliveredCount = 0;
        int cancelledCount = 0;

        for (Order order : orders) {
            if (order.getTotalAmount() != null)
                totalRevenue = totalRevenue.add(order.getTotalAmount());
            if (order.getStatus() == Order.Status.DELIVERED) deliveredCount++;
            if (order.getStatus() == Order.Status.CANCELLED)  cancelledCount++;
        }

        summary.put("totalOrders",    orders.size());
        summary.put("totalRevenue",   totalRevenue);
        summary.put("deliveredOrders", deliveredCount);
        summary.put("cancelledOrders", cancelledCount);
        summary.put("generatedAt",    new Date());
        return summary;
    }

    public Map<Integer, BigDecimal> revenuePerUser(List<Order> orders) {
        Map<Integer, BigDecimal> result = new HashMap<>();
        for (Order order : orders) {
            result.merge(order.getUserId(),
                         order.getTotalAmount() == null ? BigDecimal.ZERO
                                                        : order.getTotalAmount(),
                         BigDecimal::add);
        }
        return result;
    }

    public List<Order> getTopRevenueOrders(List<Order> orders, int topN) {
        return orders.stream()
                .filter(o -> o.getTotalAmount() != null)
                .sorted((a, b) -> b.getTotalAmount().compareTo(a.getTotalAmount()))
                .limit(topN)
                .collect(Collectors.toList());
    }

    public Map<String, Long> orderStatusBreakdown(List<Order> orders) {
        Map<String, Long> breakdown = new HashMap<>();
        for (Order.Status s : Order.Status.values()) {
            long count = orders.stream()
                    .filter(o -> o.getStatus() == s)
                    .count();
            breakdown.put(s.name(), count);
        }
        return breakdown;
    }

    // ── User Activity ──────────────────────────────────────────────────────────

    public Map<String, Object> getUserActivityReport(int userId, List<Order> orders) {
        User user = userService.getUserById(userId);
        List<Order> userOrders = orders.stream()
                .filter(o -> o.getUserId() == userId)
                .collect(Collectors.toList());

        Map<String, Object> report = new HashMap<>();
        report.put("user",         user.getName());
        report.put("orderCount",   userOrders.size());
        report.put("totalSpent",   userOrders.stream()
                .map(o -> o.getTotalAmount() == null ? BigDecimal.ZERO : o.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        return report;
    }
}
