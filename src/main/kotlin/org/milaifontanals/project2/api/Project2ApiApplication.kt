package org.milaifontanals.project2.api

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@SpringBootApplication
@RestController
class Project2ApiApplication {
	@GetMapping("/hello")
	fun hello(@RequestParam name: String = "World") = "Hello $name!"
}

fun main(args: Array<String>) {
	runApplication<Project2ApiApplication>(*args)
}
