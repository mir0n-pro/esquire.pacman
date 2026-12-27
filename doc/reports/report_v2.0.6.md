# Release Report: v2.0.5 → HEAD

**Repo:** `esquire.pacman/develop`  
**Top commit:** `042824b`

---

## Release Notes

### doc/release_notes.txt


**v2.0.6-2612.2621**  v2.0.6 -- T7: the deployment to OKE; finalization  
&nbsp;: Config:      Deploy OKE: a merged pending pull request builds the images, deploys to OKE after an approval, and runs  
&nbsp;                 the e2e and smoke tests on the public site  
&nbsp;: Config:      OKE takes the infra images of esquire.services at esquire.version  
&nbsp;: Config:      the postgres image pin moves to v2.0.6-2612.2621  
&nbsp;: Doc:         README.md  

**v2.0.6-2612.2614**  v2.0.6 -- T5: the tests drive every operation, the socket and the failures  
&nbsp;: Feature:     o11y-test drives every business operation, the socket, the standby pacMan and three failures: the  
&nbsp;                 broker down, a failed move, a refused move  
&nbsp;: Feature:     o11y-test fails when a meter stayed empty; it checks paacMan and blinkyPostern too  
&nbsp;: Fix:         the socket timer has its trace links in Grafana  
&nbsp;: Fix:         the message-loss run starts the broker again and ends with an error when a step fails  
&nbsp;: Fix:         the hauberk settings of docker name pacman's own compose files and the compact broker  
&nbsp;: Fix:         Deploy local switches blinkyPostern between the classic and the compact shape  
&nbsp;   Components:   blinkyPostern,  
&nbsp;                 hauberk,  
&nbsp;                 test  

**v2.0.6-2612.2421**  v2.0.6 -- T5: the README tells what is here and how to build it  
&nbsp;: Refactoring: the hauberk reads the entity id of a tree node as a string  
&nbsp;: Doc:         README.md  
&nbsp;   Components:   hauberk  

**v2.0.6-2612.1723**  v2.0.6 -- T3: pacman builds on the published esquire.services, not on its source  
&nbsp;: Config:      the native images are built on the esquire.services images esquire.-mock; the version is  
&nbsp;                 esquire.version in the pom  
&nbsp;: Config:      the infra images are no longer built here; the builds are kept as comments  
&nbsp;: Config:      the build no longer includes services2: pacman has its own parent, and esquire-common comes from  
&nbsp;                 GitHub Packages  
&nbsp;: Config:      the infra tags are pacman's own (k8s-compact values); keycloak takes the realm built into its  
&nbsp;                 image  
&nbsp;: Config:      a CI workflow builds and tests every push; Deploy local pulls the esquire.services images from  
&nbsp;                 GHCR, then deploys to docker and local k8s on a pending push  
&nbsp;   Components:   pacMan,  
&nbsp;                 paacMan,  
&nbsp;                 blinkyPostern,  
&nbsp;                 blinky,  

**v2.0.6-2612.1702**  v2.0.6 -- T2: pacman deploys the pacMan domain  
&nbsp;: Feature:     a native service runs the domain: its image from esquire.services, with the pacMan.lib jar on top  
&nbsp;                 (pacMan.lib/Dockerfile.domain)  
&nbsp;: Config:      compose, compose-compact, k8s and k8s-compact build the native and infra images from the sibling  
&nbsp;                 folder services2, then put the domain on top  
&nbsp;: Config:      k8s-oci and k8s-oci-compact build and push the same way: the native image first, then the domain  
&nbsp;: Fix:         the o11y inventory reads the code of both pacman and services2  
&nbsp;   Components:   pacMan.lib,  
&nbsp;                 test  

**v2.0.6-2612.1700**  v2.0.6 -- T1: the domain moved from esquire.services  
&nbsp;: Refactoring: pacMan, paacMan, blinkyPostern and blinky moved from esquire.services, as they were there  
&nbsp;: Refactoring: hauberk copied from esquire.services, as it was there  
&nbsp;: Refactoring: k8s-oci and k8s-oci-compact moved from esquire.services, as they were there  
&nbsp;: Refactoring: compose, compose-compact, k8s, k8s-compact and the test scripts copied from esquire.services, as  
&nbsp;                 they were there  
&nbsp;: Feature:     pacMan.lib brings the domain's kinds, dictionaries and service settings (META-INF/domain)  
&nbsp;: Config:      the build includes esquire.services from the sibling folder services2; the moved modules take  
&nbsp;                 their parent from it; hauberk is esquire-pacman-hauberk  
&nbsp;   Components:   pacMan.lib,  
&nbsp;                 pacMan,  
&nbsp;                 paacMan,  
&nbsp;                 blinkyPostern,  
&nbsp;                 blinky,  
&nbsp;                 hauberk,  
&nbsp;                 test  

---

## Code Changes

### blinky/src/main/java/pro/mir0n/esquire/blinky/changes.txt

Esquire blinky -- the socket client and its command line  

**12/11/2026** mir0n  v2.0.5 -- T7: the socket sign-in before the upgrade, the token frame, the client certificate sign-in  
Blinky  
&nbsp;- v2.0.5 -- --cert / --key: the client certificate sign-in (BlinkyClient.openWithCertificate); --key goes with  
&nbsp;- -cert only; a refused sign-in (BlinkyRefusedException) prints 'refused  ' and exits 1; the wait  
&nbsp;   for a close after the upgrade out  
BlinkyCertificate  (new)  
&nbsp;- v2.0.5 -- created: an SSLContext from a client certificate and its unencrypted PKCS#8 PEM key -- sslContextOf(),  
&nbsp;   keyManagersOf()  
BlinkyClient  
&nbsp;- v2.0.5 -- connect() renews the token on the open socket: 60 s before its exp, or halfway through what is left when  
&nbsp;   that is later; a renewal that fails on the way is tried again every 10 s while the token lasts, a refused one is  
&nbsp;   not; renew(token) sends the token frame; openWithCertificate(): a wss:// socket with a client certificate and no  
&nbsp;   token; a refused upgrade throws BlinkyRefusedException with the status and the reason  
BlinkyFrames  
&nbsp;- v2.0.5 -- tokenFrame(): the op token frame; expiryOf(): the token's exp claim, read with no signature check, -1  
&nbsp;   when none  
BlinkyRefusedException  (new)  
&nbsp;- v2.0.5 -- created: a sign-in refused before the upgrade -- the HTTP status and the reason  
IBlinkyClient  
&nbsp;- v2.0.5 -- renew(token): a fresh token for the open socket, answered 200 with the new expiry or the refusal's  
&nbsp;   status; a refused sign-in fails the connect with a BlinkyRefusedException  

**11/29/2026** mir0n  v2.0.4 -- T6: code review -- the shared code in common, the per-socket limit  
BlinkyClient  
&nbsp;- v2.0.4 -- send(): the command waits in the map before the closed check; the deadline is orTimeout(), and its  
&nbsp;   TimeoutException becomes the BlinkyException 'no answer within N ms'; closed() returns a copy; BlinkyCommand,  
&nbsp;   BlinkyAnswer and BlinkyClosed from blinky.dto  
IBlinkyClient  
&nbsp;- v2.0.4 -- closed() returns a new copy each call; BlinkyCommand, BlinkyAnswer and BlinkyClosed from blinky.dto  
Blinky  
&nbsp;- v2.0.4 -- the frame types from blinky.dto  
BlinkyFrames  
&nbsp;- v2.0.4 -- the frame types from blinky.dto  
BlinkyLines  
&nbsp;- v2.0.4 -- the frame types from blinky.dto  
dto.BlinkyAnswer  (moved)  
&nbsp;- v2.0.4 -- moved from blinky to blinky.dto  
dto.BlinkyClosed  (moved)  
&nbsp;- v2.0.4 -- moved from blinky to blinky.dto  
dto.BlinkyCommand  (moved)  
&nbsp;- v2.0.4 -- moved from blinky to blinky.dto  

**11/28/2026** mir0n  v2.0.4 -- T2-T3: blinky, the client of blinkyPostern  
Blinky  (new)  
&nbsp;- v2.0.4 -- created: the picocli command line -- signs in (a login id and password on esq-socket, or a client id  
&nbsp;   and secret), opens the socket, sends one command per line from a file or the input, prints each answer; exit 0  
&nbsp;   when every answer is a 2xx, 1 when one is not, 2 when the client could not run. The password and the secret  
&nbsp;   come from the environment or a prompt, never the command line  
BlinkyAnswer  (new)  
&nbsp;- v2.0.4 -- created: one answer frame -- correlationId, status, result or problem, innerMs, outerMs and the frame  
&nbsp;   text; isOk() for a 2xx  
BlinkyClient  (new)  
&nbsp;- v2.0.4 -- created: IBlinkyClient on the JDK WebSocket -- the Bearer token on the upgrade, a correlation id per  
&nbsp;   command, the answers matched back by it, the sends put in a line; the HttpClient pinned to HTTP/1.1  
BlinkyClosed  (new)  
&nbsp;- v2.0.4 -- created: how a socket closed -- the close code and reason; NORMAL 1000, REFUSED 1008, BROKEN -1  
BlinkyCommand  (new)  
&nbsp;- v2.0.4 -- created: one command -- op, kind, id, cmd, fields; money() for an op esq-acct command  
BlinkyException  (new)  
&nbsp;- v2.0.4 -- created: a failure of the client itself  
BlinkyFrames  (new)  
&nbsp;- v2.0.4 -- created: the JSON text frames, the client's side -- commandFrame() and answerOf(), the field names of  
&nbsp;   blinkyPostern  
BlinkyLines  (new)  
&nbsp;- v2.0.4 -- created: one input line as a command -- a JSON command or a money verb (deposit, withdrawal,  
&nbsp;   transfer) with the amount typed positive; null for a blank or # line  
BlinkySignIn  (new)  
&nbsp;- v2.0.4 -- created: the Keycloak token for the socket -- password() on the app client esq-socket, client() on  
&nbsp;   client_credentials  
IBlinkyClient  (new)  
&nbsp;- v2.0.4 -- created: a signed-in socket to blinkyPostern -- send(), closed(), close()  
pom.xml  (new)  
&nbsp;- created: picocli and jackson-databind; maven-shade-plugin builds esquire-blinky.jar with the main class  
&nbsp;   pro.mir0n.esquire.blinky.Blinky  

### blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/changes.txt

Esquire blinkyPostern Microservice  

**12/26/2026** mir0n  v2.0.6 -- T5: the tests drive every operation, the socket and the failures  
**socket.PosternMeters**  
&nbsp;- v2.0.6 -- esq.postern.outer is recorded in the scope of the command's span  

**12/11/2026** mir0n  v2.0.5 -- T7: the socket sign-in before the upgrade, the token frame, the client certificate sign-in  
BlinkyPosternConfig  
&nbsp;- v2.0.5 -- posternSignInCheck() and posternSignInFilter() beans; posternSocketHandler() takes the  
&nbsp;   PosternSignInCheck in place of the JWT decoder; socketService(): a WebFluxConfigurer hands WebFlux a  
&nbsp;   PosternSocketService around HandshakeWebSocketService, the webSocketHandlerAdapter() bean out  
dto.TokenRenewal  (new)  
&nbsp;- v2.0.5 -- created: a token frame -- the client's correlation id and the fresh token  
**socket.PosternFrames**  
&nbsp;- v2.0.5 -- read(): a frame parsed to a map; isToken() and renewalOf() for the token frame (op token, 400 when it  
&nbsp;   carries no token); commandOf(Map); renewed(): the 200 answer with result.expiresAt in epoch seconds  
**socket.PosternMeters**  
&nbsp;- v2.0.5 -- tokenSpan(): the span of a token frame, 'postern token', tag esq.op=token  
**socket.PosternSession**  
&nbsp;- v2.0.5 -- expireWith(at, timer): one expiry timer per socket, only a later expiry replaces it, returns the expiry  
&nbsp;   that holds; getExpiresAt(); close() disposes the timer  
socket.PosternSignIn  (new)  
&nbsp;- v2.0.5 -- created: a passed sign-in -- the login id, its expiry (the token's exp or the client certificate's end)  
&nbsp;   and whether a client certificate signed it in  
socket.PosternSignInCheck  (new)  
&nbsp;- v2.0.5 -- created: the sign-in check for the upgrade and the token frame -- check(token), checkRenewal(token,  
&nbsp;   span), checkCertificate(certificate) (the subject CN is the login id); the claims from the ClaimsCache, the app  
&nbsp;   role required; statusOf(error): 401, 403, 503 or 500  
socket.PosternSignInFilter  (new)  
&nbsp;- v2.0.5 -- created: a WebFilter on the socket path that signs in before the upgrade -- the bearer token, or the  
&nbsp;   client certificate when the request carries no Authorization; a pass puts the PosternSignIn in the exchange  
&nbsp;   attributes, a refusal answers 401 or 403 with the reason, a 5xx a fixed text with the request id  
**socket.PosternSocketHandler**  
&nbsp;- v2.0.5 -- the sign-in out (PosternSignInFilter); the PosternSignIn comes with the WebSocket session, none closes  
&nbsp;   it with 1011 'not signed in'; an expiry timer closes the socket with 1008 'token expired'; the token frame:  
&nbsp;   PosternSignInCheck.checkRenewal() under its own span, 200 with the expiry that holds, 403 for another login id or  
&nbsp;   a certificate connection, a 5xx detail kept in the log; a claims TimeoutException answers 503, logged 'claims  
&nbsp;   timed out'; a 5xx command fault other than a ResponseStatusException answers a fixed detail with the socket id  
socket.PosternSocketService  (new)  
&nbsp;- v2.0.5 -- created: a WebSocketService around the plain one -- the PosternSignIn from the exchange attributes goes  
&nbsp;   on to the WebSocket session attributes  
**socket.SignInRefusedException**  
&nbsp;- v2.0.5 -- carries the HttpStatus (401 or 403): the constructors take it, getStatus()  

**12/10/2026** mir0n  v2.0.5 -- pacMan.lib: the account domain out of the framework  
**socket.PosternFrames**  
&nbsp;- v2.0.5 -- BIZ_OP_ACCT from PacManConstants (pacMan.lib)  

**12/09/2026** mir0n  v2.0.5 -- the claims lookup on the request-response bus  
BlinkyPosternApplication  
&nbsp;- v2.0.5 -- the bus keys add rr-claims  
BlinkyPosternConfig  
&nbsp;- v2.0.5 -- claimsCache(Environment, ObjectMapper, ObjectProvider): common's ClaimsCache  
&nbsp;   on the request-response bus, its settings read under esq.blinky-postern.oauth; the cache-idle-ms,  
&nbsp;   claims-uri, claims-timeout-ms and connect-timeout-ms fields, the WebClient building and the  
&nbsp;   EvictionListener bean out; bizBusClient() on BUS_KEY_BIZ  
**socket.PosternSocketHandler**  
&nbsp;- v2.0.5 -- the sign-in hands the request span from the Reactor context (EsqReactiveTrace.spanOf) to  
&nbsp;   claimsOf, a command its command span; the WebClientRequestException -> 503 branch out  

**11/29/2026** mir0n  v2.0.4 -- T6: code review -- the shared code in common, the per-socket limit  
BlinkyPosternConfig  
&nbsp;- v2.0.4 -- BizBusClient, ClaimsCache, EvictionListener and WebClientUserClaimsClient from common; the claims cache  
&nbsp;   counts under esq.biz.postern.oauth.total; esq.blinky-postern.max-in-flight (default 100) and over-limit-wait-ms  
&nbsp;   (default 0) to the socket handler  
**socket.PosternSocketHandler**  
&nbsp;- v2.0.4 -- maxInFlight and overLimitWaitMs in the constructor: a command over the socket's limit is held until a  
&nbsp;   place frees up, or with a wait answered 429 once it runs out (counted under its op); doOnCancel ends the span of a  
&nbsp;   command its socket closed under; BizBusClient and ClaimsCache from common, SocketCommand from blinkyPostern.dto  
**socket.PosternSession**  
&nbsp;- v2.0.4 -- the per-socket limit: maxInFlight in the constructor (0 = no limit); admit(), hold(), unhold(),  
&nbsp;   heldCount(), release() -- a command over the limit is held, and each command leaving the bus starts the oldest  
&nbsp;   held one; close() drops the held ones  
**socket.PosternMeters**  
&nbsp;- v2.0.4 -- cancelled(span): a command its socket closed under tags esq.status=cancelled and ends its span, nothing  
&nbsp;   counted; openSockets() out; SocketCommand from blinkyPostern.dto  
**socket.PosternFrames**  
&nbsp;- v2.0.4 -- SocketCommand from blinkyPostern.dto  
dto.SocketCommand  (moved)  
&nbsp;- v2.0.4 -- moved from blinkyPostern.socket to blinkyPostern.dto  
bus.BizBusClient  (removed)  
&nbsp;- v2.0.4 -- the copy out; common's backend.messaging.biz.BizBusClient in its place  
oauth.ClaimsCache  (removed)  
&nbsp;- v2.0.4 -- the copy out; common's backend.security.claims.ClaimsCache in its place  
oauth.EvictionListener  (removed)  
&nbsp;- v2.0.4 -- the copy out; common's backend.security.claims.EvictionListener in its place  
oauth.IUserClaimsClient  (removed)  
&nbsp;- v2.0.4 -- the copy out; common's backend.security.claims.IUserClaimsClient in its place  
oauth.WebClientUserClaimsClient  (removed)  
&nbsp;- v2.0.4 -- the copy out; common's backend.security.claims.WebClientUserClaimsClient in its place  
**resources/application.yml**  
&nbsp;- esq.blinky-postern.max-in-flight (BLINKY_POSTERN_MAX_IN_FLIGHT, default 100); esq.blinky-postern.over-limit-wait-ms  
&nbsp;    (BLINKY_POSTERN_OVER_LIMIT_WAIT_MS, default 0)  

**11/29/2026** mir0n  v2.0.4 -- the socket in o11y: meters, traces, the boards  
socket.PosternMeters  (new)  
&nbsp;- v2.0.4 -- created: the socket's meters and its span per command -- the gauge esq.postern.sockets (through  
&nbsp;   Gauges), the counter esq.postern.commands.total (op, status), the timers esq.postern.outer (frame in to answer  
&nbsp;   out) and esq.postern.inner (the bus round trip), both by op; commandSpan() opens the span 'postern '  
&nbsp;   (esq.op, esq.kind) and answered() tags esq.status and ends it. No registry or no tracer -> no-ops  
**socket.PosternSocketHandler**  
&nbsp;- v2.0.4 -- PosternMeters and the service-times flag in the constructor: a socket counts open and closed, every  
&nbsp;   answered frame counts by status with its outer time, a bus answer records the inner time; a span per command  
&nbsp;   goes to the bus client, and with a span the bus correlation id is its trace id; capture follows service-times;  
&nbsp;   a bad frame counts under op bad-frame; statusOf() / detailOf() in place of errorFrame()  
**socket.PosternFrames**  
&nbsp;- v2.0.4 -- statusOf(): the answer body's status, 502 when it has none; answer() reads it  
BlinkyPosternConfig  
&nbsp;- v2.0.4 -- esq.blinky-postern.service-times (default true); the socket handler gets PosternMeters on the meter  
&nbsp;   registry and the tracer, each taken only when observability built it  
**resources/application.yml**  
&nbsp;- esq.blinky-postern.service-times (BLINKY_POSTERN_SERVICE_TIMES, default true);  
&nbsp;   esquire.observability.metrics.histogram-timers: esq.postern.outer, esq.postern.inner  

**11/28/2026** mir0n  v2.0.4 -- T1-T4: blinkyPostern, the socket face of the blinky app  
BlinkyPosternApplication  (new)  
&nbsp;- v2.0.4 -- created: the blinkyPostern process, the side gate of the blinky app; the bus health on  
&nbsp;   /actuator/health, kept out of the readiness group  
BlinkyPosternConfig  (new)  
&nbsp;- v2.0.4 -- created: the beans under esq.blinky-postern -- the biz bus client, the claims cache over keySmith's  
&nbsp;   /esq-claims with its eviction listener, the token decoder on the Keycloak keys (jwk-set-uri), and the socket  
&nbsp;   handler mapped on socket-path  
bus.BizBusClient  (new)  
&nbsp;- v2.0.4 -- created: copied from the gateway's -- the CLIENT end of the biz bus; send() posts a command and  
&nbsp;   returns a Mono completed by the answer with the same correlation id, a deadline sweep, maxPending  
oauth.ClaimsCache  (new)  
&nbsp;- v2.0.4 -- created: copied from the gateway's -- the user claims keyed by login id, evicted by uid, kept while  
&nbsp;   asked for; counts esq.biz.postern.oauth.total (hit / miss / stale)  
oauth.EvictionListener  (new)  
&nbsp;- v2.0.4 -- created: copied from the gateway's -- an access-profile DELETE on the claims bus evicts the user from  
&nbsp;   the claims cache  
oauth.IUserClaimsClient  (new)  
&nbsp;- v2.0.4 -- created: copied from the gateway's -- fetch(loginId) of the user claims  
oauth.WebClientUserClaimsClient  (new)  
&nbsp;- v2.0.4 -- created: copied from the gateway's -- IUserClaimsClient on a WebClient GET to keySmith; a 404 is a  
&nbsp;   BadCredentialsException  
socket.BadFrameException  (new)  
&nbsp;- v2.0.4 -- created: a frame that cannot become a command; carries the status and the client's correlation id  
socket.PosternFrames  (new)  
&nbsp;- v2.0.4 -- created: the JSON text frames -- commandOf() reads a command frame (correlationId, op esq-acct only,  
&nbsp;   kind, id, cmd, fields), answer() and error() write the answer and the problem frames  
socket.PosternSession  (new)  
&nbsp;- v2.0.4 -- created: one signed-in socket -- the login id, the outbound frames on a unicast sink, the commands in  
&nbsp;   flight by client correlation id; close() cancels them  
socket.PosternSocketHandler  (new)  
&nbsp;- v2.0.4 -- created: the WebSocketHandler -- the Bearer token on the upgrade checked on the Keycloak keys, the  
&nbsp;   claims from the cache, the app role required; a refusal closes with 1008 and the reason. Each command frame  
&nbsp;   goes to paacMan over the biz bus with a fresh 32-character bus correlation id and the user's claims; the answer  
&nbsp;   goes back as a frame with the client's correlation id; a repeated in-flight correlation id answers 409. A  
&nbsp;   client gone with no close frame logs as dropped (INFO), any other end of the socket as socket failed (ERROR)  
socket.SignInRefusedException  (new)  
&nbsp;- v2.0.4 -- created: a sign-in the postern refuses; the message is the close reason  
socket.SocketCommand  (new)  
&nbsp;- v2.0.4 -- created: one command frame as it came in -- correlationId, op, kind, id, cmd, fields  
resources/application.yml  (new)  
&nbsp;- created: esq.blinky-postern -- socket-path, app-role, jwk-set-uri, the oauth claims cache (claims-uri on  
&nbsp;   keySmith, cache-idle-ms, timeouts), the biz bus client (timeout, max-pending, sweep); the biz and claims bus  
&nbsp;   refs, the observability switches, the management port and its health groups  
resources/logback-spring.xml  (new)  
&nbsp;- created: the develop and msg channels writing logs/blinkyPostern-develop.log and logs/blinkyPostern-msg.log  
pom.xml  (new)  
&nbsp;- created: depends on esquire-common, herald-messaging, herald-tp-activemq, spring-boot-starter-webflux,  
&nbsp;   spring-boot-starter-actuator and spring-security-oauth2-jose; spring-boot-maven-plugin builds  
&nbsp;   esquire-blinky-postern.jar  
Dockerfile  (new)  
&nbsp;- created: COPY target/esquire-blinky-postern.jar app.jar  
compose.yaml  (new)  
&nbsp;- created: builds the esquire.blinky-postern image from this module  

### hauberk/changes.txt

hauberk changes  

**12/26/2026** mir0n  v2.0.6 -- T5: the tests drive every operation, the socket and the failures  
**simulations.MessageLossSimulation**  
&nbsp;- v2.0.6 -- the broker is started again and the office removed also when a step fails; the sweep is repeated until  
&nbsp;   four tree reads in a row have the user, 20 sweeps at most; an assertion on the last tree read ends a failed run  
&nbsp;   with an error  
**hauberk.properties**  
&nbsp;- v2.0.6 -- cmd.recreate-biztree on pacman's compose.yaml  
&nbsp;- v2.0.6 -- cmd.move-queue-small, cmd.move-queue-normal, cmd.biz-to-pacman and cmd.biz-to-paacman added  
**hauberk-compact.properties**  
&nbsp;- v2.0.6 -- cmd.recreate-biztree on pacman's compose.yaml; cmd.stop-amq and cmd.start-amq on esqc-activemq  
&nbsp;- v2.0.6 -- cmd.move-queue-small, cmd.move-queue-normal, cmd.biz-to-pacman and cmd.biz-to-paacman added  
**hauberk-k8s.properties**  
&nbsp;- v2.0.6 -- cmd.move-queue-small, cmd.move-queue-normal, cmd.biz-to-pacman and cmd.biz-to-paacman added  
**hauberk-k8s-compact.properties**  
&nbsp;- v2.0.6 -- cmd.move-queue-small, cmd.move-queue-normal, cmd.biz-to-pacman and cmd.biz-to-paacman added  

**12/24/2026** mir0n  v2.0.6 -- T5: the entity id of a tree node is a string  
**simulations.RaceCacheLoadSimulation**  
&nbsp;- v2.0.6 -- the entityId of a tree node is read from a String  
**simulations.RaceMoveCreateSimulation**  
&nbsp;- v2.0.6 -- the entityId of a tree node is read from a String  

