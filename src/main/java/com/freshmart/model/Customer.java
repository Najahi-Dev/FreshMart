package com.freshmart.model;

import com.freshmart.util.InputValidator;

/**
 * A registered customer. The NIC is the unique key and cannot change.
 * Every setter validates its value, so a Customer object is never invalid.
 */
public class Customer {

    private final String nic;
    private String fullName;
    private String contactNumber;
    private String deliveryAddress;
    private String email;

    public Customer(String nic, String fullName, String contactNumber, String deliveryAddress, String email) {
        this.nic = InputValidator.validateNic(nic);
        setFullName(fullName);
        setContactNumber(contactNumber);
        setDeliveryAddress(deliveryAddress);
        setEmail(email);
    }

    public String getNic() {
        return nic;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = InputValidator.requireText(fullName, "Full name");
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = InputValidator.validatePhone(contactNumber);
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = InputValidator.requireText(deliveryAddress, "Delivery address");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = InputValidator.validateEmail(email);
    }

    @Override
    public String toString() {
        return fullName + " (NIC: " + nic + ")";
    }
}
