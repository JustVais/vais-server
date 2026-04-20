package com.vais.server.finance.common

import jakarta.persistence.*
import org.springframework.data.domain.Persistable
import java.util.UUID

@MappedSuperclass
@Access(AccessType.FIELD)
abstract class BaseEntity : Persistable<UUID> {

    @field:Id
    @get:JvmName("getEntityId")
    val id: UUID = UUID.randomUUID()

    @Transient
    private var _isNew: Boolean = true

    override fun getId(): UUID = id
    override fun isNew(): Boolean = _isNew

    @PostLoad
    @PostPersist
    fun markNotNew() {
        _isNew = false
    }
}
