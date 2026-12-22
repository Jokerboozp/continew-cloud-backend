/*
 * Copyright (c) 2026 Jokerboozp
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 */

package top.continew.cloud.ai;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import top.continew.cloud.api.system.dto.AiPrincipal;
import top.continew.cloud.api.system.feign.RemoteAiAccessApi;
import top.continew.cloud.common.core.constant.CloudHeaderConstants;
import top.continew.cloud.common.core.model.CloudResult;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/**
 * 聊天、个人历史和额度查询。异步阶段只持有已核验的身份。
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@RestController
@RequestMapping("/ai")
class ChatController {

    @Resource
    private RemoteAiAccessApi access;
    @Resource
    private ChatService service;
    @Resource
    private ChatStore store;
    @Resource
    private HttpServletRequest request;

    record Question(UUID conversationId, @NotBlank @Size(max = 4000) String message) {
    }

    private AiPrincipal owner() {
        String same = request.getHeader("SA-SAME-TOKEN");
        String auth = request.getHeader(CloudHeaderConstants.AUTHORIZATION);
        if (same == null || same.isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "请通过网关访问");
        }
        if (auth == null || auth.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "请先登录");
        }
        try {
            CloudResult<AiPrincipal> result = access.authorize(auth, same,
                request.getHeader(CloudHeaderConstants.TENANT_ID),
                request.getHeader(CloudHeaderConstants.TRACE_ID));
            if (result == null || !result.isSuccess() || result.getData() == null) {
                throw new ResponseStatusException(result != null && "401".equals(result.getCode())
                    ? HttpStatus.UNAUTHORIZED : HttpStatus.FORBIDDEN, "无权访问对话");
            }
            return result.getData();
        } catch (FeignException ex) {
            HttpStatus status = switch (ex.status()) {
                case 401 -> HttpStatus.UNAUTHORIZED;
                case 403 -> HttpStatus.FORBIDDEN;
                default -> HttpStatus.SERVICE_UNAVAILABLE;
            };
            throw new ResponseStatusException(status, "身份验证失败");
        }
    }

    private ChatStore.Turn prepare(Question input) {
        return store.reserve(owner(), input.conversationId(), input.message());
    }

    @PostMapping("/chat")
    CloudResult<ChatStore.Reply> chat(@Valid @RequestBody Question input) {
        return CloudResult.ok(service.chat(prepare(input)));
    }

    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    Flux<ServerSentEvent<Object>> stream(@Valid @RequestBody Question input) {
        return service.stream(prepare(input));
    }

    @GetMapping("/conversations")
    CloudResult<?> conversations(@RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit,
        @RequestParam(defaultValue = "0") @Min(0) int offset) {
        return CloudResult.ok(store.conversations(owner(), limit, offset));
    }

    @GetMapping("/conversations/{id}/messages")
    CloudResult<?> messages(@PathVariable UUID id,
        @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit,
        @RequestParam(defaultValue = "0") @Min(0) int offset) {
        return CloudResult.ok(store.history(owner(), id, limit, offset));
    }

    @DeleteMapping("/conversations/{id}")
    CloudResult<Boolean> delete(@PathVariable UUID id) {
        store.delete(owner(), id);
        return CloudResult.ok(true);
    }

    @GetMapping("/usage")
    CloudResult<ChatStore.Quota> usage() {
        return CloudResult.ok(store.usage(owner()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class})
    ResponseEntity<CloudResult<Void>> invalidRequest() {
        return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON)
            .body(CloudResult.fail("400", "请检查会话 ID、分页参数及消息长度（1 至 4000 字符）"));
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<CloudResult<Void>> error(ResponseStatusException error) {
        int status = error.getStatusCode().value();
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON)
            .body(CloudResult.fail(String.valueOf(status), error.getReason()));
    }
}
