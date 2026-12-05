package bankdesk.model;

import java.io.Serializable;

/** A bank customer (account holder). */
public class Customer implements Serializable {

    private int id;
    private String firstName;
    private String lastName;
    private String nationalId;
    private String phone;
    private String email;
    private String address;
    private String gender;
    private boolean kycVerified;   // "Know Your Customer" identity check done
    private String dateJoined;     // yyyy-MM-dd

    public Customer(int id, String firstName, String lastName, String nationalId, String phone,
                    String email, String address, String gender, boolean kycVerified, String dateJoined) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.nationalId = nationalId;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.gender = gender;
        this.kycVerified = kycVerified;
        this.dateJoined = dateJoined;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    // JComboBox and JList call toString() to display an item.
    @Override
    public String toString() {
        return "#" + id + "  " + getFullName();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getNationalId() { return nationalId; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public String getGender() { return gender; }
    public boolean isKycVerified() { return kycVerified; }
    public String getDateJoined() { return dateJoined; }
}
