/*
 *  Esquire frameworks (tm)
 *  pacMan.lib
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/27/2026 mir0n  v2.0.7 -- created: the user group, a node of the tree under an organization, with no status
 */

package pro.mir0n.esquire.pacMan.jpa.entity;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import pro.mir0n.esquire.backend.biz.IEsqBizNode;
import pro.mir0n.esquire.backend.jpa.EsqEntityJpa;

/** The user group. Its parent is an organization, and it has no status. */
@Entity
@Getter @Setter @ToString
public class EsqUserGroupJpa extends EsqEntityJpa implements IEsqBizNode {
    private String path;

    @Override
    public String getStatus() {
        return null;
    }
}
