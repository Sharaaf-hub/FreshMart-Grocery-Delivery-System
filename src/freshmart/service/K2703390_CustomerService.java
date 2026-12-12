
package freshmart.service;

import java.util.ArrayList;
import java.util.List;

import freshmart.model.K2703390_Customer;

public class K2703390_CustomerService {

    // Store registered customers
    private List<K2703390_Customer> customers = new ArrayList<>();

    // Register a new customer
    public void registerCustomer(K2703390_Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be empty.");
        }

        if (findCustomer(customer.getNic()) != null) {
            throw new IllegalArgumentException("Customer with this NIC already exists.");
        }

        customers.add(customer);

        System.out.println("Customer registered successfully.");
    }

    // Find customer using NIC
    public K2703390_Customer findCustomer(String nic) {

        if (nic == null || nic.trim().isEmpty()) {
            return null;
        }

        for (K2703390_Customer customer : customers) {

            if (customer.getNic().equalsIgnoreCase(nic.trim())) {
                return customer;
            }
        }

        return null;
    }

    // Update customer account details
    public void updateCustomer(String nic, String fullName,
            String contactNumber, String deliveryAddress, String email) {

        K2703390_Customer customer = findCustomer(nic);

        if (customer == null) {
            throw new IllegalArgumentException("Customer not found.");
        }

        // Validate all details before updating
        K2703390_Customer validatedCustomer = new K2703390_Customer(
                customer.getNic(),
                fullName,
                contactNumber,
                deliveryAddress,
                email
        );

        // Update customer details after successful validation
        customer.setFullName(validatedCustomer.getFullName());
        customer.setContactNumber(validatedCustomer.getContactNumber());
        customer.setDeliveryAddress(validatedCustomer.getDeliveryAddress());
        customer.setEmail(validatedCustomer.getEmail());

        System.out.println("Customer account updated successfully.");
    }

    // Display a customer's details
    public void viewCustomer(String nic) {

        K2703390_Customer customer = findCustomer(nic);

        if (customer == null) {
            throw new IllegalArgumentException("Customer not found.");
        }

        customer.displayCustomer();
    }

    // Display all registered customers
    public void viewAllCustomers() {

        if (customers.isEmpty()) {
            System.out.println("No customers registered.");
            return;
        }

        for (K2703390_Customer customer : customers) {
            customer.displayCustomer();
            System.out.println("--------------------------");
        }
    }
}
