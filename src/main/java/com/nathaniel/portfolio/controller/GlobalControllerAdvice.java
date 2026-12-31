package com.nathaniel.portfolio.controller;

import com.nathaniel.portfolio.config.SiteProperties;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.Year;

@ControllerAdvice
public class GlobalControllerAdvice {

    private final SiteProperties siteProperties;

    public GlobalControllerAdvice(
            SiteProperties siteProperties) {

        this.siteProperties = siteProperties;
    }

    @ModelAttribute("currentYear")
    public int currentYear() {
        return Year.now().getValue();
    }

    @ModelAttribute("siteName")
    public String siteName() {
        return siteProperties.getName();
    }

    @ModelAttribute("siteUrl")
    public String siteUrl() {
        return siteProperties.getUrl();
    }

    @ModelAttribute("siteDescription")
    public String siteDescription() {
        return siteProperties.getDescription();
    }

    @ModelAttribute("canonicalUrl")
    public String canonicalUrl(
            HttpServletRequest request) {

        String baseUrl = siteProperties.getUrl()
                .replaceAll("/+$", "");

        return baseUrl + request.getRequestURI();
    }

    @ModelAttribute("currentPath")
    public String currentPath(
            HttpServletRequest request) {

        return request.getRequestURI()
                .substring(
                        request.getContextPath().length()
                );
    }
}
