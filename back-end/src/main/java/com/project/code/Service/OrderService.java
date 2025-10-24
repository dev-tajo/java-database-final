package com.project.code.Service;

import com.project.code.Model.*;
import com.project.code.Repo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private OrderDetailsRepository orderDetailsRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    // 1. **saveOrder Method**:
    //    - Processes a customer's order, including saving the order details and associated items.
    //    - Parameters: `PlaceOrderRequestDTO placeOrderRequest` (Request data for placing an order)
    //    - Return Type: `void` (This method doesn't return anything, it just processes the order)

    public void saveOrder(PlaceOrderRequestDTO placeOrderRequest) {

        // 2. **Retrieve or Create the Customer**:
        //    - Check if the customer exists by their email using `findByEmail`.
        //    - If the customer exists, use the existing customer; otherwise, create and save a new customer using `customerRepository.save()`.

        // Kunde abrufen oder erstellen
        Customer existingCustomer = customerRepository.findByEmail(placeOrderRequest.getCustomerEmail());
        Customer customer = new Customer();

        if (existingCustomer == null) {
            customer.setName(placeOrderRequest.getCustomerName());
            customer.setEmail(placeOrderRequest.getCustomerEmail());
            customer.setPhone(placeOrderRequest.getCustomerPhone());
            customer = customerRepository.save(customer);
        } else {
            customer = existingCustomer;
        }

        // 3. **Retrieve the Store**:
        //    - Fetch the store by ID from `storeRepository`.
        //    - If the store doesn't exist, throw an exception. Use `storeRepository.findById()`.

        // Geschäft abrufen
        Store store = storeRepository.findById(placeOrderRequest.getStoreId())
                .orElseThrow(() -> new RuntimeException("Geschäft nicht gefunden"));

        // 4. **Create OrderDetails**:
        //    - Create a new `OrderDetails` object and set customer, store, total price, and the current timestamp.
        //    - Set the order date using `java.time.LocalDateTime.now()` and save the order with `orderDetailsRepository.save()`.

        // Bestelldetails erstellen
        OrderDetails orderDetails = new OrderDetails();
        orderDetails.setCustomer(customer);
        orderDetails.setStore(store);
        orderDetails.setTotalPrice(placeOrderRequest.getTotalPrice());
        orderDetails.setDate(java.time.LocalDateTime.now()); // Aktuelles Datum und Uhrzeit verwenden

        orderDetails = orderDetailsRepository.save(orderDetails);

        // 5. **Create and Save OrderItems**:
        //    - For each product purchased, find the corresponding inventory, update stock levels, and save the changes using `inventoryRepository.save()`.
        //    - Create and save `OrderItem` for each product and associate it with the `OrderDetails` using `orderItemRepository.save()`.

        // Bestellpositionen (gekaufte Produkte) erstellen und speichern
        List<PurchaseProductDTO> purchaseProducts = placeOrderRequest.getPurchaseProduct();
        for (PurchaseProductDTO productDTO : purchaseProducts) {
            OrderItem orderItem = new OrderItem();

            Inventory inventory = inventoryRepository.findByProductIdAndStoreId(productDTO.getId(), placeOrderRequest.getStoreId());

            inventory.setStockLevel(inventory.getStockLevel() - productDTO.getQuantity());
            inventoryRepository.save(inventory);

            orderItem.setOrder(orderDetails); // Verknüpfung der Bestellung mit der Bestellposition

            orderItem.setProduct(productRepository.findByid(productDTO.getId()));

            orderItem.setQuantity(productDTO.getQuantity());
            orderItem.setPrice(productDTO.getPrice() * productDTO.getQuantity());

            orderItemRepository.save(orderItem); // Bestellposition speichern
        }
    }
}
