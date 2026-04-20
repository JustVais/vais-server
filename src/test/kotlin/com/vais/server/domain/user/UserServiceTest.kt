package com.vais.server.domain.user

import com.ninjasquad.springmockk.MockkBean
import com.vais.server.exception.NotFoundException
import io.mockk.every
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import kotlin.test.assertEquals

@SpringBootTest
@ActiveProfiles("test")
class UserServiceTest {

    @Autowired
    lateinit var userService: UserService

    @MockkBean
    lateinit var userRepository: UserRepository

    @Test
    fun `findByEmail returns user when found`() {
        val user = User(email = "test@example.com", password = "encoded")
        every { userRepository.findByEmail("test@example.com") } returns user

        val result = userService.findByEmail("test@example.com")

        assertEquals("test@example.com", result.email)
    }

    @Test
    fun `findByEmail throws NotFoundException when not found`() {
        every { userRepository.findByEmail("missing@example.com") } returns null

        assertThrows<NotFoundException> {
            userService.findByEmail("missing@example.com")
        }
    }
}
