/*
 *  Esquire frameworks (tm)
 *  pacMan.lib
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/27/2026 mir0n  v2.0.7 -- created: a member of a user group as the tree loads it: a shortcut under the group that
 *                   leads to the user
 */

package pro.mir0n.esquire.pacMan;

import pro.mir0n.esquire.backend.biz.IEsqBizNode;

/** A member of a user group as the tree loads it: a shortcut under the group that leads to the user. */
public class GroupMember implements IEsqBizNode {

    private final String  groupId;
    private final String  id;
    private final Integer kind;
    private final String  name;
    private final String  desc;
    private final String  path;
    private final String  deleted;
    private final Long    changeNo;
    private final Long    pathChangeNo;

    //xxx: the order of the columns is the one of EsqUserGroupJpa.findMembersForTree; the class of a number depends on
    // the database
    GroupMember(Object[] row) {
        this.groupId      = toLong(row[0]).toString();
        this.id           = toLong(row[1]).toString();
        this.kind         = toLong(row[2]).intValue();
        this.name         = (String) row[3];
        this.desc         = (String) row[4];
        this.path         = (String) row[5];
        this.deleted      = row[6] == null ? null : row[6].toString();
        this.changeNo     = toLong(row[7]);
        this.pathChangeNo = toLong(row[8]);
    }

    private static Long toLong(Object value) {
        return value == null ? null : ((Number) value).longValue();
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public Integer getKind() {
        return kind;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDesc() {
        return desc;
    }

    @Override
    public String getParentId() {
        return groupId;
    }

    @Override
    public String getPath() {
        return path;
    }

    @Override
    public String getStatus() {
        return deleted;
    }

    @Override
    public Long getChangeNo() {
        return changeNo;
    }

    @Override
    public Long getPathChangeNo() {
        return pathChangeNo;
    }

    @Override
    public boolean isShortcut() {
        return true;
    }
}
