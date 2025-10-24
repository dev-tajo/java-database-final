package com.project.code.Model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;


@Entity
@Table(name = "product", uniqueConstraints = @UniqueConstraint(columnNames = "sku"))
public class Product {

    // 1. Add 'id' field:
    //    - Type: private long
    //    - This field will be auto-incremented.
    //    - Use @Id to mark it as the primary key.
    //    - Use @GeneratedValue(strategy = GenerationType.IDENTITY) to auto-increment it.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 2. Add 'name' field:
    //    - Type: private String
    //    - This field cannot be empty, use the @NotNull annotation to enforce this rule.

    @NotBlank(message = "Name darf nicht leer sein")
    private String name;

    // 3. Add 'category' field:
    //    - Type: private String
    //    - This field cannot be empty, use the @NotNull annotation to enforce this rule.

    @NotNull(message = "Kategorie darf nicht null sein")
    private String category;

    // 4. Add 'price' field:
    //    - Type: private Double
    //    - This field cannot be empty, use the @NotNull annotation to enforce this rule.

    @Min(0)
    @NotNull(message = "Preis darf nicht null sein")
    private Double price;

    // 5. Add 'sku' field:
    //    - Type: private String
    //    - This field cannot be empty, must be unique, use the @NotNull annotation to enforce this rule.
    //    - Use the @Table annotation with uniqueConstraints to ensure the 'sku' column is unique.
    //    Example: @Table(name = "product", uniqueConstraints = @UniqueConstraint(columnNames = "sku"))

    @NotEmpty(message = "SKU darf nicht leer sein")
    private String sku;

    // 6. Add relationships:
    //    - **Inventory**: A product can have multiple inventory entries.
    //    - Use @OneToMany(mappedBy = "product") to reflect the one-to-many relationship with Inventory.
    //    - Use @JsonManagedReference("inventory-product") to manage bidirectional relationships and avoid circular references.

    @OneToMany(mappedBy = "product", fetch = FetchType.EAGER)
    @JsonManagedReference("inventory-product")
    private List<Inventory> inventory;

    // Getter und Setter

    // Konstruktoren
    public Product() {
    }

    public Product(String name, String category, Double price, String sku) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.sku = sku;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public List<Inventory> getInventory() {
        return inventory;
    }

    public void setInventory(List<Inventory> inventory) {
        this.inventory = inventory;
    }

    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", price=" + price +
                ", sku='" + sku + '\'' +
                '}';
    }
}