**12/13/2026** mir0n  v2.0.5 -- T8: the domain behind one biz interface, the folder by kind  
**chain.CompareTrees**  
&nbsp;- v2.0.5 -- the missing shortcut report names the accounts folder in place of FOLDER_ACCOUNT  

**12/11/2026** mir0n  v2.0.5 -- T7: the socket sign-in before the upgrade, the token frame, the client certificate sign-in  
**chain.SocketOpen**  
&nbsp;- v2.0.5 -- the probe frame out -- a refused sign-in answers 401 or 403 in place of the upgrade; with  
&nbsp;   postern.keystore set, the connect drops the Authorization header (ignoreProtocolHeaders) and signs in with the  
&nbsp;   certificate  
chain.SocketRenew  (new)  
&nbsp;- v2.0.5 -- created: ifDue -- a token frame with a fresh Test Driver token on the open socket, checked for 200 and  
&nbsp;   result.expiresAt; due on the first pass, then 60 s before the expiry or halfway through what is left; never with  
&nbsp;   the certificate sign-in  
**cli.EsqRunCommand**  
&nbsp;- v2.0.5 -- certificateToGatling(): with postern.keystore set, hands Gatling its TLS key store  
&nbsp;   (gatling.ssl.keyStore.file, type PKCS12, the password from postern.keystore.password) before the run  
**config.EsqHauberkConfig**  
&nbsp;- v2.0.5 -- KEY_POSTERN_KEYSTORE, KEY_POSTERN_KEYSTORE_PASSWORD; POSTERN_KEYSTORE (postern.keystore, optional)  
**simulations.LoadScenarios**  
&nbsp;- v2.0.5 -- SOCKET_TX: SocketRenew.ifDue at the top of each loop pass  

**11/28/2026** mir0n  v2.0.4 -- the socket tx load over blinkyPostern  
chain.SocketFrames  (new)  
&nbsp;- v2.0.4 -- created: what the socket chains share -- newCorrelationId (cid), money() the esq-acct frame on kind  
&nbsp;   50, AWAIT 35 s, answer() the check matching the cid and status 200  
chain.SocketOpen  (new)  
&nbsp;- v2.0.4 -- created: ws connect to postern.socket, then a probe frame with no id that must come back 400 with the  
&nbsp;   same correlationId -- a refused sign-in fails here  
chain.SocketDeposit  (new)  
&nbsp;- v2.0.4 -- created: the deposit (typeId 1) as a socket frame, awaiting its answer  
chain.SocketWithdrawal  (new)  
&nbsp;- v2.0.4 -- created: the withdrawal (typeId 2, the amount negated) as a socket frame, awaiting its answer  
chain.SocketTransfer  (new)  
&nbsp;- v2.0.4 -- created: the transfer (typeId 3, the amount negated, id2 / kind2 / rate 1) as a socket frame,  
&nbsp;   awaiting its answer  
**config.EsqHauberkConfig**  
&nbsp;- v2.0.4 -- POSTERN_SOCKET (postern.socket, optional)  
**simulations.LoadScenarios**  
&nbsp;- v2.0.4 -- SOCKET_TX (load-socket-tx): the tx cycle over the socket, one socket per VU opened after the pool  
&nbsp;   fetch  
simulations.SocketTxLoadSimulation  (new)  
&nbsp;- v2.0.4 -- created: socket-tx-load -- LoadScenarios.SOCKET_TX on super.tx.workers for super.duration.seconds;  
&nbsp;   postern.socket required  
**resources/logback.xml**  
&nbsp;- the header comment reads "Esquire Haubergeon: logging." -- a "--" inside an XML comment made the file  
&nbsp;   unreadable  
**hauberk.properties**  
&nbsp;- postern.socket=ws://localhost:7071/socket  
**hauberk-compact.properties**  
&nbsp;- postern.socket=ws://localhost:7071/socket  
**hauberk-k8s.properties**  
&nbsp;- postern.socket=ws://blinky.esquire.localhost/socket  
**hauberk-k8s-compact.properties**  
&nbsp;- postern.socket=ws://blinky.esquire.localhost/socket  

**11/25/2026** mir0n  v2.0.3 -- code review: what the claims mode left behind  
**reconcile.KcRecover**  
&nbsp;- the two stores are paired by login id (au_login_id = the KC username, in lower case), not by esq_uid;  
&nbsp;   EMAIL_MISMATCH: the KC email against esq_auth.au_email; EsqUser / KcUser carry the email  

**11/24/2026** mir0n  v2.0.3 -- one kind of sign-in: the relay and lab clients and race-8c out  
**chain.ConnectUser**  
&nbsp;- javadoc: kcMaster assigns no realm roles; the roles stay on the access profile  
**chain.KcAdminAuth**  
&nbsp;- javadoc: the master-realm admin token serves the orphan cleanup (the race-8c verify is removed)  
**chain.ReadTreeRoot**  
&nbsp;- the root-path note names the access profile, not the token  
**cli.KcReconcileCommand**  
&nbsp;- --repair removed; the check reports missing-in-KC and orphan-in-KC only  
**config.EsqHauberkConfig**  
&nbsp;- javadoc: the root path is the access profile's, not a token claim  
**reconcile.KcRecover**  
&nbsp;- the stale-path check and its repair removed (KeyCloak holds no esq_rootpath): run() reports MISSING_IN_KC  
&nbsp;   and ORPHAN_IN_KC only; EsqUser / KcUser carry no path; the connected-user query reads esq_auth alone; the  
&nbsp;   report counts in a loop  
**simulations.KcCleanupSimulation**  
&nbsp;- javadoc: an orphan comes from a lost sync request, not from race-8c  
**simulations.RaceMoveCreateSimulation**  
&nbsp;- javadoc: the wrong path reaches biztree only; KeyCloak holds no path  
simulations.RaceMoveCreateKcSimulation  (removed)  
&nbsp;- the race-8c verify: KeyCloak holds no esq_rootpath to diff against  
simulations.RaceMoveCreateKcSingleShotSimulation  (removed)  
&nbsp;- the single-shot race-8c repro: it needed the removed keySmith hold  
hauberk-P.properties  (removed)  
&nbsp;- the pure OAuth overlay for docker (esq-hauberk-P)  
hauberk-k8s-P.properties  (removed)  
&nbsp;- the pure OAuth overlay for local k8s classic (esq-hauberk-P)  
hauberk-k8s-compact-P.properties  (removed)  
&nbsp;- the pure OAuth overlay for local k8s compact (esq-hauberk-P)  
hauberk-S.properties  (removed)  
&nbsp;- the Vanilla Token Relay overlay (esq-hauberk-S)  
hauberk-M.properties  (removed)  
&nbsp;- the Phantom Token Relay overlay (esq-hauberk-M)  
**hauberk.properties**  
&nbsp;- the tokenRelay.type key and its plain / vanilla / phantom notes out; the comments name no race-8c, no  
&nbsp;   hauberk-S and no esq_rootpath  
**hauberk-compact.properties**  
&nbsp;- the tokenRelay.type key and its plain / vanilla / phantom notes out; the comments name no race-8c, no  
&nbsp;   hauberk-S and no esq_rootpath  
**hauberk-k8s.properties**  
&nbsp;- the --S usage line out  
**hauberk-k8s-compact.properties**  
&nbsp;- the --S usage line out  
**hauberk-oke.properties**  
&nbsp;- the --S usage line out  
**perf-matrix.ps1**  
&nbsp;- the docker-OFF-PURE, k8s-x2-OFF-PURE and k8sc-x2-OFF-PURE cells out, with the -P overlay choice  
**README.md**  
&nbsp;- one certified client (esq-hauberk); kc-reconcile reports missing / orphan accounts; the --S line out  

**11/22/2026** mir0n  v2.0.2 -- the load as the pure OAuth client  
hauberk-P.properties  (new)  
&nbsp;- the pure OAuth overlay for docker: kc.client.id esq-hauberk-P and its dev secret  
hauberk-k8s-P.properties  (new)  
&nbsp;- the pure OAuth overlay for local k8s classic: hauberk-k8s.properties with kc.client.id esq-hauberk-P  
hauberk-k8s-compact-P.properties  (new)  
&nbsp;- the pure OAuth overlay for local k8s compact: hauberk-k8s-compact.properties with kc.client.id  
&nbsp;   esq-hauberk-P  
src/main/resources/logback.xml  (new)  
&nbsp;- the console at INFO for the whole harness, in place of the DEBUG default  
**perf-matrix.ps1**  
&nbsp;- the docker-OFF-PURE, k8s-x2-OFF-PURE and k8sc-x2-OFF-PURE cells (pure = the -P properties); the docker  
&nbsp;   gate reads the gateway container's health status  

**10/22/2026** mir0n  v2.0.1 -- the tx cycle with transfers; the REST / bus pair  
**simulations.LoadScenarios**  
&nbsp;- the tx scenario on two random accounts: deposit A, transfer A->B, transfer B->A, withdraw A (net-zero; the  
&nbsp;   transfers skipped when A and B are the same)  
**simulations.TxLoadSimulation**  
&nbsp;- the javadoc and @SimulationInfo name the new tx cycle  
**perf-matrix.ps1**  
&nbsp;- -GatewayTag: the classic gateway image for both cells; the k8s-x2-OFF-BUS cell (classic, the account routes  
&nbsp;   on the biz bus); the gateway upgraded before the o11y arm; $SVCS points at services2  
**perf-pairs.ps1**  
&nbsp;- -Shapes: the two cells of a pair, in run order; -GatewayTag passed to perf-matrix  
**oke-perf-matrix.ps1**  
&nbsp;- $SVCS points at services2  

**10/17/2026** mir0n  v2.0.0 -- the 2.0 line: the bus, the keep and the base libraries moved out  
hauberk  (new project, esquire-hauberk)  
&nbsp;- the Esquire test routines move in from explorer/hauberk: chain (36 operation classes), simulations (22  
&nbsp;   plus LoadScenarios), reconcile.KcRecover, cli.KcReconcileCommand, config.EntityKinds, the per-target  
&nbsp;   properties and the perf / smoke scripts. The harness they ran on is Armoury's armoury-hauberk now  
config.EsqHauberkConfig  (new)  
&nbsp;- the Esquire half of the old HauberkConfig: gw.base, bff.base, enyman.base, playground.parent.id and the  
&nbsp;   prepare / move / super shape knobs, read through Armoury's accessors. Every property NAME is unchanged  
simulations.AEsqSimulation  (new)  
&nbsp;- one line over Armoury's AHauberkSimulation: it supplies the gateway base URL. The 22 Simulations extend  
&nbsp;   this instead of HauberkSimulation; nothing else in them changed  
cli.EsqRunCommand  (new)  
&nbsp;- the seventeen Esquire shape knobs (--read / --update / --create / --move / --tx / --tree / --readacct /  
&nbsp;- -treesmall / --cache / --cachesmall, --prep-*, --move-*), added back onto Armoury's run subcommand by  
&nbsp;   extension. picocli reads inherited options, so the command line is unchanged from v1.2.16  
cli.EsqHauberkCli  (new)  
&nbsp;- the Main-Class of the shaded jar: the Esquire run subcommand plus Armoury's list / summary / diff and  
&nbsp;   the Esquire kc-reconcile. finalName stays "hauberk", so hauberk.cmd and every script run as before  
**hauberk.properties**  
&nbsp;- the settings the harness itself now needs told: simulations.package, the three health.probe.* /  
&nbsp;   health.auth.probe URLs that used to be hard-coded, the five perf.header.* names that used to be  
&nbsp;   compiled-in mirrors of EsqConstants, perf.run.label, and kc.admin.client.id  
&nbsp;- cmd.recreate-biztree runs the services2 compose file, not the 1.2 one  
**hauberk-compact.properties**  
&nbsp;- cmd.recreate-biztree runs the services2 compose-compact file, not the 1.2 one  
**pom.xml**  
&nbsp;- : armoury from GitHub Packages (maven.pkg.github.com/mir0n-pro/armoury). The project has  
&nbsp;   no parent, so it declares its own  
**perf-pairs.ps1**  
&nbsp;- the default -OutDir is output\perf-pairs inside this project  
hauberk-aws.properties  (removed)  
&nbsp;- no aws target on the 2.0 line  
(the tree)  
&nbsp;- the projects that left: mir0n-utils, messaging, dataKeep and tp-* x5. What stays is the Esquire domain  
&nbsp;   and its services, plus the new hauberk project  
&nbsp;- anything aws left with them: compose-aws, k8s-aws, k8s-aws-compact, test/aws. The 2.0 line has no AWS  
&nbsp;   path until one is built; the 1.2 overlays are frozen and untouched  
&nbsp;- doc/ is out: the doc set is refined separately, and the rendered 1.2 reports at the root went with it  
**pom.xml**  
&nbsp;- version 2.0.0 (the parent too); the module list is common, bizTree, gateway, enyMan, pacMan, keySmith,  
&nbsp;   kcMaster, mesnie, gateWard, audit, auKeep, hauberk. The AWS SDK BOM import is gone with the tp-*  
&nbsp;   providers that used it; ${armoury.version} and ${herald.version} are new  
&nbsp;- : armoury and herald from GitHub Packages (maven.pkg.github.com/mir0n-pro/...)  
.github/workflows/ci.yml  
&nbsp;- a step writes the Maven settings for GitHub Packages: servers armoury and herald, token GHCR_TOKEN  
**build.all.bat**  
&nbsp;- the mir0n-utils, messaging and dataKeep steps are gone (Armoury and Herald build in their own trees);  
&nbsp;   the frontend and backend images build from ..\explorer2  
**build.services.bat**  
&nbsp;- the comment names the reactor as it now is, and says where the bus and the base libraries come from  
compose/compose.yaml, compose-compact/compose.yaml  
&nbsp;- the backend and frontend build contexts point at ../../explorer2, so a 2.0 stack cannot bake the 1.2 SPA  
**test/audit-smoke/run.sh**  
&nbsp;- hauberk is found at ${SVCS}/hauberk, inside this tree, instead of ../explorer/hauberk  
enyMan, keySmith, mesnie, pacMan application.yml  
&nbsp;- rod-class: pro.mir0n.dataKeep.keep.XRodInProcessKeep -- the keep pod is named reflectively in config,  
&nbsp;   so the package move lands here too  

**10/11/2026** mir0n  v1.2.16 -- one operation per cell: the read scenarios, and the paired driver  
chain.ReadTreeRoot  (new)  
&nbsp;- Chain GET /esq-cmd-tree on the driver's own root office; used by Tree load  
chain.ReadTreeUser  (new)  
&nbsp;- Chain GET /esq-cmd-tree on one client user's subtree; used by TreeSmall load  
chain.ReadCacheRoot  (new)  
&nbsp;- Chain GET /esq-tree on the driver's own root, served from the bizTree cache; used by Cache load  
chain.ReadCacheUser  (new)  
&nbsp;- Chain GET /esq-tree on one customer's subtree from the bizTree cache; used by CacheSmall load  
chain.ReadAcctDetail  (new)  
&nbsp;- Chain GET /esq-cmd?kind=50&id=pickedAcctId for a single account; used by ReadAcct load  
**simulations.LoadScenarios**  
&nbsp;- five read scenarios added: TREE (ReadTreeRoot), TREE_SMALL (PoolFetchUsers +  
&nbsp;   PickRandomFromPool.userChain + ReadTreeUser), CACHE (ReadCacheRoot), CACHE_SMALL (PoolFetchUsers +  
&nbsp;   PickRandomFromPool.userChain + ReadCacheUser) and READ_ACCT (PoolFetchAccounts +  
&nbsp;   PickRandomFromPool.acctChain + ReadAcctDetail). The three pooled ones carry the same  
&nbsp;   exitHereIfFailed() between the setup and the .forever() loop  
**simulations.SuperLoadSimulation**  
&nbsp;- TREE, READ_ACCT, TREE_SMALL, CACHE and CACHE_SMALL join the parallel populations, each injected only  
&nbsp;   when its worker count is above zero; the nothing-to-run guard sums all ten. The javadoc and  
&nbsp;   @SimulationInfo no longer say five  
**config.HauberkConfig**  
&nbsp;- added SUPER_TREE_WORKERS, SUPER_READACCT_WORKERS, SUPER_TREESMALL_WORKERS, SUPER_CACHE_WORKERS and  
&nbsp;   SUPER_CACHESMALL_WORKERS (super.tree.workers, super.readacct.workers, super.treesmall.workers,  
&nbsp;   super.cache.workers, super.cachesmall.workers), each requireIntMin0  
**cli.RunCommand**  
&nbsp;- added --tree, --readacct, --treesmall, --cache and --cachesmall, each overriding its  
&nbsp;   super.*.workers property  
**hauberk.properties**  
&nbsp;- super.tree.workers, super.readacct.workers, super.treesmall.workers, super.cache.workers and  
&nbsp;   super.cachesmall.workers, all 0  
**perf-matrix.ps1**  
&nbsp;- -Kinds: ONE KIND PER CELL, named "-", driving that scenario alone at -KindVus with every  
&nbsp;   other scenario passed an explicit 0; the kinds of a config share one build, and the names are checked  
&nbsp;   against KIND_NAMES  
&nbsp;- -MetricsVus / -MetricsDuration: a LIGHT --metrics leg pass per kind after the plateau cycles, never  
&nbsp;   sharing a cycle with one, landing as "--legs"  
&nbsp;- -PrepDepth / -PrepClients / -PrepAccounts replace the fixed 5 / 5 / 2 passed to prepare-for-anything  
&nbsp;- -PoolMax sets BIZTREE_H2_POOL_MAX on the workload that holds the tree cache (gateward in compact,  
&nbsp;   biztree in classic); -ServiceMetrics sets GW_SERVICE_METRICS_ENABLED on the gate after each build  
&nbsp;- Save-Result takes the duration the row was measured over, so a leg row's rps is not divided by the  
&nbsp;   plateau duration  
&nbsp;- the resume check matches the exact cell names this invocation produces instead of the config prefix,  
&nbsp;   and the discard sweeps the capture rows with the plateau rows  
perf-pairs.ps1  (new)  
&nbsp;- per-operation pairs: for each kind, the classic cell then the compact cell back to back, each one a  
&nbsp;   separate perf-matrix.ps1 invocation, with a full helm drain between cells, a refusal to measure while  
&nbsp;   any esquire pod survives the drain, and an optional -RecycleVm restart of the Docker VM  

**09/07/2026** mir0n  v1.2.15 -- kc-reconcile reads every environment  
**KcRecover.java**  
&nbsp;- adminToken() takes a client_credentials token on the realm admin client instead of a  
&nbsp;   master-realm password grant  
**HauberkConfig.java**  
&nbsp;- added KC_ADMIN_CLIENT_ID (kc.admin.client.id, default esq-kcMaster) and KC_ADMIN_SECRET, the  
&nbsp;   latter read from the environment only (KC_ADMIN_SECRET / KCMASTER_ADMIN_SECRET)  
**hauberk-oke.properties**  
&nbsp;- pg.url added: the OKE database over a port-forward on 35432  
**hauberk-aws.properties**  
&nbsp;- pg.url to the in-pod postgres over a port-forward on 45432; cluster and statefulset in cmd.*  
&nbsp;   moved to esquire-aws-compact and esquire-gateward  

**09/06/2026** mir0n  v1.2.15 -- kc-reconcile reads the stack database  
**hauberk.properties**  
&nbsp;- pg.url port 5432 -> 5433, the port the compose stack publishes its own postgres on  
**hauberk-compact.properties**  
&nbsp;- pg.url port 5432 -> 5433, the port the compose stack publishes its own postgres on  

**09/01/2026** mir0n  v1.2.14 -- the AWS run profile  
hauberk-aws.properties  (new)  
&nbsp;- the AWS overlay: it inherits hauberk.properties and replaces only the endpoints and the  
&nbsp;   infra-orchestration commands. One public host serves all three paths on AWS, so KC, the BFF and the  
&nbsp;   gateway differ by path rather than by hostname  

**08/26/2026** mir0n  v1.2.13 -- the transfer body, and the test-data marker removed  
**Transfer.java**  
&nbsp;- the transfer body sends the amount NEGATED, a rate of 1, and refCode "other"  
**EntityKinds.java**  
&nbsp;- TEST_EMAIL_DOMAIN removed  
**CreateUser.java**  
&nbsp;- userEmail builds the domain inline  
**CreateAccount.java**  
&nbsp;- the account body no longer carries desc  

**08/20/2026** mir0n  v1.2.13 -- the composed services on the cloud  
**perf-matrix.ps1**  
&nbsp;- six k8sc-* configs for the compact stack (x1/x2 x OFF/LOG/FULL), each carrying dir=k8s-compact; APPS_COMPACT  
&nbsp;   is gateward/mesnie/pacman/aukeep/backend, and Wl() returns the workload name per profile -- esquire-  
&nbsp;   on compact, esquire-- on classic  
&nbsp;**- Build-K8s takes its stack folder and its fleet from the config instead of the fixed services\k8s**  
&nbsp;- Wait-Url reads the status: 2xx/3xx passes, and 4xx passes only with -GuardedOk; the gateway gate uses it  
&nbsp;   and compact gates on /esq-enode, classic on /actuator/health  
**oke-perf-matrix.ps1**  
&nbsp;- Set-OkeConfig exports ESQ_REPLICAS before the arm, and Restore-Default's helm upgrade carries  
&nbsp;- -force-conflicts  

**08/15/2026** mir0n  v1.2.13 -- gateWard  
**chain.EnsureOffice**  
&nbsp;- the note on the accepted statuses states that an absent office is a 404; 400 stays accepted  
**chain.LookupOfficeIdByName**  
&nbsp;- the note on the accepted statuses states that an absent office is a 404; 400 stays accepted  
**chain.LookupAccessProfile**  
&nbsp;- the class note states that "no access profile yet" is a 404; 400 stays accepted  
**simulations.LoadScenarios**  
&nbsp;- the in-loop transient-failure example no longer names a status code  

**07/19/2026** mir0n  v1.2.11 -- T12: the OKE performance matrix  
oke-perf-matrix.ps1  (new)  
&nbsp;- the OKE twin of perf-matrix.ps1: drives the 200-VU super-load across x1/x2 x OFF/LOG/FULL on the LIVE OKE  
&nbsp;   cluster, same CSV schema (perf-matrix-report.py reads it). TOGGLE IN PLACE, not from scratch -- OKE is live  
&nbsp;   and ALTER-migrated, no PVC wipe: each cell scales the replicas + calls oke-o11y-on , with clean-house  
&nbsp;   between cells. The broker is NEVER rolled (SKIP_INFRA_ROLL -- a broker bounce drops the app's messagingBus,  
&nbsp;   which does not self-heal); Wait-OkePods kicks any straggler. ONE run per config (no from-scratch, so a second  
&nbsp;   run is not an independent replicate -- it only deepens the run-order drift), MaxLoads 12 (OKE warms far  
&nbsp;   slower over the ~55ms RTT). Starts and ends at the OKE default (ERROR logging, no stack, x2)  
oke-perf-matrix.bat  (new)  
&nbsp;- entry point for the OKE matrix: launches oke-perf-matrix.ps1 detached so a multi-hour run survives the  
&nbsp;   console (resumable); --fresh starts a new CSV, --fg runs in the current console; refuses docker-desktop  

**07/17/2026** mir0n  v1.2.11 -- T11 cleanup: fix/resolve issues noted during development  
**perf-matrix.ps1**  
&nbsp;- the o11y arms go from OFF/ON to three modes OFF / LOG / FULL so logging is isolated from tracing+metrics;  
&nbsp;   the knob is levelMir0n (not levelRoot, which cannot silence the app -- pro.mir0n reaches the console by  
&nbsp;   additivity); -Scale scales the VU count, -Only runs a subset; docker is dropped from the o11y measurement  
&nbsp;   (uncapped -> its sag biases the delta) and kept only as a smoke test; required-infra-only removes kafka and  
&nbsp;   (at x1) redis where nothing under test uses them (I49)  

**07/15/2026** mir0n  v1.2.11 -- T11 cleanup: fix/resolve issues noted during development  
hauberk-S.properties  (new)  
&nbsp;- the VANILLA token-relay overlay: tokenRelay.type=vanilla + the esq-hauberk-S client (HTTP Basic at the edge,  
&nbsp;   the gateway runs client_credentials on its behalf) (I8)  
hauberk-M.properties  (new)  
&nbsp;- the PHANTOM token-relay overlay: tokenRelay.type=phantom + the esq-hauberk-M client (a Bearer the gateway  
&nbsp;   exchanges via RFC 8693) (I8)  

