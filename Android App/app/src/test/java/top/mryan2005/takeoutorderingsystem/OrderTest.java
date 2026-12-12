package top.mryan2005.takeoutorderingsystem;

import com.google.gson.Gson;
import org.junit.Test;
import top.mryan2005.takeoutorderingsystem.Mods.Order;
import top.mryan2005.takeoutorderingsystem.Mods.ApiClient;

import static org.junit.Assert.*;

public class OrderTest {
    @Test
    public void countQuantitiesAndReadSnapshot() {
        Order order = new Gson().fromJson("""
                {"id":4,"status":"pending","isPaid":true,"orderItems":[
                 {"productId":1,"productName":"Tea","quantity":3,"purchasePrice":2.5},
                 {"productId":1,"productType":"combo","quantity":2}]}
                """, Order.class);
        assertEquals(5, order.getItemCount());
        assertEquals("Tea", order.getOrderItems().get(0).getName());
        assertEquals(2.5, order.getOrderItems().get(0).getPrice(), 0.001);
        assertFalse(order.canPay());
        assertEquals("待接单", order.getStatusLabel());
    }

    @Test
    public void catalogAndReceiptUseTheSameImageAddress() {
        String resolved = ApiClient.BASE_URL + "uploads/tea.png";
        assertEquals(resolved, ApiClient.imageUrl("tea.png"));
        assertEquals(resolved, ApiClient.imageUrl("/uploads/tea.png"));
        assertEquals(resolved, ApiClient.imageUrl("http://127.0.0.1:8081/uploads/tea.png"));
        assertEquals("https://example.org/img.png", ApiClient.imageUrl("https://example.org/img.png"));
    }

    @Test
    public void closedOrdersCannotBePaid() {
        Order order = new Order();
        order.setStatus("pending");
        assertTrue(order.canPay());
        order.setStatus("cancelled");
        assertFalse(order.canPay());
    }
}
