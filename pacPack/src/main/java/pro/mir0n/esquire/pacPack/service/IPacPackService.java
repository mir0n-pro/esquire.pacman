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
 */

package pro.mir0n.esquire.pacPack.service;

import pro.mir0n.esquire.backend.dto.EsqEntity;

import java.util.Map;

/** The commands of the user group. The caller (uid, root path, roles) is read from the request context. */
public interface IPacPackService {

    String CMD_ADD = "add";

    /** The group, if it is under the caller's root path; else {@code ResourceNotFoundException}. */
    EsqEntity esquireCommand(int kind, String id, String cmd);

    /** Saves the name and the description, for a caller who may modify a group, and tells the tree. */
    EsqEntity esquireCommandSave(int kind, String id, String cmd, Map<String, Object> fields);

    /**
     * Deletes the node of {@code kind}, and tells the tree. A group: for a caller who may delete one; its users stay.
     * A shortcut to a user, with the id {@code <group id>~<user id>}: the user is taken out of the group, for a caller
     * who may modify the group.
     */
    void esquireCommandDelete(int kind, String id, String cmd);

    /**
     * Adds the user {@code userId} to the group, for a caller who may modify a group. The user is under the group's
     * organization, is of a kind the group contains, and is not in the group yet. {@code cmd} is {@link #CMD_ADD}.
     */
    void esquireCommandMember(int kind, String id, String cmd, String userId);
}
