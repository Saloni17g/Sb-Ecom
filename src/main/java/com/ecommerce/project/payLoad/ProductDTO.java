package com.ecommerce.project.payLoad;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private  Long productId;
    private String productName;
    private String image;
    private  String description;
    private double price;
    private Integer quantity;
    private double discount;
    private double specialPrice;
}
