package com.example.graalvmdemo

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class GraalVmDemoApplication

fun main(args: Array<String>) {
    runApplication<GraalVmDemoApplication>(*args)
}
