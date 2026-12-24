package mn.fitness.fitnessbackend.member;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MemberProfileAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MemberService memberService;

    @Test
    void userCanReadOwnSafeProfile() throws Exception {
        when(memberService.getMyProfile("user@example.com"))
                .thenReturn(profile("user-id", "USER"));

        mockMvc.perform(get("/api/members/me")
                        .with(user("user@example.com").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("user-id"))
                .andExpect(jsonPath("$.email").value("user@example.com"))
                .andExpect(jsonPath("$.phone").value("+976 9911-2233"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.token").doesNotExist());

        verify(memberService).getMyProfile("user@example.com");
    }

    @Test
    void userCanUpdateOwnNameAndPhone() throws Exception {
        when(memberService.updateMyProfile(
                "user@example.com",
                new MemberProfileRequest("Updated Name", "+976 9911-2233")))
                .thenReturn(new MemberProfileResponse(
                        "user-id",
                        "Updated Name",
                        "+976 9911-2233",
                        "user@example.com",
                        "USER",
                        LocalDate.of(2026, 1, 1)));

        mockMvc.perform(put("/api/members/me")
                        .with(user("user@example.com").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Updated Name",
                                  "phone": "+976 9911-2233"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.token").doesNotExist());

        verify(memberService).updateMyProfile(
                "user@example.com",
                new MemberProfileRequest("Updated Name", "+976 9911-2233"));
    }

    @Test
    void userCannotReadAllMembers() throws Exception {
        mockMvc.perform(get("/api/members")
                        .with(user("user@example.com").roles("USER")))
                .andExpect(status().isForbidden());
    }

    private MemberProfileResponse profile(String id, String role) {
        return new MemberProfileResponse(
                id,
                "Member Name",
                "+976 9911-2233",
                "user@example.com",
                role,
                LocalDate.of(2026, 1, 1));
    }
}
