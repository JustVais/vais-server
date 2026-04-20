package com.vais.server

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class VaisServerApplication

fun main(args: Array<String>) {
    runApplication<VaisServerApplication>(*args)
}
