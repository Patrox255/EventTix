package com.eventtix.user.auth;

import com.eventtix.user.RoleRepository;
import com.eventtix.user.UserRepository;
import com.eventtix.user.dtos.LoginUserRequest;
import com.eventtix.user.entities.Role;
import com.eventtix.user.entities.RoleEnum;
import com.eventtix.user.entities.User;
import jakarta.servlet.http.Cookie;
import jakarta.transaction.Transactional;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.jwt.accessToken.expiration=1",
        "spring.jwt.refreshToken.expiration=3600",
        "spring.jwt.secret=t/Z1oMndDIfUAsXUlVfFzMqDxrePLGlblCorVqc8H9E=",
        "spring.jwt.refreshToken.cookie=refresh_token",
        // Absolutely necessary when mocking db as it is not mandatory to recreate the whole database and only its bare
        // form defined by entities even though I utilize the database-first approach.
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
@ActiveProfiles("test")
public class AuthenticationFlowIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String TEST_USER_EMAIL = "test@example.com";
    private static final String TEST_USER_PASSWORD = "Password123!";
    private static final String TEST_USER_NAME = "testuser";
    private static final String TEST_USER_AGENT = "MockMvc-Test-Agent";

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role role = new Role();
        role.setName(RoleEnum.USER);
        roleRepository.save(role);

        User user = new User();
        user.setEmail(TEST_USER_EMAIL);
        user.setPassword(passwordEncoder.encode(TEST_USER_PASSWORD));
        user.setUsername(TEST_USER_NAME);
        user.setRole(role);
        userRepository.save(user);
    }

    // Successful login and approved access to a protected endpoint /me
    @Test
    void shouldLoginAndAccessMeEndpointSuccessfully() throws Exception {
        LoginUserRequest loginUserRequest =  new LoginUserRequest(TEST_USER_NAME, TEST_USER_PASSWORD);

        MvcResult loginResult = performLogin(loginUserRequest)
                .andExpect(status().isOk())
                .andExpect(cookie().exists("refresh_token"))
                .andReturn();

        String accessToken = loginResult.getResponse().getContentAsString();
        performGetMe(accessToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(TEST_USER_NAME));
    }

    private @NonNull ResultActions performLogin(LoginUserRequest loginUserRequest) throws Exception {
        return mockMvc.perform(post("/users/login")
                .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                .header("User-Agent", TEST_USER_AGENT)
                .content(objectMapper.writeValueAsString(loginUserRequest)));
    }

    // Check whether after access token expiration it is possible to retrieve a new one thanks to the refresh token
    @Test
    void shouldRefreshAccessTokenWhenItExpires() throws Exception {
        LoginUserRequest loginUserRequest = new LoginUserRequest(TEST_USER_NAME, TEST_USER_PASSWORD);

        MvcResult loginResult = performLogin(loginUserRequest)
            .andExpect(status().isOk())
            .andExpect(cookie().exists("refresh_token"))
            .andReturn();

        String accessToken = loginResult.getResponse().getContentAsString();
        Cookie refreshTokenCookie = loginResult.getResponse().getCookie("refresh_token");

        // Forcing access token to get outdated
        Thread.sleep(2000);

        performGetMe(accessToken)
                .andExpect(status().isUnauthorized());

        MvcResult refreshResult = performGetAccessTokenBasedOnRefreshToken(refreshTokenCookie)
                .andExpect(status().isOk())
                .andReturn();

        String newAccessToken = refreshResult.getResponse().getContentAsString();

        performGetMe(newAccessToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(TEST_USER_NAME));
    }

    private @NonNull ResultActions performGetAccessTokenBasedOnRefreshToken(Cookie refreshTokenCookie) throws Exception {
        return mockMvc.perform(post("/users/refresh-token")
                .cookie(refreshTokenCookie));
    }

    private @NonNull ResultActions performGetMe(String accessToken) throws Exception {
        return mockMvc.perform(get("/users/me")
                .header("Authorization", "Bearer " + accessToken));
    }

    // When refresh token gets obsolete it shouldn't be possible to utilize it in order to get a new access token
    @Test
    void shouldFailToRefreshWhenRefreshTokenIsRevoked() throws Exception {
        LoginUserRequest loginUserRequest = new LoginUserRequest(TEST_USER_NAME, TEST_USER_PASSWORD);

        MvcResult loginResult = performLogin(loginUserRequest)
                .andExpect(status().isOk())
                .andReturn();

        Cookie refreshTokenCookie = loginResult.getResponse().getCookie("refresh_token");
        User savedUser = userRepository.findUserByUsername(TEST_USER_NAME).get();

        refreshTokenRepository.updateRevokedByUserIdAndUserAgent(true, savedUser.getId(), TEST_USER_AGENT);

        performGetAccessTokenBasedOnRefreshToken(refreshTokenCookie)
                .andExpect(status().isUnauthorized());
    }
}
