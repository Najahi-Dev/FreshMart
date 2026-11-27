package com.freshmart.service;

import com.freshmart.exception.DuplicateEntityException;
import com.freshmart.exception.EntityNotFoundException;
import com.freshmart.model.Customer;
import com.freshmart.util.InputValidator;

import java.util.HashMap;
import java.util.Map;

/**
 * Customer registration, login (by NIC, Assumption 9) and account updates.
 */
public class CustomerService {

    // HashMap keyed by NIC: login is one O(1) lookup, and the map makes
    // duplicate NICs easy to reject (NIC must be unique).
    private final Map<String, Customer> customers = new HashMap<>();

    public Customer register(String nic, String fullName, String contactNumber, String deliveryAddress, String email) {
        Customer customer = new Customer(nic, fullName, contactNumber, deliveryAddress, email);
        if (customers.containsKey(customer.getNic())) {
            throw new DuplicateEntityException("A customer with NIC " + customer.getNic() + " is already registered.");
        }
        customers.put(customer.getNic(), customer);
        return customer;
    }

    public boolean isRegistered(String nic) {
        return customers.containsKey(InputValidator.validateNic(nic));
    }

    public Customer login(String nic) {
        Customer customer = customers.get(InputValidator.validateNic(nic));
        if (customer == null) {
            throw new EntityNotFoundException("No customer is registered with NIC " + nic.trim().toUpperCase() + ".");
        }
        return customer;
    }

    /** Updates every editable field. All values are checked first, so nothing changes if one is invalid. */
    public void updateAccount(Customer customer, String fullName, String contactNumber, String deliveryAddress, String email) {
        InputValidator.requireText(fullName, "Full name");
        InputValidator.validatePhone(contactNumber);
        InputValidator.requireText(deliveryAddress, "Delivery address");
        InputValidator.validateEmail(email);

        customer.setFullName(fullName);
        customer.setContactNumber(contactNumber);
        customer.setDeliveryAddress(deliveryAddress);
        customer.setEmail(email);
    }
}
