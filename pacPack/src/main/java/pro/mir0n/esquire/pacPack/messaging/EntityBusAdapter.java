/*
 *  Esquire frameworks (tm)
 *  pacPack service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/28/2026 mir0n  v2.0.7 -- created: sends the changes of the groups and of the shortcuts to the entity bus
 */
package pro.mir0n.esquire.pacPack.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.messaging.BusConstants;
import pro.mir0n.messaging.MessagingBus;
import pro.mir0n.messaging.IXRod;
import pro.mir0n.messaging.RodEvent;

import java.util.Map;

/**
 * The pacPack end of the entity bus (SERVER role): the transmit leg onto the entity-broadcast TOPIC. Each call
 * builds a {@link RodEvent} (msg-type UE) and sends it out the leg. Publish only after the transaction commits.
 */
@Slf4j
@Component
public class EntityBusAdapter {

    private final IXRod rod;

    public EntityBusAdapter() {
        // entity SERVER: transmit only (no receive worker).
        this.rod = MessagingBus.getInstance().getXRod(EsqConstants.BUS_KEY_ENTITY);
        this.rod.transmit(null);   // role-support: probe -- throws if the rod has no transmit leg
    }

    public void publish(int entityKind, String entityId, String eventType,
                        String requestId, String correlationId, Map<String, Object> text, Long changeNo) {
        RodEvent e = new RodEvent(RodEvent.opFromCode(eventType), entityKind, entityId, null, changeNo,
                System.currentTimeMillis(), correlationId, requestId, null, null,
                BusConstants.MSG_TYPE_ENTITY_BROADCASTS, text != null ? text : Map.of());
        rod.transmit(e);
        log.info("ENTITY | UE | {} | {} | {} | {} | cn={}", eventType, entityKind, entityId, correlationId, changeNo);
    }
}
