package com.gzhuoj.contest.validator;

import com.gzhuoj.contest.dto.req.Judge.RegContestJudgeSubmitReqDTO;
import common.enums.Language;
import common.exception.ClientException;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

import static org.gzhuoj.common.sdk.convention.errorcode.BaseErrorCode.SUBMISSION_LANGUAGE_NOT_SUPPORT;
import static org.gzhuoj.common.sdk.convention.errorcode.BaseErrorCode.SUBMISSION_LENGTH_TOO_LONG;

@Component
public class JudgeValidator {
    private final static List<Integer> SUPPORT_LANGUAGE = Arrays.asList(
            Language.C.getCode(),
            Language.Go.getCode(),
            Language.Java.getCode(),
            Language.CPlusPlus.getCode(),
            Language.Python.getCode()
    );

    /**
     * 评测参数校验
     */
    public void submitArgChecker(RegContestJudgeSubmitReqDTO requestParam){
        // 评测语言是否支持
        if(!SUPPORT_LANGUAGE.contains(requestParam.getLanguage())){
            throw new ClientException(SUBMISSION_LANGUAGE_NOT_SUPPORT);
        }
        //代码长度限制
        if (requestParam.getCode() == null || requestParam.getCode().isBlank()) throw new ClientException("请先填写源代码");
        if(requestParam.getCode().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 65535){
            throw new ClientException(SUBMISSION_LENGTH_TOO_LONG);
        }
    }
}
