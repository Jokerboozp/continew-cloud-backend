/*
 * Copyright (c) 2022-present Charles7c Authors. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package top.continew.cloud.common.core.model;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 轻量级统一响应包装（供网关与内部 Feign 契约共用，无 Servlet 依赖）
 *
 * @param <T> 响应数据类型
 * @author Jokerboozp
 * @since 1.0.0
 */
@Data
public class CloudResult<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 状态码（"0" 表示成功）
     */
    private String code;

    /**
     * 状态消息
     */
    private String msg;

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 时间戳
     */
    private long timestamp;

    /**
     * 构造成功响应
     *
     * @param data 数据
     * @param <T>  数据类型
     * @return 成功响应
     */
    public static <T> CloudResult<T> ok(T data) {
        CloudResult<T> result = new CloudResult<>();
        result.setCode("0");
        result.setMsg("ok");
        result.setSuccess(true);
        result.setData(data);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    /**
     * 构造失败响应（默认错误码 500）
     *
     * @param msg 错误消息
     * @param <T> 数据类型
     * @return 失败响应
     */
    public static <T> CloudResult<T> fail(String msg) {
        return fail("500", msg);
    }

    /**
     * 构造失败响应
     *
     * @param code 错误码
     * @param msg  错误消息
     * @param <T>  数据类型
     * @return 失败响应
     */
    public static <T> CloudResult<T> fail(String code, String msg) {
        CloudResult<T> result = new CloudResult<>();
        result.setCode(code);
        result.setMsg(msg);
        result.setSuccess(false);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }
}
