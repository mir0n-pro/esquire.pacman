/*
 *  Esquire frameworks (tm)
 *  pacPack service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/28/2026 mir0n  v2.0.7 -- created: the audit @Bean: a CommitBridge with the audit message type and
 *                   EsqEventContext
 */

package pro.mir0n.esquire.pacPack.audit;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pro.mir0n.esquire.backend.service.EsqEventContext;
import pro.mir0n.messaging.BusConstants;
import pro.mir0n.messaging.bridge.CommitBridge;
import pro.mir0n.messaging.bridge.ICommitBridge;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.messaging.MessagingBus;

@Configuration
public class AuditConfig {

    @Bean
    public ICommitBridge audit() {
        return new CommitBridge(MessagingBus.getInstance().getXRod(EsqConstants.BUS_KEY_AUDIT),
                BusConstants.MSG_TYPE_AUDIT, new EsqEventContext());
    }
}
