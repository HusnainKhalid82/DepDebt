package com.bookstore.model;

import java.math.BigDecimal;

/**
 * Represents a book (product) available in the bookstore catalogue.
 */
public class Product {

    private int productId;
    private String title;
    private String author;
    private String isbn;
    private String category;     // e.g. "Fiction", "Science", "Technology"
    private BigDecimal price;
    private int stockQuantity;
    private boolean available;

    public Product() {}

    public Product(int productId, String title, String author,
                   String isbn, String category, BigDecimal price, int stock) {
        this.productId     = productId;
        this.title         = title;
        this.author        = author;
        this.isbn          = isbn;
        this.category      = category;
        this.price         = price;
        this.stockQuantity = stock;
        this.available     = stock > 0;
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────

    public int getProductId()               { return productId; }
    public void setProductId(int id)        { this.productId = id; }

    public String getTitle()                { return title; }
    public void setTitle(String t)          { this.title = t; }

    public String getAuthor()               { return author; }
    public void setAuthor(String a)         { this.author = a; }

    public String getIsbn()                 { return isbn; }
    public void setIsbn(String isbn)        { this.isbn = isbn; }

    public String getCategory()             { return category; }
    public void setCategory(String c)       { this.category = c; }

    public BigDecimal getPrice()            { return price; }
    public void setPrice(BigDecimal p)      { this.price = p; }

    public int getStockQuantity()           { return stockQuantity; }
    public void setStockQuantity(int qty)   { this.stockQuantity = qty; }

    public boolean isAvailable()            { return available; }
    public void setAvailable(boolean a)     { this.available = a; }

    @Override
    public String toString() {
        return "Product{id=" + productId + ", title='" + title +
               "', author='" + author + "', price=" + price + "}";
    }
}
