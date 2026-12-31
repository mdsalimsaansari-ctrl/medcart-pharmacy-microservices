package com.medcart.ui.controller;

import com.medcart.ui.service.LayoutService;
import com.medcart.ui.util.UiRoutes;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequiredArgsConstructor
public class StoreController {

    private final LayoutService layoutService;

    @GetMapping(UiRoutes.HOME)
    public String home(Model model) {
        return layoutService.render(UiRoutes.TILE_HOME, model);
    }

    @GetMapping(UiRoutes.PRODUCTS)
    public String products(Model model) {
        return layoutService.render(UiRoutes.TILE_PRODUCTS, model);
    }

    @GetMapping(UiRoutes.PRODUCT_DETAIL)
    public String productDetail(@PathVariable("skuCode") String skuCode, Model model) {
        model.addAttribute("skuCode", skuCode);
        return layoutService.render(UiRoutes.TILE_PRODUCT_DETAIL, model);
    }

    @GetMapping(UiRoutes.CART)
    public String cart(Model model) {
        return layoutService.render(UiRoutes.TILE_CART, model);
    }

    @GetMapping(UiRoutes.ORDERS)
    public String orders(Model model) {
        return layoutService.render(UiRoutes.TILE_ORDERS, model);
    }

    @GetMapping(UiRoutes.ORDER_DETAIL)
    public String orderDetail(@PathVariable("orderNumber") String orderNumber, Model model) {
        model.addAttribute("orderNumber", orderNumber);
        return layoutService.render(UiRoutes.TILE_ORDER_DETAIL, model);
    }
}
