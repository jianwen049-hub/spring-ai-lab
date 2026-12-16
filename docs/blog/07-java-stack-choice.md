# 07 · 服务已经是 Spring Boot，我到底用哪套

这个仓库里的 Java 类是照着 Spring AI 的样子自己写的，`pom.xml` 里没有 Spring AI 的依赖，不配密钥也能跑冒烟。下面是真要接到 Boot 工程时我会怎么选。

退款问答是加在现有服务上的。服务是 Spring Boot，数据库是 PostgreSQL，订单和退款接口都在。我不想为了接个模型再单独起一个 Python 服务。

框架就两个，我用 Spring AI。调用方式和 `RestClient` 差不多，检索、工具都挂在 `ChatClient` 上，配置还是原来那套。LangChain4j 也能做，而且不绑 Spring，但这边已经是 Boot 了，没必要同一个进程里再来一种写法。Python 的 LangChain 我只用来看工具调用长什么样，不放进这个服务。

版本别抄错。Spring Boot 3 用 Spring AI 1.1 这一支。Spring AI 2.x 是给 Boot 4 的，塞进 Boot 3 的工程会对不上。LangChain4j 自己把 Boot 3 和 Boot 4 的 starter 分开了。`pom.xml` 注释里以前只写了 1.0，已经改成按 Boot 版本选。

向量库也没上新的。退款说明就那些文档，量不大，PostgreSQL 本来就有，用 pgvector 就行，备份和权限都不用另搞。文档特别多，或者公司已经有 Elasticsearch，再考虑 Milvus 或直接用搜索集群。

这里的 `InMemoryVectorStore` 只是按词撞上没有来打分，好让没网也能跑。它不是 pgvector，也不是 Chroma。Chroma 怎么用写在 [rag-agent-lab 第 03 篇](https://github.com/jianwen049-hub/rag-agent-lab/blob/main/docs/blog/03-vector-db-choice.md)。

退款会改账，所以工具还在这个 Java 进程里。同一个订单打两次，`IdempotentToolGuard` 把第一次的结果返回去。别的系统也要来查，才用 MCP 把接口露出去。只给自己这个服务用的，就别先拆。

模型用大家都能对上的 OpenAI 那种接口。国内我碰到的是 DeepSeek、通义，自己电脑上试可以用 Ollama。换模型就是改地址和密钥，退款那段代码不用跟着换框架。
