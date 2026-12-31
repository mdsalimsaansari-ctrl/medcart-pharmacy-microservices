package com.medcart.ui.service.impl;

import com.medcart.ui.config.TilesLayoutDefinition;
import com.medcart.ui.config.TilesLayoutRegistry;
import com.medcart.ui.service.LayoutService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

@Service
@RequiredArgsConstructor
public class LayoutServiceImpl implements LayoutService {

    private final TilesLayoutRegistry tilesLayoutRegistry;

    @Value("${medcart.gateway.base-url:http://localhost:8080}")
    private String gatewayBaseUrl;

    @Value("${medcart.eureka.dashboard-url:http://localhost:8761}")
    private String eurekaDashboardUrl;

    @Value("${medcart.adminer.url:http://localhost:8088}")
    private String adminerUrl;

    @Override
    public String render(String tileName, Model model) {
        TilesLayoutDefinition def = tilesLayoutRegistry.getDefinition(tileName);
        model.addAttribute("tile", def);
        model.addAttribute("pageTitle", def.getPageTitle());
        model.addAttribute("bodyJsp", def.getBodyJsp());
        model.addAttribute("activeNav", def.getActiveNav());
        model.addAttribute("pageCss", def.getPageCss());
        model.addAttribute("pageJs", def.getPageJs());
        model.addAttribute("gatewayBaseUrl", gatewayBaseUrl);
        model.addAttribute("eurekaDashboardUrl", eurekaDashboardUrl);
        model.addAttribute("adminerUrl", adminerUrl);
        return def.getLayoutView();
    }
}
