package com.example.graalvmdemo

import org.springframework.amqp.core.Binding
import org.springframework.amqp.core.BindingBuilder
import org.springframework.amqp.core.DirectExchange
import org.springframework.amqp.core.ExchangeBuilder
import org.springframework.amqp.core.Queue
import org.springframework.amqp.core.QueueBuilder
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean

@TestConfiguration(proxyBeanMethods = true)
class RabbitTestConfiguration {

    // FIXME: @Bean / @ServiceConnection doesnt work in AOT-processed tests
    //  see: https://github.com/spring-projects/spring-boot/issues/42851
//    @Bean
//    @ServiceConnection
//    fun rabbitContainer() = RabbitMQContainer("rabbitmq:4.2")

    @Bean
    fun helloWorldExchange(): DirectExchange {
        return ExchangeBuilder
            .directExchange("hello-world")
            .durable(true)
            .build()
    }

    @Bean
    fun helloWorldQueue(): Queue {
        return QueueBuilder
            .durable("hello-world")
            .quorum()
            .build()
    }

    @Bean
    fun helloWorldBinding(): Binding {
        return BindingBuilder
            .bind(helloWorldQueue())
            .to(helloWorldExchange())
            .with("hello")
    }
}
