package com.vais.server.domain.user

import com.vais.server.exception.NotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
class UserService(
    private val userRepository: UserRepository,
) {

    fun findById(id: UUID): User =
        userRepository.findById(id).orElseThrow { NotFoundException("User not found: $id") }

    fun findByEmail(email: String): User =
        userRepository.findByEmail(email) ?: throw NotFoundException("User not found: $email")

    fun findAll(): List<User> = userRepository.findAll()
}
