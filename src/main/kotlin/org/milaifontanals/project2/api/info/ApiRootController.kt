package org.milaifontanals.project2.api.info

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.view.RedirectView

@RestController
class ApiRootController {

    @GetMapping("/")
    fun home(): RedirectView = RedirectView("/api")

    @GetMapping("/api/")
    fun trailingSlash(): RedirectView = RedirectView("/api")
}