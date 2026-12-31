package com.medcart.ui.config;

import lombok.Builder;
import lombok.Value;

/**
 * Jakarta EE 10 / Spring Boot 3 equivalent of an Apache Tiles &lt;definition&gt;.
 * Apache Tiles 3 targets javax.servlet and cannot run on Tomcat 10.1,
 * so this record defines the exact same master-layout + body-fragment contract.
 */
@Value
@Builder
public class TilesLayoutDefinition {
    String name;
    String layoutView;
    String pageTitle;
    String bodyJsp;
    String activeNav;
    String pageCss;
    String pageJs;
}
