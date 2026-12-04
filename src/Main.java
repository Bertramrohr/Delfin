import java.io.IOException;
import java.util.List;

void main() {
        MemberRepository memberRepository =
                new MemberRepository("memberInfo.csv");

        ResultRepository resultRepository =
                new ResultRepository("swimmingResults.csv");

        Club club = new Club();

        try {
                List<Member> members =
                        memberRepository.loadAll(club.getTeams());

                club.getMembers().addAll(members);

                List<Result> results = resultRepository.loadAll();
                club.getResults().addAll(results);

        } catch (IOException e) {
                IO.println("Kunne ikke indlæse klubbens data: " + e.getMessage());
                return;
        }

        MemberService memberService =
                new MemberService(club, memberRepository);

        ResultService resultService =
                new ResultService(club, resultRepository);

        UI ui = new UI(club, memberService, resultService);
        ui.run();
}
