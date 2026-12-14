package service;

import java.util.ArrayList;
import model.Donor;

public class DonorService {
    private ArrayList<Donor> donors = new ArrayList<>();

    public boolean addDonor(Donor donor) {
        if (searchDonor(donor.getDonorId()) != null) {
            return false;
        }
        donors.add(donor);
        return true;
    }

    public ArrayList<Donor> getAllDonors() {
        return donors;
    }

    public Donor searchDonor(String id) {
        for (Donor d : donors) {
            if (d.getDonorId().equalsIgnoreCase(id)) {
                return d;
            }
        }
        return null;
    }

    public boolean updateDonor(String id, String name,
                               String phone, String bloodGroup,
                               String city, int days) {
        Donor d = searchDonor(id);
        if (d != null) {
            d.setName(name);
            d.setPhone(phone);
            d.setBloodGroup(bloodGroup);
            d.setCity(city);
            d.setDaysSinceDonation(days);
            return true;
        }
        return false;
    }

    public boolean deleteDonor(String id) {
        Donor d = searchDonor(id);
        if (d != null) {
            donors.remove(d);
            return true;
        }
        return false;
    }

    // Can this donor's blood be given to this patient?
    public boolean canDonate(String donor, String patient) {
        if (donor.equals("O-")) return true;
        if (donor.equals(patient)) return true;
        if (donor.equals("O+")) return patient.endsWith("+");
        if (donor.equals("A+")) return patient.equals("AB+");
        if (donor.equals("B+")) return patient.equals("AB+");
        if (donor.equals("A-")) return patient.startsWith("A");
        if (donor.equals("B-")) {
            return patient.startsWith("B") || patient.startsWith("AB");
        }
        if (donor.equals("AB-")) return patient.startsWith("AB");
        return false;
    }

    // Find eligible donors who match the patient's blood group
    public ArrayList<Donor> findCompatibleDonors(String patientGroup) {
        ArrayList<Donor> result = new ArrayList<>();
        for (Donor d : donors) {
            if (d.isEligible()
                    && canDonate(d.getBloodGroup(), patientGroup)) {
                result.add(d);
            }
        }
        return result;
    }
}
