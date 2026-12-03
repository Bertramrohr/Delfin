import java.time.LocalDate;
import java.time.Period;

public abstract class Member {

    private final String name;
    private final int memberID;
    private final LocalDate birthday;
    private final String address;
    private final String phoneNumber;
    private final String email;
    private final LocalDate signUpDate;

    private boolean paid;
    private Team team;

    public Member(String name, int memberID, LocalDate birthday,
                  String address, String phoneNumber,
                  String email, LocalDate signUpDate) {

        this.name = name;
        this.memberID = memberID;
        this.birthday = birthday;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.signUpDate = signUpDate;
        this.paid = false;
    }

    public int calculateAge(LocalDate date) {
        return Period.between(birthday, date).getYears();
    }

    public int calculateAge() {
        return calculateAge(LocalDate.now());
    }

    public abstract double calculateFee(int age);

    public double calculateFee() {
        return calculateFee(calculateAge());
    }

    public double getArrears() {
        return getArrears(LocalDate.now());
    }

    public double getArrears(LocalDate date) {
        if (paid) {
            return 0;
        }

        return calculateFee(calculateAge(date));
    }

    public abstract String getMembershipType();

    public String getName() {
        return name;
    }

    public int getMemberID() {
        return memberID;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public String getAddress() {
        return address;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getSignUpDate() {
        return signUpDate;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public Team getTeam() {
        return team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    @Override
    public String toString() {
        return String.format("""
                Navn: %s
                Medlemsnummer: %d
                Fødselsdato: %s
                Adresse: %s
                Telefon: %s
                Email: %s
                Oprettelsesdato: %s
                Medlemstype: %s
                Betalt: %s
                """,
                name, memberID, birthday, address,
                phoneNumber, email, signUpDate,
                getMembershipType(), paid ? "Ja" : "Nej");
    }
}