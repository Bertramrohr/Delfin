
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MemberCalculatefeeTest {

    @Test
    void testCalculateTotalFeeForDifferentMemberTypes() {

        // Arrange
        Club club = new Club();

        ActiveMember activeMember = new ActiveMember(
                "Rasmus Hansen",
                101,
                LocalDate.of(2001, 2, 15),
                "Albertslund",
                "53648391",
                "rasmus@gmail.com",
                LocalDate.now()
        );

        PassiveMember passiveMember = new PassiveMember(
                "Peter Nielsen",
                102,
                LocalDate.of(1996, 3, 20),
                "Roskilde",
                "87654321",
                "peter@gmail.com",
                LocalDate.now()
        );

        CompetitiveSwimmer competitiveSwimmer = new CompetitiveSwimmer(
                "Emma Jensen",
                103,
                LocalDate.of(2012, 5, 10),
                "København",
                "12345678",
                "emma@gmail.com",
                LocalDate.now()
        );

        club.addMember(activeMember);
        club.addMember(passiveMember);
        club.addMember(competitiveSwimmer);

        MemberService memberService = new MemberService(club, null);

        // Act
        double totalFee = memberService.calculateTotalFee();

        // Assert
        assertEquals(3100.0, totalFee);
    }
}
