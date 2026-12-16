package com.example.Invoicely.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
class InvoiceItemTest {
    @Test
    void calculateLineTotal_shouldMultiplyQunatityAndPrice(){
        //Arrange
        InvoiceItem item= new InvoiceItem();
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("500.00"));

        //Act
        item.calculateLineTotal();

        //Assert
        assertEquals(new BigDecimal("1000.00"),item.getLineTotal());
    }

}