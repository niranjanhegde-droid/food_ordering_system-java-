package com.foodapp.util;

import com.foodapp.model.Order;
import com.foodapp.model.OrderItem;

import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;

/** Builds a nicely formatted receipt/bill for an order (for on-screen display and file export). */
public class ReceiptGenerator {

    private static final String LINE = "------------------------------------------------------";

    public static String generate(Order order, String customerName) {
        StringBuilder sb = new StringBuilder();
        sb.append("                 FOODEXPRESS - ORDER RECEIPT\n");
        sb.append(LINE).append("\n");
        sb.append(String.format("Order ID       : #%d%n", order.getOrderId()));
        if (order.getOrderDate() != null) {
            sb.append(String.format("Date           : %s%n",
                    new SimpleDateFormat("dd MMM yyyy, hh:mm a").format(order.getOrderDate())));
        }
        sb.append(String.format("Customer       : %s%n", customerName));
        sb.append(String.format("Restaurant     : %s%n", order.getRestaurantName()));
        sb.append(String.format("Delivery to    : %s%n", order.getDeliveryAddress()));
        sb.append(LINE).append("\n");
        sb.append(String.format("%-30s %5s %10s%n", "Item", "Qty", "Amount"));
        sb.append(LINE).append("\n");
        for (OrderItem item : order.getItems()) {
            sb.append(String.format("%-30s %5d %10.2f%n",
                    truncate(item.getItemName(), 30), item.getQuantity(), item.getLineTotal()));
        }
        sb.append(LINE).append("\n");
        sb.append(String.format("%-36s %10.2f%n", "Subtotal", order.getSubtotal()));
        sb.append(String.format("%-36s %10.2f%n", "Tax (5%)", order.getTax()));
        sb.append(String.format("%-36s %10.2f%n", "Delivery Fee", order.getDeliveryFee()));
        sb.append(LINE).append("\n");
        sb.append(String.format("%-36s %10.2f%n", "TOTAL PAID", order.getTotalAmount()));
        sb.append(LINE).append("\n");
        sb.append(String.format("Payment Method : %s%n", order.getPaymentMethod()));
        sb.append(String.format("Transaction ID : %s%n", order.getTransactionId()));
        sb.append(String.format("Payment Status : %s%n", order.getPaymentStatus()));
        sb.append(LINE).append("\n");
        sb.append("        Thank you for ordering with FoodExpress!\n");
        sb.append("            Track your order status anytime.\n");
        return sb.toString();
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }

    public static void saveToFile(String receiptText, String filePath) throws IOException {
        try (FileWriter fw = new FileWriter(filePath)) {
            fw.write(receiptText);
        }
    }
}
