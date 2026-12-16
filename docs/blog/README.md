# 技术博客（中文深拆）

围绕 **Spring AI 在支付 / 风控 / 运营后端的真实落地**：从 RestTemplate 硬调到 ChatClient，再到 Advisor、Tool 幂等、RAG 抽象、SSE 与 Token 预算。

| # | 标题 | 代码锚点 |
|---|------|----------|
| [01](./01-resttemplate-pain-to-chatclient.md) | RestTemplate 硬调 LLM 为什么会在业务里炸掉 | `chat/ChatModel.java` · `ChatClient.java` · `StubChatModel.java` |
| [02](./02-advisors-tools-structured.md) | Advisor、Tool Calling 与结构化输出 | `advisor/*` · `tool/*` · `structured/*` |
| [03](./03-rag-vectorstore.md) | VectorStore 抽象 vs 手工拼装 RAG | `rag/*` · `advisor/RagAdvisor.java` |
| [04](./04-sse-token-idempotent.md) | SSE 流式、Token 预算与支付域 Tool 幂等 | `stream/*` · `TokenBudgetAdvisor` · `IdempotentToolGuard` |
| [05](./05-tool-boundary-and-eval-gate.md) | 工具放在哪，改提示词前先过固定问句 | `eval/EvalGate.java` · `IdempotentToolGuard` · `SmokeMain` |
| [06](./06-empty-retrieval-on-java-side.md) | 空检索被放过去，模型编退款规则 | `advisor/RagAdvisor.java` · `SmokeMain` |
| [07](./07-java-stack-choice.md) | 服务已经是 Spring Boot 时怎么选 | `lab/pom.xml` 的版本注释 · `InMemoryVectorStore` |
| [08](./08-how-i-wired-the-refund-assistant.md) | 从一次 HTTP 调用讲到退款工具、检索和固定问句 | `ChatClient` · `RagAdvisor` · `RefundTool` · `EvalGate` |
| [09](./09-bad-answers-and-memory.md) | 答非所问、第二句忘了订单号、答案又长又不准 | `RagAdvisor` · `TokenBudgetAdvisor` · `ChatClient` · `EvalGate` |
