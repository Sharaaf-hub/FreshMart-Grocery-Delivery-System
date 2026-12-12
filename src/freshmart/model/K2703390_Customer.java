
package freshmart.model;

public class K2703390_Customer {

    // Attributes
    private String nic;
    private String fullName;
    private String contactNumber;
    private String deliveryAddress;
    private String email;

    // Constructor
    public K2703390_Customer(String nic, String fullName,
            String contactNumber, String deliveryAddress, String email) {

        this.nic = validateNIC(nic);
        this.fullName = validateFullName(fullName);
        this.contactNumber = validateContactNumber(contactNumber);
        this.deliveryAddress = validateDeliveryAddress(deliveryAddress);
        this.email = validateEmail(email);
    }
    // Validate NIC
    private String validateNIC(String nic) {

        if (nic == null || nic.trim().isEmpty()) {
            throw new IllegalArgumentException("NIC is required.");
        }
        nic = nic.trim();

        // Accept old NIC format (9 digits followed by V/X)
        // or new NIC format (12 digits)
        if (!nic.matches("([0-9]{9}[VvXx]|[0-9]{12})")) {
            throw new IllegalArgumentException("Invalid NIC format.");
        }
        return nic;
    }
    // Validate full name
    private String validateFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        fullName = fullName.trim();
        // Allow letters, spaces, hyphens and apostrophes
        if (!fullName.matches("[\\p{L}]+([ '\\-][\\p{L}]+)*")) {
            throw new IllegalArgumentException("Full name must contain only letters.");
        }
        return fullName;
    }
    // Validate contact number
    private String validateContactNumber(String contactNumber) {

        if (contactNumber == null || contactNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Contact number is required.");
        }
        contactNumber = contactNumber.trim();
        // Accept Sri Lankan mobile numbers with 10 digits starting with 07
        if (!contactNumber.matches("07[0-9]{8}")) {
            throw new IllegalArgumentException(
                    "Invalid contact number. Use a 10-digit number starting with 07.");
        }
        return contactNumber;
    }
    // Validate delivery address
    private String validateDeliveryAddress(String deliveryAddress) {

        if (deliveryAddress == null || deliveryAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("Delivery address is required.");
        }
        return deliveryAddress.trim();
    }
    // Validate email
    private String validateEmail(String email) {

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }

        email = email.trim();
        // Check basic email format, including a domain extension
        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        return email;
    }
    // Getters
    public String getNic() {
        return nic;
    }

    public String getFullName() {
        return fullName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public String getEmail() {
        return email;
    }

    // Setters
    public void setFullName(String fullName) {
        this.fullName = validateFullName(fullName);
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = validateContactNumber(contactNumber);
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = validateDeliveryAddress(deliveryAddress);
    }

    public void setEmail(String email) {
        this.email = validateEmail(email);
    }

    // Display customer details
    public void displayCustomer() {
        System.out.println("NIC: " + nic);
        System.out.println("Full Name: " + fullName);
        System.out.println("Contact Number: " + contactNumber);
        System.out.println("Delivery Address: " + deliveryAddress);
        System.out.println("Email: " + email);
    }
}
