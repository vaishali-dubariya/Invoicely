package com.example.Invoicely.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

public class InvoiceTest {

    //helper: makes one item with its line total already calculated
    private InvoiceItem createItem(int quantity,String price){
        InvoiceItem item= new InvoiceItem();
        item.setQuantity(quantity);
        item.setUnitPrice(new BigDecimal(price));
        item.calculateLineTotal();
        return item;
    }

    @Test
    void recalculateTotals_withDiscountAndTax(){
        //Arrange: 2 x 500= 1000,1 x 500 =500 ,subTotal 1500
        Invoice invoice=Invoice.builder()
                .discount(new BigDecimal("100.00"))
                .taxRate(new BigDecimal("10.00"))
                .build();
        invoice.getItems().add(createItem(2,"500.00"));
        invoice.getItems().add(createItem(1,"500.00"));

        //Act
        invoice.recalculateTotals();

        //Assert :(1500-100)=1400, tax 10%=140 ,total 1540
        assertEquals(new BigDecimal("1500.00"),invoice.getSubtotal());
        assertEquals(new BigDecimal("1540.00"), invoice.getTotalAmount());
    }

    @Test
    void recalculateTotals_withoutTaxAndDiscount() {
        // Arrange: taxRate and discount are not set (null)
        Invoice invoice = Invoice.builder().build();
        invoice.getItems().add(createItem(3, "500.00"));

        // Act
        invoice.recalculateTotals();

        // Assert: total is same as subtotal
        assertEquals(new BigDecimal("1500.00"), invoice.getSubtotal());
        assertEquals(new BigDecimal("1500.00"), invoice.getTotalAmount());
    }

    @Test
    void recalculateTotals_whenDiscountMoreThanSubtotal_totalShouldBeZero() {
        // Arrange: subtotal 1000, discount 5000
        Invoice invoice = Invoice.builder()
                .discount(new BigDecimal("5000.00"))
                .taxRate(new BigDecimal("10.00"))
                .build();
        invoice.getItems().add(createItem(2, "500.00"));

        // Act
        invoice.recalculateTotals();

        // Assert: total should never go negative
        assertEquals(new BigDecimal("0.00"), invoice.getTotalAmount());
    }
}

