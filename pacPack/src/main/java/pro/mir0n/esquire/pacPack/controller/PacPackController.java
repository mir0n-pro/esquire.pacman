/*
 *  Esquire frameworks (tm)
 *  pacPack service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/28/2026 mir0n  v2.0.7 -- created: GET /esq-cmd, POST /esq-cmd-save, /esq-cmd-del and /esq-ugrp
 * 12/29/2026 mir0n  v2.0.7 -- /esq-ugrp takes add and remove, with the user in the body
 */

package pro.mir0n.esquire.pacPack.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pro.mir0n.esquire.backend.dto.EsqEntity;
import pro.mir0n.esquire.pacMan.dto.entity.EsqUserGroup;
import pro.mir0n.esquire.pacPack.service.IPacPackService;

import java.util.Map;

/**
 * @author mir0n
 */
@Tag(
        name = "Esquire user group REST API",
        description = "REST API to manage user groups"
)
@RestController
@RequestMapping(path = "", produces = {MediaType.APPLICATION_JSON_VALUE})
@AllArgsConstructor
@Validated
@CrossOrigin(origins = "http://localhost:4200")
public class PacPackController {

    private static final org.slf4j.Logger devLog = LoggerFactory.getLogger("develop." + PacPackController.class.getName());

    private final IPacPackService iPacPackService;

    @Operation(summary = "Save a user group")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "HTTP Status OK",
                    content = @Content(schema = @Schema(implementation = EsqUserGroup.class))),
            @ApiResponse(responseCode = "404", description = "HTTP Status Not Found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/esq-cmd-save")
    public ResponseEntity<EsqEntity> esquireCommandSave(
           @Parameter(description = "Entity kind code")
           @RequestParam(name = "kind", required = true) Integer kind,
           @Parameter(description = "Entity id")
           @RequestParam(name = "id", required = true) String id,
           @Parameter(description = "Command code")
           @RequestParam(name = "cmd", required = false, defaultValue = "save") String cmd,
           @RequestBody Map<String, Object> fields
    ) {
        EsqEntity ret = iPacPackService.esquireCommandSave(kind, id, cmd, fields);
        devLog.debug("esquireCommandSave: kind:{}, id:{}, cmd:{}, result:{}", kind, id, cmd, ret);
        return ResponseEntity.status(HttpStatus.OK).body(ret);
    }

    @Operation(summary = "Delete a user group")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "HTTP Status OK"),
            @ApiResponse(responseCode = "404", description = "HTTP Status Not Found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/esq-cmd-del")
    public ResponseEntity<Void> esquireCommandDelete(
           @Parameter(description = "Entity kind code")
           @RequestParam(name = "kind", required = true) Integer kind,
           @Parameter(description = "Entity id")
           @RequestParam(name = "id", required = true) String id,
           @Parameter(description = "Command code")
           @RequestParam(name = "cmd", required = false, defaultValue = "delete") String cmd
    ) {
        iPacPackService.esquireCommandDelete(kind, id, cmd);
        devLog.debug("esquireCommandDelete: kind:{}, id:{}, cmd:{}", kind, id, cmd);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Add a user to a group, or remove one")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "HTTP Status OK"),
            @ApiResponse(responseCode = "400", description = "HTTP Status Bad Request",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "HTTP Status Not Found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/esq-ugrp")
    public ResponseEntity<Void> esquireCommandMember(
           @Parameter(description = "Entity kind code of the group")
           @RequestParam(name = "kind", required = true) Integer kind,
           @Parameter(description = "Entity id of the group")
           @RequestParam(name = "id", required = true) String id,
           @Parameter(description = "Command code: 'add' or 'remove'")
           @RequestParam(name = "cmd", required = true) String cmd,
           @Parameter(description = "The user: 'usr_id'")
           @RequestBody Map<String, Object> fields
    ) {
        iPacPackService.esquireCommandMember(kind, id, cmd, fields);
        devLog.debug("esquireCommandMember: kind:{}, id:{}, cmd:{}, fields:{}", kind, id, cmd, fields);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Read a user group")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "HTTP Status OK",
                    content = @Content(schema = @Schema(implementation = EsqUserGroup.class))),
            @ApiResponse(responseCode = "404", description = "HTTP Status Not Found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/esq-cmd")
    public ResponseEntity<EsqEntity> esquireCommand(
           @Parameter(description = "Entity kind code")
           @RequestParam(name = "kind", required = true) Integer kind,
           @Parameter(description = "Entity id")
           @RequestParam(name = "id", required = true) String id,
           @Parameter(description = "Command code: 'details' only")
           @RequestParam(name = "cmd", required = false, defaultValue = "details") String cmd
    ) {
        EsqEntity ret = iPacPackService.esquireCommand(kind, id, cmd);
        devLog.debug("esquireCommand: kind:{}, id:{}, cmd:{}, result:{}", kind, id, cmd, ret);
        return ResponseEntity.status(HttpStatus.OK).body(ret);
    }
}
