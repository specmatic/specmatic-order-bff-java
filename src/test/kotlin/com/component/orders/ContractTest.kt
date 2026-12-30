package com.component.orders

import com.github.dockerjava.api.command.WaitContainerResultCallback
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.BindMode
import org.testcontainers.containers.GenericContainer
import java.net.InetAddress
import java.net.ServerSocket
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.TimeUnit

/**
 * Tests this service against specs/product_search_bff_v6.yaml. Specmatic runs in a container, mocks the Order API and
 * Kafka from their specifications, and sends requests to the application. See specmatic.yaml.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext
class ContractTest {
    companion object {
        private const val WORKDIR = "/usr/src/app"

        // In GitLab CI, Docker runs on another host, named in DOCKER_HOST. Everywhere else, it's on this machine.
        private val remoteDockerHost: String? = System.getenv("DOCKER_HOST")
            ?.let(URI::create)
            ?.takeIf { it.scheme == "tcp" && it.host !in setOf("localhost", "127.0.0.1") }
            ?.host

        /** Where the application reaches the mocks. */
        private val mockHost = remoteDockerHost ?: "localhost"
        private val orderApiPort: Int
        private val kafkaPort: Int

        init {
            // Hold both sockets open together so that the two ports differ.
            ServerSocket(0).use { first ->
                ServerSocket(0).use { second ->
                    orderApiPort = first.localPort
                    kafkaPort = second.localPort
                }
            }
        }

        @JvmStatic
        @DynamicPropertySource
        fun mockProperties(registry: DynamicPropertyRegistry) {
            registry.add("order.api.url") { "http://$mockHost:$orderApiPort" }
            registry.add("spring.kafka.bootstrap-servers") { "$mockHost:$kafkaPort" }
        }
    }

    @LocalServerPort
    private var applicationPort: Int = 0

    @Test
    fun `application conforms to its API specification`() {
        val project = Path.of("").toAbsolutePath()
        // Otherwise Docker creates these as root on Linux.
        val reports = Files.createDirectories(project.resolve("build/reports/specmatic"))
        val license = Files.createDirectories(Path.of(System.getProperty("user.home"), ".specmatic"))
        val applicationHost = if (remoteDockerHost == null) "host-gateway" else InetAddress.getLocalHost().hostAddress

        GenericContainer("specmatic/enterprise").use { specmatic ->
            specmatic.withCommand("run-suite", "--agent")
                .withWorkingDirectory(WORKDIR)
                .withFileSystemBind(project.toString(), WORKDIR, BindMode.READ_ONLY)
                .withFileSystemBind(reports.toString(), "$WORKDIR/build/reports/specmatic", BindMode.READ_WRITE)
                .withFileSystemBind(license.toString(), "/root/.specmatic", BindMode.READ_ONLY)
                .withExtraHost("host.docker.internal", applicationHost)
                .withEnv("PROVIDER_URL", "http://host.docker.internal:$applicationPort")
                .withEnv("ORDER_API_URL", "http://0.0.0.0:$orderApiPort")
                // The broker also advertises this address, so it must be the one the application uses.
                .withEnv("KAFKA_BROKER", "$mockHost:$kafkaPort")
                .withLogConsumer { frame -> print(frame.utf8String) }
            // Lets the broker reach itself at the address it advertises.
            remoteDockerHost?.let { specmatic.withExtraHost(it, "127.0.0.1") }
            System.getenv("SPECMATIC_LICENSE_CONTENT")?.takeIf { it.isNotBlank() }
                ?.let { specmatic.withEnv("SPECMATIC_LICENSE_CONTENT", it) }
            specmatic.portBindings = listOf("$orderApiPort:$orderApiPort", "$kafkaPort:$kafkaPort")
            specmatic.start()

            val exitCode = specmatic.dockerClient
                .waitContainerCmd(specmatic.containerId)
                .exec(WaitContainerResultCallback())
                .awaitStatusCode(10, TimeUnit.MINUTES)

            assertEquals(0, exitCode, "Contract tests failed. See $reports")
        }
    }
}
