package org.example.cli;

import java.util.List;
import java.util.OptionalInt;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.service.OrderAdministration;

/** The manager's order screens: list all orders or filter them by status. */
public class OrderManagementCommands {

    private final ConsoleIO io;
    private final SessionState state;
    private final OrderAdministration orderService;

    public OrderManagementCommands(ConsoleIO io, SessionState state, OrderAdministration orderService) {
        this.io = io;
        this.state = state;
        this.orderService = orderService;
    }

    public void showMenu() {
        while (true) {
            int choice = io.chooseOption("مدیریت سفارش‌ها",
                    List.of("همه‌ی سفارش‌ها", "فقط سفارش‌های پرداخت‌شده (آماده‌سازی و ارسال)", "فقط سفارش‌های در انتظار پرداخت"),
                    "بازگشت");
            switch (choice) {
                case 1 -> io.attempt(() -> show(orderService.listAllOrders(state.get())));
                case 2 -> io.attempt(() -> show(orderService.filterOrdersByStatus(state.get(), OrderStatus.PAID)));
                case 3 -> io.attempt(() -> show(orderService.filterOrdersByStatus(state.get(), OrderStatus.PENDING_PAYMENT)));
                default -> {
                    return;
                }
            }
        }
    }

    private void show(List<Order> orders) {
        if (orders.isEmpty()) {
            io.println("سفارشی وجود ندارد.");
            return;
        }
        io.title("سفارش‌ها");
        for (int i = 0; i < orders.size(); i++) {
            io.println((i + 1) + ". " + ViewFormatter.orderLine(orders.get(i)));
        }
        OptionalInt index = io.chooseIndex("شماره‌ی سفارش برای دیدن جزئیات", orders.size());
        if (index.isPresent()) {
            io.title("جزئیات سفارش");
            io.println(ViewFormatter.orderDetails(orders.get(index.getAsInt())));
        }
    }
}