**07/14/2026** mir0n  v1.2.11 -- the performance matrix; a VU whose setup failed no longer spins; the user pool excludes the create loop's office  
perf-matrix.bat  (new)  
&nbsp;- entry point for the performance matrix: 6 configurations (docker / k8s x1 / k8s x2, each o11y OFF and ON) x 2  
&nbsp;   runs x 4+ loads. Launches perf-matrix.ps1 detached so a multi-hour matrix survives the console; --fresh starts  
&nbsp;   a new CSV, --fg runs in the current console  
perf-matrix.ps1  (new)  
&nbsp;- the matrix engine. Every run is built FROM SCRATCH -- the stack is torn down and rebuilt and the Postgres,  
&nbsp;   KeyCloak and broker data dropped (k8s-down.bat leaves the PVCs and `docker compose down` keeps the volume, so  
&nbsp;   both are deleted explicitly). Loads run until the throughput STOPS MOVING (4 minimum, extended while the last  
&nbsp;   load is still climbing >3%, capped at 6). o11y OFF also UNINSTALLS the viewing stack. Only one stack is ever  
&nbsp;   up: before the docker half it uninstalls every esquire helm release and ABORTS if any pod survives. Readiness  
&nbsp;   is gated on the DB being seeded + the realm imported + the gateway UP, and a failed playground prepare aborts  
&nbsp;   the run. Results are appended to matrix.csv after every load and a completed run is skipped on rerun  
perf-matrix-report.py  (new)  
&nbsp;- reads matrix.csv and prints the three answers: does super-load pass (KO rate per config), what is the noise  
&nbsp;   floor (the gap between a config's own two from-scratch runs), and what each comparison costs. Steady state is  
&nbsp;   the PLATEAU -- the trailing loads within 3% of each other; load 1 (warm-up) and any load still climbing or  
&nbsp;   sagging are excluded. Every comparison is printed next to the noise it must beat, plus a separation check  
**simulations.LoadScenarios**  
&nbsp;- exitHereIfFailed() between the setup and the .forever() loop in all five scenarios -- a VU whose setup failed  
&nbsp;   used to walk into the loop with no session attributes, so its requests were never SENT and the loop spun at  
&nbsp;   full CPU issuing nothing  
**chain.PoolFetchUsers**  
&nbsp;- userPool EXCLUDES users parented by the deepest office -- the CREATE scenario's churn ground. It fetches the  
&nbsp;   subtree, finds the deepest ORG by the same rule LoadScenarios.CREATE uses, and drops the users whose parentId  
&nbsp;   is that office; an empty pool marks the VU failed  
**hauberk-k8s.properties**  
&nbsp;- kc.base and gw.base both moved onto the ingress (esquire.localhost / api.esquire.localhost); no port-forward.  
&nbsp;   gw.base was localhost:8808, a single-threaded userspace proxy that capped every k8s load run; kc.base was  
&nbsp;   localhost:8081 to dodge a JDK-HttpClient/nginx hang that KcTokenClient already fixes by pinning HTTP_1_1, and  
&nbsp;   the forward died on every KeyCloak rollout  

**07/03/2026** mir0n  v1.2.10 -- KCEsquire reconcile utility; write-time X-Request-ID companion  
cli.KcReconcileCommand  (new)  
&nbsp;- picocli "kc-reconcile" subcommand -- detect (and optionally --repair) drift between esq2025 and KeyCloak, PG(JDBC) + KC(REST) directly, out of the Esquire services  
reconcile.KcRecover  (new)  
&nbsp;- KCEsquire data-recover core: reads connected-user state from esq2025 over PG/JDBC + KeyCloak over REST admin; diffs and (repair mode) fixes a stale KC esq_rootpath in place  
**cli.HauberkCli**  
&nbsp;- registered the kc-reconcile subcommand  
**config.HauberkConfig**  
&nbsp;- added PG_URL / PG_USER / PG_PASSWORD (pg.url / pg.user / pg.password) for the kc-reconcile utility's direct JDBC read of esq2025  
**simulations.HauberkSimulation**  
&nbsp;- every outbound request carries a fresh X-Request-ID (UUID) so hauberk writes satisfy the services' write-time X-Request-ID guard  
**pom.xml**  
&nbsp;- added org.postgresql:postgresql (JDBC driver for kc-reconcile)  
**hauberk.properties**  
&nbsp;- pg.url / pg.user / pg.password (kc-reconcile, docker: localhost:5432/esq2025)  
**hauberk-k8s.properties**  
&nbsp;- pg.url (kc-reconcile, local k8s: port-forward localhost:25432)  

**06/29/2026** mir0n  v1.2.10 -- R6 query-timeout HA smoke  
simulations.HaTimeoutSmokeSimulation  (new)  
&nbsp;- hits enyMan's flag-gated /test slow-query hook directly (not via the gateway): a capped slow query  
&nbsp;   (/test/slow-query) is cancelled at the cap (timedOut=true); an opt-out slow query  
&nbsp;   (/test/slow-query-optout, the move / cache-load mechanism) completes (timedOut=false)  
**config.HauberkConfig**  
&nbsp;- added ENYMAN_BASE (enyman.base, required) -- enyMan reached directly for the R6 timeout smoke  
**hauberk.properties**  
&nbsp;- added enyman.base=http://localhost:3003 (enyMan's own port; compose exposes 3003, local k8s port-forward)  

**06/10/2026** mir0n  v1.2.7 -- SimulationInfo descriptions trimmed to the hauberk list 90-char cap  
**simulations.MessageLossSimulation**  
&nbsp;- @SimulationInfo trimmed 112 -> 86 chars (SimulationCatalogContractTest.descriptionFitsTerminalWidth)  
**simulations.MessageLossTerminateSimulation**  
&nbsp;- @SimulationInfo trimmed 114 -> 85 chars  
**simulations.ResidueCleanupSimulation**  
&nbsp;- @SimulationInfo trimmed 105 -> 74 chars (dropped the -Dcleanup.prefix default-value note)  

**06/03/2026** mir0n  v1.2.7 -- PerformanceMatrix AIOOBE fix in the post-run summary  
**perf.PerformanceMatrix**  
&nbsp;- printSummary() made synchronized (same monitor as add()) so a straggler response cannot grow a  
&nbsp;   request's row list mid-summary; column() snapshots rows.size() once so the loop bound never exceeds  
&nbsp;   the allocated array (was AIOOBE at high sample counts, aborting the run summary / CSV / HTML report)  

**06/02/2026** mir0n  v1.2.6 race-8c -- KC esq_rootpath verification + single-shot repro + KC orphan cleanup  
chain.KcAdminAuth  (new)  
&nbsp;- POST master-realm token endpoint (admin-cli, grant_type=password, kc.admin.user / kc.admin.password);  
&nbsp;   saves access_token as session "kcAdminToken" for subsequent KC admin REST calls  
chain.CleanupKcOrphans  (new)  
&nbsp;- GET esquire-realm users (search=hauberk-) then DELETE each via admin REST (accepts 200 / 204 / 404);  
&nbsp;   reports kcOrphansDeleted  
simulations.RaceMoveCreateKcSimulation  (new)  
&nbsp;- race-8c verify: move-oscillate + connected USR creates; verifier diffs DB ep_path (/esq-cmd-tree) against  
&nbsp;   KC esq_rootpath (admin REST). Poll-until-stable with per-tick KcAdminAuth refresh (60s token) and a  
&nbsp;   KC-count stability gate (3 equal ticks) so a zero-mismatch reading is only taken once kcMaster has drained  
simulations.RaceMoveCreateKcSingleShotSimulation  (new)  
&nbsp;- deterministic single-shot race-8c: one disabled user + exactly ONE move during the keySmith hold, nothing  
&nbsp;   heals it; buffer OFF (ttl=-1) -> FAIL (reproduce), buffer ON (10000) -> PASS (fix proven)  
simulations.KcCleanupSimulation  (new)  
&nbsp;- standalone teardown: KcAdminAuth + CleanupKcOrphans -- DELETE hauberk-* KC users left behind after CleanHouse  
**chain.MoveEntity**  
&nbsp;- accept HTTP 202 in addition to 200 (v1.2.6 Goal 3 made /esq-move async-ack, returns 202 at submit)  
**config.HauberkConfig**  
&nbsp;- KC_ADMIN_USER / KC_ADMIN_PASSWORD added (kc.admin.user / kc.admin.password, default admin/q)  
**simulations.RaceMoveCreateSimulation**  
&nbsp;- bounded load (during(dur) replaces forever()) + 200ms / 100ms pacing; poll-until-quiescent verifier  
&nbsp;   (5s tick, 5-min budget) replaces the single post-load snapshot; int counters + snapshot maps replace  
&nbsp;   the List collectors  
**hauberk.properties**  
&nbsp;- kc.admin.user / kc.admin.password (default admin/q) for the KC admin REST sims  
**simulations.ResidueCleanupSimulation**  
&nbsp;- name-prefix driven: lists offices directly under Test House and runs each whose name starts with  
&nbsp;- Dcleanup.prefix (default "hauberk-office-smoke") through CleanupOfficeByName (disconnect connected  
&nbsp;   USRs, then delete the subtree bottom-up via the FK /esq-cmd-tree). Catches msgloss / other-named  
&nbsp;   leftovers the old exact-match missed; deletes via the API so it works on prod (direct DB deletes blocked)  

**05/23/2026** mir0n  v1.2.5 Taijitu night-watch -- message-loss sims + infra-command framework  
chain.Cmd  (new)  
&nbsp;- sim step that runs a configured infra command (cmd.) through the OS shell (cmd /c on  
&nbsp;   Windows, sh -c elsewhere); {KEY} placeholder substitution from a passed env map; blocks until exit  
chain.ForceSweep  (new)  
&nbsp;- POST /esq-sweep through the gateway (authenticated) to force a night-watch sweep; checks 202  
chain.WaitCacheReady  (new)  
&nbsp;- poll GET /esq-tree until bizTree answers 200 (cache loaded + serving), after a restart/recreate  
chain.WaitBizTreeDown  (new)  
&nbsp;- poll GET /esq-tree until 5xx -- confirms OVER REST that the TERMINATE reaction took bizTree down  
simulations.MessageLossSimulation  (new)  
&nbsp;- night-watch SWAP scenario: recreate biztree (SWAP), stop AMQ, create a user (CREATE broadcast  
&nbsp;   lost), prove it MISSING, wait one sweep, prove the SWAP promoted the fresh shadow (user present);  
&nbsp;   fully automatic via Cmd  
simulations.MessageLossTerminateSimulation  (new)  
&nbsp;- night-watch TERMINATE scenario: recreate biztree (TERMINATE), stop AMQ, create a user, prove  
&nbsp;   drift, force a sweep -> mismatch System.exit, assert bizTree DOWN (WaitBizTreeDown); restores the stack  
**config.HauberkConfig**  
&nbsp;- added the cmd.* infra-command map (COMMANDS) + static command(key) accessor (cmd. property,  
&nbsp;- Dcmd. override)  
**simulations.RaceCacheLoadSimulation**  
&nbsp;- automated the operator restart: a race-restart population fires Cmd.run("restart-biztree") ~15s in  
&nbsp;   (was a manual banner); verify population waits via WaitCacheReady; maxDuration margin raised  
**hauberk.properties**  
&nbsp;- added cmd.* defaults (stop-amq / start-amq / restart-biztree / recreate-biztree -- docker)  
**hauberk-k8s.properties**  
&nbsp;- cmd.* overrides for local k8s (kubectl scale/wait AMQ; kubectl set env + rollout restart biztree)  
**hauberk-oke.properties**  
&nbsp;- cmd.* overrides for OKE prod (same kubectl steps, -n default); enables the message-loss sims  
&nbsp;   against the live cluster (run with the OKE kubectl context active)  

**05/17/2026** created: Gatling-based stress / load / smoke / race-repro harness  
auth.KcTokenClient  
&nbsp;- plain-Java client_credentials grant against KC /token  
**auth.RefreshableToken**  
&nbsp;- thread-safe access-token holder; lazy first fetch; auto-refresh at TTL-30s  
**config.HauberkConfig**  
&nbsp;- typed config (endpoints, KC client+secret, playground id, prepare/move/super knobs, metrics)  
&nbsp;    loaded from hauberk.properties + optional overlay via --config  
&nbsp;- added tokenRelay.type (plain | vanilla | phantom) + isBasicAuth() + basicAuthHeader()  
&nbsp;    so the harness can present HTTP Basic at the edge for Vanilla Token Relay runs; overlay javadoc decoupled from JWS+ naming  
**config.EntityKinds**  
&nbsp;- kind-code constants (ORG=20, USR_CLIENT=34, ACCT_CLIENT=50, TX_DEPOSIT/WITHDRAW/TRANSFER, ...)  
**health.HealthPreCheck**  
&nbsp;- KC well-known + gateway health probes run before sim start; aborts on failure  
&nbsp;- auth-path probe branches on HauberkConfig.AUTH_MODE  
&nbsp;    presents Basic for Vanilla Token Relay, Bearer otherwise;  
**perf.PerformanceMatrix**  
&nbsp;- per-response transformResponse hook capturing the four observability headers  
&nbsp;   (X-Response-Time / Esq-Gw-Inner-Time / Esq-Srv-Outer-Time / Esq-Srv-Inner-Time);  
**cli.HauberkCli**  
&nbsp;- picocli @Command root entry point; dispatches to subcommands  
**cli.RunCommand**  
&nbsp;- programmatic Gatling launch with --metrics, --output, --config, --times, shape knobs  
**cli.ListCommand**  
&nbsp;- catalogue of discovered Simulations with @SimulationInfo descriptions  
**cli.SummaryCommand**  
&nbsp;- per-URL percentile summary from a saved perf-matrix CSV  
**cli.DiffCommand**  
&nbsp;- side-by-side per-URL diff of two perf-matrix CSV snapshots  
**cli.CsvSnapshot**  
&nbsp;- in-memory snapshot of a perf-matrix CSV (YAML preamble + row arrays)  
**cli.SimulationCatalog**  
&nbsp;- classpath scanner for concrete Simulation classes; resolves short / kebab / FQCN names  
**chain.***  
&nbsp;- 26 atomic ChainBuilder building blocks:  
**simulations.SimulationInfo**  
&nbsp;- SimulationInfo: class-level annotation carrying the one-line catalog description (read reflectively by ListCommand)  
**simulations.HauberkSimulation**  
&nbsp;- abstract base for every hauberk Simulation -- pulls up lazy RefreshableToken,  
&nbsp;   instrumented httpProtocol with PerformanceMatrix, and after() perf-matrix flush  
&nbsp;- Authorization header branches on HauberkConfig.AUTH_MODE --  
&nbsp;   Basic for Vanilla Token Relay, Bearer (KC JWT) otherwise  
**simulations.LoadScenarios**  
&nbsp;- shared scenario library (READ/UPDATE/CREATE/MOVE/TX) used by SuperLoad and the five standalone *LoadSimulation variants  
**simulations.SmokeSimulation**  
&nbsp;- single-VU wiring check (KC token + one GET /esq-kinds)  
**simulations.EntitySmokeSimulation**  
&nbsp;- end-to-end entity walk -- every CRUD Chain exercised sequentially by a single VU  
**simulations.CleanHouseSimulation**  
&nbsp;- stateless name-driven teardown -- find hauberk-office-smoke + delete its subtree  
**simulations.CompareTreesSimulation**  
&nbsp;- standalone CompareTrees runner across the playground subtree  
**simulations.PrepareForAnythingSimulation**  
&nbsp;- load-test playground builder (D nested offices x N users x M accounts)  
**simulations.MoveSmokeSimulation**  
&nbsp;- /esq-move smoke for USR + ORG re-parenting on a D-deep chain  
**simulations.KcIntegrationSmokeSimulation**  
&nbsp;- access-profile end-to-end via enyMan + keySmith + kcMaster + KC + BFF login  
**simulations.CreateLoadSimulation**  
&nbsp;- standalone variants of the create load scenarios  
**simulations.ReadLoadSimulation**  
&nbsp;- standalone variants of the read load scenarios  
**simulations.UpdateLoadSimulation**  
&nbsp;- standalone variants of the update load scenarios  
**simulations.MoveLoadSimulation**  
&nbsp;- standalone variants of the move load scenarios  
**simulations.TxLoadSimulation**  
&nbsp;- standalone variants of the deposit-withdrawal load scenarios  
simulations.SuperLoadSimulation:  
&nbsp;- all 5 LoadScenarios in parallel for super.duration.seconds  
**simulations.RaceCacheLoadSimulation**  
&nbsp;- Race repro (cache-load race); self-validating PASS/FAIL  
**simulations.RaceMoveCreateSimulation**  
&nbsp;- Race repro (move + concurrent create path race); self-validating PASS/FAIL  
**simulations.ResidueCleanupSimulation**  
&nbsp;- targeted residue purge for hauberk-office-smoke leftovers  

### paacMan/src/main/java/pro/mir0n/esquire/paacMan/changes.txt

Esquire paacMan Microservice  

**12/13/2026** mir0n  v2.0.5 -- T8: the domain behind one biz interface, the folder by kind  
PaacManApplication  
&nbsp;- v2.0.5 -- BizLogicLifecycleRegistrar added to the listeners; pro.mir0n.esquire.pacMan.jpa.entity out of  
&nbsp;   @EntityScan  

**12/10/2026** mir0n  v2.0.5 -- pacMan.lib: the account domain out of the framework  
PaacManApplication  
&nbsp;- v2.0.5 -- @EntityScan adds pro.mir0n.esquire.pacMan.jpa.entity  
**messaging.BizRequestHandler**  
&nbsp;- v2.0.5 -- BIZ_OP_ACCT, BIZ_OP_CMD, BIZ_OP_CMD_SAVE and BIZ_OP_CMD_DEL from PacManConstants (pacMan.lib)  

**11/29/2026** mir0n  v2.0.4 -- T6: code review -- the shared code in common, the per-socket limit  
PaacManApplication  
&nbsp;- v2.0.4 -- the scan names backend.error in place of backend.exception (GlobalExceptionHandler moved)  

**10/22/2026** mir0n  v2.0.1 -- paacMan: pacMan's commands served over the biz bus  
paacMan  (new project, esquire-paac-man)  
&nbsp;- pacMan's code, from its classes jar, with a bus face and no REST face  
PaacManApplication  (new)  
&nbsp;- created: the paacMan process: pacMan's code without PacManController and PacManApplication in the scan, the  
&nbsp;   bizBus BusServerAdapter on BizRequestHandler, and the buses entity, audit and biz  
messaging.BizRequestHandler  (new)  
&nbsp;- created: serves one biz request: the caller's claims from the message into the request context  
&nbsp;   (EsqRequestScope), the JPA timing, the INCOMING / OUTGOING lines and the esq.srv.* meters, then the  
&nbsp;   PacManCommands operation the request names (esq-acct, esq-cmd, esq-cmd-save, esq-cmd-del); the answer is URS  
&nbsp;   on a 2xx, URR with the problem detail otherwise  
pom.xml  (new)  
&nbsp;- esquire-pac-man (classifier classes), esquire-common, esquire-audit, herald-messaging and the herald-tp-*  
&nbsp;   transports  
resources/application.yml  (new)  
&nbsp;- pacMan's settings, and the herald.biz-bus SERVER ref (bus-id esquire.biz) beside the entity and audit refs  
resources/logback-spring.xml  (new)  
&nbsp;- pacMan's logging, the develop and msg logs at logs/paacMan-*.log  

### pacMan/src/main/java/pro/mir0n/esquire/pacMan/changes.txt

Esquire pacMan Microservice  

**12/14/2026** mir0n  v2.0.5 -- T9: the domain's queries in the domain's library; the audit bridge in Herald  
**audit.AuditConfig**  
&nbsp;- v2.0.5 -- the audit @Bean is an ICommitBridge: a CommitBridge (herald-messaging) with the audit message type and  
&nbsp;   EsqEventContext, in place of AuditBusBridge  
**acct.service.AcctTransactionProcessorSingle**  
&nbsp;- v2.0.5 -- ICommitBridge (herald-messaging) in place of AuditBusBridge  
**acct.service.AcctTransactionProcessorTransfer**  
&nbsp;- v2.0.5 -- ICommitBridge (herald-messaging) in place of AuditBusBridge  
**acct.service.AcctTransactionService**  
&nbsp;- v2.0.5 -- ICommitBridge (herald-messaging) in place of AuditBusBridge  
**service.impl.PacManService**  
&nbsp;- v2.0.5 -- ICommitBridge (herald-messaging) in place of AuditBusBridge  

**12/13/2026** mir0n  v2.0.5 -- T8: the domain behind one biz interface, the folder by kind  
PacManApplication  
&nbsp;- v2.0.5 -- BizLogicLifecycleRegistrar added to the listeners; PacManLib.install() removed;  
&nbsp;   pro.mir0n.esquire.pacMan.jpa.entity out of @EntityScan  
**resources/META-INF/postgres-acct.xml**  
&nbsp;- v2.0.5 -- EsqAcctJpa declared as an entity  
**resources/META-INF/oracle-acct.xml**  
&nbsp;- v2.0.5 -- EsqAcctJpa declared as an entity  

**12/10/2026** mir0n  v2.0.5 -- pacMan.lib: the account domain out of the framework  
PacManApplication  
&nbsp;- v2.0.5 -- @EntityScan adds pro.mir0n.esquire.pacMan.jpa.entity; PacManLib.install() after the kinds load  
**acct.AcctOperation**  
&nbsp;- v2.0.5 -- ACCT_KIND_PAPER removed (PacKinds.KIND_P_ACCT)  
**acct.service.AcctTransactionProcessorSingle**  
&nbsp;- v2.0.5 -- PacKinds.isAcct() and PacPermissions.isAcctPermitted() in place of isAcct() and AdminCmd.ACCT;  
&nbsp;   EsqAcctJpa from pacMan.lib  
**acct.service.AcctTransactionProcessorTransfer**  
&nbsp;- v2.0.5 -- PacKinds.KIND_P_ACCT in place of AcctOperation.ACCT_KIND_PAPER; EsqAcctJpa from pacMan.lib  
**controller.PacManController**  
&nbsp;- v2.0.5 -- EsqAcct from pacMan.lib  
**jpa.EsqAcctRepository**  
&nbsp;- v2.0.5 -- EsqAcctJpa from pacMan.lib  
**service.BizValidatorFactory**  
&nbsp;- v2.0.5 -- PacKinds.KIND_CL_ACCT, KIND_MR_ACCT and KIND_P_ACCT in place of IPacManService's; EsqAcctJpa from  
&nbsp;   pacMan.lib  
**service.IPacManService**  
&nbsp;- v2.0.5 -- KIND_CL_ACCT, KIND_MR_ACCT and KIND_P_ACCT removed (PacKinds)  
**service.impl.PacManService**  
&nbsp;- v2.0.5 -- PacKinds.isAcct() in place of isAcct(); EsqAcctJpa from pacMan.lib  
**resources/META-INF/postgres-acct.xml**  
&nbsp;- v2.0.5 -- EsqAcctJpaMapping: entity-class pro.mir0n.esquire.pacMan.jpa.entity.EsqAcctJpa  
**resources/META-INF/oracle-acct.xml**  
&nbsp;- v2.0.5 -- EsqAcctJpaMapping: entity-class pro.mir0n.esquire.pacMan.jpa.entity.EsqAcctJpa  

**11/29/2026** mir0n  v2.0.4 -- T6: code review -- the shared code in common, the per-socket limit  
PacManApplication  
&nbsp;- v2.0.4 -- the scan names backend.error in place of backend.exception (GlobalExceptionHandler moved)  

**10/22/2026** mir0n  v2.0.1 -- one set of commands for REST and the biz bus; the roles from the request context  
service.PacManCommands  (new)  
&nbsp;- created: the pacMan commands for every front: esquireCommandSave / esquireCommandDelete / esquireCommandAcct  
&nbsp;   / esquireCommand over IPacManService and AcctTransactionService, with the develop log lines; the caller is  
&nbsp;   read from the request context  
**controller.PacManController**  
&nbsp;- calls PacManCommands; the @AuthenticationPrincipal Claims parameters and the roles read from the token  
&nbsp;   removed  
**service.IPacManService**  
&nbsp;- esquireCommandSave / esquireCommandDelete: the roles parameter removed  
**service.impl.PacManService**  
&nbsp;- esquireCommandSave / esquireCommandDelete: the roles parameter removed; the admin permissions come from  
&nbsp;   RequestContextUtils.getRoles()  
**acct.IAcctTransactionProcessor**  
&nbsp;- esquireCommandAcct: the roles parameter removed  
**acct.service.AcctTransactionProcessorSingle**  
&nbsp;- esquireCommandAcct / validatePermissions: the roles parameter removed; the admin permissions come from  
&nbsp;   RequestContextUtils.getRoles()  
**acct.service.AcctTransactionProcessorTransfer**  
&nbsp;- esquireCommandAcct / esquireCommandTransfer: the roles parameter removed  
**acct.service.AcctTransactionService**  
&nbsp;- esquireCommandAcct: the roles parameter removed  
PacManApplication  
&nbsp;- MessagingBusLifecycleRegistrar.busKeys(): the buses the process builds (entity, audit), protected so a  
&nbsp;   service built on pacMan adds its own  
**pom.xml**  
&nbsp;- a second artifact, classifier classes: the plain classes jar without application.yml and logback-spring.xml,  
&nbsp;   for paacMan to build on  
**resources/application.yml**  
&nbsp;- the bus refs move under herald:; the overlay comment names herald.messaging-bus  

**10/17/2026** mir0n  v2.0.0 -- the 2.0 line: the bus, the keep and the base libraries moved out  
(every file that imported them)  
&nbsp;- pro.mir0n.esquire.messaging -> pro.mir0n.messaging, pro.mir0n.esquire.dataKeep -> pro.mir0n.dataKeep,  
&nbsp;   pro.mir0n.esquire.tp -> pro.mir0n.tp. The types and the method signatures are unchanged; only the  
&nbsp;   package root moved, because the bus is the Herald Messaging Framework now  
&nbsp;- o11y.EsqBizMeters / EsqTraceMark -> pro.mir0n.o11y.BizMeters / TraceMark,  
&nbsp;   from armoury-utils; the meter and span names are unchanged  
**pom.xml**  
&nbsp;- esquire-messaging -> pro.mir0n:herald-messaging, esquire-dataKeep -> pro.mir0n:herald-datakeep,  
&nbsp;   esquire-tp-* -> pro.mir0n:herald-tp-*, mir0n-utils -> pro.mir0n:armoury-utils. Versions come from  
&nbsp;   ${herald.version} and ${armoury.version} in the parent  

**08/26/2026** mir0n  v1.2.13 -- the kind checked, both accounts read, every save broadcast  
**acct.service.AcctTransactionProcessorSingle**  
&nbsp;- assertKindMatches refuses an operation whose request kind differs from the account row kind;  
&nbsp;   entityRepository made protected for the transfer processor  
**acct.service.AcctTransactionProcessorTransfer**  
&nbsp;- the transfer reads BOTH accounts before it moves anything and raises ResourceNotFoundException when  
&nbsp;   either is absent  
**controller.PacManController**  
&nbsp;- the develop log lines pass the value itself instead of String.valueOf  
**service.impl.PacManService**  
&nbsp;- every esquireCommandSave publishes an UPDATE -- isBroadcastableUpdate removed  
**resources/logback-spring.xml**  
&nbsp;- the develop pattern drops the "develop." prefix from the logger name  

**08/11/2026** mir0n  v1.2.12 -- entity change number  
**acct.jpa.EsqAcctTransactionJpa**  
&nbsp;- accChangeNo field added: the ACCOUNT change number the transaction produced, nullable  
**acct.jpa.EsqAcctTransactionRepository**  
&nbsp;- insertAcctTransaction takes an accChangeNo @Param  
**acct.service.AcctTransactionProcessorSingle**  
&nbsp;- the account's change number is raised before the insert, so the ledger line and the balance update  
&nbsp;   carry the same value and the transaction row points at the account history record it causes  
**jpa.EsqAcctRepository**  
&nbsp;- updateAcct and updateAcctBalance take a changeNo @Param  
**messaging.EntityBusAdapter**  
&nbsp;- publish() takes the change number onto the event header and prints it on the UE line  
**service.IPacManService**  
&nbsp;- esquireCommandDelete returns the delete's change number  
**service.impl.PacManService**  
&nbsp;- the account row raises its change number before every update, the entity broadcast carries it on  
&nbsp;   create, save and delete, and esquireCommandDelete returns the number the delete raised  
**resources/META-INF/postgres-acct.xml**  
&nbsp;- the account reads select acc_change_no, and updateAcct / updateAcctBalance set it from :changeNo  
**resources/META-INF/oracle-acct.xml**  
&nbsp;- the same account change-number read and updates, matching the postgres dialect  
**resources/META-INF/postgres-acct-transaction.xml**  
&nbsp;- the ledger INSERT carries atr_acc_change_no from :accChangeNo, and the read maps it to accChangeNo  
**resources/META-INF/oracle-acct-transaction.xml**  
&nbsp;- the same ledger column and mapping, matching the postgres dialect  

**07/23/2026** mir0n  v1.2.11 -- homework: fix/resolve issues found in the fresh-mind audit  
**acct.service.AcctTransactionProcessorSingle**  
&nbsp;- round3(): the amount and the new balance are rounded to 3 decimals (the NUMERIC(16,3) scale, half away from  
&nbsp;   zero) before any check or store, so double FP dust never reaches the ledger  
**acct.service.AcctTransactionProcessorTransfer**  
&nbsp;- credit leg promotes the shared fields map (AMOUNT overwritten with the credit amount) and passes it straight  
&nbsp;   through -- per-request map, deliberately not cloned  
**service.BizValidatorFactory**  
&nbsp;- account validation guard refined with a balance != 0 condition  
**resources/application.yml**  
&nbsp;- the entity-broadcast leg gets feed-await-ms:0 (wait forever) so a full feed HOLDS the producer instead of  
&nbsp;   dropping an entity broadcast  
&nbsp;- actuator moved to a separate internal-only management port 8090 (MANAGEMENT_SERVER_PORT), off the public  
&nbsp;   server.port  

**07/17/2026** mir0n  v1.2.11 -- T11 cleanup: fix/resolve issues noted during development  
**resources/application.yml**  
&nbsp;- the tracing and metrics switches each read their own env var (ESQ_TRACING_ENABLED / ESQ_METRICS_ENABLED),  
&nbsp;   defaulting to the ESQ_OBSERVABILITY_ENABLED umbrella, so either pillar can be turned off on its own (I41)  

**07/11/2026** mir0n  v1.2.11 -- business meters (O1/T8): the money path  
**acct.service.AcctTransactionProcessorSingle**  
&nbsp;- esquireCommandAcct() counts esq.biz.acct.tx.total and times esq.biz.acct.tx.duration (tags type =  
&nbsp;   AcctOperation.Code, outcome = ok|denied|error); _esquireCommandAcct() counts esq.biz.acct.fx.apply.total when  
&nbsp;   convRate is non-null (a conversion rate is present only on the cross-currency leg, so it IS the FX  
&nbsp;   application). operTag() added: the type tag is NULL-SAFE because these read from a finally, and a raw  
&nbsp;   oper.name() there throws an NPE that REPLACES the real exception on its way out  
**acct.service.AcctTransactionProcessorTransfer**  
&nbsp;- esquireCommandAcct() counts esq.biz.acct.tx.total and times esq.biz.acct.tx.duration (tags type, outcome) --  
&nbsp;   its OWN meters, because this override does NOT call super, so the meters on AcctTransactionProcessorSingle  
&nbsp;   never see a transfer and the whole transfer path would have been silently missing from the money panel  
**service.impl.PacManService**  
&nbsp;- deleteAcct() counts esq.biz.acct.close.total (tag purge = test-house|none), only once the delete has SUCCEEDED  
&nbsp;   past the three guards, so a refused delete never inflates it; the purge tag names the Test-House branch that  
&nbsp;   forces those guards open. The branch condition is lifted to a local flag  
**resources/application.yml**  
&nbsp;- esquire.observability.metrics.business-enabled: ${ESQ_METRICS_BUSINESS:true} added -- the sub-switch gating  
&nbsp;   the esq.biz.* domain tier under the observability master  

**07/11/2026** mir0n  v1.2.11 -- observability config namespace + the metrics sub-switches (O1/T5)  
**resources/application.yml**  
&nbsp;- the tracing keys move under the umbrella: esquire.tracing.* -> esquire.observability.tracing.*  
&nbsp;   (otlp-endpoint, sampling-ratio, marks-enabled, excluded-paths, msg-bus-alive-trace);  
&nbsp;   esquire.observability.metrics.* sub-switches added -- histograms-enabled (ESQ_METRICS_HISTOGRAMS,  
&nbsp;   default false) and bandwidth-enabled (ESQ_METRICS_BANDWIDTH, default true)  

**07/10/2026** mir0n  v1.2.11 -- metrics foundation (O1): Prometheus export + the observability umbrella switch  
**resources/application.yml**  
&nbsp;- esquire.observability.enabled (ESQ_OBSERVABILITY_ENABLED) now gates BOTH tracing and metrics (replaces the  
&nbsp;   tracing-only switch); management.prometheus.metrics.export.enabled + endpoints.web.exposure.include prometheus added  

**07/09/2026** mir0n  v1.2.11 -- the RR liveness round-trip trace knob  
**resources/application.yml**  
&nbsp;- esquire.tracing.msg-bus-alive-trace: ${ESQ_MSG_BUS_ALIVE_TRACE:false} added  

**07/08/2026** mir0n  v1.2.11 -- distributed tracing (O2): trace marks on the account commands  
**service.impl.PacManService**  
&nbsp;- @EsqTraced on esquireCommand / esquireCommandSave / esquireCommandDelete  
&nbsp;   (esq.svc.acct.read / save / delete)  
**acct.service.AcctTransactionProcessorSingle**  
&nbsp;- esquireCommandAcct() body wrapped in EsqTraceMark.around("esq.svc.acct.tx", "account transaction", ...) -- this  
&nbsp;   processor is constructed with new() by AcctTransactionService, so Spring never proxies it and @EsqTraced  
&nbsp;   would not be advised  
**acct.service.AcctTransactionProcessorTransfer**  
&nbsp;- esquireCommandAcct() delegates to the new private esquireCommandTransfer(), wrapped in  
&nbsp;   EsqTraceMark.around("esq.svc.acct.tx", "account transfer", ...) -- this processor is constructed with new() by  
&nbsp;   AcctTransactionService, so Spring never proxies it and @EsqTraced would not be advised  
PacManApplication  
&nbsp;- @Import(TracingConfig.class): the common distributed-tracing wiring  
**resources/application.yml**  
&nbsp;- esquire.tracing block (enabled / otlp-endpoint / sampling-ratio / marks-enabled / excluded-paths) with  
&nbsp;   the ESQ_TRACING_* env overrides; management.tracing.enabled mirrors esquire.tracing.enabled  
k8s chart esquire-pacman/values.yaml  
&nbsp;- tracing block (enabled "false" / otlpEndpoint / samplingRatio / marksEnabled / excludedPaths) --  
&nbsp;   opt-in, off by default  
k8s chart esquire-pacman/templates/configmap.yaml  
&nbsp;- ESQ_TRACING_ENABLED / ESQ_OTLP_ENDPOINT / ESQ_TRACING_SAMPLING_RATIO / ESQ_TRACING_MARKS_ENABLED /  
&nbsp;   ESQ_TRACING_EXCLUDED_PATHS rendered from .Values.tracing  

**07/03/2026** mir0n  v1.2.10 -- X-Request-ID required on write commands; send-retry-backoff key -sec suffix  
**service.impl.PacManService**  
&nbsp;- saveAcct / deleteAcct read requestId via requireRequestId() -- X-Request-ID mandatory on writes  
**acct.service.AcctTransactionService**  
&nbsp;- esquireCommandAcct guards X-Request-ID presence via requireRequestId()  
**resources/application.yml**  
&nbsp;- send-retry-backoff -> send-retry-backoff-sec (env *_SEND_RETRY_BACKOFF -> *_SEND_RETRY_BACKOFF_SEC) mirroring the XRodParams key rename  

**06/29/2026** mir0n  v1.2.10 -- R1-R6 env wiring (request-path cap, keep cap, pool/threads/fail-fast DB)  
**resources/application.yml**  
&nbsp;- spring.transaction.default-timeout (ESQ_TX_TIMEOUT_S, -1 = no cap); keep query-timeout-seconds  
&nbsp;   (ESQ_KEEP_QUERY_TIMEOUT_S); Tomcat threads.max/accept-count, Hikari pool/connect-timeout, pgjdbc  
&nbsp;   socketTimeout/tcpKeepAlive env-bound (pre-HA defaults unchanged)  

**06/24/2026** mir0n  v1.2.9 -- EsqMsgConstants references repointed  
PacManApplication  
&nbsp;- EsqMsgConstants app constants -> common.EsqConstants (references repointed)  
**acct.service.AcctTransactionProcessorSingle**  
&nbsp;- EsqMsgConstants app constants -> common.EsqConstants (references repointed)  
**audit.AuditConfig**  
&nbsp;- EsqMsgConstants app constants -> common.EsqConstants (references repointed)  
**messaging.EntityBusAdapter**  
&nbsp;- EsqMsgConstants references -> messaging.BusConstants (wire) + common.EsqConstants (app)  
**service.impl.PacManService**  
&nbsp;- EsqMsgConstants references -> messaging.BusConstants (wire) + common.EsqConstants (app)  

**06/22/2026** mir0n  messaging-bus health indicator + readiness/liveness  
PacManApplication  
&nbsp;- the MessagingBusLifecycleRegistrar, at ApplicationReadyEvent, registers a BusHealthIndicator (the bus  
&nbsp;   facade handed in explicitly) into the Actuator HealthContributorRegistry programmatically -- no @Bean --  
&nbsp;   exposing the bus connection at /actuator/health  
**application.yml**  
&nbsp;- added a management block: health probes.enabled=true, show-details=always, validate-group-membership=false,  
&nbsp;   and a readiness group including readinessState + messagingBus  
k8s chart esquire-pacman/templates/deployment.yaml  
&nbsp;- split the probes: readinessProbe -> /actuator/health/readiness, livenessProbe -> /actuator/health/liveness  

**06/22/2026** mir0n  messaging-bus: EntityBusAdapter + lifecycle registrar  
**messaging.EntityBusAdapter**  
&nbsp;- new (replaces messaging.EsqEntityBroadcastPublisher): the pacMan end of the entity bus (SERVER) -- the  
&nbsp;   transmit leg onto the entity-broadcast TOPIC  
&nbsp;- ctor pulls its rod via MessagingBus.getInstance().getXRod(BUS_KEY_ENTITY) and probes the transmit leg via  
&nbsp;   transmit(null); publish() builds a RodEvent (msg-type UE) and transmits it post-commit  
PacManApplication  
&nbsp;- the 3 bus listener inner classes collapsed into ONE MessagingBusLifecycleRegistrar (Ordered  
&nbsp;   LOWEST_PRECEDENCE, registered last): env-prepared -> bus.init(env, {BUS_KEY_ENTITY, BUS_KEY_AUDIT});  
&nbsp;   ready -> bus.start(); context-closed -> bus.close()  
&nbsp;- the ReadyListener keeps only the roles load  
**service.impl.PacManService**  
&nbsp;- broadcastPublisher retyped EsqEntityBroadcastPublisher -> EntityBusAdapter; RodEvent import  
&nbsp;   messaging.xrod.RodEvent -> messaging.RodEvent (package move)  
**acct.service.AcctTransactionProcessorSingle**  
&nbsp;- RodEvent import messaging.xrod.RodEvent -> messaging.RodEvent (package move)  
**audit.AuditConfig**  
&nbsp;- the audit @Bean wraps MessagingBus.getInstance().getXRod(BUS_KEY_AUDIT) in AuditBusBridge; the per-leg  
&nbsp;   sink-selection logic + the service-DataSource inject removed (the keep owns its datasource, the leg the sink)  
**application.yml**  
&nbsp;- bus refs carry a role: entity-bus SERVER, audit-bus SERVER; audit-b leg rod-class XRodInProcessKeep +  
&nbsp;   director AuditKeepDirector; the keep datasource "shared" knob dropped (dedicated *_log pool from url/hikari)  

**06/21/2026** mir0n  v1.2.9 -- audit leg disables (not crashes) on an unknown bus; topology import optional; SLOT_ID  
**audit.AuditConfig**  
&nbsp;- resolves the audit leg via catalog.find() (was the strict resolve()), so an unknown audit bus-id disables  
&nbsp;   the producer (XRodDisabled) instead of crashing at boot  
**application.yml**  
&nbsp;- spring.config.import -> optional:file:... (the topology import is now optional); the bus-ref slot-id env  
&nbsp;   vars (*_SERVICE_ID) renamed -> *_SLOT_ID  

**06/21/2026** mir0n  v1.2.9 -- audit keep: datasource sub-block + URL-derived dialect  
**audit.AuditConfig**  
&nbsp;- binds the keep datasource from the leg's "datasource" sub-block (was "log-db"); the in-process keep's  
&nbsp;   dialect comes from spring.datasource.url (shared) instead of the spring.profiles.active label  
**application.yml**  
&nbsp;- the in-process audit-b leg's log-db block renamed to datasource (vendor entry dropped); env vars renamed  
&nbsp;   ESQUIRE_AUDIT_* -> AUDIT_*, ESQUIRE_AUDIT_LOG_DB_* -> DB_DATAKEEP_*, ESQUIRE_TOPOLOGY_IMPORT -> TOPOLOGY_IMPORT  

**06/18/2026** mir0n  v1.2.8 -- Messaging Bus: audit module left common; leg-selected keep sink  
**audit.AuditConfig**  
&nbsp;- injects the service DataSource; the audit sink is selected from the leg: log-db.shared=true -> the  
&nbsp;   IN-PROCESS keep on the SERVICE's pool; a log-db url -> the IN-PROCESS keep with its OWN pool; else -> the  
&nbsp;   BUS producer; @PreDestroy closes a dedicated keep pool (a shared one is left to the service)  
service.impl.PacManService, acct.service.AcctTransactionService / AcctTransactionProcessorSingle /  
AcctTransactionProcessorTransfer  
&nbsp;- AuditBusBridge moved out of common -> pro.mir0n.esquire.audit (the import / param type repointed)  
**application.yml**  
&nbsp;- the in-process audit-b leg moved under the service-namespace key pacman.messaging-bus; rod-class  
&nbsp;   pro.mir0n.esquire.dataKeep.keep.XRodInProcess; log-db.shared + log-db.hikari.maximum-pool-size added  
**pom.xml**  
&nbsp;- depends on esquire-audit (the audit classes left common)  

**06/17/2026** mir0n  v1.2.8 -- Messaging Bus cleanup: audit via AuditBusBridge  
**audit.AuditConfig**  
&nbsp;- @Bean AuditBusBridge audit() wrapping rods.producer(BUS_KEY_AUDIT, BROADCAST) (was @Bean IXRod xRod())  
service.impl.PacManService, acct.service.AcctTransactionService / AcctTransactionProcessorSingle /  
AcctTransactionProcessorTransfer  
&nbsp;- the audit producer field IXRod xyRod -> AuditBusBridge audit; post(...) calls drop the trailing  
&nbsp;   EsqMsgConstants.MSG_TYPE_AUDIT argument (the bridge stamps it)  

**06/15/2026** mir0n  v1.2.8 -- entity-broadcast migrated onto the x-Rod catalog; audit via XRodManager  
**messaging.EsqEntityBroadcastPublisher**  
&nbsp;- rewired onto the x-Rod transport seam: ctor opens the producer via  
&nbsp;   rods.producer(BUS_KEY_ENTITY, Role.BROADCAST) on the entity-bus leg  
&nbsp;- publish() builds a RodEvent (msg-type UE) and calls rod.transmit; the manual JmsTemplate send,  
&nbsp;   ObjectMapper text serialization, service-id / ctrl-id @Value, and FIX-JSON property assembly removed  
&nbsp;- the shared XRodManager owns the rod start/stop; no per-class lifecycle  
**audit.AuditConfig**  
&nbsp;- audit producer now resolved through the shared XRodManager: xRod() returns  
&nbsp;   rods.producer(BUS_KEY_AUDIT, Role.BROADCAST); the leg's rod-class selects the pod (bus / log-db /  
&nbsp;   disabled), so the injected IXRod is never null  
&nbsp;- removed the local mode/transport branching and all datasource / JMS / Redis / Kafka wiring, the  
&nbsp;   kindToSqlKey map, and the @PreDestroy shutdown  
**acct.service.AcctTransactionProcessorSingle**  
&nbsp;- audit producer field retyped messaging.xrod.IXRod (was common.xrod.XYRod); the balance-change post()  
&nbsp;   carries an explicit msgType (EsqMsgConstants.MSG_TYPE_AUDIT)  
**acct.service.AcctTransactionProcessorTransfer**  
&nbsp;- audit-producer ctor param retyped messaging.xrod.IXRod (was common.xrod.XYRod)  
**acct.service.AcctTransactionService**  
&nbsp;- audit-producer ctor param retyped messaging.xrod.IXRod (was common.xrod.XYRod)  
**service.impl.PacManService**  
&nbsp;- audit producer retyped messaging.xrod.IXRod (was common.xrod.XYRod); saveAcct UPDATE and deleteAcct  
&nbsp;   DELETE post() calls carry an explicit msgType (EsqMsgConstants.MSG_TYPE_AUDIT)  
messaging.PacManJmsConfig  (removed)  
&nbsp;- JMS configuration deleted; the jmsTopicTemplate / jmsQueueTemplate beans are no longer needed now  
&nbsp;   that entity-broadcast and audit publish through the x-Rod catalog  
**pom.xml**  
&nbsp;- transport-provider (tp) modules added: esquire-tp-activemq, esquire-tp-redis, esquire-tp-kafka  
&nbsp;   (each brings its transport client transitively)  
&nbsp;- direct transport starters removed: spring-boot-starter-activemq, spring-boot-starter-data-redis,  
&nbsp;   spring-kafka  
**src/main/resources/application.yml**  
&nbsp;- spring.config.import of the shared esquire-topology.yml (ESQUIRE_TOPOLOGY_IMPORT); esquire bus REFS  
&nbsp;   added: pacman-messaging-bus (service-local audit-b in-process leg, rod-class XRodLogDb), audit-bus,  
&nbsp;   entity-bus  
&nbsp;- removed spring.activemq / spring.data.redis / spring.kafka blocks, the pacman.messaging and  
&nbsp;   pacman.audit-logging.x-rod.* knobs, and management.health.redis.enabled  
**audit.AuditConfig**  
&nbsp;- mode=bus + x-rod.bus.transport=kafka builds a RodKafkaPublisher over the autoconfigured KafkaTemplate  
&nbsp;   (key = entityId) -> AuditRod.buildBus; transport=activemq (default) keeps the queue path  
**src/main/resources/application.yml**  
&nbsp;- spring.kafka.bootstrap-servers + producer String key/value serializers + acks / batch-size /  
&nbsp;   compression-type / linger.ms tuning; audit-logging.x-rod.bus.transport added  
**pom.xml**  
&nbsp;- spring-kafka added  

