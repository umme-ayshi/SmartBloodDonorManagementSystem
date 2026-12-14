package model;

public class Donor extends Person {
    private String donorId;
    private String bloodGroup;
    private String city;
    private int daysSinceDonation;

    public Donor(String donorId, String name,
                 String phone, String bloodGroup,
                 String city, int daysSinceDonation) {
        super(name, phone);
        this.donorId = donorId;
        this.bloodGroup = bloodGroup;
        this.city = city;
        this.daysSinceDonation = daysSinceDonation;
    }

    public String getDonorId() {
        return donorId;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public String getCity() {
        return city;
    }

    public int getDaysSinceDonation() {
        return daysSinceDonation;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setDaysSinceDonation(int daysSinceDonation) {
        this.daysSinceDonation = daysSinceDonation;
    }

    // A donor can donate again after 90 days
    public boolean isEligible() {
        return daysSinceDonation >= 90;
    }

    public String getStatus() {
        if (isEligible()) {
            return "Eligible";
        }
        return "Wait " + (90 - daysSinceDonation) + " days";
    }

    @Override
    public void displayDetails() {
        System.out.println("Donor ID: " + donorId);
        System.out.println("Name: " + getName());
        System.out.println("Phone: " + getPhone());
        System.out.println("Blood Group: " + bloodGroup);
        System.out.println("City: " + city);
        System.out.println("Days Since Donation: " + daysSinceDonation);
        System.out.println("Status: " + getStatus());
    }
}
