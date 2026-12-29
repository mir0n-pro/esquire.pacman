/*
 *  Esquire frameworks (tm)
 *  pacPack service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/28/2026 mir0n  v2.0.7 -- created: the service of the user groups: the buses entity and audit, the biz module
 *                   PacBiz
 * 12/29/2026 mir0n  v2.0.7 -- bizBus(): a server of the biz bus for the user groups; the bus key biz
 */

package pro.mir0n.esquire.pacPack;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.context.event.ApplicationStartingEvent;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.core.Ordered;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import pro.mir0n.esquire.backend.o11y.ObservabilityConfig;
import pro.mir0n.esquire.backend.biz.BizLogicLifecycleRegistrar;
import pro.mir0n.esquire.backend.messaging.BusServerAdapter;
import pro.mir0n.esquire.backend.storage.EsqEntityDictionaryStorage;
import pro.mir0n.esquire.backend.storage.EsqObjectKindStorage;
import pro.mir0n.esquire.backend.storage.EsqRolesStorage;
import pro.mir0n.esquire.backend.storage.roles.JpaRolesRepository;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.esquire.pacMan.PacKinds;
import pro.mir0n.esquire.pacPack.messaging.BizRequestHandler;
import pro.mir0n.messaging.BusHealthIndicator;
import pro.mir0n.messaging.MessagingBus;

@Slf4j
@SpringBootApplication(scanBasePackages = {
        "pro.mir0n.esquire.pacPack",
        "pro.mir0n.esquire.backend.service",
        "pro.mir0n.esquire.backend.security",
        "pro.mir0n.esquire.backend.error"
})
@Import(ObservabilityConfig.class)
@EntityScan(basePackages = {"pro.mir0n.esquire.backend.jpa"})
@EnableJpaRepositories(basePackages = {
        "pro.mir0n.esquire.pacPack.jpa",
        "pro.mir0n.esquire.backend.storage.roles"
})
public class PacPackApplication {

    private static final org.slf4j.Logger devLog = LoggerFactory.getLogger("develop." + PacPackApplication.class.getName());

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(PacPackApplication.class);
        app.addListeners(new PacPackApplicationStartingListener());
        app.addListeners(new PacPackApplicationReadyListener());
        app.addListeners(new BizLogicLifecycleRegistrar());
        // the bus lifecycle (build/start/close) in one call -- registered LAST so start() runs after roles load.
        app.addListeners(new MessagingBusLifecycleRegistrar());

        app.run(args);
    }

    /** The biz bus in the SERVER role, for the user groups. Off by default: its rod is XRodDisabled then. */
    @Bean(initMethod = "start")
    public BusServerAdapter bizBus(BizRequestHandler handler) {
        return new BusServerAdapter(EsqConstants.BUS_KEY_BIZ, handler, PacKinds.kindsOf(PacKinds.GROUP));
    }

    public static class PacPackApplicationStartingListener implements ApplicationListener<ApplicationStartingEvent> {
        @Override
        public void onApplicationEvent(ApplicationStartingEvent event) {
            devLog.debug("ApplicationStartingEvent received: {}", event.getTimestamp());

            boolean result = EsqObjectKindStorage.getInstance().init((String)null);
            if (!result) {
                System.out.println("Failed to load esq-object-kinds.xml");
                System.exit(-1); // Exit the JVM immediately
            }
            devLog.debug("EsqObjectKindStorage loaded");

            result = EsqEntityDictionaryStorage.getInstance().init((String)null);
            if (!result) {
                System.out.println("Failed to load esq-entity-dictionaries.xml");
                System.exit(-1); // Exit the JVM immediately
            }
            devLog.debug("EsqEntityDictionaryStorage loaded");
        }
    }

    public static class PacPackApplicationReadyListener implements ApplicationListener<ApplicationReadyEvent> {
        @Override
        public void onApplicationEvent(ApplicationReadyEvent event) {
            JpaRolesRepository repo = event.getApplicationContext().getBean(JpaRolesRepository.class);
            boolean result = EsqRolesStorage.getInstance().init(repo);
            if (!result) {
                System.out.println("Failed to load EsqRolesStorage");
                System.exit(-1);
            }
            devLog.debug("EsqRolesStorage loaded");
        }
    }


    public static class MessagingBusLifecycleRegistrar implements ApplicationListener<ApplicationEvent>, Ordered {

        @Override
        public int getOrder() {
            return Ordered.LOWEST_PRECEDENCE;   // each bus phase runs after the service's same-event listeners
        }

        @Override
        public void onApplicationEvent(ApplicationEvent event) {
            MessagingBus bus = MessagingBus.getInstance();
            if (event instanceof ApplicationEnvironmentPreparedEvent e) {
                bus.init(e.getEnvironment(), new String[]{EsqConstants.BUS_KEY_ENTITY, EsqConstants.BUS_KEY_AUDIT,
                        EsqConstants.BUS_KEY_BIZ});
                devLog.debug("MessagingBus initiated (rods built, paused)");
            } else if (event instanceof ApplicationReadyEvent e) {
                bus.start();                             // run them -- traffic flows only from here
                devLog.debug("MessagingBus started (rods running)");
                BusHealthIndicator.register(e.getApplicationContext(), bus);   // forward bus connection health to /actuator/health (no @Bean)
                devLog.debug("MessagingBus health indicator registered");
            } else if (event instanceof ContextClosedEvent) {
                bus.close();                             // drain in-flight + close transport
                devLog.debug("MessagingBus closed (rods shut down)");
            }
        }
    }
}
