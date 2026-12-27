/*
 *  Esquire frameworks (tm)
 *  Esquire Haubergeon (Gatling stress/load harness)
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 05/23/2026 mir0n  created: message-loss / night-watch SWAP scenario. Recreates bizTree in SWAP
 *                   mode, stops ActiveMQ, creates a user (lands in DB, CREATE broadcast lost), proves
 *                   the user is MISSING from the cache, waits one night-watch sweep, and proves the
 *                   SWAP promoted the fresh shadow so the user is now present. Fully automatic via the
 *                   Cmd infra steps (stop/start broker, recreate biztree) -- no operator.
 * 06/10/2026 mir0n  @SimulationInfo description trimmed to fit the hauberk list table (<=90 chars)
 * 10/13/2026 mir0n  v2.0.0 -- moved into services2/hauberk, the Esquire half of the harness: the
 *                   generic machinery is Armoury's armoury-hauberk, this project is the Esquire
 *                   routines over it
 * 12/25/2026 mir0n  v2.0.6 -- the broker is started again and the office removed also when a step fails; the sweep is
 *                   repeated until four tree reads in a row have the user, 20 sweeps at most; an assertion on the
 *                   last tree read ends a failed run with an error
 */
package pro.mir0n.esquire.hauberk.simulations;

import pro.mir0n.hauberk.simulations.SimulationInfo;

import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;
import pro.mir0n.esquire.hauberk.chain.*;
import pro.mir0n.hauberk.chain.Cmd;

import java.time.Duration;
import java.util.Map;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * Anti-entropy proof: the night-watch detects a cache that drifted because a JMS broadcast was lost,
 * and (in SWAP mode) self-heals by promoting the freshly-loaded shadow.
 *
 * Flow (single VU, fully automatic):
 *   1. recreate bizTree with on-mismatch = SWAP and a LONG sweep interval (so the periodic sweep
 *      won't auto-heal before we observe the miss), wait until it is serving.
 *   2. ensure the test office exists (broker UP, so it lands in the cache).
 *   3. stop ActiveMQ.
 *   4. create a user -> persisted in the DB, but the CREATE broadcast is lost (no broker).
 *   5. CompareTrees -> the user is MISSING in the cache (cmpMissingInBiztree >= 1). EXPECTED.
 *   6. force a sweep (POST /esq-sweep) -> night-watch loads the shadow from postgres (it HAS the user),
 *      checksums mismatch, SWAP promotes the shadow to serving. Repeated, one replica at a time.
 *   7. CompareTrees -> the user is now PRESENT (cmpMissingInBiztree == 0). The sweep self-healed.
 *   8. start ActiveMQ, clean up -- also when a step before it failed. The run ends with an error then.
 */
@SimulationInfo("Message-loss + night-watch SWAP: broker down, user missed, sweep promotes fresh shadow")
public class MessageLossSimulation extends AEsqSimulation {

    private static final String RECOVERED = "GET /esq-tree (recovered)";
    private static final int    MAX_SWEEPS = 20;
    private static final int    MATCHES_IN_A_ROW = 4;

    private final ChainBuilder brokerDown =
            // 4. create a user -> DB only; CREATE broadcast lost.
            exec(CreateUser.chain)
            // 5. prove the drift: user missing from the cache.
            .exec(CompareTrees.chain)
            .exec(session -> {
                int missing = session.getInt("cmpMissingInBiztree");
                System.err.println("[MessageLoss] after create with broker DOWN: missingInBiztree="
                        + missing + " (expect >=1: the user's CREATE broadcast was lost)");
                return session.set("lost", missing >= 1).set("matches", 0);
            })
            // 6. sweep OVER REST (gateway): 202 (async); the sweep runs on the director's night-watch thread
            //    -> loads shadow from postgres -> mismatch -> SWAP.
            //xxx: each replica has its own cache and one sweep reaches one replica, so the sweep is repeated
            //     until several reads in a row are right
            .asLongAs(session -> session.getInt("matches") < MATCHES_IN_A_ROW
                                 && session.getInt("sweeps") < MAX_SWEEPS, "sweeps").on(
                exec(ForceSweep.chain)
                .pause(Duration.ofSeconds(2))
                .exec(CompareTrees.chain)
                .exec(session -> {
                    int matches = 0;
                    if (session.getInt("cmpMissingInBiztree") == 0) {
                        matches = session.getInt("matches") + 1;
                    }
                    return session.set("matches", matches);
                }))
            // 7. prove recovery: the user is in the cache of every replica that answered.
            .exec(session -> {
                System.err.println("[MessageLoss] after sweep (SWAP): missingInBiztree="
                        + session.getInt("cmpMissingInBiztree") + ", right reads in a row="
                        + session.getInt("matches") + " (expect 0 and " + MATCHES_IN_A_ROW + ")");
                return session.set("recovered", session.getBoolean("lost")
                                                && session.getInt("matches") >= MATCHES_IN_A_ROW);
            });

    ScenarioBuilder scn = scenario("message-loss-swap")
            .exec(session -> session.set("officeName", "hauberk-office-msgloss"))
            // 1. bizTree in SWAP mode + long sweep interval (we force the one sweep ourselves), fresh.
            .exec(Cmd.run("recreate-biztree",
                    Map.of("BIZTREE_ON_MISMATCH", "SWAP",
                           "BIZTREE_SWEEP_INTERVAL_MS", "600000"))).exitHereIfFailed()
            .exec(WaitCacheReady.chain).exitHereIfFailed()
            // 2. office in the cache (broker up).
            .exec(EnsureOffice.chain).exitHereIfFailed()
            // 3. lose the broker.
            .exec(Cmd.run("stop-amq")).exitHereIfFailed()
            // 4-7. whatever fails in here, the broker comes back in step 8.
            .exec(brokerDown)
            // 8. restore the broker, clean up.
            .exec(Cmd.run("start-amq"))
            .exec(WaitCacheReady.chain)
            .exec(CleanupOfficeByName.chain)
            .doIf(session -> session.contains("recovered") && session.getBoolean("recovered")).then(
                exec(http(RECOVERED).get("/esq-tree").queryParam("id", "1").check(status().is(200))));

    {
        setUp(scn.injectOpen(atOnceUsers(1)))
                .protocols(httpProtocol)
                //xxx: a session that failed is no error for Gatling; without this the run ends with exit 0
                .assertions(details(RECOVERED).successfulRequests().count().is(1L));
    }
}