**06/08/2026** mir0n  v1.2.7 -- audit logging (d): redis producer mode  
**audit.AuditConfig**  
&nbsp;- mode=redis builds a RodRedisPublisher over the injected StringRedisTemplate (ObjectProvider), wired  
&nbsp;   through buildBus / buildBusPool; reads x-rod.redis.stream / max-len  
**src/main/resources/application.yml**  
&nbsp;- audit-logging.x-rod.redis.{stream,max-len} + spring.data.redis.host/port +  
&nbsp;   management.health.redis.enabled=false added  
**pom.xml**  
&nbsp;- spring-boot-starter-data-redis added  

**06/06/2026** mir0n  v1.2.7 -- audit logging (c): mode-aware producer (bus) + async publisher pool + SQL externalized  
**audit.AuditConfig**  
&nbsp;- mode-aware: mode=bus builds RodEventBusPublisher + AuditRod.buildBus; publisher-pool-size>0 builds a  
&nbsp;   dedicated useAsyncSend connection + AuditRod.buildBusPool (CF closed in @PreDestroy); mode=in-process keeps (b)  
**messaging.PacManJmsConfig**  
&nbsp;- jmsQueueTemplate (pubSubDomain=false) bean added for the audit bus producer  
**messaging.EsqEntityBroadcastPublisher**  
&nbsp;- @Qualifier("jmsTopicTemplate") on the ctor param (a 2nd JmsTemplate bean now exists -> disambiguate)  
src/main/resources/META-INF/audit/postgres.xml  (new)  
src/main/resources/META-INF/audit/oracle.xml  (new)  
&nbsp;- the account *_log statement pacMan writes, externalized out of code (loaded by common AuditLogSql)  
**src/main/resources/application.yml**  
&nbsp;- audit-logging.x-rod.mode + bus.publisher-pool-size added  

**06/05/2026** mir0n  v1.2.7 -- audit logging (b): account UPDATE / DELETE / balance -> esq_account_log  
audit.AuditConfig  (new)  
&nbsp;- reads pacman.audit-logging.*; maps the account kinds to the ACCOUNT statement; builds the x-Rod  
**service.impl.PacManService**  
&nbsp;- XYRod injected; saveAcct posts an account UPDATE, deleteAcct a DELETE audit event  
**acct.service.AcctTransactionService**  
&nbsp;- XYRod ctor param added + passed to the single / transfer processors  
**acct.service.AcctTransactionProcessorSingle**  
&nbsp;- XYRod injected; balance change posts an account UPDATE (new balance + funded_dt mirror on first funding)  
**acct.service.AcctTransactionProcessorTransfer**  
&nbsp;- XYRod ctor param added + forwarded to super (both transfer legs audit the balance change)  
**src/main/resources/application.yml**  
&nbsp;- pacman.audit-logging.* block added  

**06/04/2026** mir0n  v1.2.7 -- uid / rootPath read from the unified request context (not method params)  
**service.IPacManService**  
&nbsp;- esquireCommand / Save / Delete: rootPath + uid params removed  
**service.impl.PacManService**  
&nbsp;- reads rootPath / uid via RequestContextUtils where needed; passed to saveAcct / deleteAcct  
**acct.service.AcctTransactionService**  
&nbsp;- esquireCommandAcct: rootPath + uid params removed; read via RequestContextUtils, passed to the  
&nbsp;   single / transfer processors (processor signatures unchanged)  
**controller.PacManController**  
&nbsp;- stops extracting rootPath / uid from claims; delegates without them (roles still extracted)  

**06/03/2026** mir0n  v1.2.7 -- account funded-date moved from DB trigger to the service  
src/main/resources/META-INF/postgres-acct.xml, oracle-acct.xml  
&nbsp;- updateAcctBalance: added acc_funded_dt = COALESCE(acc_funded_dt, CURRENT_TIMESTAMP|SYSDATE);  
&nbsp;   stamps the funded date on the first balance change and preserves it after -- replaces the  
&nbsp;   esq_account_briud trigger's funded-date logic so the audit triggers can be removed  

**06/02/2026** mir0n  v1.2.6 -- Postgres datasource port typo fixed  
**src/main/resources/application.yml**  
&nbsp;- dev-postgres datasource url now reads ${DB_PACMAN_PORT:5432} (was the mixed-case ${DB_pacMAN_PORT:5432},  
&nbsp;   a silent no-op that pinned the port at the default); now matches the dev-oracle profile  

**06/01/2026** mir0n  v1.2.6 -- account CREATE removed from pacMan (moved to enyMan)  
**controller.PacManController**  
&nbsp;- esquireCommandNew() handler removed.  
**service.IPacManService**  
&nbsp;- esquireCommandNew(int, String, String, Map, String, String, List) removed from interface.  
**service.impl.PacManService**  
&nbsp;- esquireCommandNew() and private createAcct() helper removed.  
**jpa.EsqAcctRepository**  
&nbsp;- insertAcct() and insertAcctPath() Spring Data methods removed (CREATE moved to enyMan).  
src/main/resources/META-INF/postgres-acct.xml, oracle-acct.xml  
&nbsp;- EsqAcctJpa.insertAcct and EsqAcctJpa.insertAcctPath named native queries removed.  
&nbsp;- EsqAcctJpa.acctPath retained.  

