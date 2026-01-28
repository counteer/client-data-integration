package org.example;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

@Component
public class CamelRoutes extends RouteBuilder {

    @Override
    public void configure() {

        from("platform-http:/xml/users?httpMethodRestrict=POST")
                .routeId("xml-to-users-return-backend-as-xml")
                .log("Incoming XML:\n${body}")

                // 1) XML -> IncomingUser
                .unmarshal().jacksonXml(org.example.model.IncomingUser.class)

                // 2) Map IncomingUser -> User (split fullName)
                .transform().method(org.example.mapping.UserMapperBean.class, "toUser")

                // 3) User -> JSON for backend
                .marshal().json(JsonLibrary.Jackson)
                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))

                // 4) Avoid HTTP header pollution when bridging
                .removeHeaders("CamelHttp*")

                // 5) POST to backend; don't throw on non-2xx so we can branch
                .toD("http://localhost:8080/users"
                        + "?httpMethod=POST"
                        + "&bridgeEndpoint=true"
                        + "&throwExceptionOnFailure=false")

                // 6) Handle success vs error
                .choice()

                // ========== SUCCESS path (2xx) ==========
                .when().simple("${header.CamelHttpResponseCode} >= 200 && ${header.CamelHttpResponseCode} < 300")
                // Decide based on body presence / Location header
                .choice()
                // ---- Case A: Backend returned JSON body -> convert to XML and return
                .when().simple("${body} != null && ${body} != ''")

                .log("RESPONSE TO CLIENT (as POJO before XML): ${body}")
                .unmarshal().json(JsonLibrary.Jackson, org.example.model.User.class)
                .log("RESPONSE TO CLIENT (XML): ${body}")

                .marshal().jacksonXml(org.example.model.CreatedUser.class)
                .setHeader(Exchange.CONTENT_TYPE, constant("application/xml"))
                .setHeader(Exchange.HTTP_RESPONSE_CODE, header("CamelHttpResponseCode"))

                // ---- Case B: No body, but Location -> follow-up GET, then convert to XML and return
                .when(header("Location").isNotNull())
                // Keep and clean headers for the GET
                .setHeader("CamelHttpUri", header("Location"))
                .removeHeaders("CamelHttp*")
                // Optionally request JSON explicitly
                .setHeader("Accept", constant("application/json"))
                // GET the created resource
                .toD("${header.CamelHttpUri}"
                        + "?httpMethod=GET"
                        + "&bridgeEndpoint=true"
                        + "&throwExceptionOnFailure=false")

                // Convert the fetched JSON to XML for the client
                .unmarshal().json(JsonLibrary.Jackson, org.example.model.User.class)
                .marshal().jacksonXml()
                .setHeader(Exchange.CONTENT_TYPE, constant("application/xml"))
                // If backend GET returned 200/OK, you can override the response code
                .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(200))

                // ---- Case C: No body and no Location -> return minimal XML with status
                .otherwise()
                .setBody(simple(
                        "<Result><status>${header.CamelHttpResponseCode}</status></Result>"
                ))
                .setHeader(Exchange.CONTENT_TYPE, constant("application/xml"))
                .setHeader(Exchange.HTTP_RESPONSE_CODE, header("CamelHttpResponseCode"))
                .endChoice()

                // ========== ERROR path (4xx/5xx) ==========
                .otherwise()
                // Pass-through status and content-type; body remains as backend returned
                .setHeader(Exchange.HTTP_RESPONSE_CODE, header("CamelHttpResponseCode"))
                .choice()
                .when(header("Content-Type").isNotNull())
                .setHeader(Exchange.CONTENT_TYPE, header("Content-Type"))
                .endChoice()
                .end();
    }
}