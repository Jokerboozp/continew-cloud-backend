/*
 * Copyright (c) 2026 Jokerboozp
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 */

package top.continew.cloud.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import top.continew.cloud.ai.ChatStore.Reply;
import top.continew.cloud.ai.ChatStore.Turn;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeoutException;

/**
 * 一个请求对应一次预留。仅在完整响应落库后发送完成事件。
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Service
class ChatService {

    @Resource
    private ChatClient.Builder chatClientBuilder;
    @Resource
    private ChatStore store;
    @Resource
    private AiLimits limits;
    private ChatClient client;
    private Duration timeout;

    @PostConstruct
    void init() {
        this.client = chatClientBuilder.build();
        this.timeout = Duration.ofSeconds(limits.timeoutSeconds());
    }

    Reply chat(Turn turn) {
        Output output = new Output();
        try {
            ChatResponse response = Mono.fromCallable(() -> client.prompt().messages(turn.context())
                .call().chatResponse()).subscribeOn(Schedulers.boundedElastic()).timeout(timeout)
                .onErrorMap(TimeoutException.class, e -> new ResponseStatusException(
                    HttpStatus.GATEWAY_TIMEOUT, "模型响应超时"))
                .block();
            output.append(response);
            return finish(turn, output);
        } catch (RuntimeException ex) {
            store.fail(turn, false);
            if (ex instanceof ResponseStatusException error) {
                throw error;
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "模型调用失败");
        }
    }

    Flux<ServerSentEvent<Object>> stream(Turn turn) {
        Output output = new Output();
        Mono<Long> deadline = Mono.delay(timeout).flatMap(t -> Mono.error(new TimeoutException()));
        Flux<ServerSentEvent<Object>> chunks = Flux
            .defer(() -> client.prompt().messages(turn.context())
                .stream().chatResponse())
            .subscribeOn(Schedulers.boundedElastic())
            .takeUntilOther(deadline).publishOn(Schedulers.boundedElastic(), 1)
            .map(output::append).filter(text -> !text.isEmpty())
            .map(text -> event("delta", Map.of("text", text)));
        return Flux.concat(Mono.just(event("start", turn.conversationId())), chunks,
            Mono.fromCallable(() -> {
                if (!output.finished) {
                    throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "模型流提前结束");
                }
                Reply reply = finish(turn, output);
                return event("done",
                    Map.of("tokens", reply.tokens(), "estimated", reply.estimated()));
            }).subscribeOn(Schedulers.boundedElastic()))
            .onErrorResume(ex -> Mono.fromCallable(() -> {
                store.fail(turn, output.started);
                return event("error", ex instanceof TimeoutException ? "模型响应超时" : "对话未完成");
            }).subscribeOn(Schedulers.boundedElastic()))
            .doOnCancel(
                () -> Schedulers.boundedElastic().schedule(() -> store.fail(turn, output.started)));
    }

    private ServerSentEvent<Object> event(String type, Object data) {
        return ServerSentEvent.builder(data).event(type).build();
    }

    private Reply finish(Turn turn, Output output) {
        if (output.answer.toString().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "模型返回空内容");
        }
        return store.complete(turn, output.answer.toString(), output.total);
    }

    // 部分兼容接口只在最后一个无正文的块中返回累计用量。
    private static final class Output {

        private final StringBuilder answer = new StringBuilder();
        private long total;
        private volatile boolean started;
        private boolean finished;

        String append(ChatResponse response) {
            if (response == null) {
                return "";
            }
            if (response.getMetadata() != null && response.getMetadata().getUsage() != null) {
                Integer tokens = response.getMetadata().getUsage().getTotalTokens();
                if (tokens != null && tokens > 0) {
                    total = tokens;
                }
            }
            if (response.getResult() == null || response.getResult().getOutput() == null) {
                return "";
            }
            String reason = response.getResult().getMetadata().getFinishReason();
            if (reason != null && !reason.isBlank()) {
                finished = true;
            }
            String text = response.getResult().getOutput().getText();
            if (text == null) {
                return "";
            }
            if (answer.length() + text.length() > 131072) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "模型回复过长");
            }
            if (!text.isEmpty()) {
                started = true;
            }
            answer.append(text);
            return text;
        }
    }
}