**04/20/2026** mir0n  acct transfer: conversion rate support; transaction PK Long->String  
**acct.IAcctTransactionProcessor**  
&nbsp;- abstract 8-param signature extended: convRate, amtIncoming, ccyIncoming, pkTx, counterpartId  
**acct.dto.AcctTransactionSingle**  
&nbsp;- FIELD_RATE added; response fields: ccy, convRate, amtIncoming, ccyIncoming; id type Long->String  
**acct.jpa.EsqAcctTransactionJpa**  
&nbsp;- fields added: pkTx, amtIncoming, ccyIncoming, convRate; id type Long->String  
**acct.jpa.EsqAcctTransactionRepository**  
&nbsp;- nextId() removed; PK type Long->String; insertAcctTransaction: pkTx, amtIncoming, ccyIncoming, convRate params added  
**acct.service.AcctTransactionProcessorSingle**  
&nbsp;- generateTransId() replaces nextId(); conversion rate params threaded through  
&nbsp;- ccy populated in result; refCode4 auto-note on both transfer legs  
**acct.service.AcctTransactionProcessorTransfer**  
&nbsp;- FIELD_RATE required and validated (must be > 0)  
&nbsp;- credit amount = abs(debit) * rate; shared pkTx links both legs; sourceCcy forwarded to credit leg  

**04/15/2026** mir0n  acct transaction PK from ESQ_ATR_SEQ sequence  
**acct.jpa.EsqAcctTransactionRepository**  
&nbsp;- nextId(): returns next value from ESQ_ATR_SEQ (vendor-specific SQL in oracle/postgres XML)  
**acct.service.AcctTransactionProcessorSingle**  
&nbsp;- transaction PK: EsqUtils.generateEntityId() replaced by transactionRepository.nextId()  

**04/14/2026** mir0n  acct transfer fixes -- DICT_KIND_TRANSFER corrected; paper account guard; detailAcctForUpdate kind param removed  
**acct.AcctOperation**  
&nbsp;- DICT_KIND_TRANSFER corrected: 1002 -> 1004  
&nbsp;- ACCT_KIND_PAPER = 54 added  
**acct.service.AcctTransactionProcessorSingle**  
&nbsp;- detailAcctForUpdate call: kind param dropped  
**acct.service.AcctTransactionProcessorTransfer**  
&nbsp;- instanceof check bug fixed (was testing rawKind2 instead of rawId2)  
&nbsp;- same-account validation added (source == target -> InvalidValueException)  
&nbsp;- paper account restriction added (ACCT_KIND_PAPER -> InvalidValueException)  
**jpa.EsqAcctRepository**  
&nbsp;- detailAcctForUpdate: kind param removed; query: AND acc_et_pk = :kind dropped  
**service.impl.PacManService**  
&nbsp;- saveAcct(), deleteAcct(): kind param removed (detailAcctForUpdate aligned)  

**04/13/2026** mir0n  account transaction Phase III -- single op complete; transfer draft; AcctTransactionService refactored to thin router  
&nbsp;+ added acct.AcctOperation  
&nbsp;- AmountEffect enum (NEGATIVE/ANY/POSITIVE); Code enum (DEPOSIT/WITHDRAWAL/TRANSFER/ADJUSTMENT/COMMISSION/UNKNOWN)  
&nbsp;- each Code carries id, AmountEffect, transfer flag, dict kind  
&nbsp;+ added acct.IAcctTransactionProcessor  
&nbsp;- default 7-param delegates to abstract 8-param with skipValidation (test-only validation bypass)  
&nbsp;+ added acct.dto.AcctTransactionSingle  
&nbsp;- FIELD_* constants for all map keys; fill(Map) sets desc/refCode fields  
&nbsp;- replaces AcctTransactionSimple  
&nbsp;+ added acct.service.AcctTransactionProcessorSingle  
&nbsp;- permission check via EsqRolesStorage.AdminCmd.ACCT  
&nbsp;- amount sign/zero validation per AmountEffect; status and balance checks (skippable)  
&nbsp;- EntityFieldUtils.applyFields(oper.kind, fields) -- dictionary-driven field validation  
&nbsp;- inserts transaction row, updates account balance  
&nbsp;+ added acct.service.AcctTransactionProcessorTransfer  
&nbsp;- two-leg transfer: debit source (first leg), credit target with -amount (second leg, skipValidation=true)  
&nbsp;- validates id2/kind2 presence; permissions checked for both legs  
**acct.service.AcctTransactionService**  
&nbsp;- refactored to thin router; processors instantiated explicitly (no Spring management)  
&nbsp;- pre-validates: fields not null, typeId present, operation not UNKNOWN, amount not null  
&nbsp;- routes by AcctOperation.Code.transfer flag  
**controller.PacManController**  
&nbsp;- AcctTransactionSimple -> AcctTransactionSingle  

**04/12/2026** mir0n  account transaction Phase II -- KIND_ACCTTR=1000; EntityFieldUtils validation; explicit skipValidation param  
**acct.service.AcctTransactionService**  
&nbsp;- KIND_ACCTTR: 980 -> 1000 (aligns with esq-entity-dictionaries.xml kind)  
&nbsp;- skipValidation: explicit boolean parameter (no longer derived from fields map)  
&nbsp;- field validation: EntityFieldUtils.applyFields(KIND_ACCTTR, fields) -- dictionary-driven with listvalues check  

**04/09/2026** mir0n  account transaction command Phase I -- POST /esq-acct; isolated pacMan.acct package  
&nbsp;+ added acct.dto.AcctTransactionSimple  (new)  
&nbsp;- account transaction result DTO: id, kind, typeId, amount, desc, refCode/2/3/4, memo  
&nbsp;+ added acct.jpa.EsqAcctTransactionJpa  (new)  
&nbsp;- JPA entity for ESQ_ACCT_TRANSACTION; no @Table/@Column -- XML field mapping only  
&nbsp;+ added acct.jpa.EsqAcctTransactionRepository  (new)  
&nbsp;- insertAcctTransaction: 14-param native INSERT  
&nbsp;+ added acct.service.AcctTransactionService  (new)  
&nbsp;- esquireCommandAcct(): kind/permission gate (AdminCmd.ACCT); delegates to postAcctTransaction()  
&nbsp;- postAcctTransaction(): null/zero/negative amount guards; open status check (skipValidation bypass); negative balance check; insertAcctTransaction + updateAcctBalance  
&nbsp;- private constants: KIND_ACCTTR=980, FIELD_AMOUNT, FIELD_TYPE_ID, FIELD_SKIP_VALIDATION  
&nbsp;+ added META-INF/postgres-acct-transaction.xml  (new)  
&nbsp;- insertAcctTransaction named query; EsqAcctTransactionJpaMapping sql-result-set-mapping  
&nbsp;+ added META-INF/oracle-acct-transaction.xml  (new)  
&nbsp;- insertAcctTransaction named query (Oracle syntax); EsqAcctTransactionJpaMapping  
PacManApplication  
&nbsp;- @EntityScan + @EnableJpaRepositories: pro.mir0n.esquire.pacMan.acct.jpa added  
**controller.PacManController**  
&nbsp;- POST /esq-acct -> esquireCommandAcct(); AcctTransactionService injected directly  
**jpa.EsqAcctRepository**  
&nbsp;- updateAcctBalance native query added  
**META-INF/postgres-acct.xml**  
&nbsp;- EsqAcctJpa.updateAcctBalance named query added  
**META-INF/oracle-acct.xml**  
&nbsp;- EsqAcctJpa.updateAcctBalance named query added (Oracle syntax)  

**04/09/2026** mir0n  funded account fields; biz validation rules; applyFields/enforceDefaults to EntityFieldUtils  
**service.IPacManService**  
&nbsp;- FIELD_CCY constant added  
**service.BizValidatorFactory**  
&nbsp;- StatusBizValidator renamed to AcctBizValidator  
&nbsp;- validate(): ccy rule added -- cannot change currency on a funded account (fundedDate != null)  
&nbsp;- validateDelete(): funded account cannot be deleted; account must be closed (status="C") before delete  
**jpa.EsqAcctRepository**  
&nbsp;- insertAcct: negativeAllowed param added  
&nbsp;- updateAcct: ccy + negativeAllowed params added  
**service.impl.PacManService**  
&nbsp;- createAcct(): applyFields + enforceDefaults loop replace direct field extraction; negativeAllowed passed to insertAcct  
&nbsp;- saveAcct(): ccy + negativeAllowed passed to updateAcct; EntityFieldUtils.applyFields replaces private applyFields  
&nbsp;- deleteAcct(): ValidatorFactory.getInstance().validateDelete(acct) replaces explicit status check  
&nbsp;- private applyFields() removed -- delegated to EntityFieldUtils  
**META-INF/postgres-acct.xml**  
&nbsp;- SELECT: TO_CHAR(acc_funded_dt, 'YYYY-MM-DD'), acct_neg_allowed_flg added; mapping entries added  
&nbsp;- INSERT: acct_neg_allowed_flg column + :negativeAllowed param added  
&nbsp;- UPDATE: acc_ccy = :ccy, acct_neg_allowed_flg = :negativeAllowed added  
**META-INF/oracle-acct.xml**  
&nbsp;- same changes as postgres-acct.xml (Oracle syntax)  

**04/07/2026** mir0n  unified facade API: /esq-new->/esq-cmd-new, /esq-del->/esq-cmd-del  
**controller.PacManController**  
&nbsp;- @PostMapping paths: /esq-new->/esq-cmd-new, /esq-del->/esq-cmd-del  

**04/07/2026** mir0n  unified facade API: a-prefix POST mappings replaced with unified paths  
**controller.PacManController**  
&nbsp;- @PostMapping paths: /esq-cmd-asave->/esq-cmd-save, /esq-anew->/esq-new, /esq-adel->/esq-del  
&nbsp;- API description updated: "REST API to manage accounts" -> "REST API to manage account entities"  

**04/07/2026** mir0n  kind validation: normalization removed; Integer -> int service params; upfront applicability checks  
**service.IPacManService**  
&nbsp;- all kind params Integer -> int (primitive)  
**service.impl.PacManService**  
&nbsp;- all kind params Integer -> int; normalization removed  
&nbsp;- upfront applicability check (!isAcct -> ResourceNotFoundException) at all entry points before permission gate  

**04/06/2026** mir0n  log audit line fix  
**messaging.EsqEntityBroadcastPublisher**  
&nbsp;- log.info: requestId and correlationId added to ENTITY | UE audit line  

**03/31/2026** mir0n  insertAcctPath: kind param added (ep_et_pk)  
**jpa.EsqAcctRepository**  
&nbsp;- insertAcctPath: kind param added  
**service.impl.PacManService**  
&nbsp;- insertAcctPath call: kind param added  
**META-INF/postgres-acct.xml**  
&nbsp;- insertAcctPath: ep_et_pk column added  
**META-INF/oracle-acct.xml**  
&nbsp;- insertAcctPath: ep_et_pk column added  

**03/28/2026** mir0n  ESQ_ENTITY_PATH -- path column extracted to satellite table; JOIN-based path resolution  
**jpa.EsqAcctRepository**  
&nbsp;- insertAcctPath native query added (INSERT INTO esq_entity_path)  
&nbsp;- insertAcct: path param removed (path row inserted separately before entity row)  
&nbsp;- deleteEntityPath native query added (DELETE FROM esq_entity_path)  
**service.impl.PacManService**  
&nbsp;- createAcct(): insertAcctPath called before insertAcct (trigger atomicity)  
&nbsp;- deleteAcct(): deleteEntityPath called after deleteAcct (FK satisfied)  
META-INF/oracle-acct.xml, postgres-acct.xml  
&nbsp;- detailAcct, detailAcctForUpdate: JOIN esq_entity_path; filter on ep_path  
&nbsp;- acctPath: queries esq_entity_path directly (was esq_user.usr_path)  
&nbsp;- insertAcctPath named query added  
&nbsp;- insertAcct: path column/value removed  
&nbsp;- deleteEntityPath named query added  

**03/28/2026** mir0n  default field -- dict-driven defaults at account creation  
**service.impl.PacManService**  
&nbsp;- createAcct(): hardcoded ccy/status ternaries replaced with EsqEntityDictionaryStorage.injectDefaults loop  

**03/28/2026** mir0n  ACCT delete pre-check -- status must be "C" (closed) before delete  
**service.impl.PacManService**  
&nbsp;- deleteAcct(): status != "C" -> DeleteRestrictedException (HTTP 409)  

**03/26/2026** mir0n  Entity CREATE/DELETE -- esq-anew/esq-adel endpoints; ACCT create/delete  
**controller.PacManController**  
&nbsp;- POST /esq-anew -> esquireCommandNew(); POST /esq-adel -> esquireCommandDelete()  
**service.IPacManService**  
&nbsp;- esquireCommandNew(), esquireCommandDelete() added  
**service.impl.PacManService**  
&nbsp;- createAcct(), deleteAcct(), esquireCommandNew(), esquireCommandDelete() added  
&nbsp;- publishDeleteEvent added; TEXT_* constants replace raw JSON string literals  
**jpa.EsqAcctRepository**  
&nbsp;- acctPath, insertAcct, deleteAcct native queries added  

**03/21/2026** mir0n  three-tier logging normalization  
**messaging.EsqEntityBroadcastPublisher**  
&nbsp;- msgLog/devLog added; props map migrated to LinkedHashMap+Utils.setProps/formatProps  
&nbsp;- dual-mode ENTITY msg audit (isDebugEnabled: full props / compact fields); console echo log.info  
&nbsp;- final variable copies (finalRid, finalCid, finalText) removed  
PacManApplication, controller.PacManController  
&nbsp;- devLog added; log.debug->devLog.debug  
**service.impl.PacManService**  
&nbsp;- devLog added; log.debug->devLog.debug; dual error pattern (publishEntityEvent catch: log.warn->log.error+devLog.error)  

**03/20/2026** mir0n  Messaging Phase 2 -- status broadcast; publisher decoupling; service-id fix  
**messaging.EsqEntityBroadcastPublisher**  
&nbsp;- switched to properties-only transport: Message (no body) replaces TextMessage; FIX-JSON body removed  
&nbsp;- Text serialized as JSON string JMS property (entity state snapshot only, no envelope)  
&nbsp;- @Value: removed inline fallback; service-id is config-only (no default in code)  
**service.impl.PacManService**  
&nbsp;- isBroadcastableUpdate(): "status" (acc_status) added as broadcast trigger  
&nbsp;- publishEntityEvent(): emits "status" raw field value in Text JSON  
**resources/application.yml**  
&nbsp;- pacman.messaging.service-id default corrected: pacMan -> entity-update-broadcast  

**03/19/2026** mir0n  Messaging Phase 1 -- entity broadcast producer  
messaging.PacManJmsConfig  (new)  
&nbsp;- JMS/ActiveMQ configuration for entity broadcast producer (JmsTemplate)  
messaging.EsqEntityBroadcastPublisher  (new)  
&nbsp;- publishes FIX-JSON envelope to esquire.entity.broadcast on ACCT update  
&nbsp;- fires when name or desc is in the update fields  
**service.impl.PacManService**  
&nbsp;- broadcastPublisher injected; publishEntityEvent() added  
&nbsp;- isBroadcastableUpdate(): fires when fields contains "name" or "desc"  
&nbsp;- text body: id + kind + name/desc  
**resources/application.yml**  
&nbsp;- spring.activemq: broker-url, user, password  
&nbsp;- pacman.messaging: service-id, ctrl-id, client-id  
&nbsp;- LOG_LEVEL_JMS, LOG_LEVEL_AMQ log levels added; pro.mir0n default changed ERROR->INFO  

**03/10/2026** mir0n  fillKindFieldLayer() call updated: the leading K of the name had been a Cyrillic letter, now ASCII K  
**service.impl.PacManService**  
&nbsp;- fillKindFieldLayer() call updated: the leading K of the name had been a Cyrillic letter, now ASCII K  

**03/10/2026** mir0n  observability, security, exception handling generalized to common  
x removed exception.GlobalExceptionHandler (moved to common backend.exception)  
x removed security.JwtAuthenticationFilter, JwtService, SecurityConfiguration (moved to common)  
x removed service.MdcFilter, RequestContextUtils, RequestPerformance, PerformanceAspect (moved to common)  
PacManApplication  
&nbsp;- scanBasePackages: backend.service, backend.security, backend.exception added  
**service.impl.PacManService**  
&nbsp;- import: RequestContextUtils updated to backend.service package  

**03/09/2026** mir0n  
**exception.GlobalExceptionHandler**  
&nbsp;- refactored: thin delegate; all handlers forward to GenericExceptionHandler (common)  

**03/09/2026** mir0n  service-side permission validation added; JWT roles claim validated  
**controller.PacManController**  
&nbsp;- realm_access.roles extracted from JWT claims; roles passed to esquireCommandSave()  
**security.JwtAuthenticationFilter**  
&nbsp;- realm_access.roles extracted and validated; request rejected (401) if missing/empty  
**resources/application.yml**  
&nbsp;- META-INF/oracle-roles.xml and META-INF/postgres-roles.xml added to JPA named queries  
PacManApplication  
&nbsp;- EsqRolesStorage.init() via ApplicationReadyEvent listener  
&nbsp;- @EnableJpaRepositories extended with backend.storage.roles  
**service.IPacManService**  
&nbsp;- esquireCommandSave(): roles param added; unused imports removed (EsqTreeNode, EsqEntityLayer)  
**service.impl.PacManService**  
&nbsp;- roles param added; isAdminCmdPermitted(UPDATE) permission check  
&nbsp;- PermissionDeniedException thrown on auth failure; stray debug comment removed  
**exception.GlobalExceptionHandler**  
&nbsp;- @Slf4j added; logging added to all handlers  
&nbsp;- PermissionDeniedException (HTTP 403) and InvalidValueException (HTTP 400) handlers added  
&nbsp;- ResourceNotFoundException: NOT_FOUND -> BAD_REQUEST  

**03/08/2026** mir0n  validate() interface alignment: personal param added (no behavior change)  
**service.BizValidatorFactory**  
&nbsp;- validate(): boolean personal param added (interface alignment, no behavior change)  
**service.impl.PacManService**  
&nbsp;- validate() calls pass personal=false  

**03/06/2026** mir0n  field validation via ValidatorFactory; biz validator added  
&nbsp;+ added service.BizValidatorFactory  
&nbsp;- biz validator for acct kinds (50/52/54): cannot close account with positive balance  
**service.IPacManService**  
&nbsp;- KIND_CL_ACCT (50), KIND_MR_ACCT (52), KIND_P_ACCT (54) constants added  
&nbsp;- FIELD_STATUS constant added  
**service.impl.PacManService**  
&nbsp;- ACCT_WRITABLE set removed (dict-driven)  
&nbsp;- applyFields() refactored: dict-driven via ValidatorFactory  

**02/19/2026** mir0n  save (update) functionality added  
**controller.PacManController**  
&nbsp;- added esquireCommandSave() POST /esq-cmd-asave  
**service.IPacManService**  
&nbsp;- added esquireCommandSave()  
**service.impl.PacManService**  
&nbsp;- EntityManager and TransactionTemplate injected  
&nbsp;- FlushModeType.COMMIT prevents Hibernate auto-flush before native queries  
&nbsp;- esquireCommandSave() with saveAcct() helper  
&nbsp;- ACCT_WRITABLE = {desc, status}  
**jpa.EsqAcctRepository**  
&nbsp;- base type changed from EsqEntityJpa to EsqAcctJpa  
&nbsp;- added detailAcctForUpdate (SELECT FOR UPDATE)  
&nbsp;- added updateAcct @Modifying native query (UPDATE esq_account with audit columns)  
META-INF/oracle-acct.xml, postgres-acct.xml  
&nbsp;- query renamed EsqEntityJpa.detailAcct -> EsqAcctJpa.detailAcct  
&nbsp;- added detailAcctForUpdate (SELECT FOR UPDATE)  
&nbsp;- added updateAcct (UPDATE esq_account with audit columns)  

**02/12/2026** mir0n  
**service.impl.PacManService**  
&nbsp;- EsqObjectKind instead if EsqEntityKind  
&nbsp;- removed "profile" command  
PacManApplication  
&nbsp;- initiate EsqObjectKindStorage  

**02/04/2026** mir0n  
**service.PerformanceAspect**  
&nbsp;- cleanup: @Around("execution(* pro.mir0n.esquire.pacMan.jpa.*.*(..))")  

**01/24/2026** mir0n initial  

---

## Commits

