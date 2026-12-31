package com.medcart.ui.controller;

import com.medcart.ui.service.LayoutService;
import com.medcart.ui.util.UiRoutes;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping(UiRoutes.ADMIN_BASE)
@RequiredArgsConstructor
public class AdminController {

    private final LayoutService layoutService;

    @GetMapping({"", "/"})
    public String dashboard(Model model) {
        return layoutService.render(UiRoutes.TILE_ADMIN_DASHBOARD, model);
    }

    @GetMapping(UiRoutes.ADMIN_PRODUCTS)
    public String products(Model model) {
        return layoutService.render(UiRoutes.TILE_ADMIN_PRODUCTS, model);
    }

    @GetMapping(UiRoutes.ADMIN_INVENTORY)
    public String inventory(Model model) {
        return layoutService.render(UiRoutes.TILE_ADMIN_INVENTORY, model);
    }

    @GetMapping(UiRoutes.ADMIN_ORDERS)
    public String orders(Model model) {
        return layoutService.render(UiRoutes.TILE_ADMIN_ORDERS, model);
    }

    @GetMapping(UiRoutes.ADMIN_USERS)
    public String users(Model model) {
        return layoutService.render(UiRoutes.TILE_ADMIN_USERS, model);
    }

    @GetMapping(UiRoutes.ADMIN_SYSTEM)
    public String system(Model model) {
        return layoutService.render(UiRoutes.TILE_ADMIN_SYSTEM, model);
    }
}
