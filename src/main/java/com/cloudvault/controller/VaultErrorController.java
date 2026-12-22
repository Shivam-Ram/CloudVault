package com.cloudvault.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class VaultErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Integer statusCode = (Integer) request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        String errorMessage = (String) request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        String errorType = (String) request.getAttribute(RequestDispatcher.ERROR_EXCEPTION_TYPE);

        model.addAttribute("status", statusCode != null ? statusCode : 500);
        model.addAttribute("error", errorType != null ? errorType : "Error");
        model.addAttribute("message", errorMessage != null ? errorMessage : "An unexpected error occurred.");
        model.addAttribute("path", request.getRequestURI());

        return "error";
    }
}
