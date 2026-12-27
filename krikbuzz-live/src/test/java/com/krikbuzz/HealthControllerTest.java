package com.krikbuzz;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.krikbuzz.controller.HealthController;
class HealthControllerTest {
 @Test void healthContractReturnsOk() { assertEquals("ok", new HealthController().health().get("status")); }
}
