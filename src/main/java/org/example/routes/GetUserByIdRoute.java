package org.example.routes;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

@Component
public class GetUserByIdRoute extends RouteBuilder {

    @Override
    public void configure() {

        from("platform-http:/xml/user/get?httpMethodRestrict=POST")
                .routeId("get-user-by-id")
                .log("Incoming XML Request:\n${body}")

                // XML → GetUserRequest POJO
                .unmarshal().jacksonXml( org.example.model.GetUserRequest.class)

                // Extract ID
                .setHeader("userId", simple("${body.id}"))

                // Prepare backend GET
                .removeHeaders("CamelHttp*")
                .setHeader(Exchange.HTTP_METHOD, constant("GET"))
                .setHeader("Accept", constant("application/json"))

                // GET http://localhost:8080/users/{id}
                .toD("http://localhost:8080/users/${header.userId}"
                        + "?bridgeEndpoint=true"
                        + "&throwExceptionOnFailure=false")

                // ERROR? → return XML error
                .choice()
                .when().simple("${header.CamelHttpResponseCode} != 200")
                .setHeader(Exchange.HTTP_RESPONSE_CODE, header("CamelHttpResponseCode"))
                .convertBodyTo(String.class)
                .setBody(simple(
                        "<Error>" +
                                "<status>${header.CamelHttpResponseCode}</status>" +
                                "<message>User not found or backend error</message>" +
                                "</Error>"
                ))
                .setHeader(Exchange.CONTENT_TYPE, constant("application/xml"))
                .stop()
                .end()

                // SUCCESS: backend JSON → User POJO
                .unmarshal().json(JsonLibrary.Jackson, org.example.model.User.class)

                // User POJO → XML
                .marshal().jacksonXml()
                .setHeader(Exchange.CONTENT_TYPE, constant("application/xml"))
                .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(200));
    }
}
