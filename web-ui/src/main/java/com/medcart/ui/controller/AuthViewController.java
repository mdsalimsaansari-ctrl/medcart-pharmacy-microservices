package com.medcart.ui.controller;

import com.medcart.ui.service.LayoutService;
import com.medcart.ui.util.UiRoutes;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping(UiRoutes.AUTH_BASE)
@RequiredArgsConstructor
public class AuthViewController {

    private final LayoutService layoutService;

    @GetMapping(UiRoutes.LOGIN)
    public String login(Model model) {
        return layoutService.render(UiRoutes.TILE_LOGIN, model);
    }

    @GetMapping(UiRoutes.REGISTER)
    public String register(Model model) {
        return layoutService.render(UiRoutes.TILE_REGISTER, model);
    }
}
