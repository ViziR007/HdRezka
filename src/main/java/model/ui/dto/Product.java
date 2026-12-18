package model.ui.dto;

import lombok.Value;

/** A product as a list card shows it: name and price text (e.g. "Rs. 500"). */
@Value
public class Product {
    String name;
    String price;
}
