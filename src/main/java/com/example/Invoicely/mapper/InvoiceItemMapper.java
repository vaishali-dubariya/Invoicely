package com.example.Invoicely.mapper;

import com.example.Invoicely.DTO.InvoiceItemRequestDTO;
import com.example.Invoicely.DTO.InvoiceItemResponseDTO;
import com.example.Invoicely.model.InvoiceItem;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InvoiceItemMapper {
    InvoiceItem toEntity(InvoiceItemRequestDTO dto);
    InvoiceItemResponseDTO toResponse(InvoiceItem invoiceItem);
}
