/*
 *  Esquire frameworks (tm)
 *  paacMan service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 10/19/2026 mir0n  created: serves one biz request: the caller's claims from the message into the request context
 *                   (EsqRequestScope), the JPA timing, the INCOMING / OUTGOING lines and the esq.srv.* meters, then
 *                   the PacManCommands operation the request names (esq-acct, esq-cmd, esq-cmd-save, esq-cmd-del);
 *                   the answer is URS on a 2xx, URR with the problem detail otherwise
 * 12/10/2026 mir0n  v2.0.5 -- BIZ_OP_ACCT, BIZ_OP_CMD, BIZ_OP_CMD_SAVE and BIZ_OP_CMD_DEL from PacManConstants
 *                   (pacMan.lib)
 * 12/29/2026 mir0n  v2.0.7 -- extends ABizRequestHandler (common); only the commands of pacMan stay here
 */

package pro.mir0n.esquire.paacMan.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import pro.mir0n.esquire.backend.messaging.biz.ABizRequestHandler;
import pro.mir0n.esquire.backend.service.EsqRequestScope;
import pro.mir0n.esquire.pacMan.PacManConstants;
import pro.mir0n.esquire.pacMan.service.PacManCommands;

import java.util.Map;

/** pacMan's commands over the biz bus, the same ones its REST face calls. */
@Component
public class BizRequestHandler extends ABizRequestHandler {

    private final PacManCommands commands;

    public BizRequestHandler(PacManCommands commands, ObjectMapper objectMapper, EsqRequestScope scope) {
        super(objectMapper, scope);
        this.commands = commands;
    }

    @Override
    protected Object _execute(String operation, Integer kind, String id, String cmd, Map<String, Object> fields) {
        Object ret = null;
        switch (operation) {
        case PacManConstants.BIZ_OP_ACCT:
            ret = commands.esquireCommandAcct(kind, id, cmd != null ? cmd : "acct", fields);
            break;
        case PacManConstants.BIZ_OP_CMD:
            ret = commands.esquireCommand(kind, id, cmd != null ? cmd : "details");
            break;
        case PacManConstants.BIZ_OP_CMD_SAVE:
            ret = commands.esquireCommandSave(kind, id, cmd != null ? cmd : "save", fields);
            break;
        case PacManConstants.BIZ_OP_CMD_DEL:
            commands.esquireCommandDelete(kind, id, cmd != null ? cmd : "delete");
            break;
        default:
            throw unknownOperation(operation);
        }
        return ret;
    }
}
