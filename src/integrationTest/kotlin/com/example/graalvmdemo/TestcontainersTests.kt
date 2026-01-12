package com.example.graalvmdemo

import org.awaitility.kotlin.await
import org.awaitility.kotlin.untilAsserted
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.amqp.rabbit.core.RabbitAdmin
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.testcontainers.containers.RabbitMQContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@Testcontainers
@SpringBootTest(classes = [RabbitTestConfiguration::class])
class TestcontainersTests(
    @Autowired private val rabbitTemplate: RabbitTemplate,
    @Autowired private val rabbitAdmin: RabbitAdmin
) {

    companion object {

        @Container
        @ServiceConnection
        val rabbitContainer = RabbitMQContainer("rabbitmq:4.2")
    }

    @Test
    fun `test exchange`() {
        rabbitTemplate.setExchange("hello-world")
        rabbitTemplate.routingKey = "hello"

        rabbitTemplate.convertAndSend("world")

        await untilAsserted {
            assertEquals(1, rabbitAdmin.getQueueProperties("hello-world")[RabbitAdmin.QUEUE_MESSAGE_COUNT] as Int)
        }
    }
}
