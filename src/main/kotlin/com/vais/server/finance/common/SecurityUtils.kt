package com.vais.server.finance.common

import com.vais.server.domain.user.User
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class SecurityUtils {
    fun currentUser(): User =
        SecurityContextHolder.getContext().authentication.principal as User

    fun currentUserId(): UUID = currentUser().id
}
