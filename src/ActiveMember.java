import java.time.LocalDate;

public class ActiveMember extends Member {

    public ActiveMember(String name, int memberID, LocalDate birthday,
                        String address, String phoneNumber,
                        String email, LocalDate signUpDate) {
        super(name, memberID, birthday, address, phoneNumber, email, signUpDate);
    }

    @Override
    public double calculateFee(int age) {

        if (age < 18) {
            return 1000;
        }
        if (age >= 60) {
            return 1200;
        }
        return 1600;
    }

    @Override
    public String getMembershipType() {
        return "ACTIVE";
    }
}