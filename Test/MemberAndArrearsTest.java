import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class MemberAndArrearsTest {

    @Test
    void testNewMemberIsUnpaidAndHasArrearsEqualToFee() {
        ActiveMember adult = new ActiveMember(
                "Sofie Jensen",
                201,
                LocalDate.of(2000, 1, 10),
                "Strandvej 5",
                "22334455",
                "sofie@example.com",
                LocalDate.of(2026, 1, 1)
        );

        assertFalse(adult.isPaid());
        assertEquals(1600.0, adult.getArrears(LocalDate.of(2026, 12, 1)));
    }

    @Test
    void testPaidMemberHasZeroArrears() {
        PassiveMember passive = new PassiveMember(
                "Lars Holm",
                202,
                LocalDate.of(1985, 4, 20),
                "Bredgade 10",
                "33445566",
                "lars@example.com",
                LocalDate.of(2026, 1, 1)
        );

        passive.setPaid(true);

        assertTrue(passive.isPaid());
        assertEquals(0.0, passive.getArrears(LocalDate.of(2026, 12, 1)));
    }

    @Test
    void testCompetitiveSwimmerDisciplines() {
        CompetitiveSwimmer swimmer = new CompetitiveSwimmer(
                "Mikkel Dal",
                203,
                LocalDate.of(2011, 7, 15),
                "Søvej 8",
                "44556677",
                "mikkel@example.com",
                LocalDate.of(2026, 2, 1)
        );

        swimmer.addDiscipline("Crawl");
        swimmer.addDiscipline("Butterfly");

        assertEquals("COMPETITIVE", swimmer.getMembershipType());
        assertEquals(2, swimmer.getDisciplines().size());
        assertTrue(swimmer.getDisciplines().contains("Crawl"));
        assertTrue(swimmer.getDisciplines().contains("Butterfly"));
    }
}