package org.milaifontanals.project2.api.info

import io.swagger.v3.oas.annotations.Hidden
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.view.RedirectView

@RestController
class ApiRootController {

    @Hidden
    @GetMapping("/")
    fun home(): RedirectView = RedirectView("/api")

    @Hidden
    @GetMapping("/api/")
    fun trailingSlash(): RedirectView = RedirectView("/api")
}