package com.component.orders

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.kafka.core.ConsumerFactory
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.kafka.KafkaContainer
import java.time.Duration
import java.util.concurrent.TimeUnit

@SpringBootTest
@DirtiesContext
@Testcontainers
class OrderDeliveryTest {
    companion object {
        @Container
        @JvmField
        val broker = KafkaContainer("apache/kafka-native:3.8.0")

        @JvmStatic
        @DynamicPropertySource
        fun kafkaProperties(registry: DynamicPropertyRegistry) {
            registry.add("spring.kafka.bootstrap-servers", broker::getBootstrapServers)
        }
    }

    @Test
    fun `work in progress order triggers delivery`(
        @Autowired kafka: KafkaTemplate<String, String>,
        @Autowired consumers: ConsumerFactory<String, String>
    ) {
        consumers.createConsumer("delivery-test", "").use { consumer ->
            consumer.subscribe(listOf("out-for-delivery-orders"))
            kafka.send("wip-orders", """{"id":42}""").get(30, TimeUnit.SECONDS)
            val delivery = consumer.poll(Duration.ofSeconds(30)).single()
            assertEquals(42, ObjectMapper().readTree(delivery.value())["orderId"].asInt())
        }
    }
}