```

-- 2026-12-27 | commit: 042824b | mir0n.the.programmer | Update deploy-oke.yml --
M	.github/workflows/deploy-oke.yml
 1 file changed, 5 insertions(+), 3 deletions(-)


-- 2026-12-27 | commit: e35c626 | mir0n.the.programmer | v2.0.6 -- T7: the deployment to OKE; finalization --
M	README.md
M	doc/release_notes.txt
M	k8s-compact/values/aukeep.yaml
M	k8s-compact/values/backend.yaml
M	k8s-compact/values/blinky-postern.yaml
M	k8s-compact/values/gateward.yaml
M	k8s-compact/values/mesnie.yaml
M	k8s-compact/values/paacman.yaml
M	k8s-compact/values/pacman.yaml
M	k8s-compact/values/postgres.yaml
M	k8s/values/activemq.yaml
M	k8s/values/aukeep.yaml
M	k8s/values/backend.yaml
M	k8s/values/biztree.yaml
M	k8s/values/blinky-postern.yaml
M	k8s/values/enyman.yaml
M	k8s/values/gateway.yaml
M	k8s/values/kcmaster.yaml
M	k8s/values/keycloak.yaml
M	k8s/values/keysmith.yaml
M	k8s/values/paacman.yaml
M	k8s/values/pacman.yaml
M	k8s/values/postgres.yaml
 23 files changed, 34 insertions(+), 22 deletions(-)

-- 2026-12-26 | commit: b67b45b | mir0n.the.programmer | v2.0.6 -- T7 OKE scripts --
M	.github/scripts/deploy-oke.sh
M	.github/scripts/oke-build-push.sh
A	.github/workflows/deploy-oke.yml
M	k8s-oci-compact/oke-up.bat
M	k8s-oci/oke-up.bat
 5 files changed, 434 insertions(+), 82 deletions(-)

-- 2026-12-26 | commit: 1f7f202 | mir0n.the.programmer | v2.0.6 -- T5: the tests drive every operation, the socket and the failures --
M	.github/scripts/deploy-local.cmd
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/changes.txt
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternMeters.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternMetersTest.java
M	compose-compact/o11y-test.bat
M	compose/o11y-test.bat
M	compose/o11y-verify.bat
M	doc/release_notes.txt
M	hauberk/changes.txt
M	hauberk/hauberk-compact.properties
M	hauberk/hauberk-k8s-compact.properties
M	hauberk/hauberk-k8s.properties
M	hauberk/hauberk.properties
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/MessageLossSimulation.java
M	k8s-compact/o11y-test.bat
M	k8s/o11y-test.bat
M	test/o11y/fleet-compact-k8s.bat
M	test/o11y/fleet-compact.bat
A	test/o11y/o11y-full.py
M	test/o11y/o11y-inventory.py
M	test/o11y/o11y-verify.py
 21 files changed, 742 insertions(+), 77 deletions(-)

-- 2026-12-24 | commit: 2630055 | mir0n.the.programmer | v2.0.6 -- T5: the README tells what is here and how to build it --
M	.github/workflows/ci.yml
M	README.md
M	compose-compact/topology/esquire-topology.yml
M	compose/topology/esquire-topology.yml
M	doc/release_notes.txt
M	hauberk/changes.txt
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/RaceCacheLoadSimulation.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/RaceMoveCreateSimulation.java
M	paacMan/pom.xml
M	pacMan/pom.xml
 10 files changed, 45 insertions(+), 33 deletions(-)

-- 2026-12-18 | commit: 9931e10 | mir0n.the.programmer | v2.0.6 -- T3: pacman builds on the published esquire.services, not on its source --
A	.github/scripts/ci.sh
A	.github/scripts/deploy-compose.cmd
A	.github/scripts/deploy-local.cmd
A	.github/scripts/deploy-oke.sh
A	.github/scripts/oke-build-push.sh
A	.github/scripts/pull-base-images.cmd
A	.github/workflows-off/ci.yml
A	.github/workflows-off/deploy-local.yml
A	.github/workflows-off/deploy-oke.yml
A	.github/workflows/ci.yml
A	.github/workflows/deploy-local.yml
M	blinky/pom.xml
M	blinkyPostern/pom.xml
M	build.all.bat
M	compose-compact/compose-rebuild.bat
M	compose-compact/compose.yaml
M	compose/compose-rebuild.bat
M	compose/compose.yaml
M	doc/release_notes.txt
M	k8s-compact/k8s-rebuild.bat
M	k8s-compact/values/aukeep.yaml
M	k8s-compact/values/backend.yaml
M	k8s-compact/values/blinky-postern.yaml
M	k8s-compact/values/gateward.yaml
M	k8s-compact/values/mesnie.yaml
M	k8s-compact/values/paacman.yaml
M	k8s-compact/values/pacman.yaml
M	k8s-oci-compact/ghcr-push.bat
M	k8s-oci-compact/oke-rebuild.bat
M	k8s-oci/ghcr-push.bat
M	k8s-oci/oke-rebuild.bat
M	k8s-oci/publish.bat
M	k8s/k8s-rebuild.bat
M	k8s/values/activemq.yaml
M	k8s/values/aukeep.yaml
M	k8s/values/backend.yaml
M	k8s/values/biztree.yaml
M	k8s/values/blinky-postern.yaml
M	k8s/values/enyman.yaml
M	k8s/values/gateway.yaml
M	k8s/values/kcmaster.yaml
M	k8s/values/keycloak.yaml
M	k8s/values/keysmith.yaml
M	k8s/values/paacman.yaml
M	k8s/values/pacman.yaml
M	k8s/values/postgres.yaml
M	paacMan/pom.xml
M	pacMan.lib/Dockerfile.domain
M	pacMan/pom.xml
M	pom.xml
 50 files changed, 1850 insertions(+), 232 deletions(-)

-- 2026-12-17 | commit: 4490b79 | mir0n.the.programmer | v2.0.6 -- T2: pacman deploys the pacMan domain --
A	build-with-JaCoCo.bat
A	build.all.bat
M	compose-compact/compose-rebuild.bat
M	compose-compact/compose.yaml
M	compose/compose-rebuild.bat
M	compose/compose.yaml
M	doc/release_notes.txt
M	k8s-compact/k8s-rebuild.bat
M	k8s-compact/values/aukeep.yaml
M	k8s-compact/values/backend.yaml
M	k8s-compact/values/blinky-postern.yaml
M	k8s-compact/values/gateward.yaml
M	k8s-compact/values/mesnie.yaml
M	k8s-compact/values/paacman.yaml
M	k8s-compact/values/pacman.yaml
M	k8s-oci-compact/ghcr-push.bat
M	k8s-oci-compact/oke-rebuild.bat
M	k8s-oci/ghcr-push.bat
M	k8s-oci/oke-rebuild.bat
M	k8s-oci/publish.bat
M	k8s/k8s-rebuild.bat
M	k8s/values/activemq.yaml
M	k8s/values/aukeep.yaml
M	k8s/values/backend.yaml
M	k8s/values/biztree.yaml
M	k8s/values/blinky-postern.yaml
M	k8s/values/enyman.yaml
M	k8s/values/gateway.yaml
M	k8s/values/kcmaster.yaml
M	k8s/values/keycloak.yaml
M	k8s/values/keysmith.yaml
M	k8s/values/paacman.yaml
M	k8s/values/pacman.yaml
M	k8s/values/postgres.yaml
A	pacMan.lib/Dockerfile.domain
M	pom.xml
M	test/JaCoCo/framed.html
M	test/o11y/o11y-inventory.py
 38 files changed, 464 insertions(+), 160 deletions(-)

-- 2026-12-17 | commit: ea0dee5 | mir0n.the.programmer | v2.0.6 -- T1: the domain moved from esquire.services --
A	blinky/blinky-money-docker.bat
A	blinky/blinky-money-k8s-tls.bat
A	blinky/blinky-money-k8s.bat
A	blinky/blinky-money-oke.bat
A	blinky/blinky-money.bat
A	blinky/pom.xml
A	blinky/src/main/java/pro/mir0n/esquire/blinky/Blinky.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyCertificate.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyClient.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyException.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyFrames.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyLines.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyRefusedException.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkySignIn.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/IBlinkyClient.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/changes.txt
A	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyAnswer.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyClosed.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyCommand.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyCertificateTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyCliTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyClientTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyFramesTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyLinesTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkySignInTest.java
A	blinkyPostern/Dockerfile
A	blinkyPostern/compose.yaml
A	blinkyPostern/k8s-tls.bat
A	blinkyPostern/pom.xml
A	blinkyPostern/postern-certs.bat
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternApplication.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternConfig.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/changes.txt
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/dto/SocketCommand.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/dto/TokenRenewal.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/BadFrameException.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFrames.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternMeters.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSession.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignIn.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInCheck.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInFilter.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandler.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketService.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/SignInRefusedException.java
A	blinkyPostern/src/main/resources/application.yml
A	blinkyPostern/src/main/resources/logback-spring.xml
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFramesTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSessionTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInFilterTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandlerTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketServiceTest.java
A	compose-compact/compose-rebuild.bat
A	compose-compact/compose.postern-tls.yaml
A	compose-compact/compose.yaml
A	compose-compact/docker-compose-down.bat
A	compose-compact/docker-compose-start.bat
A	compose-compact/docker-compose-stop.bat
A	compose-compact/docker-compose-up.bat
A	compose-compact/logs/-placeholder-
A	compose-compact/o11y-log-off.bat
A	compose-compact/o11y-log-on.bat
A	compose-compact/o11y-off.bat
A	compose-compact/o11y-on.bat
A	compose-compact/o11y-test.bat
A	compose-compact/o11y-verify.bat
A	compose-compact/o11y/alloy-config.alloy
A	compose-compact/o11y/grafana/gen-dashboard.py
A	compose-compact/o11y/grafana/gen-datasources.py
A	compose-compact/o11y/grafana/gen-topology.py
A	compose-compact/o11y/grafana/icons/activemq.svg
A	compose-compact/o11y/grafana/icons/aukeep.svg
A	compose-compact/o11y/grafana/icons/biztree.svg
A	compose-compact/o11y/grafana/icons/blinkypostern.svg
A	compose-compact/o11y/grafana/icons/enyman.svg
A	compose-compact/o11y/grafana/icons/explorer.svg
A	compose-compact/o11y/grafana/icons/gateward.svg
A	compose-compact/o11y/grafana/icons/gateway.svg
A	compose-compact/o11y/grafana/icons/kcmaster.svg
A	compose-compact/o11y/grafana/icons/keycloak.svg
A	compose-compact/o11y/grafana/icons/keysmith.svg
A	compose-compact/o11y/grafana/icons/mesnie.svg
A	compose-compact/o11y/grafana/icons/pacman.svg
A	compose-compact/o11y/grafana/icons/postgres.svg
A	compose-compact/o11y/grafana/provisioning/dashboards/dashboards.yaml
A	compose-compact/o11y/grafana/provisioning/dashboards/esquire-logging.json
A	compose-compact/o11y/grafana/provisioning/dashboards/esquire-services.json
A	compose-compact/o11y/grafana/provisioning/dashboards/esquire-topology.json
A	compose-compact/o11y/grafana/provisioning/datasources/loki.yaml
A	compose-compact/o11y/grafana/provisioning/datasources/prometheus.yaml
A	compose-compact/o11y/grafana/provisioning/datasources/tempo.yaml
A	compose-compact/o11y/loki-config.yaml
A	compose-compact/o11y/otel-collector-config.yaml
A	compose-compact/o11y/prometheus.yml
A	compose-compact/o11y/rules.yml
A	compose-compact/o11y/tempo-config.yaml
A	compose-compact/topology/esquire-topology.yml
A	compose/compose-rebuild.bat
A	compose/compose.ha-smoke.yaml
A	compose/compose.oracle.yaml
A	compose/compose.postern-tls.yaml
A	compose/compose.yaml
A	compose/data/activemq/-placeholder-
A	compose/data/keycloak/-placeholder-
A	compose/docker-compose-down.bat
A	compose/docker-compose-up.bat
A	compose/kafka-connect/redis-audit-sink.json
A	compose/logs/-placeholder-
A	compose/o11y-log-off.bat
A	compose/o11y-log-on.bat
A	compose/o11y-off.bat
A	compose/o11y-on.bat
A	compose/o11y-test.bat
A	compose/o11y-verify.bat
A	compose/o11y/alloy-config.alloy
A	compose/o11y/grafana/gen-dashboard.py
A	compose/o11y/grafana/gen-datasources.py
A	compose/o11y/grafana/gen-topology.py
A	compose/o11y/grafana/icons/activemq.svg
A	compose/o11y/grafana/icons/aukeep.svg
A	compose/o11y/grafana/icons/biztree.svg
A	compose/o11y/grafana/icons/blinkypostern.svg
A	compose/o11y/grafana/icons/enyman.svg
A	compose/o11y/grafana/icons/explorer.svg
A	compose/o11y/grafana/icons/gateway.svg
A	compose/o11y/grafana/icons/kcmaster.svg
A	compose/o11y/grafana/icons/keycloak.svg
A	compose/o11y/grafana/icons/keysmith.svg
A	compose/o11y/grafana/icons/pacman.svg
A	compose/o11y/grafana/icons/postgres.svg
A	compose/o11y/grafana/provisioning/dashboards/dashboards.yaml
A	compose/o11y/grafana/provisioning/dashboards/esquire-logging.json
A	compose/o11y/grafana/provisioning/dashboards/esquire-services.json
A	compose/o11y/grafana/provisioning/dashboards/esquire-topology.json
A	compose/o11y/grafana/provisioning/datasources/loki.yaml
A	compose/o11y/grafana/provisioning/datasources/prometheus.yaml
A	compose/o11y/grafana/provisioning/datasources/tempo.yaml
A	compose/o11y/loki-config.yaml
A	compose/o11y/otel-collector-config.yaml
A	compose/o11y/prometheus.yml
A	compose/o11y/rules.yml
A	compose/o11y/tempo-config.yaml
A	compose/topology/esquire-topology.yml
M	doc/release_notes.txt
A	hauberk/README.md
A	hauberk/changes.txt
A	hauberk/hauberk-compact.properties
A	hauberk/hauberk-k8s-compact.properties
A	hauberk/hauberk-k8s.properties
A	hauberk/hauberk-oke.properties
A	hauberk/hauberk.cmd
A	hauberk/hauberk.properties
A	hauberk/k8s-smoke.bat
A	hauberk/oke-perf-matrix.bat
A	hauberk/oke-perf-matrix.ps1
A	hauberk/perf-matrix-report.py
A	hauberk/perf-matrix.bat
A	hauberk/perf-matrix.ps1
A	hauberk/perf-pairs.ps1
A	hauberk/pom.xml
A	hauberk/smoke-5.bat
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CleanupKcOrphans.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CleanupOfficeByName.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CloseAccount.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CompareTrees.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ConnectUser.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CreateAccount.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CreateOffice.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CreateSubOffice.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CreateUser.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/DeleteEntity.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/Deposit.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/DisconnectUser.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/EnsureOffice.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ForceSweep.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/KcAdminAuth.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/LoginViaBff.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/LookupAccessProfile.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/LookupOfficeIdByName.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/MoveEntity.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/PickRandomFromPool.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/PoolFetchAccounts.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/PoolFetchUsers.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadAccounts.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadAcctDetail.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadCacheRoot.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadCacheUser.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadTreeRoot.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadTreeUser.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadUserDetail.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadUserDetails.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadUsers.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketDeposit.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketFrames.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketOpen.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketRenew.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketTransfer.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketWithdrawal.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/Transfer.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/UpdateUserAddress.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/WaitBizTreeDown.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/WaitCacheReady.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/Withdrawal.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/cli/EsqHauberkCli.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/cli/EsqRunCommand.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/cli/KcReconcileCommand.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/config/EntityKinds.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/config/EsqHauberkConfig.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/reconcile/KcRecover.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/AEsqSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/CleanHouseSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/CompareTreesSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/CreateLoadSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/EntitySmokeSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/HaTimeoutSmokeSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/KcCleanupSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/KcIntegrationSmokeSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/LoadScenarios.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/MessageLossSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/MessageLossTerminateSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/MoveLoadSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/MoveSmokeSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/PrepareForAnythingSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/RaceCacheLoadSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/RaceMoveCreateSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/ReadLoadSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/ResidueCleanupSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/SmokeSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/SocketTxLoadSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/SuperLoadSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/TxLoadSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/UpdateLoadSimulation.java
A	hauberk/src/main/resources/logback.xml
A	hauberk/src/test/java/pro/mir0n/esquire/hauberk/simulations/SimulationCatalogContractTest.java
A	k8s-compact/addIngressNginx.bat
A	k8s-compact/addMetalLB.bat
A	k8s-compact/charts/esquire-aukeep/Chart.yaml
A	k8s-compact/charts/esquire-aukeep/templates/configmap.yaml
A	k8s-compact/charts/esquire-aukeep/templates/deployment.yaml
A	k8s-compact/charts/esquire-aukeep/templates/secret.yaml
A	k8s-compact/charts/esquire-aukeep/templates/service.yaml
A	k8s-compact/charts/esquire-aukeep/values.yaml
A	k8s-compact/charts/esquire-backend/Chart.yaml
A	k8s-compact/charts/esquire-backend/templates/configmap.yaml
A	k8s-compact/charts/esquire-backend/templates/deployment.yaml
A	k8s-compact/charts/esquire-backend/templates/secret.yaml
A	k8s-compact/charts/esquire-backend/templates/service.yaml
A	k8s-compact/charts/esquire-backend/templates/spa-config.yaml
A	k8s-compact/charts/esquire-backend/values.yaml
A	k8s-compact/charts/esquire-blinky-postern/Chart.yaml
A	k8s-compact/charts/esquire-blinky-postern/templates/configmap.yaml
A	k8s-compact/charts/esquire-blinky-postern/templates/deployment.yaml
A	k8s-compact/charts/esquire-blinky-postern/templates/ingress.yaml
A	k8s-compact/charts/esquire-blinky-postern/templates/service.yaml
A	k8s-compact/charts/esquire-blinky-postern/values.yaml
A	k8s-compact/charts/esquire-gateward/Chart.yaml
A	k8s-compact/charts/esquire-gateward/templates/configmap.yaml
A	k8s-compact/charts/esquire-gateward/templates/deployment.yaml
A	k8s-compact/charts/esquire-gateward/templates/secret.yaml
A	k8s-compact/charts/esquire-gateward/templates/service.yaml
A	k8s-compact/charts/esquire-gateward/values.yaml
A	k8s-compact/charts/esquire-mesnie/Chart.yaml
A	k8s-compact/charts/esquire-mesnie/templates/configmap.yaml
A	k8s-compact/charts/esquire-mesnie/templates/deployment.yaml
A	k8s-compact/charts/esquire-mesnie/templates/secret.yaml
A	k8s-compact/charts/esquire-mesnie/templates/service.yaml
A	k8s-compact/charts/esquire-mesnie/values.schema.json
A	k8s-compact/charts/esquire-mesnie/values.yaml
A	k8s-compact/charts/esquire-paacman/Chart.yaml
A	k8s-compact/charts/esquire-paacman/templates/configmap.yaml
A	k8s-compact/charts/esquire-paacman/templates/deployment.yaml
A	k8s-compact/charts/esquire-paacman/templates/secret.yaml
A	k8s-compact/charts/esquire-paacman/templates/service.yaml
A	k8s-compact/charts/esquire-paacman/values.yaml
A	k8s-compact/charts/esquire-pacman/Chart.yaml
A	k8s-compact/charts/esquire-pacman/templates/configmap.yaml
A	k8s-compact/charts/esquire-pacman/templates/deployment.yaml
A	k8s-compact/charts/esquire-pacman/templates/secret.yaml
A	k8s-compact/charts/esquire-pacman/templates/service.yaml
A	k8s-compact/charts/esquire-pacman/values.yaml
A	k8s-compact/charts/esquire-topology/Chart.yaml
A	k8s-compact/charts/esquire-topology/esquire-topology.yml
A	k8s-compact/charts/esquire-topology/templates/configmap.yaml
A	k8s-compact/charts/esquire-topology/values.yaml
A	k8s-compact/charts/infra/activemq/Chart.yaml
A	k8s-compact/charts/infra/activemq/templates/service.yaml
A	k8s-compact/charts/infra/activemq/templates/statefulset.yaml
A	k8s-compact/charts/infra/activemq/values.yaml
A	k8s-compact/charts/infra/alloy/Chart.yaml
A	k8s-compact/charts/infra/alloy/templates/configmap.yaml
A	k8s-compact/charts/infra/alloy/templates/deployment.yaml
A	k8s-compact/charts/infra/alloy/templates/pvc.yaml
A	k8s-compact/charts/infra/alloy/templates/rbac.yaml
A	k8s-compact/charts/infra/alloy/values.yaml
A	k8s-compact/charts/infra/grafana/Chart.yaml
A	k8s-compact/charts/infra/grafana/dashboards/esquire-logging.json
A	k8s-compact/charts/infra/grafana/dashboards/esquire-services.json
A	k8s-compact/charts/infra/grafana/dashboards/esquire-topology.json
A	k8s-compact/charts/infra/grafana/icons/activemq.svg
A	k8s-compact/charts/infra/grafana/icons/aukeep.svg
A	k8s-compact/charts/infra/grafana/icons/biztree.svg
A	k8s-compact/charts/infra/grafana/icons/blinkypostern.svg
A	k8s-compact/charts/infra/grafana/icons/enyman.svg
A	k8s-compact/charts/infra/grafana/icons/explorer.svg
A	k8s-compact/charts/infra/grafana/icons/gateward.svg
A	k8s-compact/charts/infra/grafana/icons/gateway.svg
A	k8s-compact/charts/infra/grafana/icons/kcmaster.svg
A	k8s-compact/charts/infra/grafana/icons/keycloak.svg
A	k8s-compact/charts/infra/grafana/icons/keysmith.svg
A	k8s-compact/charts/infra/grafana/icons/mesnie.svg
A	k8s-compact/charts/infra/grafana/icons/pacman.svg
A	k8s-compact/charts/infra/grafana/icons/postgres.svg
A	k8s-compact/charts/infra/grafana/templates/configmap-dashboards.yaml
A	k8s-compact/charts/infra/grafana/templates/configmap-datasource.yaml
A	k8s-compact/charts/infra/grafana/templates/configmap-icons.yaml
A	k8s-compact/charts/infra/grafana/templates/deployment.yaml
A	k8s-compact/charts/infra/grafana/templates/ingress.yaml
A	k8s-compact/charts/infra/grafana/templates/pvc.yaml
A	k8s-compact/charts/infra/grafana/templates/service.yaml
A	k8s-compact/charts/infra/grafana/values.yaml
A	k8s-compact/charts/infra/keycloak/Chart.yaml
A	k8s-compact/charts/infra/keycloak/templates/secret.yaml
A	k8s-compact/charts/infra/keycloak/templates/service.yaml
A	k8s-compact/charts/infra/keycloak/templates/statefulset.yaml
A	k8s-compact/charts/infra/keycloak/values.yaml
A	k8s-compact/charts/infra/loki/Chart.yaml
A	k8s-compact/charts/infra/loki/templates/configmap.yaml
A	k8s-compact/charts/infra/loki/templates/deployment.yaml
A	k8s-compact/charts/infra/loki/templates/pvc.yaml
A	k8s-compact/charts/infra/loki/templates/service.yaml
A	k8s-compact/charts/infra/loki/values.yaml
A	k8s-compact/charts/infra/otel-collector/Chart.yaml
A	k8s-compact/charts/infra/otel-collector/templates/configmap.yaml
A	k8s-compact/charts/infra/otel-collector/templates/deployment.yaml
A	k8s-compact/charts/infra/otel-collector/templates/service.yaml
A	k8s-compact/charts/infra/otel-collector/values.yaml
A	k8s-compact/charts/infra/postgres-exporter/Chart.yaml
A	k8s-compact/charts/infra/postgres-exporter/templates/deployment.yaml
A	k8s-compact/charts/infra/postgres-exporter/templates/service.yaml
A	k8s-compact/charts/infra/postgres-exporter/values.yaml
A	k8s-compact/charts/infra/postgres/Chart.yaml
A	k8s-compact/charts/infra/postgres/templates/secret.yaml
A	k8s-compact/charts/infra/postgres/templates/service.yaml
A	k8s-compact/charts/infra/postgres/templates/statefulset.yaml
A	k8s-compact/charts/infra/postgres/values.yaml
A	k8s-compact/charts/infra/prometheus/Chart.yaml
A	k8s-compact/charts/infra/prometheus/rules.yml
A	k8s-compact/charts/infra/prometheus/templates/configmap.yaml
A	k8s-compact/charts/infra/prometheus/templates/deployment.yaml
A	k8s-compact/charts/infra/prometheus/templates/pvc.yaml
A	k8s-compact/charts/infra/prometheus/templates/rbac.yaml
A	k8s-compact/charts/infra/prometheus/templates/service.yaml
A	k8s-compact/charts/infra/prometheus/values.yaml
A	k8s-compact/charts/infra/redis/Chart.yaml
A	k8s-compact/charts/infra/redis/templates/deployment.yaml
A	k8s-compact/charts/infra/redis/templates/service.yaml
A	k8s-compact/charts/infra/redis/values.yaml
A	k8s-compact/charts/infra/tempo/Chart.yaml
A	k8s-compact/charts/infra/tempo/templates/configmap.yaml
A	k8s-compact/charts/infra/tempo/templates/deployment.yaml
A	k8s-compact/charts/infra/tempo/templates/pvc.yaml
A	k8s-compact/charts/infra/tempo/templates/service.yaml
A	k8s-compact/charts/infra/tempo/values.yaml
A	k8s-compact/cluster/ingress.yaml
A	k8s-compact/k8s-down.bat
A	k8s-compact/k8s-rebuild.bat
A	k8s-compact/k8s-up.bat
A	k8s-compact/metallb-config.yaml
A	k8s-compact/o11y-forward-stop.bat
A	k8s-compact/o11y-forward.bat
A	k8s-compact/o11y-full-on.bat
A	k8s-compact/o11y-log-off.bat
A	k8s-compact/o11y-log-on.bat
A	k8s-compact/o11y-off.bat
A	k8s-compact/o11y-on.bat
A	k8s-compact/o11y-test.bat
A	k8s-compact/o11y-verify.bat
A	k8s-compact/values/activemq.yaml
A	k8s-compact/values/aukeep.yaml
A	k8s-compact/values/backend.yaml
A	k8s-compact/values/blinky-postern.yaml
A	k8s-compact/values/gateward.yaml
A	k8s-compact/values/keycloak.yaml
A	k8s-compact/values/mesnie.yaml
A	k8s-compact/values/paacman.yaml
A	k8s-compact/values/pacman.yaml
A	k8s-compact/values/postgres.yaml
A	k8s-oci-compact/cluster/ingress.yaml
A	k8s-oci-compact/esquire-topology.yml
A	k8s-oci-compact/ghcr-push.bat
A	k8s-oci-compact/grafana/esquire-logging.json
A	k8s-oci-compact/grafana/esquire-services.json
A	k8s-oci-compact/grafana/esquire-topology.json
A	k8s-oci-compact/oke-config-parity.bat
A	k8s-oci-compact/oke-down.bat
A	k8s-oci-compact/oke-grafana-forward.bat
A	k8s-oci-compact/oke-login.bat
A	k8s-oci-compact/oke-o11y-off.bat
A	k8s-oci-compact/oke-o11y-on.bat
A	k8s-oci-compact/oke-o11y-test.bat
A	k8s-oci-compact/oke-o11y-verify.bat
A	k8s-oci-compact/oke-pg-forward.bat
A	k8s-oci-compact/oke-rebuild.bat
A	k8s-oci-compact/oke-up.bat
A	k8s-oci-compact/values/activemq.yaml
A	k8s-oci-compact/values/backend.yaml
A	k8s-oci-compact/values/blinky-postern.yaml
A	k8s-oci-compact/values/gateward.yaml
A	k8s-oci-compact/values/keycloak.yaml
A	k8s-oci-compact/values/mesnie.yaml
A	k8s-oci-compact/values/paacman.yaml
A	k8s-oci-compact/values/pacman.yaml
A	k8s-oci-compact/values/postgres.yaml
A	k8s-oci-compact/values/redis.yaml
A	k8s-oci/README.md
A	k8s-oci/add-oke-security-rules.bat
A	k8s-oci/cluster/create-nodepool-placement.json
A	k8s-oci/cluster/create-nodepool-source.json
A	k8s-oci/cluster/ingress.yaml
A	k8s-oci/cluster/letsencrypt-prod.yaml
A	k8s-oci/cluster/node-labels.bat
A	k8s-oci/cluster/oke-egress-rules.json
A	k8s-oci/cluster/oke-ingress-rules.json
A	k8s-oci/cluster/pod-network-options.json
A	k8s-oci/cluster/service-lb-subnets.json
A	k8s-oci/create-basic-cluster.bat
A	k8s-oci/create-nodepool.bat
A	k8s-oci/esquire-topology.yml
A	k8s-oci/ghcr-push.bat
A	k8s-oci/grafana/esquire-logging.json
A	k8s-oci/grafana/esquire-services.json
A	k8s-oci/grafana/esquire-topology.json
A	k8s-oci/oke-bootstrap.bat
A	k8s-oci/oke-config-parity.bat
A	k8s-oci/oke-down.bat
A	k8s-oci/oke-grafana-forward.bat
A	k8s-oci/oke-login.bat
A	k8s-oci/oke-o11y-off.bat
A	k8s-oci/oke-o11y-on.bat
A	k8s-oci/oke-o11y-test.bat
A	k8s-oci/oke-o11y-verify.bat
A	k8s-oci/oke-pg-forward.bat
A	k8s-oci/oke-rebuild.bat
A	k8s-oci/oke-up.bat
A	k8s-oci/policy-statements.json
A	k8s-oci/publish.bat
A	k8s-oci/values/activemq.yaml
A	k8s-oci/values/backend.yaml
A	k8s-oci/values/biztree.yaml
A	k8s-oci/values/blinky-postern.yaml
A	k8s-oci/values/enyman.yaml
A	k8s-oci/values/gateway.yaml
A	k8s-oci/values/kcmaster.yaml
A	k8s-oci/values/keycloak.yaml
A	k8s-oci/values/keysmith.yaml
A	k8s-oci/values/paacman.yaml
A	k8s-oci/values/pacman.yaml
A	k8s-oci/values/postgres.yaml
A	k8s-oci/values/redis.yaml
A	k8s/addIngressNginx.bat
A	k8s/addMetalLB.bat
A	k8s/charts/esquire-aukeep/Chart.yaml
A	k8s/charts/esquire-aukeep/templates/configmap.yaml
A	k8s/charts/esquire-aukeep/templates/deployment.yaml
A	k8s/charts/esquire-aukeep/templates/secret.yaml
A	k8s/charts/esquire-aukeep/templates/service.yaml
A	k8s/charts/esquire-aukeep/values.yaml
A	k8s/charts/esquire-backend/Chart.yaml
A	k8s/charts/esquire-backend/templates/configmap.yaml
A	k8s/charts/esquire-backend/templates/deployment.yaml
A	k8s/charts/esquire-backend/templates/secret.yaml
A	k8s/charts/esquire-backend/templates/service.yaml
A	k8s/charts/esquire-backend/templates/spa-config.yaml
A	k8s/charts/esquire-backend/values.yaml
A	k8s/charts/esquire-biztree/Chart.yaml
A	k8s/charts/esquire-biztree/templates/configmap.yaml
A	k8s/charts/esquire-biztree/templates/deployment.yaml
A	k8s/charts/esquire-biztree/templates/secret.yaml
A	k8s/charts/esquire-biztree/templates/service.yaml
A	k8s/charts/esquire-biztree/values.yaml
A	k8s/charts/esquire-blinky-postern/Chart.yaml
A	k8s/charts/esquire-blinky-postern/templates/configmap.yaml
A	k8s/charts/esquire-blinky-postern/templates/deployment.yaml
A	k8s/charts/esquire-blinky-postern/templates/ingress.yaml
A	k8s/charts/esquire-blinky-postern/templates/service.yaml
A	k8s/charts/esquire-blinky-postern/values.yaml
A	k8s/charts/esquire-enyman/Chart.yaml
A	k8s/charts/esquire-enyman/templates/configmap.yaml
A	k8s/charts/esquire-enyman/templates/deployment.yaml
A	k8s/charts/esquire-enyman/templates/secret.yaml
A	k8s/charts/esquire-enyman/templates/service.yaml
A	k8s/charts/esquire-enyman/values.schema.json
A	k8s/charts/esquire-enyman/values.yaml
A	k8s/charts/esquire-gateway/Chart.yaml
A	k8s/charts/esquire-gateway/templates/configmap.yaml
A	k8s/charts/esquire-gateway/templates/deployment.yaml
A	k8s/charts/esquire-gateway/templates/service.yaml
A	k8s/charts/esquire-gateway/values.yaml
A	k8s/charts/esquire-kcmaster/Chart.yaml
A	k8s/charts/esquire-kcmaster/templates/configmap.yaml
A	k8s/charts/esquire-kcmaster/templates/deployment.yaml
A	k8s/charts/esquire-kcmaster/templates/secret.yaml
A	k8s/charts/esquire-kcmaster/templates/service.yaml
A	k8s/charts/esquire-kcmaster/values.yaml
A	k8s/charts/esquire-keysmith/Chart.yaml
A	k8s/charts/esquire-keysmith/templates/configmap.yaml
A	k8s/charts/esquire-keysmith/templates/deployment.yaml
A	k8s/charts/esquire-keysmith/templates/secret.yaml
A	k8s/charts/esquire-keysmith/templates/service.yaml
A	k8s/charts/esquire-keysmith/values.yaml
A	k8s/charts/esquire-paacman/Chart.yaml
A	k8s/charts/esquire-paacman/templates/configmap.yaml
A	k8s/charts/esquire-paacman/templates/deployment.yaml
A	k8s/charts/esquire-paacman/templates/secret.yaml
A	k8s/charts/esquire-paacman/templates/service.yaml
A	k8s/charts/esquire-paacman/values.yaml
A	k8s/charts/esquire-pacman/Chart.yaml
A	k8s/charts/esquire-pacman/templates/configmap.yaml
A	k8s/charts/esquire-pacman/templates/deployment.yaml
A	k8s/charts/esquire-pacman/templates/secret.yaml
A	k8s/charts/esquire-pacman/templates/service.yaml
A	k8s/charts/esquire-pacman/values.yaml
A	k8s/charts/esquire-topology/Chart.yaml
A	k8s/charts/esquire-topology/esquire-topology.yml
A	k8s/charts/esquire-topology/templates/configmap.yaml
A	k8s/charts/esquire-topology/values.yaml
A	k8s/charts/infra/activemq/Chart.yaml
A	k8s/charts/infra/activemq/templates/service.yaml
A	k8s/charts/infra/activemq/templates/statefulset.yaml
A	k8s/charts/infra/activemq/values.yaml
A	k8s/charts/infra/alloy/Chart.yaml
A	k8s/charts/infra/alloy/templates/configmap.yaml
A	k8s/charts/infra/alloy/templates/deployment.yaml
A	k8s/charts/infra/alloy/templates/pvc.yaml
A	k8s/charts/infra/alloy/templates/rbac.yaml
A	k8s/charts/infra/alloy/values.yaml
A	k8s/charts/infra/grafana/Chart.yaml
A	k8s/charts/infra/grafana/dashboards/esquire-logging.json
A	k8s/charts/infra/grafana/dashboards/esquire-services.json
A	k8s/charts/infra/grafana/dashboards/esquire-topology.json
A	k8s/charts/infra/grafana/icons/activemq.svg
A	k8s/charts/infra/grafana/icons/aukeep.svg
A	k8s/charts/infra/grafana/icons/biztree.svg
A	k8s/charts/infra/grafana/icons/blinkypostern.svg
A	k8s/charts/infra/grafana/icons/enyman.svg
A	k8s/charts/infra/grafana/icons/explorer.svg
A	k8s/charts/infra/grafana/icons/gateway.svg
A	k8s/charts/infra/grafana/icons/kcmaster.svg
A	k8s/charts/infra/grafana/icons/keycloak.svg
A	k8s/charts/infra/grafana/icons/keysmith.svg
A	k8s/charts/infra/grafana/icons/pacman.svg
A	k8s/charts/infra/grafana/icons/postgres.svg
A	k8s/charts/infra/grafana/templates/configmap-dashboards.yaml
A	k8s/charts/infra/grafana/templates/configmap-datasource.yaml
A	k8s/charts/infra/grafana/templates/configmap-icons.yaml
A	k8s/charts/infra/grafana/templates/deployment.yaml
A	k8s/charts/infra/grafana/templates/ingress.yaml
A	k8s/charts/infra/grafana/templates/pvc.yaml
A	k8s/charts/infra/grafana/templates/service.yaml
A	k8s/charts/infra/grafana/values.yaml
A	k8s/charts/infra/kafka/Chart.yaml
A	k8s/charts/infra/kafka/templates/deployment.yaml
A	k8s/charts/infra/kafka/templates/service.yaml
A	k8s/charts/infra/kafka/values.yaml
A	k8s/charts/infra/keycloak/Chart.yaml
A	k8s/charts/infra/keycloak/templates/secret.yaml
A	k8s/charts/infra/keycloak/templates/service.yaml
A	k8s/charts/infra/keycloak/templates/statefulset.yaml
A	k8s/charts/infra/keycloak/values.yaml
A	k8s/charts/infra/loki/Chart.yaml
A	k8s/charts/infra/loki/templates/configmap.yaml
A	k8s/charts/infra/loki/templates/deployment.yaml
A	k8s/charts/infra/loki/templates/pvc.yaml
A	k8s/charts/infra/loki/templates/service.yaml
A	k8s/charts/infra/loki/values.yaml
A	k8s/charts/infra/otel-collector/Chart.yaml
A	k8s/charts/infra/otel-collector/templates/configmap.yaml
A	k8s/charts/infra/otel-collector/templates/deployment.yaml
A	k8s/charts/infra/otel-collector/templates/service.yaml
A	k8s/charts/infra/otel-collector/values.yaml
A	k8s/charts/infra/postgres-exporter/Chart.yaml
A	k8s/charts/infra/postgres-exporter/templates/deployment.yaml
A	k8s/charts/infra/postgres-exporter/templates/service.yaml
A	k8s/charts/infra/postgres-exporter/values.yaml
A	k8s/charts/infra/postgres/Chart.yaml
A	k8s/charts/infra/postgres/templates/secret.yaml
A	k8s/charts/infra/postgres/templates/service.yaml
A	k8s/charts/infra/postgres/templates/statefulset.yaml
A	k8s/charts/infra/postgres/values.yaml
A	k8s/charts/infra/prometheus/Chart.yaml
A	k8s/charts/infra/prometheus/rules.yml
A	k8s/charts/infra/prometheus/templates/configmap.yaml
A	k8s/charts/infra/prometheus/templates/deployment.yaml
A	k8s/charts/infra/prometheus/templates/pvc.yaml
A	k8s/charts/infra/prometheus/templates/rbac.yaml
A	k8s/charts/infra/prometheus/templates/service.yaml
A	k8s/charts/infra/prometheus/values.yaml
A	k8s/charts/infra/redis/Chart.yaml
A	k8s/charts/infra/redis/templates/deployment.yaml
A	k8s/charts/infra/redis/templates/service.yaml
A	k8s/charts/infra/redis/values.yaml
A	k8s/charts/infra/tempo/Chart.yaml
A	k8s/charts/infra/tempo/templates/configmap.yaml
A	k8s/charts/infra/tempo/templates/deployment.yaml
A	k8s/charts/infra/tempo/templates/pvc.yaml
A	k8s/charts/infra/tempo/templates/service.yaml
A	k8s/charts/infra/tempo/values.yaml
A	k8s/cluster/ingress.yaml
A	k8s/k8s-down.bat
A	k8s/k8s-rebuild.bat
A	k8s/k8s-up.bat
A	k8s/logs/-placeholder-
A	k8s/metallb-config.yaml
A	k8s/o11y-forward-stop.bat
A	k8s/o11y-forward.bat
A	k8s/o11y-full-on.bat
A	k8s/o11y-log-off.bat
A	k8s/o11y-log-on.bat
A	k8s/o11y-off.bat
A	k8s/o11y-on.bat
A	k8s/o11y-test.bat
A	k8s/o11y-verify.bat
A	k8s/values/activemq.yaml
A	k8s/values/aukeep.yaml
A	k8s/values/backend.yaml
A	k8s/values/biztree.yaml
A	k8s/values/blinky-postern.yaml
A	k8s/values/enyman.yaml
A	k8s/values/gateway.yaml
A	k8s/values/kcmaster.yaml
A	k8s/values/keycloak.yaml
A	k8s/values/keysmith.yaml
A	k8s/values/paacman.yaml
A	k8s/values/pacman.yaml
A	k8s/values/postgres.yaml
A	paacMan/Dockerfile
A	paacMan/Dockerfile.lx
A	paacMan/compose.yaml
A	paacMan/docker-compose-build.bat
A	paacMan/pom.xml
A	paacMan/src/main/java/pro/mir0n/esquire/paacMan/PaacManApplication.java
A	paacMan/src/main/java/pro/mir0n/esquire/paacMan/changes.txt
A	paacMan/src/main/java/pro/mir0n/esquire/paacMan/messaging/BizRequestHandler.java
A	paacMan/src/main/resources/application.yml
A	paacMan/src/main/resources/logback-spring.xml
A	paacMan/src/test/java/pro/mir0n/esquire/paacMan/messaging/BizRequestHandlerTest.java
A	paacMan/src/test/resources/logback-test.xml
A	pacMan.lib/src/main/resources/META-INF/domain/aukeep.yml
A	pacMan.lib/src/main/resources/META-INF/domain/biztree.yml
A	pacMan.lib/src/main/resources/META-INF/domain/enyman.yml
A	pacMan.lib/src/main/resources/META-INF/domain/esq-entity-dictionaries.xml
A	pacMan.lib/src/main/resources/META-INF/domain/esq-object-kinds.xml
A	pacMan.lib/src/main/resources/META-INF/domain/gateward.yml
A	pacMan.lib/src/main/resources/META-INF/domain/gateway.yml
A	pacMan.lib/src/main/resources/META-INF/domain/mesnie.yml
A	pacMan/Dockerfile
A	pacMan/Dockerfile.lx
A	pacMan/compose.yaml
A	pacMan/docker-compose-build.bat
A	pacMan/pom.xml
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/PacManApplication.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/AcctOperation.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/IAcctTransactionProcessor.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/dto/AcctTransactionSingle.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/jpa/EsqAcctTransactionJpa.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/jpa/EsqAcctTransactionRepository.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorSingle.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorTransfer.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionService.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/audit/AuditConfig.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/changes.txt
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/controller/PacManController.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/jpa/EsqAcctRepository.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/messaging/EntityBusAdapter.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/BizValidatorFactory.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/IPacManService.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/PacManCommands.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/impl/PacManService.java
A	pacMan/src/main/resources/META-INF/oracle-acct-transaction.xml
A	pacMan/src/main/resources/META-INF/oracle-acct.xml
A	pacMan/src/main/resources/META-INF/postgres-acct-transaction.xml
A	pacMan/src/main/resources/META-INF/postgres-acct.xml
A	pacMan/src/main/resources/application.yml
A	pacMan/src/main/resources/logback-spring.xml
A	pacMan/src/test/java/pro/mir0n/esquire/pacMan/MappingXmlWellFormedTest.java
A	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/jpa/AcctTransactionSqlTest.java
A	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorTransferTest.java
A	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionServiceTest.java
A	pacMan/src/test/java/pro/mir0n/esquire/pacMan/controller/PacManControllerTest.java
A	pacMan/src/test/java/pro/mir0n/esquire/pacMan/service/PacManServiceTest.java
A	pacMan/src/test/resources/logback-test.xml
M	pom.xml
A	test/JaCoCo/framed.html
A	test/audit-smoke/README.md
A	test/audit-smoke/run.sh
A	test/config-parity/config-parity.py
A	test/freshness-guard/run.sh
A	test/health-smoke/README.md
A	test/health-smoke/run.sh
A	test/o11y/fleet-compact-k8s.bat
A	test/o11y/fleet-compact.bat
A	test/o11y/fleet-supercompact-k8s.bat
A	test/o11y/o11y-aspects.py
A	test/o11y/o11y-drive.py
A	test/o11y/o11y-inventory.py
A	test/o11y/o11y-verify.py
 706 files changed, 125295 insertions(+), 2 deletions(-)
```

