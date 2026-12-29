/*
 *  Esquire frameworks (tm)
 *  pacMan.lib
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/28/2026 mir0n  v2.0.7 -- created: the user group: the name, the description and the organization
 */

package pro.mir0n.esquire.pacMan.dto.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import pro.mir0n.esquire.backend.dto.EsqEntity;
import pro.mir0n.esquire.backend.jpa.EsqEntityJpa;
import pro.mir0n.esquire.backend.jpa.EsqNameValueJpa;

import java.util.List;

/** The user group: the name, the description and the organization, all of them in EsqEntity. */
@Data
@Schema(
        name = "EsqUserGroup",
        description = "Holds User group entity state. Extends EsqEntity"
)
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class EsqUserGroup extends EsqEntity {

    public EsqUserGroup() {
        super();
    }

    @Override
    protected void fillDetails(EsqEntityJpa jpa) {}

    @Override
    protected void fillCustom(List<EsqNameValueJpa> custom) {}

    @Override
    protected void fillChildren(List<EsqEntityJpa> children) {}

    @Override
    protected void fillPerson(EsqEntityJpa person) {}

    @Override
    protected void fillAddress(EsqEntityJpa address) {}

    @Override
    protected void fillBizAddress(EsqEntityJpa address) {}
}
