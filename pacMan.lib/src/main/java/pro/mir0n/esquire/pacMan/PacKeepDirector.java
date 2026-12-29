/*
 *  Esquire frameworks (tm)
 *  pacMan.lib
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/13/2026 mir0n  v2.0.5 -- created: the keep director of pacMan and paacMan: the SQL group audit, the kinds of the family
 *                   acct only
 * 12/28/2026 mir0n  v2.0.7 -- the kinds of the family ugrp too
 */
package pro.mir0n.esquire.pacMan;

import pro.mir0n.dataKeep.director.IKeepDirector;
import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;

import java.util.HashMap;
import java.util.Map;

/** The audit keep of a pacMan service: the kinds of the account and of the user group, the statements in META-INF/audit. */
public final class PacKeepDirector implements IKeepDirector {

    private static final String SQL_GROUP = "audit";

    @Override
    public String sqlGroup() {
        return SQL_GROUP;
    }

    @Override
    public Map<Integer, String> kinds() {
        Map<Integer, String> ret = new HashMap<>();
        for (EsqObjectKind kind : EsqObjectKindStorage.getInstance().getAll()) {
            if (PacKinds.isAcct(kind)) {
                ret.put(kind.getId(), PacBiz.AUDIT_KEY);
            } else if (PacKinds.isGroup(kind)) {
                ret.put(kind.getId(), PacBiz.AUDIT_KEY_GROUP);
            }
        }
        return ret;
    }
}
