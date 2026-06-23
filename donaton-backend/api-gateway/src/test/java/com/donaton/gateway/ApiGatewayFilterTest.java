package com.donaton.gateway;

import com.donaton.gateway.config.JwtUtil;
import com.donaton.gateway.filter.AuthenticationFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para el API Gateway.
 * Verifica la lógica de validación JWT y el filtro de autenticación.
 */
@SpringBootTest
public class ApiGatewayFilterTest {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationFilter authenticationFilter;

    private String validToken;

    @BeforeEach
    void setUp() {
        validToken = jwtUtil.generateToken("testuser");
    }

    @Test
    void testGenerateToken_ShouldReturnNonNull() {
        String token = jwtUtil.generateToken("amaro");
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testValidateToken_WithValidToken_ShouldReturnTrue() {
        assertTrue(jwtUtil.validateToken(validToken));
    }

    @Test
    void testValidateToken_WithInvalidToken_ShouldReturnFalse() {
        assertFalse(jwtUtil.validateToken("token.invalido.xyz"));
    }

    @Test
    void testGetUsername_ShouldReturnCorrectUsername() {
        String token = jwtUtil.generateToken("amaro392");
        assertEquals("amaro392", jwtUtil.getUsername(token));
    }

    @Test
    void testFilterOrder_ShouldBeNegativeOne() {
        assertEquals(-1, authenticationFilter.getOrder());
    }

    @Test
    void testValidateToken_WithEmptyString_ShouldReturnFalse() {
        assertFalse(jwtUtil.validateToken(""));
    }

    @Test
    void testValidateToken_WithNullLikeString_ShouldReturnFalse() {
        assertFalse(jwtUtil.validateToken("null"));
    }
}
