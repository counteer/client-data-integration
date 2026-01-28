package org.example.routes;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

@Component
public class CamelRoutes extends RouteBuilder {

    @Override
    public void configure() {

        from("platform-http:/xml/users?httpMethodRestrict=POST")
                .routeId("xml-to-users-clean")
                .log("Incoming XML:\n${body}")

                // 1) XML -> IncomingUser (Jackson XML)
                .unmarshal().jacksonXml(org.example.model.IncomingUser.class)

                // 2) Map via bean (your 'transformer' style)
                .transform().method(org.example.mapping.UserMapperBean.class, "toUser")

                // (Optional) keep copy of mapped user for returning as XML
                .setProperty("mappedUser").body()

                // 3) Mapped User -> JSON for backend
                .marshal().json(JsonLibrary.Jackson)
                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))

                // 4) Avoid URL/header pollution when bridging HTTP
                .removeHeaders("CamelHttp*")

                // 5) Call backend; do not throw on 4xx/5xx so we can branch
                .toD("http://localhost:8080/users"
                        + "?httpMethod=POST"
                        + "&bridgeEndpoint=true"
                        + "&throwExceptionOnFailure=false")

                // 6) Decide response by backend status; always return XML to caller
                .choice()
                .when().simple("${header.CamelHttpResponseCode} in '200,201'")
                // Return the mapped user as XML (echo)
                .setBody(exchangeProperty("mappedUser"))
                .marshal().jacksonXml()
                .setHeader(Exchange.CONTENT_TYPE, constant("application/xml"))
                .setHeader(Exchange.HTTP_RESPONSE_CODE, header("CamelHttpResponseCode"))

                .when().simple("${header.CamelHttpResponseCode} == 409")
                .setBody(simple(
                        "<Error><status>409</status><code>CONFLICT</code>"
                                + "<message>Resource already exists</message></Error>"
                ))
                .setHeader(Exchange.CONTENT_TYPE, constant("application/xml"))
                .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(409))

                .when().simple("${header.CamelHttpResponseCode} >= 400 && ${header.CamelHttpResponseCode} < 500")
                .convertBodyTo(String.class)
                .setBody(simple(
                        "<Error><status>${header.CamelHttpResponseCode}</status>"
                                + "<code>CLIENT_ERROR</code><details><![CDATA[${body}]]></details></Error>"
                ))
                .setHeader(Exchange.CONTENT_TYPE, constant("application/xml"))
                .setHeader(Exchange.HTTP_RESPONSE_CODE, header("CamelHttpResponseCode"))

                .otherwise()
                .convertBodyTo(String.class)
                .setBody(simple(
                        "<Error><status>${header.CamelHttpResponseCode}</status>"
                                + "<code>UPSTREAM_FAILURE</code><message>Backend service error</message></Error>"
                ))
                .setHeader(Exchange.CONTENT_TYPE, constant("application/xml"))
                .setHeader(Exchange.HTTP_RESPONSE_CODE, header("CamelHttpResponseCode"))
                .end();
    }
}

//package org.example.routes;
//
//import org.apache.camel.Exchange;
//import org.apache.camel.builder.RouteBuilder;
//import org.apache.camel.component.jacksonxml.JacksonXMLDataFormat;
//import org.apache.camel.model.dataformat.JsonLibrary;
//import org.springframework.stereotype.Component;
//
//@Component
//public class CamelRoutes extends RouteBuilder {
//
//    @Override
//    public void configure() {
//
//        JacksonXMLDataFormat xmlDf = new JacksonXMLDataFormat(org.example.model.User.class);
//
//        restConfiguration()
//                .component("platform-http")
//                .contextPath("/");
//
//        rest("/xml")
//                .post("/users")
//                .consumes("application/xml")
//                .produces("application/json")
//                .to("direct:processUserXml");
//
//        from("direct:processUserXml")
//                .routeId("xml-to-users")
//                .log("Incoming XML:\n${body}")
//                // XML -> POJO using Jackson XML
//                .unmarshal().jacksonXml(org.example.model.User.class)
//                .log("POJO: ${body}")
//                // POJO -> JSON
//                .marshal().json(JsonLibrary.Jackson)
//                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
//                // POST to your REST endpoint
//                .toD("http://localhost:8080/users?httpMethod=POST&bridgeEndpoint=true")
//                .setHeader(Exchange.HTTP_RESPONSE_CODE, header("CamelHttpResponseCode"))
//                .unmarshal().json(JsonLibrary.Jackson, org.example.model.User.class)
//                .marshal().jacksonXml()
//                .setHeader(Exchange.CONTENT_TYPE, constant("application/xml"))
//                .setHeader(Exchange.HTTP_RESPONSE_CODE, header("CamelHttpResponseCode"))
//        ;
//    }
//}
