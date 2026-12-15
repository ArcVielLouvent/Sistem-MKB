package com.josjis.mkb.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Aplikasi bisa start (H2 + skema db/schema.sql + validasi Hibernate) dan endpoint dasar menjawab. */
class PingControllerTest extends ApiTestSupport {

    @Test
    void pingReturnsOkWithoutLogin() {
        Res r = get("/api/ping", null);
        assertEquals(200, r.status());
        assertEquals("ok", r.map().get("status"));
    }

    @Test
    void unknownEndpointReturns404() {
        assertEquals(404, get("/api/tidak-ada", null).status());
    }
}
