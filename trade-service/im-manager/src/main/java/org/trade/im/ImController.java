package org.trade.im;

import static org.trade.im.ImTypes.*;

import jakarta.servlet.http.HttpServletRequest;

import org.springblade.core.tool.api.R;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class ImController {
    record Open(String language) {}

    record Send(String clientId, String body) {}

    record Cursor(long seq) {}

    record Change(String action, int version, String target) {}

    record Accept(String code, String language) {}

    record Flag(boolean blocked) {}

    private final ConversationService service;
    private final ImIdentity identity;
    private final KnowledgeService knowledge;
    private final RetryTemplate sendRetry =
            RetryTemplate.builder()
                    .maxAttempts(3)
                    .uniformRandomBackoff(10, 50)
                    .retryOn(PessimisticLockingFailureException.class)
                    .build();

    ImController(ConversationService service, ImIdentity identity, KnowledgeService knowledge) {
        this.service = service;
        this.identity = identity;
        this.knowledge = knowledge;
    }

    private Actor actor(String scope, HttpServletRequest req) {
        return switch (scope) {
            case "guest" -> identity.guest(req.getHeader("X-Im-Guest"));
            case "desk" -> identity.desk();
            case "user" -> identity.login();
            default -> throw new Problem(404, "NOT_FOUND");
        };
    }

    @ExceptionHandler(Problem.class)
    public ResponseEntity<R<Void>> problem(Problem e) {
        return ResponseEntity.status(e.code).body(R.fail(e.code, e.getMessage()));
    }

    @ExceptionHandler(org.springframework.dao.DataAccessException.class)
    public ResponseEntity<R<Void>> storageFailure(
            org.springframework.dao.DataAccessException failure) {
        boolean transientFailure =
                failure instanceof org.springframework.dao.TransientDataAccessException
                        || failure
                                instanceof
                                org.springframework.dao.DataAccessResourceFailureException;
        int code = transientFailure ? 503 : 500;
        org.slf4j.LoggerFactory.getLogger(ImController.class)
                .error("IM storage operation failed ({})", failure.getClass().getSimpleName());
        return ResponseEntity.status(code)
                .body(R.fail(code, transientFailure ? "TEMPORARILY_UNAVAILABLE" : "STORAGE_ERROR"));
    }

    @PostMapping("/guest/token")
    public R<String> token(HttpServletRequest req) {
        return R.data(identity.issue(req));
    }

    @PostMapping("/{scope:guest|user}/sessions")
    public R<Session> open(
            @PathVariable String scope, @RequestBody Open body, HttpServletRequest req) {
        return R.data(
                scope.equals("guest")
                        ? service.openGuest(req.getHeader("X-Im-Guest"), body.language())
                        : service.open(identity.login(), body.language()));
    }

    @GetMapping("/{scope:guest|user}/sessions")
    public R<List<Session>> sessions(
            @PathVariable String scope,
            @RequestParam(defaultValue = "0") long before,
            @RequestParam(required = false) String cursor,
            HttpServletRequest req) {
        return R.data(service.list(actor(scope, req), before, cursor));
    }

    @GetMapping("/{scope:guest|user|desk}/sessions/{id}")
    public R<ThreadView> thread(
            @PathVariable String scope,
            @PathVariable String id,
            @RequestParam(defaultValue = "0") long after,
            HttpServletRequest req) {
        Actor caller = actor(scope, req);
        return R.data(
                caller.staff()
                        ? service.thread(caller, id, after)
                        : service.participantThread(caller, id, after));
    }

    @PostMapping("/{scope:guest|user|desk}/sessions/{id}/messages")
    public R<Message> send(
            @PathVariable String scope,
            @PathVariable String id,
            @RequestBody Send body,
            HttpServletRequest req) {
        // The proxy starts a new transaction per attempt. The same client ID is used throughout.
        return R.data(
                sendRetry.execute(
                        attempt ->
                                service.send(actor(scope, req), id, body.clientId(), body.body())));
    }

    @PostMapping(
            value = "/{scope:guest|user|desk}/sessions/{id}/attachments",
            consumes = "multipart/form-data")
    public R<Message> upload(
            @PathVariable String scope,
            @PathVariable String id,
            @RequestParam String clientId,
            @RequestParam(defaultValue = "") String body,
            @RequestParam org.springframework.web.multipart.MultipartFile file,
            HttpServletRequest req)
            throws java.io.IOException {
        Actor who = actor(scope, req);
        ImUpload upload = ImUpload.from(file);
        return R.data(sendRetry.execute(attempt -> service.send(who, id, clientId, body, upload)));
    }

    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public ResponseEntity<R<Void>> tooLarge() {
        return ResponseEntity.status(413).body(R.fail(413, "FILE_TOO_LARGE"));
    }

    @GetMapping("/{scope:guest|user|desk}/sessions/{id}/attachments/{seq}")
    public ResponseEntity<byte[]> download(
            @PathVariable String scope,
            @PathVariable String id,
            @PathVariable long seq,
            HttpServletRequest req) {
        var file = service.download(actor(scope, req), id, seq);
        return ResponseEntity.ok()
                .cacheControl(org.springframework.http.CacheControl.noStore())
                .header("X-Content-Type-Options", "nosniff")
                .header("Content-Security-Policy", "default-src 'none'; sandbox")
                .header(
                        "Content-Disposition",
                        org.springframework.http.ContentDisposition.attachment()
                                .filename(file.filename(), java.nio.charset.StandardCharsets.UTF_8)
                                .build()
                                .toString())
                .contentType(org.springframework.http.MediaType.parseMediaType(file.mediaType()))
                .body(file.data());
    }

    @PutMapping("/{scope:guest|user|desk}/sessions/{id}/read")
    public R<Boolean> read(
            @PathVariable String scope,
            @PathVariable String id,
            @RequestBody Cursor body,
            HttpServletRequest req) {
        service.read(actor(scope, req), id, body.seq());
        return R.data(true);
    }

    @PostMapping("/{scope:guest|user|desk}/sessions/{id}/actions")
    public R<Session> action(
            @PathVariable String scope,
            @PathVariable String id,
            @RequestBody Change body,
            HttpServletRequest req) {
        return R.data(
                service.action(
                        actor(scope, req),
                        id,
                        text(body.action(), 16),
                        body.version(),
                        body.target()));
    }

    @GetMapping("/desk/sessions")
    public R<List<Session>> desk(
            @RequestParam(defaultValue = "waiting") String tab,
            @RequestParam(defaultValue = "0") long before,
            @RequestParam(required = false) String cursor) {
        return R.data(service.desk(identity.desk(), tab, before, cursor));
    }

    @GetMapping("/desk/me")
    public R<Map<String, Object>> me() {
        Actor actor = identity.desk();
        return R.data(Map.of("id", actor.id(), "supervisor", actor.supervisor()));
    }

    record BrandSetting(String brand, boolean enabled) {}

    record AgentGrant(String brand, String userId, boolean grant) {}

    @GetMapping("/desk/brand")
    public R<Boolean> brand(@RequestParam String brand) {
        Actor staff = identity.desk();
        require(staff.supervisor(), 403, "SUPERVISOR_REQUIRED");
        return R.data(service.aiEnabled(staff.tenant(), brand));
    }

    @PostMapping("/desk/brand")
    public R<Boolean> brand(@RequestBody BrandSetting args) {
        service.configure(identity.desk(), args.brand(), args.enabled());
        return R.data(true);
    }

    @PostMapping("/desk/queue")
    public R<Boolean> queue(@RequestBody AgentGrant args) {
        service.grantQueue(identity.desk(), args.brand(), args.userId(), args.grant());
        return R.data(true);
    }

    @GetMapping("/desk/faq")
    public R<List<Faq>> faqs() {
        return R.data(knowledge.list(identity.desk()));
    }

    @PostMapping("/desk/faq")
    public R<Boolean> saveFaq(@RequestBody Faq faq) {
        knowledge.save(identity.desk(), faq);
        return R.data(true);
    }

    @GetMapping("/{scope:guest|user}/questions")
    public R<List<String>> questions(
            @PathVariable String scope, @RequestParam String language, HttpServletRequest req) {
        Actor owner = actor(scope, req);
        return R.data(knowledge.questions(owner.tenant(), owner.brand(), language(language)));
    }

    @PostMapping("/user/invites")
    public R<String> invite() {
        return R.data(service.invite(identity.login()));
    }

    @PostMapping("/user/contacts")
    public R<Session> accept(@RequestBody Accept body) {
        return R.data(service.accept(identity.login(), body.code(), body.language()));
    }

    @PostMapping("/user/sessions/{id}/block")
    public R<Boolean> block(@PathVariable String id, @RequestBody Flag body) {
        service.block(identity.login(), id, body.blocked());
        return R.data(true);
    }

    @PostMapping("/user/claim-guest")
    public R<Boolean> claimGuest(@RequestHeader("X-Im-Guest") String token) {
        service.claimGuest(identity.login(), token);
        return R.data(true);
    }
}
