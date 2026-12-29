/*
 *  Esquire frameworks (tm)
 *  pacMan.lib
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/10/2026 mir0n  v2.0.5 -- created: ACCT (the biz family name), KIND_CL_ACCT, KIND_MR_ACCT, KIND_P_ACCT;
 *                   isAcct(kind)
 * 12/27/2026 mir0n  v2.0.7 -- GROUP (the biz family ugrp) and KIND_GROUP
 * 12/28/2026 mir0n  v2.0.7 -- isGroup(kind), canContain(group, userKind), linkKind(kind), isUserLink(kind)
 * 12/29/2026 mir0n  v2.0.7 -- kindsOf(family); isUserLink(kind) removed
 */

package pro.mir0n.esquire.pacMan;

import pro.mir0n.esquire.backend.dto.EsqObjectKind;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;

import java.util.ArrayList;
import java.util.List;

/**
 * The domain's kinds: the biz families they are in, in the kinds file, and the kinds the domain names.
 */
public final class  PacKinds {

    public static final String ACCT      = "acct";
    public static final String GROUP     = "ugrp";

    public static final int    KIND_CL_ACCT = 50; // client account
    public static final int    KIND_MR_ACCT = 52; // merchant account
    public static final int    KIND_P_ACCT  = 54; // paper/demo account
    public static final int    KIND_GROUP   = 60; // user group

    private PacKinds() {
    }

    public static boolean isAcct(EsqObjectKind kind) {
        return kind != null && kind.inFamily(ACCT);
    }

    public static boolean isGroup(EsqObjectKind kind) {
        return kind != null && kind.inFamily(GROUP);
    }

    /** The kinds of the family {@code family}, the shortcuts too. */
    public static List<Integer> kindsOf(String family) {
        List<Integer> ret = new ArrayList<>();
        for (EsqObjectKind kind : EsqObjectKindStorage.getInstance().getAll()) {
            if (kind.inFamily(family)) {
                ret.add(kind.getId());
            }
        }
        return ret;
    }

    /** True when the kinds file lets {@code group} contain the user kind {@code userKind}. */
    public static boolean canContain(EsqObjectKind group, int userKind) {
        //xxx: childKinds of a group name the shortcuts
        return group.getChildKinds() != null && group.getChildKinds().contains(linkKind(userKind));
    }

    /** The kind of a shortcut to an entity of {@code kind}. */
    public static int linkKind(int kind) {
        return kind + 1;
    }
}
