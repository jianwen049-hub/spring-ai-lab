# 06 · Java 侧把空检索放过去，模型就会编一条退款规则

> 对应代码：`lab/src/main/java/com/jianwen/springailab/advisor/RagAdvisor.java` · `SmokeMain.java`

## 问题背景

我在 Java 服务里加退款问答。Controller 还是原来的，模型调用放进 `ChatClient`，检索放进 `RagAdvisor`。用知识库里有的问题试，回答能带上「T+1」。换一句库外的话，「今天月球汇率是多少」，接口仍返回一段像制度的说明。

`RagAdvisor.before` 当时的写法：`similaritySearch` 为空就 `return messages`。后面的调用和查到了文档时长得一样。空列表在 Java 里通常表示没有数据，到了模型这里却变成「没有额外约束，可以按常识写」。

## 为什么会遇到

Java 服务习惯把「没有数据」留给下游自己判断。查询订单查不到会返回空列表，调用方再决定 404。套到模型上，空列表的含义变了：模型没有义务把空列表理解成拒答，它会用参数里的常识补全文。

Spring AI 的 Advisor 管道容易让人觉得「RAG Advisor 加上了，幻觉就处理了」。Advisor 只在命中时插入上下文，命中失败的分支如果没写，就等于没处理。

## 最终怎么解

空结果也插入一条系统消息：`检索结果为空。不要回答业务事实，直接说明知识库没有查到。`

`SmokeMain` 用「今天月球汇率是多少」打这条分支。这句话和种子文档（退款、订单号、风控码、夜间批处理）没有共同词，`InMemoryVectorStore` 的重合分为 0，不进入结果。断言第一条系统消息里有「知识库没有查到」。

这仍然是提示约束。我另用 Python 写了 `grounded_answer`，检索为空或草稿没有来源标记时直接丢掉草稿。那是为了把规则写成能离线断言的函数，方便对照。Java 这条链路还没有在 `Advisor.after` 里做同样的拦截，所以这里不写成已经做完。

## 接入时另外三件已经在这个仓库里的事

| 碰到的问题 | 为什么出现 | 代码里怎么处理 |
|---|---|---|
| 模型输出包一层 markdown，退款决策解析失败 | 只在提示词里要求 JSON | `StructuredOutputParser` 解析失败就失败，不把散文当成拒绝退款 |
| 同一订单退两次 | 模型重试和用户双击都会再次调用工具 | `IdempotentToolGuard` 按 `refund_order` + `orderId` 回放第一次结果 |
| 改提示词之后不知道是检索坏了还是措辞变了 | 没有固定问句 | `EvalGate.refundBaseline()`，失败数必须为 0 |

向量库在这个 lab 里是 `InMemoryVectorStore`：按词重合排序，用来把检索接口固定下来。它不是 Chroma，也没有元数据过滤。元数据过滤和混合检索写在 [rag-agent-lab 的向量库一篇](https://github.com/jianwen049-hub/rag-agent-lab/blob/main/docs/blog/03-vector-db-choice.md)，不要把内存打分说成生产向量库。
