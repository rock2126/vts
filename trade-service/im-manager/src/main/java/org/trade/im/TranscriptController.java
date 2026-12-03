package org.trade.im;

import jakarta.servlet.http.HttpServletRequest;

import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;

@RestController
class TranscriptController {
    private final ImIdentity identity;
    private final TranscriptionService transcription;

    TranscriptController(ImIdentity identity, TranscriptionService transcription) {
        this.identity = identity;
        this.transcription = transcription;
    }

    @PostMapping("/{scope:guest|user|desk}/sessions/{id}/attachments/{seq}/transcript")
    R<TranscriptionService.Result> transcript(
            @PathVariable String scope,
            @PathVariable String id,
            @PathVariable long seq,
            @RequestParam(defaultValue = "false") boolean retry,
            HttpServletRequest req) {
        var actor =
                switch (scope) {
                    case "guest" -> identity.guest(req.getHeader("X-Im-Guest"));
                    case "desk" -> identity.desk();
                    default -> identity.login();
                };
        return R.data(transcription.request(actor, id, seq, retry));
    }

    @ExceptionHandler(ImTypes.Problem.class)
    org.springframework.http.ResponseEntity<R<Void>> problem(ImTypes.Problem e) {
        return org.springframework.http.ResponseEntity.status(e.code)
                .body(R.fail(e.code, e.getMessage()));
    }
}
