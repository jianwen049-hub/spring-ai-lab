# 07 · 服务已经是 Spring Boot 时，Java 侧我怎么选

> 这个仓库里的类是按 Spring AI 的形状写的 JDK 存根，`pom.xml` 没有引入 Spring AI 依赖，冒烟检查不需要密钥。下面说的是接到真正的 Boot 工程时我会怎么选，不是这个 lab 已经跑过的版本。

## 当时要决定的事

退款问答要加进现有服务。服务是 Spring Boot，库是 PostgreSQL，旁边已经有订单和退款接口。不打算为了接模型再养一套 Python 服务。

要定四件事：用哪套 Java 库、Boot 版本配哪条线、向量放哪、工具留在哪。

## 框架

两条都能用。

- **Spring AI**。调用长得像 `RestClient`：`ChatClient` 上挂 Advisor、工具和检索。服务本来就是 Spring 时，配置、观测都还在原来的那套里。
- **LangChain4j**。更像声明一个 Java 接口，由库去实现。不绑死 Spring，Quarkus 或普通 Java 工程也能用。Spring 工程一样能接。

我这条服务继续用 Spring AI。LangChain4j 不是不能用，而是没必要在同一个进程里再引入第二种写法。Python 的 LangChain 只拿来对照工具调用长什么样，不进这个服务。

## 版本

Spring AI 2.x 配 Spring Boot 4。Boot 3 的老服务用 Spring AI 1.1 这一支，不能把 2.x 的依赖直接塞进 Boot 3 的工程。LangChain4j 给 Boot 3 和 Boot 4 分了两套 starter。

这个 lab 的 `pom.xml` 注释里原先只写了 1.0 的 BOM，容易让人在 Boot 3 工程里抄错。注释已改成按 Boot 大版本选线。

## 向量放哪

制度、退款说明这种文档，量不大。公司已经在用 PostgreSQL，就用 **pgvector**，备份和权限都还是原来的库。文档很多、或者本来就有 Elasticsearch，再单独上 Milvus、Elasticsearch。

本仓库的 `InMemoryVectorStore` 只按词有没有重合来打分，用来固定检索接口、让冒烟检查离线能跑。它不是 pgvector，也不是 Chroma。Chroma 的用法在 [rag-agent-lab 第 03 篇](https://github.com/jianwen049-hub/rag-agent-lab/blob/main/docs/blog/03-vector-db-choice.md)。

## 工具留在哪

退款会改账，继续留在这个 JVM 里，用 `IdempotentToolGuard` 按订单号挡住第二次。只有别的应用也要调同一批查询时，才用 MCP 把工具暴露出去。只给这一个 Spring 进程用的工具，不先拆成 MCP。

模型地址用各家都提供的 OpenAI 兼容接口就行，国内常见的是 DeepSeek、通义，本机调试可以用 Ollama。换模型主要是改地址和密钥，业务代码不必跟着换一套框架。
