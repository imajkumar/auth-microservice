package com.bellpatra.auth.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller for serving the main dashboard and handling root URL redirects
 */
@Controller
public class DashboardController {

    /**
     * Redirect root URL to the landing page
     */
    @GetMapping("/")
    public String redirectToLanding() {
        return "redirect:/landing.html";
    }

    /**
     * Serve the main dashboard page
     */
    @GetMapping("/dashboard")
    public String dashboard() {
        return "redirect:/dashboard.html";
    }
}
