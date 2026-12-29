/*
 *  Esquire frameworks (tm)
 *  pacPack service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/28/2026 mir0n  v2.0.7 -- created: the commands of the user group: read, save, delete, add a user, remove a
 *                   user
 * 12/29/2026 mir0n  v2.0.7 -- esquireCommandMember() adds or removes a user by the command; the delete is for groups only
 */

package pro.mir0n.esquire.pacPack.service;

import pro.mir0n.esquire.backend.dto.EsqEntity;

import java.util.Map;

/** The commands of the user group. The caller (uid, root path, roles) is read from the request context. */
public interface IPacPackService {

    String CMD_ADD = "add";
    String CMD_REMOVE = "remove";
    String FIELD_USER_ID = "usr_id";

    /** The group, if it is under the caller's root path; else {@code ResourceNotFoundException}. */
    EsqEntity esquireCommand(int kind, String id, String cmd);

    /** Saves the name and the description, for a caller who may modify a group, and tells the tree. */
    EsqEntity esquireCommandSave(int kind, String id, String cmd, Map<String, Object> fields);

    /** Deletes the group, for a caller who may delete one, and tells the tree. Its users stay. */
    void esquireCommandDelete(int kind, String id, String cmd);

    /**
     * A command on the users of the group, for a caller who may modify a group. {@link #FIELD_USER_ID} of {@code fields}
     * is the user. {@link #CMD_ADD}: the user is under the group's organization, is of a kind the group contains, and is
     * not in the group yet. {@link #CMD_REMOVE}: the user is in the group, and stays in the system.
     */
    void esquireCommandMember(int kind, String id, String cmd, Map<String, Object> fields);
}
