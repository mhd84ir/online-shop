package org.example.cli;

import java.util.List;
import java.util.OptionalInt;
import org.example.cli.menu.Menu;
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
        new Menu(io, "مدیریت سفارش‌ها")
                .item("همه‌ی سفارش‌ها", () -> show(orderService.listAllOrders(state.get())))
                .item("فقط سفارش‌های پرداخت‌شده (آماده‌سازی و ارسال)",
                        () -> show(orderService.filterOrdersByStatus(state.get(), OrderStatus.PAID)))
                .item("فقط سفارش‌های در انتظار پرداخت",
                        () -> show(orderService.filterOrdersByStatus(state.get(), OrderStatus.PENDING_PAYMENT)))
                .loop();
    }

    private void show(List<Order> orders) {
        if (orders.isEmpty()) {
            io.println("سفارشی وجود ندارد.");
            return;
        }
        io.title("سفارش‌ها");
        for (int i = 0; i < orders.size(); i++) {
            io.println((i + 1) + ". " + OrderView.orderLine(orders.get(i)));
        }
        OptionalInt index = io.chooseIndex("شماره‌ی سفارش برای دیدن جزئیات", orders.size());
        if (index.isPresent()) {
            io.title("جزئیات سفارش");
            io.println(OrderView.orderDetails(orders.get(index.getAsInt())));
        }
    }
}