---

## Files Modified

```
A	.github/scripts/ci.sh
A	.github/scripts/deploy-compose.cmd
A	.github/scripts/deploy-local.cmd
A	.github/scripts/deploy-oke.sh
A	.github/scripts/oke-build-push.sh
A	.github/scripts/pull-base-images.cmd
A	.github/workflows-off/ci.yml
A	.github/workflows-off/deploy-local.yml
A	.github/workflows-off/deploy-oke.yml
A	.github/workflows/ci.yml
A	.github/workflows/deploy-local.yml
A	.github/workflows/deploy-oke.yml
M	README.md
A	blinky/blinky-money-docker.bat
A	blinky/blinky-money-k8s-tls.bat
A	blinky/blinky-money-k8s.bat
A	blinky/blinky-money-oke.bat
A	blinky/blinky-money.bat
A	blinky/pom.xml
A	blinky/src/main/java/pro/mir0n/esquire/blinky/Blinky.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyCertificate.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyClient.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyException.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyFrames.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyLines.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyRefusedException.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkySignIn.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/IBlinkyClient.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/changes.txt
A	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyAnswer.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyClosed.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyCommand.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyCertificateTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyCliTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyClientTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyFramesTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyLinesTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkySignInTest.java
A	blinkyPostern/Dockerfile
A	blinkyPostern/compose.yaml
A	blinkyPostern/k8s-tls.bat
A	blinkyPostern/pom.xml
A	blinkyPostern/postern-certs.bat
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternApplication.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternConfig.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/changes.txt
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/dto/SocketCommand.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/dto/TokenRenewal.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/BadFrameException.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFrames.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternMeters.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSession.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignIn.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInCheck.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInFilter.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandler.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketService.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/SignInRefusedException.java
A	blinkyPostern/src/main/resources/application.yml
A	blinkyPostern/src/main/resources/logback-spring.xml
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFramesTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternMetersTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSessionTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInFilterTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandlerTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketServiceTest.java
A	build-with-JaCoCo.bat
A	build.all.bat
A	compose-compact/compose-rebuild.bat
A	compose-compact/compose.postern-tls.yaml
A	compose-compact/compose.yaml
A	compose-compact/docker-compose-down.bat
A	compose-compact/docker-compose-start.bat
A	compose-compact/docker-compose-stop.bat
A	compose-compact/docker-compose-up.bat
A	compose-compact/logs/-placeholder-
A	compose-compact/o11y-log-off.bat
A	compose-compact/o11y-log-on.bat
A	compose-compact/o11y-off.bat
A	compose-compact/o11y-on.bat
A	compose-compact/o11y-test.bat
A	compose-compact/o11y-verify.bat
A	compose-compact/o11y/alloy-config.alloy
A	compose-compact/o11y/grafana/gen-dashboard.py
A	compose-compact/o11y/grafana/gen-datasources.py
A	compose-compact/o11y/grafana/gen-topology.py
A	compose-compact/o11y/grafana/icons/activemq.svg
A	compose-compact/o11y/grafana/icons/aukeep.svg
A	compose-compact/o11y/grafana/icons/biztree.svg
A	compose-compact/o11y/grafana/icons/blinkypostern.svg
A	compose-compact/o11y/grafana/icons/enyman.svg
A	compose-compact/o11y/grafana/icons/explorer.svg
A	compose-compact/o11y/grafana/icons/gateward.svg
A	compose-compact/o11y/grafana/icons/gateway.svg
A	compose-compact/o11y/grafana/icons/kcmaster.svg
A	compose-compact/o11y/grafana/icons/keycloak.svg
A	compose-compact/o11y/grafana/icons/keysmith.svg
A	compose-compact/o11y/grafana/icons/mesnie.svg
A	compose-compact/o11y/grafana/icons/pacman.svg
A	compose-compact/o11y/grafana/icons/postgres.svg
A	compose-compact/o11y/grafana/provisioning/dashboards/dashboards.yaml
A	compose-compact/o11y/grafana/provisioning/dashboards/esquire-logging.json
A	compose-compact/o11y/grafana/provisioning/dashboards/esquire-services.json
A	compose-compact/o11y/grafana/provisioning/dashboards/esquire-topology.json
A	compose-compact/o11y/grafana/provisioning/datasources/loki.yaml
A	compose-compact/o11y/grafana/provisioning/datasources/prometheus.yaml
A	compose-compact/o11y/grafana/provisioning/datasources/tempo.yaml
A	compose-compact/o11y/loki-config.yaml
A	compose-compact/o11y/otel-collector-config.yaml
A	compose-compact/o11y/prometheus.yml
A	compose-compact/o11y/rules.yml
A	compose-compact/o11y/tempo-config.yaml
A	compose-compact/topology/esquire-topology.yml
A	compose/compose-rebuild.bat
A	compose/compose.ha-smoke.yaml
A	compose/compose.oracle.yaml
A	compose/compose.postern-tls.yaml
A	compose/compose.yaml
A	compose/data/activemq/-placeholder-
A	compose/data/keycloak/-placeholder-
A	compose/docker-compose-down.bat
A	compose/docker-compose-up.bat
A	compose/kafka-connect/redis-audit-sink.json
A	compose/logs/-placeholder-
A	compose/o11y-log-off.bat
A	compose/o11y-log-on.bat
A	compose/o11y-off.bat
A	compose/o11y-on.bat
A	compose/o11y-test.bat
A	compose/o11y-verify.bat
A	compose/o11y/alloy-config.alloy
A	compose/o11y/grafana/gen-dashboard.py
A	compose/o11y/grafana/gen-datasources.py
A	compose/o11y/grafana/gen-topology.py
A	compose/o11y/grafana/icons/activemq.svg
A	compose/o11y/grafana/icons/aukeep.svg
A	compose/o11y/grafana/icons/biztree.svg
A	compose/o11y/grafana/icons/blinkypostern.svg
A	compose/o11y/grafana/icons/enyman.svg
A	compose/o11y/grafana/icons/explorer.svg
A	compose/o11y/grafana/icons/gateway.svg
A	compose/o11y/grafana/icons/kcmaster.svg
A	compose/o11y/grafana/icons/keycloak.svg
A	compose/o11y/grafana/icons/keysmith.svg
A	compose/o11y/grafana/icons/pacman.svg
A	compose/o11y/grafana/icons/postgres.svg
A	compose/o11y/grafana/provisioning/dashboards/dashboards.yaml
A	compose/o11y/grafana/provisioning/dashboards/esquire-logging.json
A	compose/o11y/grafana/provisioning/dashboards/esquire-services.json
A	compose/o11y/grafana/provisioning/dashboards/esquire-topology.json
A	compose/o11y/grafana/provisioning/datasources/loki.yaml
A	compose/o11y/grafana/provisioning/datasources/prometheus.yaml
A	compose/o11y/grafana/provisioning/datasources/tempo.yaml
A	compose/o11y/loki-config.yaml
A	compose/o11y/otel-collector-config.yaml
A	compose/o11y/prometheus.yml
A	compose/o11y/rules.yml
A	compose/o11y/tempo-config.yaml
A	compose/topology/esquire-topology.yml
M	doc/release_notes.txt
A	hauberk/README.md
A	hauberk/changes.txt
A	hauberk/hauberk-compact.properties
A	hauberk/hauberk-k8s-compact.properties
A	hauberk/hauberk-k8s.properties
A	hauberk/hauberk-oke.properties
A	hauberk/hauberk.cmd
A	hauberk/hauberk.properties
A	hauberk/k8s-smoke.bat
A	hauberk/oke-perf-matrix.bat
A	hauberk/oke-perf-matrix.ps1
A	hauberk/perf-matrix-report.py
A	hauberk/perf-matrix.bat
A	hauberk/perf-matrix.ps1
A	hauberk/perf-pairs.ps1
A	hauberk/pom.xml
A	hauberk/smoke-5.bat
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CleanupKcOrphans.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CleanupOfficeByName.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CloseAccount.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CompareTrees.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ConnectUser.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CreateAccount.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CreateOffice.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CreateSubOffice.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CreateUser.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/DeleteEntity.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/Deposit.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/DisconnectUser.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/EnsureOffice.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ForceSweep.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/KcAdminAuth.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/LoginViaBff.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/LookupAccessProfile.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/LookupOfficeIdByName.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/MoveEntity.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/PickRandomFromPool.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/PoolFetchAccounts.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/PoolFetchUsers.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadAccounts.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadAcctDetail.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadCacheRoot.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadCacheUser.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadTreeRoot.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadTreeUser.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadUserDetail.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadUserDetails.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadUsers.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketDeposit.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketFrames.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketOpen.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketRenew.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketTransfer.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketWithdrawal.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/Transfer.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/UpdateUserAddress.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/WaitBizTreeDown.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/WaitCacheReady.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/Withdrawal.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/cli/EsqHauberkCli.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/cli/EsqRunCommand.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/cli/KcReconcileCommand.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/config/EntityKinds.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/config/EsqHauberkConfig.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/reconcile/KcRecover.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/AEsqSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/CleanHouseSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/CompareTreesSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/CreateLoadSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/EntitySmokeSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/HaTimeoutSmokeSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/KcCleanupSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/KcIntegrationSmokeSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/LoadScenarios.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/MessageLossSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/MessageLossTerminateSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/MoveLoadSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/MoveSmokeSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/PrepareForAnythingSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/RaceCacheLoadSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/RaceMoveCreateSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/ReadLoadSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/ResidueCleanupSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/SmokeSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/SocketTxLoadSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/SuperLoadSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/TxLoadSimulation.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/UpdateLoadSimulation.java
A	hauberk/src/main/resources/logback.xml
A	hauberk/src/test/java/pro/mir0n/esquire/hauberk/simulations/SimulationCatalogContractTest.java
A	k8s-compact/addIngressNginx.bat
A	k8s-compact/addMetalLB.bat
A	k8s-compact/charts/esquire-aukeep/Chart.yaml
A	k8s-compact/charts/esquire-aukeep/templates/configmap.yaml
A	k8s-compact/charts/esquire-aukeep/templates/deployment.yaml
A	k8s-compact/charts/esquire-aukeep/templates/secret.yaml
A	k8s-compact/charts/esquire-aukeep/templates/service.yaml
A	k8s-compact/charts/esquire-aukeep/values.yaml
A	k8s-compact/charts/esquire-backend/Chart.yaml
A	k8s-compact/charts/esquire-backend/templates/configmap.yaml
A	k8s-compact/charts/esquire-backend/templates/deployment.yaml
A	k8s-compact/charts/esquire-backend/templates/secret.yaml
A	k8s-compact/charts/esquire-backend/templates/service.yaml
A	k8s-compact/charts/esquire-backend/templates/spa-config.yaml
A	k8s-compact/charts/esquire-backend/values.yaml
A	k8s-compact/charts/esquire-blinky-postern/Chart.yaml
A	k8s-compact/charts/esquire-blinky-postern/templates/configmap.yaml
A	k8s-compact/charts/esquire-blinky-postern/templates/deployment.yaml
A	k8s-compact/charts/esquire-blinky-postern/templates/ingress.yaml
A	k8s-compact/charts/esquire-blinky-postern/templates/service.yaml
A	k8s-compact/charts/esquire-blinky-postern/values.yaml
A	k8s-compact/charts/esquire-gateward/Chart.yaml
A	k8s-compact/charts/esquire-gateward/templates/configmap.yaml
A	k8s-compact/charts/esquire-gateward/templates/deployment.yaml
A	k8s-compact/charts/esquire-gateward/templates/secret.yaml
A	k8s-compact/charts/esquire-gateward/templates/service.yaml
A	k8s-compact/charts/esquire-gateward/values.yaml
A	k8s-compact/charts/esquire-mesnie/Chart.yaml
A	k8s-compact/charts/esquire-mesnie/templates/configmap.yaml
A	k8s-compact/charts/esquire-mesnie/templates/deployment.yaml
A	k8s-compact/charts/esquire-mesnie/templates/secret.yaml
A	k8s-compact/charts/esquire-mesnie/templates/service.yaml
A	k8s-compact/charts/esquire-mesnie/values.schema.json
A	k8s-compact/charts/esquire-mesnie/values.yaml
A	k8s-compact/charts/esquire-paacman/Chart.yaml
A	k8s-compact/charts/esquire-paacman/templates/configmap.yaml
A	k8s-compact/charts/esquire-paacman/templates/deployment.yaml
A	k8s-compact/charts/esquire-paacman/templates/secret.yaml
A	k8s-compact/charts/esquire-paacman/templates/service.yaml
A	k8s-compact/charts/esquire-paacman/values.yaml
A	k8s-compact/charts/esquire-pacman/Chart.yaml
A	k8s-compact/charts/esquire-pacman/templates/configmap.yaml
A	k8s-compact/charts/esquire-pacman/templates/deployment.yaml
A	k8s-compact/charts/esquire-pacman/templates/secret.yaml
A	k8s-compact/charts/esquire-pacman/templates/service.yaml
A	k8s-compact/charts/esquire-pacman/values.yaml
A	k8s-compact/charts/esquire-topology/Chart.yaml
A	k8s-compact/charts/esquire-topology/esquire-topology.yml
A	k8s-compact/charts/esquire-topology/templates/configmap.yaml
A	k8s-compact/charts/esquire-topology/values.yaml
A	k8s-compact/charts/infra/activemq/Chart.yaml
A	k8s-compact/charts/infra/activemq/templates/service.yaml
A	k8s-compact/charts/infra/activemq/templates/statefulset.yaml
A	k8s-compact/charts/infra/activemq/values.yaml
A	k8s-compact/charts/infra/alloy/Chart.yaml
A	k8s-compact/charts/infra/alloy/templates/configmap.yaml
A	k8s-compact/charts/infra/alloy/templates/deployment.yaml
A	k8s-compact/charts/infra/alloy/templates/pvc.yaml
A	k8s-compact/charts/infra/alloy/templates/rbac.yaml
A	k8s-compact/charts/infra/alloy/values.yaml
A	k8s-compact/charts/infra/grafana/Chart.yaml
A	k8s-compact/charts/infra/grafana/dashboards/esquire-logging.json
A	k8s-compact/charts/infra/grafana/dashboards/esquire-services.json
A	k8s-compact/charts/infra/grafana/dashboards/esquire-topology.json
A	k8s-compact/charts/infra/grafana/icons/activemq.svg
A	k8s-compact/charts/infra/grafana/icons/aukeep.svg
A	k8s-compact/charts/infra/grafana/icons/biztree.svg
A	k8s-compact/charts/infra/grafana/icons/blinkypostern.svg
A	k8s-compact/charts/infra/grafana/icons/enyman.svg
A	k8s-compact/charts/infra/grafana/icons/explorer.svg
A	k8s-compact/charts/infra/grafana/icons/gateward.svg
A	k8s-compact/charts/infra/grafana/icons/gateway.svg
A	k8s-compact/charts/infra/grafana/icons/kcmaster.svg
A	k8s-compact/charts/infra/grafana/icons/keycloak.svg
A	k8s-compact/charts/infra/grafana/icons/keysmith.svg
A	k8s-compact/charts/infra/grafana/icons/mesnie.svg
A	k8s-compact/charts/infra/grafana/icons/pacman.svg
A	k8s-compact/charts/infra/grafana/icons/postgres.svg
A	k8s-compact/charts/infra/grafana/templates/configmap-dashboards.yaml
A	k8s-compact/charts/infra/grafana/templates/configmap-datasource.yaml
A	k8s-compact/charts/infra/grafana/templates/configmap-icons.yaml
A	k8s-compact/charts/infra/grafana/templates/deployment.yaml
A	k8s-compact/charts/infra/grafana/templates/ingress.yaml
A	k8s-compact/charts/infra/grafana/templates/pvc.yaml
A	k8s-compact/charts/infra/grafana/templates/service.yaml
A	k8s-compact/charts/infra/grafana/values.yaml
A	k8s-compact/charts/infra/keycloak/Chart.yaml
A	k8s-compact/charts/infra/keycloak/templates/secret.yaml
A	k8s-compact/charts/infra/keycloak/templates/service.yaml
A	k8s-compact/charts/infra/keycloak/templates/statefulset.yaml
A	k8s-compact/charts/infra/keycloak/values.yaml
A	k8s-compact/charts/infra/loki/Chart.yaml
A	k8s-compact/charts/infra/loki/templates/configmap.yaml
A	k8s-compact/charts/infra/loki/templates/deployment.yaml
A	k8s-compact/charts/infra/loki/templates/pvc.yaml
A	k8s-compact/charts/infra/loki/templates/service.yaml
A	k8s-compact/charts/infra/loki/values.yaml
A	k8s-compact/charts/infra/otel-collector/Chart.yaml
A	k8s-compact/charts/infra/otel-collector/templates/configmap.yaml
A	k8s-compact/charts/infra/otel-collector/templates/deployment.yaml
A	k8s-compact/charts/infra/otel-collector/templates/service.yaml
A	k8s-compact/charts/infra/otel-collector/values.yaml
A	k8s-compact/charts/infra/postgres-exporter/Chart.yaml
A	k8s-compact/charts/infra/postgres-exporter/templates/deployment.yaml
A	k8s-compact/charts/infra/postgres-exporter/templates/service.yaml
A	k8s-compact/charts/infra/postgres-exporter/values.yaml
A	k8s-compact/charts/infra/postgres/Chart.yaml
A	k8s-compact/charts/infra/postgres/templates/secret.yaml
A	k8s-compact/charts/infra/postgres/templates/service.yaml
A	k8s-compact/charts/infra/postgres/templates/statefulset.yaml
A	k8s-compact/charts/infra/postgres/values.yaml
A	k8s-compact/charts/infra/prometheus/Chart.yaml
A	k8s-compact/charts/infra/prometheus/rules.yml
A	k8s-compact/charts/infra/prometheus/templates/configmap.yaml
A	k8s-compact/charts/infra/prometheus/templates/deployment.yaml
A	k8s-compact/charts/infra/prometheus/templates/pvc.yaml
A	k8s-compact/charts/infra/prometheus/templates/rbac.yaml
A	k8s-compact/charts/infra/prometheus/templates/service.yaml
A	k8s-compact/charts/infra/prometheus/values.yaml
A	k8s-compact/charts/infra/redis/Chart.yaml
A	k8s-compact/charts/infra/redis/templates/deployment.yaml
A	k8s-compact/charts/infra/redis/templates/service.yaml
A	k8s-compact/charts/infra/redis/values.yaml
A	k8s-compact/charts/infra/tempo/Chart.yaml
A	k8s-compact/charts/infra/tempo/templates/configmap.yaml
A	k8s-compact/charts/infra/tempo/templates/deployment.yaml
A	k8s-compact/charts/infra/tempo/templates/pvc.yaml
A	k8s-compact/charts/infra/tempo/templates/service.yaml
A	k8s-compact/charts/infra/tempo/values.yaml
A	k8s-compact/cluster/ingress.yaml
A	k8s-compact/k8s-down.bat
A	k8s-compact/k8s-rebuild.bat
A	k8s-compact/k8s-up.bat
A	k8s-compact/metallb-config.yaml
A	k8s-compact/o11y-forward-stop.bat
A	k8s-compact/o11y-forward.bat
A	k8s-compact/o11y-full-on.bat
A	k8s-compact/o11y-log-off.bat
A	k8s-compact/o11y-log-on.bat
A	k8s-compact/o11y-off.bat
A	k8s-compact/o11y-on.bat
A	k8s-compact/o11y-test.bat
A	k8s-compact/o11y-verify.bat
A	k8s-compact/values/activemq.yaml
A	k8s-compact/values/aukeep.yaml
A	k8s-compact/values/backend.yaml
A	k8s-compact/values/blinky-postern.yaml
A	k8s-compact/values/gateward.yaml
A	k8s-compact/values/keycloak.yaml
A	k8s-compact/values/mesnie.yaml
A	k8s-compact/values/paacman.yaml
A	k8s-compact/values/pacman.yaml
A	k8s-compact/values/postgres.yaml
A	k8s-oci-compact/cluster/ingress.yaml
A	k8s-oci-compact/esquire-topology.yml
A	k8s-oci-compact/ghcr-push.bat
A	k8s-oci-compact/grafana/esquire-logging.json
A	k8s-oci-compact/grafana/esquire-services.json
A	k8s-oci-compact/grafana/esquire-topology.json
A	k8s-oci-compact/oke-config-parity.bat
A	k8s-oci-compact/oke-down.bat
A	k8s-oci-compact/oke-grafana-forward.bat
A	k8s-oci-compact/oke-login.bat
A	k8s-oci-compact/oke-o11y-off.bat
A	k8s-oci-compact/oke-o11y-on.bat
A	k8s-oci-compact/oke-o11y-test.bat
A	k8s-oci-compact/oke-o11y-verify.bat
A	k8s-oci-compact/oke-pg-forward.bat
A	k8s-oci-compact/oke-rebuild.bat
A	k8s-oci-compact/oke-up.bat
A	k8s-oci-compact/values/activemq.yaml
A	k8s-oci-compact/values/backend.yaml
A	k8s-oci-compact/values/blinky-postern.yaml
A	k8s-oci-compact/values/gateward.yaml
A	k8s-oci-compact/values/keycloak.yaml
A	k8s-oci-compact/values/mesnie.yaml
A	k8s-oci-compact/values/paacman.yaml
A	k8s-oci-compact/values/pacman.yaml
A	k8s-oci-compact/values/postgres.yaml
A	k8s-oci-compact/values/redis.yaml
A	k8s-oci/README.md
A	k8s-oci/add-oke-security-rules.bat
A	k8s-oci/cluster/create-nodepool-placement.json
A	k8s-oci/cluster/create-nodepool-source.json
A	k8s-oci/cluster/ingress.yaml
A	k8s-oci/cluster/letsencrypt-prod.yaml
A	k8s-oci/cluster/node-labels.bat
A	k8s-oci/cluster/oke-egress-rules.json
A	k8s-oci/cluster/oke-ingress-rules.json
A	k8s-oci/cluster/pod-network-options.json
A	k8s-oci/cluster/service-lb-subnets.json
A	k8s-oci/create-basic-cluster.bat
A	k8s-oci/create-nodepool.bat
A	k8s-oci/esquire-topology.yml
A	k8s-oci/ghcr-push.bat
A	k8s-oci/grafana/esquire-logging.json
A	k8s-oci/grafana/esquire-services.json
A	k8s-oci/grafana/esquire-topology.json
A	k8s-oci/oke-bootstrap.bat
A	k8s-oci/oke-config-parity.bat
A	k8s-oci/oke-down.bat
A	k8s-oci/oke-grafana-forward.bat
A	k8s-oci/oke-login.bat
A	k8s-oci/oke-o11y-off.bat
A	k8s-oci/oke-o11y-on.bat
A	k8s-oci/oke-o11y-test.bat
A	k8s-oci/oke-o11y-verify.bat
A	k8s-oci/oke-pg-forward.bat
A	k8s-oci/oke-rebuild.bat
A	k8s-oci/oke-up.bat
A	k8s-oci/policy-statements.json
A	k8s-oci/publish.bat
A	k8s-oci/values/activemq.yaml
A	k8s-oci/values/backend.yaml
A	k8s-oci/values/biztree.yaml
A	k8s-oci/values/blinky-postern.yaml
A	k8s-oci/values/enyman.yaml
A	k8s-oci/values/gateway.yaml
A	k8s-oci/values/kcmaster.yaml
A	k8s-oci/values/keycloak.yaml
A	k8s-oci/values/keysmith.yaml
A	k8s-oci/values/paacman.yaml
A	k8s-oci/values/pacman.yaml
A	k8s-oci/values/postgres.yaml
A	k8s-oci/values/redis.yaml
A	k8s/addIngressNginx.bat
A	k8s/addMetalLB.bat
A	k8s/charts/esquire-aukeep/Chart.yaml
A	k8s/charts/esquire-aukeep/templates/configmap.yaml
A	k8s/charts/esquire-aukeep/templates/deployment.yaml
A	k8s/charts/esquire-aukeep/templates/secret.yaml
A	k8s/charts/esquire-aukeep/templates/service.yaml
A	k8s/charts/esquire-aukeep/values.yaml
A	k8s/charts/esquire-backend/Chart.yaml
A	k8s/charts/esquire-backend/templates/configmap.yaml
A	k8s/charts/esquire-backend/templates/deployment.yaml
A	k8s/charts/esquire-backend/templates/secret.yaml
A	k8s/charts/esquire-backend/templates/service.yaml
A	k8s/charts/esquire-backend/templates/spa-config.yaml
A	k8s/charts/esquire-backend/values.yaml
A	k8s/charts/esquire-biztree/Chart.yaml
A	k8s/charts/esquire-biztree/templates/configmap.yaml
A	k8s/charts/esquire-biztree/templates/deployment.yaml
A	k8s/charts/esquire-biztree/templates/secret.yaml
A	k8s/charts/esquire-biztree/templates/service.yaml
A	k8s/charts/esquire-biztree/values.yaml
A	k8s/charts/esquire-blinky-postern/Chart.yaml
A	k8s/charts/esquire-blinky-postern/templates/configmap.yaml
A	k8s/charts/esquire-blinky-postern/templates/deployment.yaml
A	k8s/charts/esquire-blinky-postern/templates/ingress.yaml
A	k8s/charts/esquire-blinky-postern/templates/service.yaml
A	k8s/charts/esquire-blinky-postern/values.yaml
A	k8s/charts/esquire-enyman/Chart.yaml
A	k8s/charts/esquire-enyman/templates/configmap.yaml
A	k8s/charts/esquire-enyman/templates/deployment.yaml
A	k8s/charts/esquire-enyman/templates/secret.yaml
A	k8s/charts/esquire-enyman/templates/service.yaml
A	k8s/charts/esquire-enyman/values.schema.json
A	k8s/charts/esquire-enyman/values.yaml
A	k8s/charts/esquire-gateway/Chart.yaml
A	k8s/charts/esquire-gateway/templates/configmap.yaml
A	k8s/charts/esquire-gateway/templates/deployment.yaml
A	k8s/charts/esquire-gateway/templates/service.yaml
A	k8s/charts/esquire-gateway/values.yaml
A	k8s/charts/esquire-kcmaster/Chart.yaml
A	k8s/charts/esquire-kcmaster/templates/configmap.yaml
A	k8s/charts/esquire-kcmaster/templates/deployment.yaml
A	k8s/charts/esquire-kcmaster/templates/secret.yaml
A	k8s/charts/esquire-kcmaster/templates/service.yaml
A	k8s/charts/esquire-kcmaster/values.yaml
A	k8s/charts/esquire-keysmith/Chart.yaml
A	k8s/charts/esquire-keysmith/templates/configmap.yaml
A	k8s/charts/esquire-keysmith/templates/deployment.yaml
A	k8s/charts/esquire-keysmith/templates/secret.yaml
A	k8s/charts/esquire-keysmith/templates/service.yaml
A	k8s/charts/esquire-keysmith/values.yaml
A	k8s/charts/esquire-paacman/Chart.yaml
A	k8s/charts/esquire-paacman/templates/configmap.yaml
A	k8s/charts/esquire-paacman/templates/deployment.yaml
A	k8s/charts/esquire-paacman/templates/secret.yaml
A	k8s/charts/esquire-paacman/templates/service.yaml
A	k8s/charts/esquire-paacman/values.yaml
A	k8s/charts/esquire-pacman/Chart.yaml
A	k8s/charts/esquire-pacman/templates/configmap.yaml
A	k8s/charts/esquire-pacman/templates/deployment.yaml
A	k8s/charts/esquire-pacman/templates/secret.yaml
A	k8s/charts/esquire-pacman/templates/service.yaml
A	k8s/charts/esquire-pacman/values.yaml
A	k8s/charts/esquire-topology/Chart.yaml
A	k8s/charts/esquire-topology/esquire-topology.yml
A	k8s/charts/esquire-topology/templates/configmap.yaml
A	k8s/charts/esquire-topology/values.yaml
A	k8s/charts/infra/activemq/Chart.yaml
A	k8s/charts/infra/activemq/templates/service.yaml
A	k8s/charts/infra/activemq/templates/statefulset.yaml
A	k8s/charts/infra/activemq/values.yaml
A	k8s/charts/infra/alloy/Chart.yaml
A	k8s/charts/infra/alloy/templates/configmap.yaml
A	k8s/charts/infra/alloy/templates/deployment.yaml
A	k8s/charts/infra/alloy/templates/pvc.yaml
A	k8s/charts/infra/alloy/templates/rbac.yaml
A	k8s/charts/infra/alloy/values.yaml
A	k8s/charts/infra/grafana/Chart.yaml
A	k8s/charts/infra/grafana/dashboards/esquire-logging.json
A	k8s/charts/infra/grafana/dashboards/esquire-services.json
A	k8s/charts/infra/grafana/dashboards/esquire-topology.json
A	k8s/charts/infra/grafana/icons/activemq.svg
A	k8s/charts/infra/grafana/icons/aukeep.svg
A	k8s/charts/infra/grafana/icons/biztree.svg
A	k8s/charts/infra/grafana/icons/blinkypostern.svg
A	k8s/charts/infra/grafana/icons/enyman.svg
A	k8s/charts/infra/grafana/icons/explorer.svg
A	k8s/charts/infra/grafana/icons/gateway.svg
A	k8s/charts/infra/grafana/icons/kcmaster.svg
A	k8s/charts/infra/grafana/icons/keycloak.svg
A	k8s/charts/infra/grafana/icons/keysmith.svg
A	k8s/charts/infra/grafana/icons/pacman.svg
A	k8s/charts/infra/grafana/icons/postgres.svg
A	k8s/charts/infra/grafana/templates/configmap-dashboards.yaml
A	k8s/charts/infra/grafana/templates/configmap-datasource.yaml
A	k8s/charts/infra/grafana/templates/configmap-icons.yaml
A	k8s/charts/infra/grafana/templates/deployment.yaml
A	k8s/charts/infra/grafana/templates/ingress.yaml
A	k8s/charts/infra/grafana/templates/pvc.yaml
A	k8s/charts/infra/grafana/templates/service.yaml
A	k8s/charts/infra/grafana/values.yaml
A	k8s/charts/infra/kafka/Chart.yaml
A	k8s/charts/infra/kafka/templates/deployment.yaml
A	k8s/charts/infra/kafka/templates/service.yaml
A	k8s/charts/infra/kafka/values.yaml
A	k8s/charts/infra/keycloak/Chart.yaml
A	k8s/charts/infra/keycloak/templates/secret.yaml
A	k8s/charts/infra/keycloak/templates/service.yaml
A	k8s/charts/infra/keycloak/templates/statefulset.yaml
A	k8s/charts/infra/keycloak/values.yaml
A	k8s/charts/infra/loki/Chart.yaml
A	k8s/charts/infra/loki/templates/configmap.yaml
A	k8s/charts/infra/loki/templates/deployment.yaml
A	k8s/charts/infra/loki/templates/pvc.yaml
A	k8s/charts/infra/loki/templates/service.yaml
A	k8s/charts/infra/loki/values.yaml
A	k8s/charts/infra/otel-collector/Chart.yaml
A	k8s/charts/infra/otel-collector/templates/configmap.yaml
A	k8s/charts/infra/otel-collector/templates/deployment.yaml
A	k8s/charts/infra/otel-collector/templates/service.yaml
A	k8s/charts/infra/otel-collector/values.yaml
A	k8s/charts/infra/postgres-exporter/Chart.yaml
A	k8s/charts/infra/postgres-exporter/templates/deployment.yaml
A	k8s/charts/infra/postgres-exporter/templates/service.yaml
A	k8s/charts/infra/postgres-exporter/values.yaml
A	k8s/charts/infra/postgres/Chart.yaml
A	k8s/charts/infra/postgres/templates/secret.yaml
A	k8s/charts/infra/postgres/templates/service.yaml
A	k8s/charts/infra/postgres/templates/statefulset.yaml
A	k8s/charts/infra/postgres/values.yaml
A	k8s/charts/infra/prometheus/Chart.yaml
A	k8s/charts/infra/prometheus/rules.yml
A	k8s/charts/infra/prometheus/templates/configmap.yaml
A	k8s/charts/infra/prometheus/templates/deployment.yaml
A	k8s/charts/infra/prometheus/templates/pvc.yaml
A	k8s/charts/infra/prometheus/templates/rbac.yaml
A	k8s/charts/infra/prometheus/templates/service.yaml
A	k8s/charts/infra/prometheus/values.yaml
A	k8s/charts/infra/redis/Chart.yaml
A	k8s/charts/infra/redis/templates/deployment.yaml
A	k8s/charts/infra/redis/templates/service.yaml
A	k8s/charts/infra/redis/values.yaml
A	k8s/charts/infra/tempo/Chart.yaml
A	k8s/charts/infra/tempo/templates/configmap.yaml
A	k8s/charts/infra/tempo/templates/deployment.yaml
A	k8s/charts/infra/tempo/templates/pvc.yaml
A	k8s/charts/infra/tempo/templates/service.yaml
A	k8s/charts/infra/tempo/values.yaml
A	k8s/cluster/ingress.yaml
A	k8s/k8s-down.bat
A	k8s/k8s-rebuild.bat
A	k8s/k8s-up.bat
A	k8s/logs/-placeholder-
A	k8s/metallb-config.yaml
A	k8s/o11y-forward-stop.bat
A	k8s/o11y-forward.bat
A	k8s/o11y-full-on.bat
A	k8s/o11y-log-off.bat
A	k8s/o11y-log-on.bat
A	k8s/o11y-off.bat
A	k8s/o11y-on.bat
A	k8s/o11y-test.bat
A	k8s/o11y-verify.bat
A	k8s/values/activemq.yaml
A	k8s/values/aukeep.yaml
A	k8s/values/backend.yaml
A	k8s/values/biztree.yaml
A	k8s/values/blinky-postern.yaml
A	k8s/values/enyman.yaml
A	k8s/values/gateway.yaml
A	k8s/values/kcmaster.yaml
A	k8s/values/keycloak.yaml
A	k8s/values/keysmith.yaml
A	k8s/values/paacman.yaml
A	k8s/values/pacman.yaml
A	k8s/values/postgres.yaml
A	paacMan/Dockerfile
A	paacMan/Dockerfile.lx
A	paacMan/compose.yaml
A	paacMan/docker-compose-build.bat
A	paacMan/pom.xml
A	paacMan/src/main/java/pro/mir0n/esquire/paacMan/PaacManApplication.java
A	paacMan/src/main/java/pro/mir0n/esquire/paacMan/changes.txt
A	paacMan/src/main/java/pro/mir0n/esquire/paacMan/messaging/BizRequestHandler.java
A	paacMan/src/main/resources/application.yml
A	paacMan/src/main/resources/logback-spring.xml
A	paacMan/src/test/java/pro/mir0n/esquire/paacMan/messaging/BizRequestHandlerTest.java
A	paacMan/src/test/resources/logback-test.xml
A	pacMan.lib/Dockerfile.domain
A	pacMan.lib/src/main/resources/META-INF/domain/aukeep.yml
A	pacMan.lib/src/main/resources/META-INF/domain/biztree.yml
A	pacMan.lib/src/main/resources/META-INF/domain/enyman.yml
A	pacMan.lib/src/main/resources/META-INF/domain/esq-entity-dictionaries.xml
A	pacMan.lib/src/main/resources/META-INF/domain/esq-object-kinds.xml
A	pacMan.lib/src/main/resources/META-INF/domain/gateward.yml
A	pacMan.lib/src/main/resources/META-INF/domain/gateway.yml
A	pacMan.lib/src/main/resources/META-INF/domain/mesnie.yml
A	pacMan/Dockerfile
A	pacMan/Dockerfile.lx
A	pacMan/compose.yaml
A	pacMan/docker-compose-build.bat
A	pacMan/pom.xml
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/PacManApplication.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/AcctOperation.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/IAcctTransactionProcessor.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/dto/AcctTransactionSingle.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/jpa/EsqAcctTransactionJpa.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/jpa/EsqAcctTransactionRepository.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorSingle.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorTransfer.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionService.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/audit/AuditConfig.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/changes.txt
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/controller/PacManController.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/jpa/EsqAcctRepository.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/messaging/EntityBusAdapter.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/BizValidatorFactory.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/IPacManService.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/PacManCommands.java
A	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/impl/PacManService.java
A	pacMan/src/main/resources/META-INF/oracle-acct-transaction.xml
A	pacMan/src/main/resources/META-INF/oracle-acct.xml
A	pacMan/src/main/resources/META-INF/postgres-acct-transaction.xml
A	pacMan/src/main/resources/META-INF/postgres-acct.xml
A	pacMan/src/main/resources/application.yml
A	pacMan/src/main/resources/logback-spring.xml
A	pacMan/src/test/java/pro/mir0n/esquire/pacMan/MappingXmlWellFormedTest.java
A	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/jpa/AcctTransactionSqlTest.java
A	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorTransferTest.java
A	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionServiceTest.java
A	pacMan/src/test/java/pro/mir0n/esquire/pacMan/controller/PacManControllerTest.java
A	pacMan/src/test/java/pro/mir0n/esquire/pacMan/service/PacManServiceTest.java
A	pacMan/src/test/resources/logback-test.xml
M	pom.xml
A	test/JaCoCo/framed.html
A	test/audit-smoke/README.md
A	test/audit-smoke/run.sh
A	test/config-parity/config-parity.py
A	test/freshness-guard/run.sh
A	test/health-smoke/README.md
A	test/health-smoke/run.sh
A	test/o11y/fleet-compact-k8s.bat
A	test/o11y/fleet-compact.bat
A	test/o11y/fleet-supercompact-k8s.bat
A	test/o11y/o11y-aspects.py
A	test/o11y/o11y-drive.py
A	test/o11y/o11y-full.py
A	test/o11y/o11y-inventory.py
A	test/o11y/o11y-verify.py
 724 files changed, 128279 insertions(+), 21 deletions(-)
```

---

*From `v2.0.5` till `HEAD`*
