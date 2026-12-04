package org.example.cli;

import java.util.List;
import java.util.OptionalInt;
import org.example.model.Address;
import org.example.model.CardInfo;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.service.AddressService;
import org.example.service.OrderService;
import org.example.service.PaymentService;

/** Screens for checkout, payment and the customer's order history. */
public class OrderCommands {

    private final ConsoleIO io;
    private final SessionState state;
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final AddressService addressService;
    private final AddressCommands addressCommands;

    public OrderCommands(ConsoleIO io, SessionState state, OrderService orderService, PaymentService paymentService,
                         AddressService addressService, AddressCommands addressCommands) {
        this.io = io;
        this.state = state;
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.addressService = addressService;
        this.addressCommands = addressCommands;
    }

    /** Creates an order from the cart and walks the customer on to the address and payment steps. */
    public void checkout() {
        Order order = orderService.startCheckout(state.get());
        io.success("سفارش با وضعیت «در انتظار پرداخت» ثبت شد (شماره‌ی سفارش: " + ViewFormatter.shortId(order.getId()) + ").");
        continueOrder(order);
    }

    public void showOrders() {
        List<Order> orders = orderService.listMyOrders(state.get());
        if (orders.isEmpty()) {
            io.println("هنوز سفارشی ثبت نکرده‌اید.");
            return;
        }
        io.title("سفارش‌های من");
        for (int i = 0; i < orders.size(); i++) {
            io.println((i + 1) + ". " + ViewFormatter.orderLine(orders.get(i)));
        }
        OptionalInt index = io.chooseIndex("شماره‌ی سفارش برای دیدن جزئیات", orders.size());
        if (index.isPresent()) {
            showOrderDetails(orders.get(index.getAsInt()).getId());
        }
    }

    private void showOrderDetails(String orderId) {
        Order order = orderService.viewMyOrder(state.get(), orderId);
        io.title("جزئیات سفارش");
        io.println(ViewFormatter.orderDetails(order));
        if (!order.isPaid() && io.confirm("می‌خواهید خرید این سفارش را ادامه دهید (آدرس و پرداخت)؟")) {
            continueOrder(order);
        }
    }

    private void continueOrder(Order order) {
        if (order.getShippingAddress().isEmpty() && !chooseShippingAddress(order)) {
            io.println("سفارش در وضعیت «در انتظار پرداخت» باقی ماند؛ از «سفارش‌های من» می‌توانید ادامه دهید.");
            return;
        }
        io.title("مبلغ نهایی");
        io.println("مبلغ قابل پرداخت (محاسبه‌شده توسط سیستم): "
                + ViewFormatter.money(orderService.viewFinalAmount(state.get(), order.getId())));
        if (io.confirm("مبلغ نهایی را می‌پذیرید و پرداخت را آغاز می‌کنید؟")) {
            pay(order);
        } else {
            io.println("سفارش در وضعیت «در انتظار پرداخت» باقی ماند.");
        }
    }

    private boolean chooseShippingAddress(Order order) {
        List<Address> addresses = addressService.listAddresses(state.get());
        if (addresses.isEmpty()) {
            io.println("هنوز آدرسی ثبت نکرده‌اید؛ ابتدا یک آدرس اضافه کنید.");
            addressCommands.addAddress();
            addresses = addressService.listAddresses(state.get());
        }
        io.title("انتخاب آدرس ارسال");
        for (int i = 0; i < addresses.size(); i++) {
            io.println((i + 1) + ". " + ViewFormatter.address(addresses.get(i)));
        }
        OptionalInt index = io.chooseIndex("شماره‌ی آدرس ارسال", addresses.size());
        if (index.isEmpty()) {
            return false;
        }
        orderService.selectShippingAddress(state.get(), order.getId(), addresses.get(index.getAsInt()).getId());
        io.success("آدرس ارسال برای سفارش ثبت شد.");
        return true;
    }

    private void pay(Order order) {
        boolean retry;
        do {
            retry = false;
            Payment payment = paymentService.initiatePayment(state.get(), order.getId());
            io.title("درگاه پرداخت بانکی");
            io.println("مبلغ: " + ViewFormatter.money(payment.getAmount()) + " | شناسه‌ی تراکنش: " + payment.getTransactionId());
            io.println("(شبیه‌سازی درگاه: کارتی که به 0000 ختم شود موجودی ناکافی دارد، "
                    + "به 9999 ختم شود مبلغ نامطابق ثبت می‌کند، بقیه‌ی کارت‌ها موفق‌اند.)");
            CardInfo card = CardInfo.of(io.readLine("شماره کارت ۱۶ رقمی"));
            Payment result = paymentService.payWithCard(state.get(), order.getId(), card);
            if (result.isSuccessful()) {
                io.success("پرداخت با موفقیت انجام شد.");
                io.println(ViewFormatter.paymentReceipt(orderService.viewMyOrder(state.get(), order.getId()), result));
            } else {
                io.error("پرداخت ناموفق بود: " + result.getFailureReason());
                io.println("وضعیت پرداخت: ناموفق؛ سفارش هنوز پرداخت نشده و قابل پرداخت مجدد است.");
                retry = io.confirm("می‌خواهید دوباره پرداخت کنید؟");
            }
        } while (retry);
    }
}
