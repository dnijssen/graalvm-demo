package com.example.graalvmdemo

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@EnableConfigurationProperties(HelloProperties::class)
@ConditionalOnProperty(prefix = "hello", name = ["enabled"], havingValue = "true")
class HelloController(val properties: HelloProperties) {

    @GetMapping("/hello")
    fun hello() = "Hello World from ${properties.from}!"
}

@ConfigurationProperties(prefix = "hello")
data class HelloProperties(val from: String?)
