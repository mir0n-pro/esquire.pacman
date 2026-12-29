package pro.mir0n.esquire.pacPack.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import pro.mir0n.esquire.backend.error.PermissionDeniedException;
import pro.mir0n.esquire.backend.service.EsqContextHolder;
import pro.mir0n.esquire.backend.service.EsqRequestScope;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.esquire.pacMan.PacManConstants;
import pro.mir0n.esquire.pacPack.service.IPacPackService;
import pro.mir0n.messaging.BusConstants;
import pro.mir0n.messaging.RodEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BizRequestHandlerTest {

    private static final Map<String, Object> FIELDS = Map.of(IPacPackService.FIELD_USER_ID, "10");

    private IPacPackService service;
    private BizRequestHandler handler;
    private final List<RodEvent> answers = new ArrayList<>();

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        service = mock(IPacPackService.class);
        ObjectProvider<MeterRegistry> registry = mock(ObjectProvider.class);
        ObjectMapper om = new ObjectMapper().registerModule(new JavaTimeModule());
        handler = new BizRequestHandler(service, om, new EsqRequestScope(registry, false));
        handler.setResultHandler(answers::add);
    }

    private int serve(String operation, String cmd) {
        Map<String, Object> body = new HashMap<>();
        body.put(EsqConstants.BIZ_KEY_OPERATION, operation);
        if (cmd != null) {
            body.put(EsqConstants.BIZ_KEY_CMD, cmd);
        }
        body.put(EsqConstants.BIZ_KEY_ROOT_PATH, "1.2.");
        body.put(EsqConstants.BIZ_KEY_ROLES, List.of("admin"));
        body.put(EsqConstants.BIZ_KEY_FIELDS, FIELDS);
        handler.serve(new RodEvent(null, 60, "20", null, null, 0L, "c1", "r1", "u1", "gateway.0",
                BusConstants.MSG_TYPE_REQUEST, body));
        return (Integer) answers.get(answers.size() - 1).body().get(EsqConstants.BIZ_KEY_STATUS);
    }

    @Test
    @DisplayName("each operation runs its command, with the default command of REST")
    void operations() {
        assertEquals(200, serve(PacManConstants.BIZ_OP_CMD, null));
        assertEquals(200, serve(PacManConstants.BIZ_OP_CMD_SAVE, null));
        assertEquals(200, serve(PacManConstants.BIZ_OP_CMD_DEL, null));
        assertEquals(200, serve(PacManConstants.BIZ_OP_UGRP, "add"));

        verify(service).esquireCommand(60, "20", "details");
        verify(service).esquireCommandSave(60, "20", "save", FIELDS);
        verify(service).esquireCommandDelete(60, "20", "delete");
        verify(service).esquireCommandMember(60, "20", "add", FIELDS);
        verifyNoMoreInteractions(service);
    }

    @Test
    @DisplayName("a refusal is answered with the status of REST, and the caller's context is gone after it")
    void refused() {
        doThrow(new PermissionDeniedException("User group", "modify"))
                .when(service).esquireCommandMember(60, "20", "remove", FIELDS);

        assertEquals(403, serve(PacManConstants.BIZ_OP_UGRP, "remove"));
        assertEquals(BusConstants.MSG_TYPE_REJECT, answers.get(0).msgType());
        assertNull(EsqContextHolder.get());
    }

    @Test
    @DisplayName("an account operation is unknown here: 400")
    void unknownOperation() {
        assertEquals(400, serve(PacManConstants.BIZ_OP_ACCT, "acct"));
        verifyNoInteractions(service);
    }
}
