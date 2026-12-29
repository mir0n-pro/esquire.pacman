/*
 *  Esquire frameworks (tm)
 *  pacPack service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/29/2026 mir0n  v2.0.7 -- created: the commands of the user group over the biz bus: esq-cmd, esq-cmd-save, esq-cmd-del and
 *                   esq-ugrp
 */

package pro.mir0n.esquire.pacPack.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import pro.mir0n.esquire.backend.messaging.biz.ABizRequestHandler;
import pro.mir0n.esquire.backend.service.EsqRequestScope;
import pro.mir0n.esquire.pacMan.PacManConstants;
import pro.mir0n.esquire.pacPack.service.IPacPackService;

import java.util.Map;

/** pacPack's commands over the biz bus, the same ones its REST face calls. */
@Component
public class BizRequestHandler extends ABizRequestHandler {

    private final IPacPackService service;

    public BizRequestHandler(IPacPackService service, ObjectMapper objectMapper, EsqRequestScope scope) {
        super(objectMapper, scope);
        this.service = service;
    }

    @Override
    protected Object _execute(String operation, Integer kind, String id, String cmd, Map<String, Object> fields) {
        Object ret = null;
        switch (operation) {
        case PacManConstants.BIZ_OP_CMD:
            ret = service.esquireCommand(kind, id, cmd != null ? cmd : "details");
            break;
        case PacManConstants.BIZ_OP_CMD_SAVE:
            ret = service.esquireCommandSave(kind, id, cmd != null ? cmd : "save", fields);
            break;
        case PacManConstants.BIZ_OP_CMD_DEL:
            service.esquireCommandDelete(kind, id, cmd != null ? cmd : "delete");
            break;
        case PacManConstants.BIZ_OP_UGRP:
            service.esquireCommandMember(kind, id, cmd, fields);
            break;
        default:
            throw unknownOperation(operation);
        }
        return ret;
    }
}
