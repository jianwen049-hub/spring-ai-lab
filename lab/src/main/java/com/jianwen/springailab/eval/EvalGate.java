package com.jianwen.springailab.eval;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Fixed questions that must keep passing before a prompt or model swap ships.
 * A failure is a count, not a feeling.
 */
public final class EvalGate {

    public static final class Case {
        public final String name;
        public final String prompt;
        public final String expectContains;

        public Case(String name, String prompt, String expectContains) {
            this.name = name;
            this.prompt = prompt;
            this.expectContains = expectContains;
        }
    }

    /** Baseline the refund assistant was accepted against. Do not edit to make a red run green. */
    public static List<Case> refundBaseline() {
        List<Case> cases = new ArrayList<>();
        cases.add(new Case("echo", "你好，支付通道探测", "stub-ok"));
        cases.add(new Case("structured", "请给出结构化退款决策 JSON", "approve"));
        cases.add(new Case("rag-hint", "退款多久到账", "退款"));
        return cases;
    }

    public int failures(List<Case> cases, Function<String, String> answer) {
        int failed = 0;
        for (Case c : cases) {
            String got = answer.apply(c.prompt);
            if (got == null || !got.contains(c.expectContains)) {
                failed++;
            }
        }
        return failed;
    }
}
