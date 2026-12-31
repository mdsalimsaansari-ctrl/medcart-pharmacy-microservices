package com.medcart.ui.service;

import org.springframework.ui.Model;

/**
 * Service interface for rendering Tiles-style composite JSP views.
 */
public interface LayoutService {

    String render(String tileName, Model model);
}
